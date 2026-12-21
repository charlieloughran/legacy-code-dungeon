package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import com.example.legacy_code_dungeon.service.LevelCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Adds the signed-in user and their level to every page, for the header in layout.html
@ControllerAdvice
public class GlobalController {

    @Autowired
    UserRepository userRepository;

    // Looks the user up by email, which is unique, rather than by display name.
    // Logged-out visitors (no authentication, or an anonymous one) get null.
    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OAuth2User oAuth2User)) {
            return null;
        }
        String email = oAuth2User.getAttribute("email");
        if (email == null) {
            return null;
        }
        return userRepository.findUserByEmail(email).orElse(null);
    }

    @ModelAttribute("currentLevel")
    public Integer currentLevel(Authentication authentication) {
        User user = currentUser(authentication);
        if (user == null) {
            return null;
        }
        return LevelCalculator.levelFor(user.getXp());
    }
}
