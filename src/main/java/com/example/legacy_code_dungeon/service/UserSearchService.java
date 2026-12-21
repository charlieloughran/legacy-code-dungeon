package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.model.Friendship;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.FriendshipRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserSearchService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    FriendshipRepository friendshipRepository;

    // Finds users whose name contains the query, ignoring case. Leaves out the person searching.
    public List<User> search(String query, Long currentUserId) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        List<User> results = new ArrayList<>();
        for (User user : userRepository.findByUsernameContainingIgnoreCase(query.trim())) {
            if (!user.getId().equals(currentUserId)) {
                results.add(user);
            }
        }
        results.sort(Comparator.comparing(User::getUsername, String.CASE_INSENSITIVE_ORDER));
        return results;
    }

    // Ids of users the current user is already friends with or has a pending request with,
    // so the results page can hide "Add friend" for them
    public Set<Long> connectedUserIds(Long currentUserId) {
        Set<Long> ids = new HashSet<>();
        List<Friendship> friendships = new ArrayList<>();
        friendships.addAll(friendshipRepository
                .findByAcceptedTrueAndUserIdOrAcceptedTrueAndFriendIdOrderByCreatedAtDesc(currentUserId, currentUserId));
        friendships.addAll(friendshipRepository.findByAcceptedFalseAndUserIdOrderByCreatedAtDesc(currentUserId));
        friendships.addAll(friendshipRepository.findByAcceptedFalseAndFriendIdOrderByCreatedAtDesc(currentUserId));
        for (Friendship friendship : friendships) {
            ids.add(friendship.getUser().getId());
            ids.add(friendship.getFriend().getId());
        }
        ids.remove(currentUserId);
        return ids;
    }
}
