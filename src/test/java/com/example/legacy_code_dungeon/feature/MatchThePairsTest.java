package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.config.TestSecurityConfiguration;
import com.example.legacy_code_dungeon.model.*;
import com.example.legacy_code_dungeon.repository.AttemptRepository;
import com.example.legacy_code_dungeon.repository.CategoryRepository;
import com.example.legacy_code_dungeon.repository.LanguageRepository;
import com.example.legacy_code_dungeon.repository.LessonRepository;
import com.example.legacy_code_dungeon.repository.MatchThePairsRepository;
import com.example.legacy_code_dungeon.repository.MtpQuestionRepository;
import com.example.legacy_code_dungeon.repository.PairMatchRepository;
import com.example.legacy_code_dungeon.repository.TranslationRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.example.legacy_code_dungeon.repository.WordRepository;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MatchThePairsTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private PairMatchRepository pairMatchRepository;

    @Autowired
    private LanguageRepository languageRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TranslationRepository translationRepository;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private MatchThePairsRepository matchThePairsRepository;

    @Autowired
    private MtpQuestionRepository mtpQuestionRepository;

    private User currentUser;
    private Lesson matchThePairsLesson;

    @BeforeEach
    void setUp() {
        currentUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        currentUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setUsername("Danish");
        currentUser.setXp(0);
        currentUser.setEnabled(true);
        userRepository.save(currentUser);

        Language english = languageRepository.findByCode("en")
                .orElseGet(() -> languageRepository.save(new Language("en", "English")));
        Language french = languageRepository.findByCode("fr")
                .orElseGet(() -> languageRepository.save(new Language("fr", "French")));

        Category food = categoryRepository.save(new Category("food"));
        matchThePairsLesson = lessonRepository.save(new Lesson(food, GameType.MATCH_THE_PAIRS, 1));
        MatchThePairs game = matchThePairsRepository.save(new MatchThePairs(matchThePairsLesson, english, french));

        Translation bread = translationRepository.save(new Translation(food));
        wordRepository.save(new Word(bread, english, "bread"));
        wordRepository.save(new Word(bread, french, "pain"));
        mtpQuestionRepository.save(new MtpQuestion(game, bread));

        Translation apple = translationRepository.save(new Translation(food));
        wordRepository.save(new Word(apple, english, "apple"));
        wordRepository.save(new Word(apple, french, "pomme"));
        mtpQuestionRepository.save(new MtpQuestion(game, apple));
    }

    @AfterEach
    void tearDown() {
        pairMatchRepository.deleteAll();
        attemptRepository.deleteAll();
        mtpQuestionRepository.deleteAll();
        matchThePairsRepository.deleteAll();
        wordRepository.deleteAll();
        translationRepository.deleteAll();
        lessonRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void boardShowsBothPairsAndSubmitStartsDisabled() {
        Response response = page.navigate("/lessons/" + matchThePairsLesson.getId() + "/match-the-pairs");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator(".pair-column").first().locator("button")).hasCount(2);
        assertThat(page.locator(".pair-column").nth(1).locator("button")).hasCount(2);
        assertThat(page.locator(".game-area")).containsText("Paired 0 of 2");
        assertThat(page.locator("button:has-text('pain')")).isDisabled();
        assertThat(page.locator("button:has-text('Submit pairs')")).isDisabled();
    }

    @Test
    void clickingALeftWordUnlocksTheRightColumn() {
        page.navigate("/lessons/" + matchThePairsLesson.getId() + "/match-the-pairs");
        page.locator("button:has-text('bread')").click();

        assertThat(page.locator("button:has-text('pain')")).isEnabled();
        assertThat(page.locator("button:has-text('pomme')")).isEnabled();
    }

    @Test
    void pairingBothWordsEnablesSubmit() {
        page.navigate("/lessons/" + matchThePairsLesson.getId() + "/match-the-pairs");

        page.locator("button:has-text('bread')").click();
        page.locator("button:has-text('pain')").click();
        page.locator("button:has-text('apple')").click();
        page.locator("button:has-text('pomme')").click();

        assertThat(page.locator(".game-area")).containsText("Paired 2 of 2");
        assertThat(page.locator("button:has-text('bread')")).isDisabled();
        assertThat(page.locator("button:has-text('pain')")).isDisabled();
        assertThat(page.locator("button:has-text('Submit pairs')")).isEnabled();
    }

    @Test
    void allCorrectPairsEarnTenXpEachAndShowOnResults() {
        page.navigate("/lessons/" + matchThePairsLesson.getId() + "/match-the-pairs");

        page.locator("button:has-text('bread')").click();
        page.locator("button:has-text('pain')").click();
        page.locator("button:has-text('apple')").click();
        page.locator("button:has-text('pomme')").click();
        page.locator("button:has-text('Submit pairs')").click();

        assertThat(page.locator("#lesson-name")).hasText("Food · Match the pairs");
        assertThat(page.locator("#score")).hasText("2 / 2");
        assertThat(page.locator("#xp-earned")).hasText("+20 XP");

        List<Attempt> attempts = attemptRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        assertEquals(1, attempts.size());
        assertEquals(20, attempts.get(0).getXpEarned());
        assertEquals(2, pairMatchRepository.findByAttemptId(attempts.get(0).getId()).size());
    }

    @Test
    void swappedPairsScoreZeroAndSaveTheWrongChoices() {
        page.navigate("/lessons/" + matchThePairsLesson.getId() + "/match-the-pairs");

        page.locator("button:has-text('bread')").click();
        page.locator("button:has-text('pomme')").click();
        page.locator("button:has-text('apple')").click();
        page.locator("button:has-text('pain')").click();
        page.locator("button:has-text('Submit pairs')").click();

        assertThat(page.locator("#score")).hasText("0 / 2");
        assertThat(page.locator("#xp-earned")).hasText("+0 XP");

        List<Attempt> attempts = attemptRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        List<PairMatch> matches = pairMatchRepository.findByAttemptId(attempts.get(0).getId());
        assertEquals(2, matches.size());
        assertFalse(matches.get(0).isCorrect());
        assertFalse(matches.get(1).isCorrect());
    }

    @Test
    void unknownLessonRedirectsToLessons() {
        page.navigate("/lessons/999999/match-the-pairs");

        assertThat(page.locator("h1")).hasText("All lessons");
    }
}