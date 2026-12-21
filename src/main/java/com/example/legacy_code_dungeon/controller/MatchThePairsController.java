package com.example.legacy_code_dungeon.controller;


import com.example.legacy_code_dungeon.model.MatchThePairs;
import com.example.legacy_code_dungeon.model.MtpQuestion;
import com.example.legacy_code_dungeon.model.Word;
import com.example.legacy_code_dungeon.service.MatchThePairsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class MatchThePairsController {
    @Autowired
    MatchThePairsService matchThePairsService;

    @GetMapping("/lessons/{lessonId}/match-pairs")
    public ModelAndView showGame(@PathVariable Long lessonId){
        MatchThePairs game = matchThePairsService.findGameByLessonId(lessonId);
        if (game==null){
            return new ModelAndView("redirect:/lessons");
        }
        List<MtpQuestion> questions = matchThePairsService.pickQuestions(game);
        List<Word> leftwords = matchThePairsService.loadLeftWords(game,questions);
        List<Word> rightWords = matchThePairsService.loadRightWords(game, questions);

        ModelAndView view = new ModelAndView("games/match-pairs");
        view.addObject("lessonId", lessonId);
        view.addObject("lesson", game.getLesson());
        view.addObject("leftWords", leftwords);
        view.addObject("rightWords", rightWords);
        return view;

    }
}
