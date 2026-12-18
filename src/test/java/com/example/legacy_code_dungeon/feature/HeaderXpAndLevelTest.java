package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.config.TestSecurityConfiguration;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class HeaderXpAndLevelTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        currentUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setUsername("charlie");
        currentUser.setXp(250);
        currentUser.setEnabled(true);
        userRepository.save(currentUser);
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    void headerShowsNameXpAndLevel() {
        page.navigate("/dashboard");

        assertThat(page.locator(".user-name")).hasText("charlie");
        assertThat(page.locator(".user-xp")).hasText("250 XP");
        assertThat(page.locator(".user-level")).hasText("Level 3");
    }

    @Test
    void headerShowsOnEveryPage() {
        for (String path : new String[]{"/dashboard", "/explore", "/lessons", "/profile", "/friends", "/leaderboard"}) {
            page.navigate(path);
            assertThat(page.locator(".user-level")).hasText("Level 3");
        }
    }

    @Test
    void headerUpdatesWhenXpChanges() {
        page.navigate("/dashboard");
        assertThat(page.locator(".user-level")).hasText("Level 3");

        // Same as finishing a lesson: XP goes up, the next page load shows it
        currentUser.setXp(310);
        userRepository.save(currentUser);
        page.reload();

        assertThat(page.locator(".user-xp")).hasText("310 XP");
        assertThat(page.locator(".user-level")).hasText("Level 4");
    }

    @Test
    void newUserIsLevelOne() {
        currentUser.setXp(0);
        userRepository.save(currentUser);

        page.navigate("/dashboard");

        assertThat(page.locator(".user-xp")).hasText("0 XP");
        assertThat(page.locator(".user-level")).hasText("Level 1");
    }
}
