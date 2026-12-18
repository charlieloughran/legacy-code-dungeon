package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.model.Friendship;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.FriendshipRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class FriendshipService {

    @Autowired
    FriendshipRepository friendshipRepository;

    @Autowired
    UserRepository userRepository;

    @Transactional
    public void sendFriendRequest(Long requesterId, Long addresseeId) {
        if (requesterId.equals(addresseeId)) {
            throw new IllegalArgumentException("Users cannot send a friend request to themselves");
        }
        if (friendshipRepository
                .findByUserIdAndFriendIdOrUserIdAndFriendId(requesterId, addresseeId, addresseeId, requesterId)
                .isPresent()) {
            throw new IllegalStateException("A friendship or request already exists between these users");
        }

        User requester = userRepository.getReferenceById(requesterId);
        User addressee = userRepository.getReferenceById(addresseeId);

        Friendship friendship = new Friendship();
        friendship.setUser(requester);
        friendship.setFriend(addressee);
        friendship.setAccepted(false);

        friendshipRepository.save(friendship);
    }

    @Transactional
    public Friendship acceptFriendRequest(Long friendshipId, Long currentUserId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        if (!friendship.getFriend().getId().equals(currentUserId)) {
            throw new SecurityException("Only the recipient can accept this friend request");
        }

        friendship.setAccepted(true);
        return friendship;
    }

    @Transactional
    public List<User> getFriends(Long userId) {
        List<Friendship> friendships = friendshipRepository
                .findByAcceptedTrueAndUserIdOrAcceptedTrueAndFriendIdOrderByCreatedAtDesc(userId, userId);
        List<User> friends = new ArrayList<>();
        for (Friendship friendship : friendships) {
            friends.add(getOtherUser(friendship, userId));
        }
        return friends;
    }

    private User getOtherUser(Friendship friendship, Long userId) {
        boolean currentUserSentRequest = friendship.getUser().getId().equals(userId);
        return currentUserSentRequest ? friendship.getFriend() : friendship.getUser();
    }

    @Transactional
    public List<Friendship> getIncomingPendingRequests(Long userId) {
        List<Friendship> pendingRequests = friendshipRepository.findByAcceptedFalseAndFriendIdOrderByCreatedAtDesc(userId);
        return new ArrayList<>(pendingRequests);
    }

    @Transactional
    public List<Friendship> getOutgoingPendingRequests(Long userId) {
        List<Friendship> sentRequests = friendshipRepository.findByAcceptedFalseAndUserIdOrderByCreatedAtDesc(userId);
        return new ArrayList<>(sentRequests);
    }

    @Transactional
    public void cancelFriendRequest(Long friendshipId, Long currentUserId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        boolean isRequester = friendship.getUser().getId().equals(currentUserId);
        if (!isRequester) {
            throw new SecurityException("Only the sender can cancel this friend request");
        }

        if (friendship.isAccepted()) {
            throw new IllegalStateException("Cannot cancel an already accepted friend request");
        }

        friendshipRepository.delete(friendship);
    }

    @Transactional
    public void declineFriendRequest(Long friendshipId, Long currentUserId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        boolean isRecipient = friendship.getFriend().getId().equals(currentUserId);
        if (!isRecipient) {
            throw new SecurityException("Only the recipient can decline this friend request");
        }

        if (friendship.isAccepted()) {
            throw new IllegalStateException("Cannot decline an already accepted friend request");
        }

        friendshipRepository.delete(friendship);
    }
}