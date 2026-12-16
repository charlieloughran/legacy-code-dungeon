package com.example.legacy_code_dungeon.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class UserController {
    @GetMapping("/users/after-login")
    public RedirectView afterLogin() {

        return new RedirectView("/");
    }
}
