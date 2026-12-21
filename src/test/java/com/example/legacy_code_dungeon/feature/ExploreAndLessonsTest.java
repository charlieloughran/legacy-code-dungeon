package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.GameType;
import com.example.legacy_code_dungeon.model.Language;
import com.example.legacy_code_dungeon.model.Lesson;
import com.example.legacy_code_dungeon.model.MultipleChoice;
import com.example.legacy_code_dungeon.repository.CategoryRepository;
import com.example.legacy_code_dungeon.repository.LanguageRepository;
import com.example.legacy_code_dungeon.repository.LessonRepository;
import com.example.legacy_code_dungeon.repository.MultipleChoiceRepository;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ExploreAndLessonsTest extends BaseFeatureTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LanguageRepository languageRepository;

    @Autowired
    private MultipleChoiceRepository multipleChoiceRepository;

    private Category food;
    private Category animals;
    private Category colours;
    private Lesson foodMultiChoice;
    private Lesson foodTyping;
    private Lesson animalsMatchThePairs;

    @BeforeEach
    void setUp() {
        Language english = languageRepository.findByCode("en")
                .orElseGet(() -> languageRepository.save(new Language("en", "English")));
        Language french = languageRepository.findByCode("fr")
                .orElseGet(() -> languageRepository.save(new Language("fr", "French")));

        food = categoryRepository.save(new Category("food"));
        animals = categoryRepository.save(new Category("animals"));
        colours = categoryRepository.save(new Category("colours"));

        foodMultiChoice = lessonRepository.save(new Lesson(food, GameType.MULTI_CHOICE, 1));
        foodTyping = lessonRepository.save(new Lesson(food, GameType.TYPING, 2));
        animalsMatchThePairs = lessonRepository.save(new Lesson(animals, GameType.MATCH_THE_PAIRS, 1));

        multipleChoiceRepository.save(new MultipleChoice(foodMultiChoice, english, french));
    }

    @AfterEach
    void tearDown() {
        multipleChoiceRepository.deleteAll();
        lessonRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void explorePageListsCategoriesAlphabetically() {
        Response response = page.navigate("/explore");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator(".category-list li")).hasText(new String[]{"Animals", "Colours", "Food"});
    }

    @Test
    void pickingACategoryShowsOnlyThatCategorysLessons() {
        page.navigate("/explore");
        page.locator("#category-" + food.getId() + " a").click();

        assertThat(page).hasURL(Pattern.compile(".*/lessons\\?category=" + food.getId() + "$"));
        assertThat(page.locator("h1")).hasText("Food lessons");
        assertThat(page.locator("#lesson-" + foodMultiChoice.getId())).containsText("Food · Multiple choice");
        assertThat(page.locator("#lesson-" + foodMultiChoice.getId())).containsText("Difficulty 1");
        assertThat(page.locator("#lesson-" + animalsMatchThePairs.getId())).hasCount(0);
    }

    @Test
    void userCanPickACategoryAndStartAMultipleChoiceLesson() {
        page.navigate("/explore");
        page.locator("#category-" + food.getId() + " a").click();
        page.locator("#lesson-" + foodMultiChoice.getId() + " a.btn").click();

        assertThat(page).hasURL(Pattern.compile(".*/lessons/" + foodMultiChoice.getId() + "/multi-choice$"));
        assertThat(page.locator("h1")).containsText("Multiple Choice");
    }

    @Test
    void matchThePairsLessonLinksToItsGameRoute() {
        page.navigate("/lessons?category=" + animals.getId());

        assertThat(page.locator("#lesson-" + animalsMatchThePairs.getId() + " a.btn"))
                .hasAttribute("href", "/lessons/" + animalsMatchThePairs.getId() + "/match-the-pairs");
    }

    @Test
    void typingLessonHasNoStartButtonYet() {
        page.navigate("/lessons?category=" + food.getId());

        assertThat(page.locator("#lesson-" + foodTyping.getId() + " a.btn")).hasCount(0);
        assertThat(page.locator("#lesson-" + foodTyping.getId())).containsText("Coming soon");
    }

    @Test
    void lessonsPageWithNoCategoryListsEveryLesson() {
        Response response = page.navigate("/lessons");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator("h1")).hasText("All lessons");
        assertThat(page.locator("#lesson-" + foodMultiChoice.getId())).isVisible();
        assertThat(page.locator("#lesson-" + animalsMatchThePairs.getId())).isVisible();
    }

    @Test
    void categoryWithNoLessonsShowsAFriendlyMessage() {
        page.navigate("/lessons?category=" + colours.getId());

        assertThat(page.locator("#no-lessons")).containsText("No lessons here yet");
    }

    @Test
    void unknownCategoryRedirectsToAllLessons() {
        page.navigate("/lessons?category=999999");

        assertThat(page).hasURL(Pattern.compile(".*/lessons$"));
        assertThat(page.locator("h1")).hasText("All lessons");
    }
}
