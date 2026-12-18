package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.config.TestSecurityConfiguration;
import com.example.legacy_code_dungeon.model.Friendship;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.FriendshipRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class UserSearchTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FriendshipRepository friendshipRepository;

    private User currentUser;
    private User siham;
    private User aidan;

    @BeforeEach
    void setUp() {
        currentUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        currentUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setUsername("charlie");
        currentUser.setXp(100);
        currentUser.setEnabled(true);
        userRepository.save(currentUser);

        siham = new User("Siham", "siham@example.com");
        siham.setXp(420);
        userRepository.save(siham);

        aidan = new User("Aidan", "aidan@example.com");
        aidan.setXp(90);
        userRepository.save(aidan);
    }

    @AfterEach
    void tearDown() {
        friendshipRepository.deleteAll();
        userRepository.deleteAll();
    }

    private void searchFor(String text) {
        page.navigate("/friends");
        page.locator("#search-input").fill(text);
        page.locator(".search-bar button").click();
    }

    @Test
    void friendsPageHasASearchBox() {
        page.navigate("/friends");

        assertThat(page.locator(".search-bar #search-input")).isVisible();
    }

    @Test
    void searchingFindsAUserAndShowsTheirNameAndXp() {
        searchFor("Siham");

        assertThat(page).hasURL(Pattern.compile(".*/friends/search\\?q=Siham$"));
        assertThat(page.locator("#result-" + siham.getId())).containsText("Siham");
        assertThat(page.locator("#result-" + siham.getId())).containsText("420 XP");
    }

    @Test
    void searchIsCaseInsensitiveAndMatchesPartOfAName() {
        searchFor("aID");

        assertThat(page.locator("#result-" + aidan.getId())).containsText("Aidan");
        assertThat(page.locator(".search-result")).hasCount(1);
    }

    @Test
    void searchDoesNotShowYourself() {
        searchFor("charlie");

        assertThat(page.locator("#result-" + currentUser.getId())).hasCount(0);
        assertThat(page.locator("#no-results")).isVisible();
    }

    @Test
    void friendlyMessageWhenNothingMatches() {
        searchFor("nobody-has-this-name");

        assertThat(page.locator("#no-results")).containsText("No one matches that name");
    }

    @Test
    void resultsPageKeepsTheSearchTextInTheBox() {
        searchFor("Siham");

        assertThat(page.locator("#search-input")).hasValue("Siham");
    }

    @Test
    void addFriendFromResultsSendsARequest() {
        searchFor("Siham");
        page.locator("#result-" + siham.getId() + " button").click();

        assertThat(page).hasURL(Pattern.compile(".*/friends$"));
        assertThat(page.locator("body")).containsText("Siham");
    }

    @Test
    void existingFriendsHaveNoAddButton() {
        Friendship friendship = new Friendship();
        friendship.setUser(currentUser);
        friendship.setFriend(siham);
        friendship.setAccepted(true);
        friendshipRepository.save(friendship);

        searchFor("Siham");

        assertThat(page.locator("#result-" + siham.getId() + " button")).hasCount(0);
        assertThat(page.locator("#result-" + siham.getId() + " .already-connected")).isVisible();
    }
}
