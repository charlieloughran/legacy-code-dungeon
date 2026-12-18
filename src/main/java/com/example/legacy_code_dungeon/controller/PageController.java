package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.AttemptRepository;
import com.example.legacy_code_dungeon.repository.CategoryRepository;
import com.example.legacy_code_dungeon.repository.LessonRepository;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.LevelCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;
import java.util.Optional;

@Controller
public class PageController {

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    AttemptRepository attemptRepository;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    LessonRepository lessonRepository;


    @GetMapping("/")
    public RedirectView index(){
        return new RedirectView("/dashboard");
    }

    @GetMapping("/dashboard")
    public ModelAndView dashboard() {
        ModelAndView view = new ModelAndView("dashboard/index");
        User currentUser = currentUserService.getCurrentUser();
        if (currentUser == null) {
            return view;
        }

        view.addObject("username", currentUser.getUsername());
        view.addObject("currentxp", currentUser.getXp());

        // "Continue progress" links to the lesson from their most recent attempt, if they've played
        List<Attempt> attempts = attemptRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        view.addObject("lastLesson", attempts.isEmpty() ? null : attempts.get(0).getLesson());
        return view;
    }

    @GetMapping("/explore")
    public ModelAndView explore() {
        ModelAndView view = new ModelAndView("explore/index");
        view.addObject("categories", categoryRepository.findAllByOrderByNameAsc());
        return view;
    }

    // /lessons lists every lesson; /lessons?category=3 lists one category's lessons
    @GetMapping("/lessons")
    public ModelAndView lessons(@RequestParam(name = "category", required = false) Long categoryId) {
        ModelAndView view = new ModelAndView("lessons/index");

        if (categoryId == null) {
            view.addObject("lessons", lessonRepository.findAllByOrderByIdAsc());
            return view;
        }

        Optional<Category> category = categoryRepository.findById(categoryId);
        if (category.isEmpty()) {
            return new ModelAndView("redirect:/lessons");
        }

        view.addObject("category", category.get());
        view.addObject("lessons", lessonRepository.findByCategoryIdOrderByIdAsc(categoryId));
        return view;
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
        // Completed lessons, newest first
        List<Attempt> attempts = attemptRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        showUserProfile.addObject("attempts", attempts);

        return showUserProfile;
    }
}
