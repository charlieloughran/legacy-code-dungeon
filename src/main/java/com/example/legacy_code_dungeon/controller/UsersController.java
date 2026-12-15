package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.repository.UserRepository;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@RestController
public class UsersController{

    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;

//    @Autowired
//    FriendshipService friendshipService;

    @GetMapping("users/after-login")
    public RedirectView afterLogin(){
        currentUserService.getOrCreateCurrentUser();
        return new RedirectView("/landing/landing-page");

    }

    @GetMapping("/landing/landing-page")
    public ModelAndView landingPage(){

        }

    }


}