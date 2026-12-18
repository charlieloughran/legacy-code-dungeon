package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.LeaderboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LeaderboardController {

    private final CurrentUserService currentUserService;
    private final LeaderboardService leaderboardService;

    public LeaderboardController(
            CurrentUserService currentUserService,
            LeaderboardService leaderboardService
    ) {
        this.currentUserService = currentUserService;
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/leaderboard")
    public String leaderboard(Model model) {
        User currentUser = currentUserService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("entries", leaderboardService.getFriendsLeaderboard(currentUser));
        return "leaderboard/index";
    }
}