package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LogoutButtonTest extends BaseFeatureTest {
    @BeforeEach
    void openDashboard(){
        page.navigate("/users/after-login");
    }

    @Test
    void logOutButtonShowsInNavbar(){
        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Log out"))).isVisible();
    }

    @Test
    void logOutFormSendsAVsrfToken(){
        assertThat(page.locator("form[action='/logout'] input[name='_csrf']")).hasCount(1);
    }
}
