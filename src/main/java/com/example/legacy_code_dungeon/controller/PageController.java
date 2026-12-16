package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.LevelCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class PageController {

    @Autowired
    CurrentUserService currentUserService;


    @GetMapping("/")
    public RedirectView index(){
        return new RedirectView("/dashboard");
    }

    @GetMapping("/dashboard")
    public ModelAndView dashboard() {
        return new ModelAndView("dashboard/index");
    }

    @GetMapping("/explore")
    public ModelAndView explore() {
        return new ModelAndView("explore/index");
    }

    @GetMapping("/lessons")
    public ModelAndView lessons() {
        return new ModelAndView("lessons/index");
    }

    @GetMapping("/profile")
    public ModelAndView profile() {
        User currentUser = currentUserService.getCurrentUser();
        int xp = currentUser.getXp();
        int level = LevelCalculator.levelFor(xp);
        int xpToNextLevel = LevelCalculator.xpToNextLevel(xp);

        ModelAndView showUserProfile = new ModelAndView("profile/index");
        showUserProfile.addObject("username", currentUser.getUsername());
        showUserProfile.addObject("currentXp", xp);
        showUserProfile.addObject("currentLevel", level);
        showUserProfile.addObject("xpToNextLevel", xpToNextLevel);

        return showUserProfile;
    }

    @GetMapping("/friends")
    public ModelAndView friends() {
        return new ModelAndView("friends/index");
    }

    @GetMapping("/leaderboard")
    public ModelAndView leaderboard() {
        return new ModelAndView("leaderboard/index") ;
    }
}
