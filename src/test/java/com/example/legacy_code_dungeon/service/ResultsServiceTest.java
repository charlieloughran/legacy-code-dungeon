package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.dto.AnswerResult;
import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.example.legacy_code_dungeon.support.GameTestData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class ResultsServiceTest {

    @Autowired
    ResultsService resultsService;

    @Autowired
    GameTestData data;

    @Autowired
    UserRepository userRepository;

    private User learner;

    @BeforeEach
    void setUp() {
        data.create();
        learner = userRepository.save(new User("learner", "learner@example.com"));
    }

    @AfterEach
    void tearDown() {
        data.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void multipleChoiceAnswersShowPromptPickAndCorrectAnswer() {
        Attempt attempt = data.attempt(learner, data.multiChoiceLesson, 10);
        data.pick(attempt, data.breadQuestion, data.bread);   // right
        data.pick(attempt, data.appleQuestion, data.cheese);  // wrong

        List<AnswerResult> answers = resultsService.answersFor(attempt);

        assertEquals(2, answers.size());

        assertEquals("bread", answers.get(0).getPrompt());
        assertEquals("pain", answers.get(0).getChosen());
        assertTrue(answers.get(0).isCorrect());

        assertEquals("apple", answers.get(1).getPrompt());
        assertEquals("fromage", answers.get(1).getChosen());
        assertEquals("pomme", answers.get(1).getCorrectAnswer());
        assertFalse(answers.get(1).isCorrect());
    }

    @Test
    void answersComeBackInTheOrderTheyWereGiven() {
        Attempt attempt = data.attempt(learner, data.multiChoiceLesson, 10);
        data.pick(attempt, data.cheeseQuestion, data.cheese);
        data.pick(attempt, data.breadQuestion, data.bread);
        data.pick(attempt, data.appleQuestion, data.apple);

        List<String> prompts = resultsService.answersFor(attempt).stream().map(AnswerResult::getPrompt).toList();

        assertEquals(List.of("cheese", "bread", "apple"), prompts);
    }

    @Test
    void matchThePairsAnswersUseTheSameShape() {
        Attempt attempt = data.attempt(learner, data.matchThePairsLesson, 10);
        data.match(attempt, data.breadPair, data.apple);   // wrong
        data.match(attempt, data.applePair, data.apple);   // right

        List<AnswerResult> answers = resultsService.answersFor(attempt);

        assertEquals(2, answers.size());
        assertEquals("bread", answers.get(0).getPrompt());
        assertEquals("pomme", answers.get(0).getChosen());
        assertEquals("pain", answers.get(0).getCorrectAnswer());
        assertFalse(answers.get(0).isCorrect());
        assertTrue(answers.get(1).isCorrect());
    }

    @Test
    void onlyThisAttemptsAnswersAreIncluded() {
        Attempt first = data.attempt(learner, data.multiChoiceLesson, 10);
        Attempt second = data.attempt(learner, data.multiChoiceLesson, 10);
        data.pick(first, data.breadQuestion, data.bread);
        data.pick(second, data.appleQuestion, data.apple);
        data.pick(second, data.cheeseQuestion, data.cheese);

        assertEquals(1, resultsService.answersFor(first).size());
        assertEquals(2, resultsService.answersFor(second).size());
    }

    @Test
    void attemptWithNoSavedAnswersGivesAnEmptyList() {
        Attempt attempt = data.attempt(learner, data.multiChoiceLesson, 0);

        assertTrue(resultsService.answersFor(attempt).isEmpty());
    }

    @Test
    void typingAttemptsGiveAnEmptyListUntilTypingSavesAnswers() {
        Attempt attempt = data.attempt(learner, data.typingLesson, 0);

        assertTrue(resultsService.answersFor(attempt).isEmpty());
    }

    @Test
    void correctCountCountsOnlyRightAnswers() {
        List<AnswerResult> answers = List.of(
                new AnswerResult("bread", "pain", "pain", true),
                new AnswerResult("apple", "fromage", "pomme", false),
                new AnswerResult("cheese", "fromage", "fromage", true)
        );

        assertEquals(2, resultsService.correctCount(answers));
        assertEquals(0, resultsService.correctCount(List.of()));
    }
}
