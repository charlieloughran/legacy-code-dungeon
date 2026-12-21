package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.config.TestSecurityConfiguration;
import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.GameType;
import com.example.legacy_code_dungeon.model.Lesson;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.AttemptRepository;
import com.example.legacy_code_dungeon.repository.CategoryRepository;
import com.example.legacy_code_dungeon.repository.LessonRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DashboardTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User currentUser;
    private Lesson foodLesson;
    private Lesson animalsLesson;
    private Lesson typingLesson;

    @BeforeEach
    void setUp() {
        currentUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        currentUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setUsername("charlie");
        currentUser.setXp(0);
        currentUser.setEnabled(true);
        userRepository.save(currentUser);

        Category food = categoryRepository.save(new Category("food"));
        Category animals = categoryRepository.save(new Category("animals"));
        foodLesson = lessonRepository.save(new Lesson(food, GameType.MULTI_CHOICE, 1));
        animalsLesson = lessonRepository.save(new Lesson(animals, GameType.MATCH_THE_PAIRS, 1));
        typingLesson = lessonRepository.save(new Lesson(food, GameType.TYPING, 1));
    }

    @AfterEach
    void tearDown() {
        attemptRepository.deleteAll();
        lessonRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void newUserSeesTheirNameZeroXpAndALinkToExplore() {
        Response response = page.navigate("/dashboard");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator("#learner-profile h1")).hasText("charlie");
        assertThat(page.locator("#current-xp")).hasText("0");
        assertThat(page.locator("#not-played-yet")).isVisible();
        assertThat(page.locator("#start-exploring")).hasAttribute("href", "/explore");
        assertThat(page.locator("#resume-lesson")).hasCount(0);
    }

    @Test
    void dashboardShowsTheUsersRealXp() {
        currentUser.setXp(340);
        userRepository.save(currentUser);

        page.navigate("/dashboard");

        assertThat(page.locator("#current-xp")).hasText("340");
    }

    @Test
    void userWithAttemptsSeesTheirLastLesson() throws InterruptedException {
        attemptRepository.save(new Attempt(currentUser, foodLesson, 20));
        Thread.sleep(20);
        attemptRepository.save(new Attempt(currentUser, animalsLesson, 30));

        page.navigate("/dashboard");

        assertThat(page.locator("#last-lesson")).hasText("Animals · Match the pairs");
        assertThat(page.locator("#resume-lesson"))
                .hasAttribute("href", "/lessons/" + animalsLesson.getId() + "/match-the-pairs");
        assertThat(page.locator("#not-played-yet")).hasCount(0);
    }

    @Test
    void lastLessonThatCannotBePlayedYetHasNoResumeButton() {
        attemptRepository.save(new Attempt(currentUser, typingLesson, 10));

        page.navigate("/dashboard");

        assertThat(page.locator("#last-lesson")).hasText("Food · Typing");
        assertThat(page.locator("#resume-lesson")).hasCount(0);
    }

    @Test
    void placeholderValuesAreGone() {
        page.navigate("/dashboard");

        assertThat(page.locator("body")).not().containsText("UserName");
        assertThat(page.locator("body")).not().containsText("Redo Hobbies");
        assertThat(page.locator("body")).not().containsText("60%");
    }
}
