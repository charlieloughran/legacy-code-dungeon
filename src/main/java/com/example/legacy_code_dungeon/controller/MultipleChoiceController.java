package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.dto.McQuestionView;
import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.MultipleChoice;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.service.AttemptService;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.MultiChoiceAnswerService;
import com.example.legacy_code_dungeon.service.MultiChoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;
import java.util.Map;

@Controller
    public class MultipleChoiceController {

        @Autowired
        MultiChoiceService multiChoiceService;
        @Autowired
        CurrentUserService currentUserService;
        @Autowired
        MultiChoiceAnswerService multiChoiceAnswerService;

        @GetMapping("/lessons/{lessonId}/multi-choice")
        public ModelAndView showGame(@PathVariable Long lessonId) {
            MultipleChoice game = multiChoiceService.findGameByLessonId(lessonId);
            if (game == null) {
                return new ModelAndView("redirect:/lessons");
            }

            List<McQuestionView> questions = multiChoiceService.loadQuestions(game);

            ModelAndView view = new ModelAndView("games/multi-choice");
            view.addObject("lessonId", lessonId);
            view.addObject("questions", questions);
            return view;
        }

        @PostMapping("/lessons/{lessonId}/multi-choice")
        public RedirectView createAnswer(@PathVariable Long lessonId, @RequestParam Map<String, String> submittedAnswers){
            User currentUser = currentUserService.getCurrentUser();

            Attempt attempt = multiChoiceAnswerService.completeQuiz(
                    currentUser.getId(), lessonId, submittedAnswers);

            return new RedirectView("/attempts/" + attempt.getId() + "/results");
        }
    }




