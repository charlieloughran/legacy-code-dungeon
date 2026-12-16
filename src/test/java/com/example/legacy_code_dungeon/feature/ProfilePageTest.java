package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.config.TestSecurityConfiguration;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ProfilePageTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    private User defaultUser;

    @BeforeEach
    void setUp() {
        defaultUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        defaultUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        defaultUser.setUsername("Nesh");
        defaultUser.setXp(250);
        userRepository.save(defaultUser);
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    void profilePageShowsNameCurrentLevelXpAndXpToNextLevel() {
        Response response = page.navigate("/profile/index");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator("h1")).containsText("Nesh");
        assertThat(page.locator("body")).containsText("3");
        assertThat(page.locator("body")).containsText("250");
        assertThat(page.locator("body")).containsText("50");
    }

    @Test
    void profilePageShowsLevelOneAndFullXpNeededAtZeroXp() {
        defaultUser.setXp(0);
        userRepository.save(defaultUser);

        Response response = page.navigate("/profile/index");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator("h1")).containsText("Nesh");
        assertThat(page.locator("body")).containsText("1");
        assertThat(page.locator("body")).containsText("0");
        assertThat(page.locator("body")).containsText("100");
    }
}