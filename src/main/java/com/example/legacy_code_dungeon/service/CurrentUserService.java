package com.example.legacy_code_dungeon.service;


import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // function to return email of current user
    public String getCurrentEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        //System.out.println("Principal type" +auth.getPrincipal().getClass());

        if (auth.getPrincipal() instanceof OAuth2User user) {
            //System.out.println("Attributes: " + user.getAttributes());
            String email = user.getAttribute("email");
            if (email != null ) {
                return email;
            }
        }
        throw new IllegalStateException("No email found for current user");
    }
    // function to return FullName of current user
    public String getCurrentUsername(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof OAuth2User user) {
            return user.getAttribute("name");
        }
        return null;
    }




    // function to return the User row of user table of the current user
    public User getCurrentUser() {
        Optional<User> user = userRepository.findUserByEmail(getCurrentEmail());
        if (user.isEmpty()) {
            return null;
        }
        return user.get();
    }

    // function to save user to database after checking that user doesn't exist in database already
    public User getOrCreateCurrentUser() {
        String email = getCurrentEmail();
        String username = getCurrentUsername();
        // String image_url = "https://media.istockphoto.com/id/2151669184/vector/vector-flat-illustration-in-grayscale-avatar-user-profile-person-icon-gender-neutral.jpg?s=1024x1024&w=is&k=20&c=KUoqqjDVM0CK523SpBQJCY3gRI4tuRSuejDphVaDUIQ=";
        return userRepository.findUserByEmail(getCurrentEmail())
                .orElseGet(() -> {
                    User user = new User(username, email);
                    user.setName(username);
                    user.setXp(0);
                    user.setEnabled(true);
                    user.setEmail(email);

                    return userRepository.save(user);
                });
    }
}


