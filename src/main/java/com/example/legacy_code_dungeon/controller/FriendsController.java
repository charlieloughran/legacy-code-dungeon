package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.Friendship;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@Controller
public class FriendsController {

    @Autowired
    FriendshipService friendshipService;

    @Autowired
    CurrentUserService currentUserService;

    @GetMapping("/friends")
    public ModelAndView showFriendsList() {
        Long userId = currentUserService.getCurrentUser().getId();
        List<User> friends = friendshipService.getFriends(userId);
        List<Friendship> outgoingRequests = friendshipService.getOutgoingPendingRequests(userId);

        ModelAndView modelAndView = new ModelAndView("friends/index");
        modelAndView.addObject("friends", friends);
        modelAndView.addObject("outgoingRequests", outgoingRequests);
        return modelAndView;
    }

    @GetMapping("/friends/requests")
    public ModelAndView showFriendRequests() {
        Long userId = currentUserService.getCurrentUser().getId();
        List<Friendship> incomingRequests = friendshipService.getIncomingPendingRequests(userId);

        ModelAndView modelAndView = new ModelAndView("friends/requests");
        modelAndView.addObject("incomingRequests", incomingRequests);
        return modelAndView;
    }

    @PostMapping("/friends/request")
    public RedirectView sendRequest(@RequestParam Long addresseeId) {
        friendshipService.sendFriendRequest(currentUserService.getCurrentUser().getId(), addresseeId);
        return new RedirectView("/friends");
    }

    @PostMapping("/friends/{friendshipId}/cancel")
    public RedirectView cancelOutgoingRequest(@PathVariable long friendshipId) {
        friendshipService.cancelFriendRequest(friendshipId, currentUserService.getCurrentUser().getId());
        return new RedirectView("/friends");
    }

    @PostMapping("/friends/{friendshipId}/confirm")
    public RedirectView confirmRequest(@PathVariable long friendshipId) {
        friendshipService.acceptFriendRequest(friendshipId, currentUserService.getCurrentUser().getId());
        return new RedirectView("/friends");
    }

    @PostMapping("/friends/{friendshipId}/deny")
    public RedirectView denyRequest(@PathVariable long friendshipId) {
        friendshipService.declineFriendRequest(friendshipId, currentUserService.getCurrentUser().getId());
        return new RedirectView("/friends/requests");
    }
}