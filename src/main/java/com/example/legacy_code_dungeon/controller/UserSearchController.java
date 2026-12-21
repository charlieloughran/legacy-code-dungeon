package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.UserSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.Set;

@Controller
public class UserSearchController {

    @Autowired
    UserSearchService userSearchService;

    @Autowired
    CurrentUserService currentUserService;

    @GetMapping("/friends/search")
    public ModelAndView search(@RequestParam(name = "q", required = false) String query) {
        User currentUser = currentUserService.getCurrentUser();
        Long currentUserId = currentUser == null ? null : currentUser.getId();

        ModelAndView view = new ModelAndView("friends/search");
        view.addObject("query", query == null ? "" : query.trim());
        view.addObject("results", userSearchService.search(query, currentUserId));
        Set<Long> connectedIds = currentUserId == null ? Set.of() : userSearchService.connectedUserIds(currentUserId);
        view.addObject("connectedIds", connectedIds);
        return view;
    }
}
