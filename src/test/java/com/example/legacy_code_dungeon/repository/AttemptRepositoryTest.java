package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.GameType;
import com.example.legacy_code_dungeon.model.Lesson;
import com.example.legacy_code_dungeon.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class AttemptRepositoryTest {

    @Autowired
    AttemptRepository attemptRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    LessonRepository lessonRepository;

    @Autowired
    CategoryRepository categoryRepository;

    private User learner;
    private User otherLearner;
    private Lesson foodLesson;
    private Lesson drinksLesson;

    @BeforeEach
    void setUp() {
        learner = userRepository.save(new User("learner", "learner@example.com"));
        otherLearner = userRepository.save(new User("other", "other@example.com"));

        Category food = categoryRepository.save(new Category("food"));
        Category drinks = categoryRepository.save(new Category("drinks"));
        foodLesson = lessonRepository.save(new Lesson(food, GameType.MULTI_CHOICE, 1));
        drinksLesson = lessonRepository.save(new Lesson(drinks, GameType.MATCH_THE_PAIRS, 1));
    }

    @AfterEach
    void tearDown() {
        attemptRepository.deleteAll();
        lessonRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    // created_at is set by the database on insert, so a short pause keeps the order certain
    private Attempt saveAttempt(User user, Lesson lesson, int xp) throws InterruptedException {
        Attempt attempt = attemptRepository.save(new Attempt(user, lesson, xp));
        Thread.sleep(20);
        return attempt;
    }

    @Test
    void returnsAUsersAttemptsNewestFirst() throws InterruptedException {
        Attempt oldest = saveAttempt(learner, foodLesson, 10);
        Attempt middle = saveAttempt(learner, drinksLesson, 20);
        Attempt newest = saveAttempt(learner, foodLesson, 30);

        List<Long> ids = attemptRepository.findByUserIdOrderByCreatedAtDesc(learner.getId())
                .stream().map(Attempt::getId).toList();

        assertEquals(List.of(newest.getId(), middle.getId(), oldest.getId()), ids);
    }

    @Test
    void doesNotIncludeOtherUsersAttempts() throws InterruptedException {
        Attempt mine = saveAttempt(learner, foodLesson, 10);
        saveAttempt(otherLearner, foodLesson, 50);

        List<Attempt> attempts = attemptRepository.findByUserIdOrderByCreatedAtDesc(learner.getId());

        assertEquals(1, attempts.size());
        assertEquals(mine.getId(), attempts.get(0).getId());
    }

    @Test
    void returnsAnEmptyListForAUserWhoHasNotPlayed() {
        assertTrue(attemptRepository.findByUserIdOrderByCreatedAtDesc(learner.getId()).isEmpty());
    }
}
