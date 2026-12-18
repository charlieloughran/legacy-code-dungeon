package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Unit tests: no Spring context or database, the repository is mocked
public class GlobalControllerTest {

    private GlobalController globalController;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        globalController = new GlobalController();
        globalController.userRepository = userRepository;
    }

    private Authentication signedInAs(String email) {
        OAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("sub", "user-1", "email", email),
                "sub"
        );
        return new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "zitadel");
    }

    private User userWithXp(int xp) {
        User user = new User("Charlie", "charlie@example.com");
        user.setXp(xp);
        return user;
    }

    @Test
    void currentUserIsNullWhenNobodyIsSignedIn() {
        assertNull(globalController.currentUser(null));
        assertNull(globalController.currentLevel(null));
    }

    @Test
    void currentUserIsNullForAnAnonymousVisitor() {
        Authentication anonymous = new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));

        assertNull(globalController.currentUser(anonymous));
        assertNull(globalController.currentLevel(anonymous));
    }

    @Test
    void currentUserIsFoundByEmail() {
        User charlie = userWithXp(250);
        when(userRepository.findUserByEmail("charlie@example.com")).thenReturn(Optional.of(charlie));

        assertSame(charlie, globalController.currentUser(signedInAs("charlie@example.com")));
    }

    @Test
    void currentUserIsNullWhenSignedInButNotYetInTheDatabase() {
        when(userRepository.findUserByEmail("new@example.com")).thenReturn(Optional.empty());

        assertNull(globalController.currentUser(signedInAs("new@example.com")));
        assertNull(globalController.currentLevel(signedInAs("new@example.com")));
    }

    @Test
    void currentLevelIsWorkedOutFromXp() {
        when(userRepository.findUserByEmail("charlie@example.com")).thenReturn(Optional.of(userWithXp(250)));

        assertEquals(3, globalController.currentLevel(signedInAs("charlie@example.com")));
    }

    @Test
    void newUserWithNoXpIsLevelOne() {
        when(userRepository.findUserByEmail("charlie@example.com")).thenReturn(Optional.of(userWithXp(0)));

        assertEquals(1, globalController.currentLevel(signedInAs("charlie@example.com")));
    }
}
