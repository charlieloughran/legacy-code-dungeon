package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.config.TestSecurityConfiguration;
import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.example.legacy_code_dungeon.support.GameTestData;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ResultsScreenTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GameTestData data;

    private User currentUser;
    private User otherUser;

    @BeforeEach
    void setUp() {
        data.create();

        currentUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        currentUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setUsername("charlie");
        currentUser.setXp(250);
        currentUser.setEnabled(true);
        userRepository.save(currentUser);

        otherUser = userRepository.save(new User("someone-else", "someone@example.com"));
    }

    @AfterEach
    void tearDown() {
        data.deleteAll();
        userRepository.deleteAll();
    }

    // One right answer (bread) and one wrong (apple, picked fromage)
    private Attempt mixedMultipleChoiceAttempt(User user) {
        Attempt attempt = data.attempt(user, data.multiChoiceLesson, 10);
        data.pick(attempt, data.breadQuestion, data.bread);
        data.pick(attempt, data.appleQuestion, data.cheese);
        return attempt;
    }

    @Test
    void showsLessonScoreXpEarnedAndTotalXp() {
        Attempt attempt = mixedMultipleChoiceAttempt(currentUser);

        Response response = page.navigate("/attempts/" + attempt.getId() + "/results");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator("#lesson-name")).hasText("Food · Multiple choice");
        assertThat(page.locator("#score")).hasText("1 / 2");
        assertThat(page.locator("#xp-earned")).hasText("+10 XP");
        assertThat(page.locator("#total-xp")).hasText("250 XP · Level 3");
    }

    @Test
    void marksEachAnswerRightOrWrongAndShowsTheCorrectAnswerForWrongOnes() {
        Attempt attempt = mixedMultipleChoiceAttempt(currentUser);

        page.navigate("/attempts/" + attempt.getId() + "/results");

        assertThat(page.locator("#answer-1")).hasClass(Pattern.compile("\\bright\\b"));
        assertThat(page.locator("#answer-1")).containsText("bread");
        assertThat(page.locator("#answer-1")).containsText("pain");
        assertThat(page.locator("#answer-1 .correct-answer")).hasCount(0);

        assertThat(page.locator("#answer-2")).hasClass(Pattern.compile("\\bwrong\\b"));
        assertThat(page.locator("#answer-2")).containsText("fromage");
        assertThat(page.locator("#answer-2 .correct-answer")).hasText("Answer: pomme");
    }

    @Test
    void allRightShowsFullScore() {
        Attempt attempt = data.attempt(currentUser, data.multiChoiceLesson, 30);
        data.pick(attempt, data.breadQuestion, data.bread);
        data.pick(attempt, data.appleQuestion, data.apple);
        data.pick(attempt, data.cheeseQuestion, data.cheese);

        page.navigate("/attempts/" + attempt.getId() + "/results");

        assertThat(page.locator("#score")).hasText("3 / 3");
        assertThat(page.locator(".answer.wrong")).hasCount(0);
    }

    @Test
    void sameScreenWorksForMatchThePairs() {
        Attempt attempt = data.attempt(currentUser, data.matchThePairsLesson, 10);
        data.match(attempt, data.breadPair, data.bread);
        data.match(attempt, data.applePair, data.bread);

        page.navigate("/attempts/" + attempt.getId() + "/results");

        assertThat(page.locator("#lesson-name")).hasText("Food · Match the pairs");
        assertThat(page.locator("#score")).hasText("1 / 2");
        assertThat(page.locator("#answer-2 .correct-answer")).hasText("Answer: pomme");
    }

    @Test
    void playAgainAndBackToExploreLinks() {
        Attempt attempt = mixedMultipleChoiceAttempt(currentUser);

        page.navigate("/attempts/" + attempt.getId() + "/results");

        assertThat(page.locator("#back-to-explore")).hasAttribute("href", "/explore");
        assertThat(page.locator("#play-again"))
                .hasAttribute("href", "/lessons/" + data.multiChoiceLesson.getId() + "/multi-choice");
    }

    @Test
    void friendlyMessageWhenNoAnswersWereSaved() {
        Attempt attempt = data.attempt(currentUser, data.multiChoiceLesson, 0);

        page.navigate("/attempts/" + attempt.getId() + "/results");

        assertThat(page.locator("#no-answers")).isVisible();
        assertThat(page.locator("#score")).hasText("0 / 0");
    }

    @Test
    void someoneElsesAttemptDoesNotShowTheirResults() {
        Attempt theirs = mixedMultipleChoiceAttempt(otherUser);

        page.navigate("/attempts/" + theirs.getId() + "/results");

        assertThat(page).hasURL(Pattern.compile(".*/lessons$"));
        assertThat(page.locator("#score")).hasCount(0);
    }

    @Test
    void unknownAttemptRedirectsToLessons() {
        page.navigate("/attempts/999999/results");

        assertThat(page).hasURL(Pattern.compile(".*/lessons$"));
    }
}
