package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.dto.McQuestionView;
import com.example.legacy_code_dungeon.model.MultipleChoice;
import com.example.legacy_code_dungeon.service.MultiChoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

    @Controller
    public class MultipleChoiceController {

        @Autowired
        MultiChoiceService multiChoiceService;

        @GetMapping("/lessons/{lessonId}/multi-choice")
        public ModelAndView showGame(@PathVariable Long lessonId) {
            MultipleChoice game = multiChoiceService.findGameByLessonId(lessonId);
            if (game == null) {
                return new ModelAndView("redirect:/lessons");
            }

            List<McQuestionView> questions = multiChoiceService.loadQuestions(game);

            ModelAndView view = new ModelAndView("games/multi-choice");
            view.addObject("lessonId", lessonId);
            view.addObject("toLanguageName", game.getToLanguage().getName());
            view.addObject("questions", questions);
            return view;
        }
    }




