package com.example.legacy_code_dungeon.controller;


import com.example.legacy_code_dungeon.model.MatchThePairs;
import com.example.legacy_code_dungeon.service.MatchThePairsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class MatchThePairsController {
    @Autowired
    MatchThePairsService matchThePairsService;

    @GetMapping("/lessons/{lessonId}/match-pairs")
    public ModelAndView showGame(@PathVariable long lessonId){
        MatchThePairs game = matchThePairsService.pickQuestions(lessonId);
    }
    }
