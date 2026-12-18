package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
 
@Service
public class LeaderboardService {

    private final FriendshipService friendshipService;

    public LeaderboardService(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;}
    

    public List<LeaderboardEntry> getFriendsLeaderboard(User currentUser) {
        List<User> allLearners = new ArrayList<>();
        allLearners.add(currentUser);

        List<User> friends = friendshipService.getFriends(currentUser.getId());
        for (int i = 0; i < friends.size(); i++) {
            allLearners.add(friends.get(i));
        }

        for (int i = 0; i < allLearners.size(); i++) {
            for (int j = i + 1; j < allLearners.size(); j++) {
                User first = allLearners.get(i);
                User second = allLearners.get(j);

                if (second.getXp() > first.getXp()) {
                    allLearners.set(i, second);
                    allLearners.set(j, first);
                }
            }
        }

        // 3. Build the leaderboard rows with rank numbers (1, 2, 3...)
        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        for (int i = 0; i < allLearners.size(); i++) {
            User learner = allLearners.get(i);
            int rank = i + 1;
            boolean isCurrentUser = learner.getId().equals(currentUser.getId());

            LeaderboardEntry entry = new LeaderboardEntry(
                    rank,
                    learner.getId(),
                    learner.getUsername(),
                    learner.getXp(),
                    isCurrentUser
            );
            leaderboard.add(entry);
        }

        return leaderboard;
    }

    public record LeaderboardEntry(
            int rank,
            Long userId,
            String username,
            int xp,
            boolean isCurrentUser
    ) {
    }
}
