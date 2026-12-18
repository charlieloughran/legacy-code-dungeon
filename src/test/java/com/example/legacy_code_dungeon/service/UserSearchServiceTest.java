package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.model.Friendship;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.FriendshipRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class UserSearchServiceTest {

    @Autowired
    UserSearchService userSearchService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    FriendshipRepository friendshipRepository;

    private User me;
    private User charlotte;
    private User charlie;
    private User aidan;
    private User siham;

    @BeforeEach
    void setUp() {
        me = userRepository.save(new User("Charles Me", "me@example.com"));
        charlotte = userRepository.save(new User("Charlotte", "charlotte@example.com"));
        charlie = userRepository.save(new User("charlie", "charlie@example.com"));
        aidan = userRepository.save(new User("Aidan", "aidan@example.com"));
        siham = userRepository.save(new User("Siham", "siham@example.com"));
    }

    @AfterEach
    void tearDown() {
        friendshipRepository.deleteAll();
        userRepository.deleteAll();
    }

    private List<String> namesFor(String query) {
        return userSearchService.search(query, me.getId()).stream().map(User::getUsername).toList();
    }

    @Test
    void matchesPartOfANameIgnoringCase() {
        assertEquals(List.of("charlie", "Charlotte"), namesFor("CHAR"));
        assertEquals(List.of("Siham"), namesFor("ham"));
    }

    @Test
    void leavesOutThePersonSearching() {
        assertTrue(namesFor("Charles").isEmpty());
    }

    @Test
    void trimsSpacesAroundTheQuery() {
        assertEquals(List.of("Aidan"), namesFor("  aidan  "));
    }

    @Test
    void blankOrMissingQueryReturnsNothing() {
        assertTrue(namesFor("").isEmpty());
        assertTrue(namesFor("   ").isEmpty());
        assertTrue(namesFor(null).isEmpty());
    }

    @Test
    void noMatchReturnsAnEmptyList() {
        assertTrue(namesFor("zzz").isEmpty());
    }

    @Test
    void connectedUsersIncludeFriendsAndPendingRequestsBothWays() {
        Friendship accepted = new Friendship();
        accepted.setUser(me);
        accepted.setFriend(charlie);
        accepted.setAccepted(true);
        friendshipRepository.save(accepted);

        Friendship outgoing = new Friendship();
        outgoing.setUser(me);
        outgoing.setFriend(aidan);
        outgoing.setAccepted(false);
        friendshipRepository.save(outgoing);

        Friendship incoming = new Friendship();
        incoming.setUser(siham);
        incoming.setFriend(me);
        incoming.setAccepted(false);
        friendshipRepository.save(incoming);

        Set<Long> connected = userSearchService.connectedUserIds(me.getId());

        assertEquals(Set.of(charlie.getId(), aidan.getId(), siham.getId()), connected);
    }

    @Test
    void noFriendshipsMeansNobodyIsConnected() {
        assertTrue(userSearchService.connectedUserIds(me.getId()).isEmpty());
    }
}
