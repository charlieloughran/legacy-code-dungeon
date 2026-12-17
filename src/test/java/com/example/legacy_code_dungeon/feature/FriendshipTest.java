package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.config.TestSecurityConfiguration;
import com.example.legacy_code_dungeon.model.Friendship;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.FriendshipRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class FriendshipTest extends BaseFeatureTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FriendshipRepository friendshipRepository;

    private User currentUser;
    private User testUser1;
    private User testUser2;
    private User testUser3;

    private Friendship acceptedFriendship;
    private Friendship incomingRequest;
    private Friendship outgoingRequest;

    @BeforeEach
    void setUp() {
        currentUser = userRepository.findUserByEmail(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseGet(User::new);
        currentUser.setEmail(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setUsername("daneshzaman");
        currentUser.setName("Danesh Zaman");
        currentUser.setXp(120);
        currentUser.setEnabled(true);
        userRepository.save(currentUser);

        testUser1 = new User();
        testUser1.setEmail("testuser1@example.com");
        testUser1.setUsername("testuser1");
        testUser1.setName("Test User 1");
        testUser1.setXp(250);
        testUser1.setEnabled(true);
        userRepository.save(testUser1);

        testUser2 = new User();
        testUser2.setEmail("testuser2@example.com");
        testUser2.setUsername("testuser2");
        testUser2.setName("Test User 2");
        testUser2.setXp(180);
        testUser2.setEnabled(true);
        userRepository.save(testUser2);

        testUser3 = new User();
        testUser3.setEmail("testuser3@example.com");
        testUser3.setUsername("testuser3");
        testUser3.setName("Test User 3");
        testUser3.setXp(300);
        testUser3.setEnabled(true);
        userRepository.save(testUser3);

        acceptedFriendship = new Friendship();
        acceptedFriendship.setUser(currentUser);
        acceptedFriendship.setFriend(testUser1);
        acceptedFriendship.setAccepted(true);
        friendshipRepository.save(acceptedFriendship);

        incomingRequest = new Friendship();
        incomingRequest.setUser(testUser2);
        incomingRequest.setFriend(currentUser);
        incomingRequest.setAccepted(false);
        friendshipRepository.save(incomingRequest);

        outgoingRequest = new Friendship();
        outgoingRequest.setUser(currentUser);
        outgoingRequest.setFriend(testUser3);
        outgoingRequest.setAccepted(false);
        friendshipRepository.save(outgoingRequest);
    }

    @AfterEach
    void tearDown() {
        friendshipRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void friendsPageShowsFriendsAndOutgoingRequests() {
        Response response = page.navigate("/friends");

        assertNotNull(response);
        assertEquals(200, response.status());
        assertThat(page.locator("#friend-" + testUser1.getId())).containsText("testuser1");
        assertThat(page.locator("#friend-" + testUser1.getId())).containsText("250 XP");
        assertThat(page.locator("#request-" + outgoingRequest.getId())).containsText("testuser3");
    }

    @Test
    void userCanAcceptIncomingFriendRequest() {
        Response response = page.navigate("/friends/requests");

        assertNotNull(response);
        assertEquals(200, response.status());
        page.locator("#incoming-" + incomingRequest.getId() + " button",
                new Page.LocatorOptions().setHasText("Confirm")).click();

        assertThat(page).hasURL("/friends");
        assertThat(page.locator("#friend-" + testUser2.getId())).containsText("testuser2");
    }

    @Test
    void userCanDeclineIncomingFriendRequest() {
        Response response = page.navigate("/friends/requests");

        assertNotNull(response);
        assertEquals(200, response.status());
        page.locator("#incoming-" + incomingRequest.getId() + " button",
                new Page.LocatorOptions().setHasText("Deny")).click();

        assertThat(page).hasURL("/friends/requests");
        assertThat(page.locator("#incoming-" + incomingRequest.getId())).not().isVisible();
    }

    @Test
    void userCanCancelOutgoingFriendRequest() {
        Response response = page.navigate("/friends");

        assertNotNull(response);
        assertEquals(200, response.status());
        page.locator("#request-" + outgoingRequest.getId() + " button",
                new Page.LocatorOptions().setHasText("Cancel Request")).click();

        assertThat(page).hasURL("/friends");
        assertThat(page.locator("#request-" + outgoingRequest.getId())).not().isVisible();
    }
}