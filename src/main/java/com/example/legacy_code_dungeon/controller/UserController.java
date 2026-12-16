package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.LevelCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@RestController
public class UserController{

    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;

//    @Autowired
//    FriendshipService friendshipService;

    @GetMapping("/")
    public RedirectView home(){
        return new RedirectView("/dashboard/index");
    }
    @GetMapping("/users/after-login")
    public RedirectView afterLogin(){
        currentUserService.getOrCreateCurrentUser();
        return new RedirectView("/dashboard/index");

    }

    @GetMapping("/dashboard/index")
    public ModelAndView dashboard(){
        User currentUser = currentUserService.getCurrentUser();
        ModelAndView dashboard = new ModelAndView("dashboard/index");
        dashboard.addObject("username", currentUser.getUsername());
        dashboard.addObject("currentxp",currentUser.getXp());
        return dashboard;
    }

    @GetMapping("/profile/index")
    public ModelAndView showUserProfile() {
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

}