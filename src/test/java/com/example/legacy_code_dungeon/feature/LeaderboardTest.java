package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.config.TestSecurityConfiguration;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.FriendshipRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class LeaderboardTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FriendshipRepository friendshipRepository;

    private User defaultUser;

    @BeforeEach
    void setUp() {
        defaultUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        defaultUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        defaultUser.setUsername("Nesh");
        defaultUser.setXp(20);
        userRepository.save(defaultUser);
    }

    @AfterEach
    void tearDown() {
        friendshipRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void leaderboardPageShowsCurrentUser() {
        Response response = page.navigate("/leaderboard");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator("h1")).containsText("Friends Leaderboard");
        assertThat(page.locator("body")).containsText("Nesh");
        assertThat(page.locator("body")).containsText("(You)");
        assertThat(page.locator("body")).containsText("20 XP");
        assertThat(page.locator("body")).containsText("No friends found");
    }
}