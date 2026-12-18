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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ProfileCompletedLessonsTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User currentUser;
    private User otherUser;
    private Lesson foodLesson;
    private Lesson animalsLesson;

    @BeforeEach
    void setUp() {
        currentUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        currentUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setUsername("charlie");
        currentUser.setXp(0);
        currentUser.setEnabled(true);
        userRepository.save(currentUser);

        otherUser = userRepository.save(new User("someone-else", "someone@example.com"));

        Category food = categoryRepository.save(new Category("food"));
        Category animals = categoryRepository.save(new Category("animals"));
        foodLesson = lessonRepository.save(new Lesson(food, GameType.MULTI_CHOICE, 1));
        animalsLesson = lessonRepository.save(new Lesson(animals, GameType.MATCH_THE_PAIRS, 1));
    }

    @AfterEach
    void tearDown() {
        attemptRepository.deleteAll();
        lessonRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void completedLessonsAreListedNewestFirst() throws InterruptedException {
        Attempt older = attemptRepository.save(new Attempt(currentUser, foodLesson, 30));
        Thread.sleep(20);
        Attempt newer = attemptRepository.save(new Attempt(currentUser, animalsLesson, 50));

        page.navigate("/profile");

        assertThat(page.locator(".completed-lesson")).hasCount(2);
        assertThat(page.locator(".completed-lesson").nth(0)).hasAttribute("id", "attempt-" + newer.getId());
        assertThat(page.locator(".completed-lesson").nth(1)).hasAttribute("id", "attempt-" + older.getId());
    }

    @Test
    void eachCompletedLessonShowsNameXpAndDate() {
        Attempt attempt = attemptRepository.save(new Attempt(currentUser, foodLesson, 30));
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM yyyy"));

        page.navigate("/profile");

        assertThat(page.locator("#attempt-" + attempt.getId())).containsText("Food · Multiple choice");
        assertThat(page.locator("#attempt-" + attempt.getId())).containsText("+30 XP");
        assertThat(page.locator("#attempt-" + attempt.getId())).containsText(today);
    }

    @Test
    void otherUsersLessonsAreNotShown() {
        attemptRepository.save(new Attempt(otherUser, foodLesson, 30));

        page.navigate("/profile");

        assertThat(page.locator(".completed-lesson")).hasCount(0);
    }

    @Test
    void friendlyMessageWhenNoLessonsCompleted() {
        page.navigate("/profile");

        assertThat(page.locator("#no-completed-lessons")).containsText("No lessons completed yet");
        assertThat(page.locator("#no-completed-lessons a")).hasAttribute("href", "/explore");
    }
}
