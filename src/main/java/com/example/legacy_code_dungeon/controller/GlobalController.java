package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

@ControllerAdvice
public class GlobalController {

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    UserRepository userRepository;

    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication){
        if(authentication == null){
            return null;
        }

        Optional<User> userOptional = userRepository.findUserByUsername(currentUserService.getCurrentUsername());
        return userOptional.orElse(null);
    }
}
