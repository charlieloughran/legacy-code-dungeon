package com.example.legacy_code_dungeon.dto;

import java.util.Comparator;

public class leaderboard {


    public List<LeaderboardEntry> getFriendsLeaderboard(User currentUser) {
        if (currentUser == null) {
            return List.of();
        }

        List<User> friends = friendshipService.getFriends(currentUser.getId());
        friends.add(currentUser); // works only if friends is mutable

        friends.sort(
                Comparator.comparingInt(User::getXp).reversed()
                        .thenComparing(User::getId, Comparator.nullsLast(Comparator.naturalOrder()))
        );

        List<LeaderboardEntry> entries = new ArrayList<>(friends.size());
        for (int i = 0; i < friends.size(); i++) {
            User user = friends.get(i);
            entries.add(new LeaderboardEntry(i + 1, user.getId(), user.getXp()));
        }

        return entries;
    }
}
