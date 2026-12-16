package com.example.legacy_code_dungeon.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class PageController {

    @GetMapping("/")
    public RedirectView index(){
        return new RedirectView("/dashboard");
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard/index";
    }

    @GetMapping("/explore")
    public String explore() {
        return "explore/index";
    }

    @GetMapping("/lessons")
    public String lessons() {
        return "lessons/index";
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile/index";
    }

    @GetMapping("/friends")
    public String friends() {
        return "friends/index";
    }

    @GetMapping("/leaderboard")
    public String leaderboard() {
        return "leaderboard/index";
    }
}
