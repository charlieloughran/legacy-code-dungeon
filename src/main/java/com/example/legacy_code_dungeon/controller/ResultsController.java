package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.dto.AnswerResult;
import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.AttemptRepository;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.LevelCalculator;
import com.example.legacy_code_dungeon.service.ResultsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Optional;

// The lesson complete screen every game redirects to after saving an attempt
@Controller
public class ResultsController {

    @Autowired
    AttemptRepository attemptRepository;

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    ResultsService resultsService;

    @GetMapping("/attempts/{attemptId}/results")
    public ModelAndView showResults(@PathVariable Long attemptId) {
        Optional<Attempt> attempt = attemptRepository.findById(attemptId);
        User currentUser = currentUserService.getCurrentUser();

        // Unknown attempts, and other people's, send you back to the lessons list
        if (attempt.isEmpty() || currentUser == null
                || !attempt.get().getUser().getId().equals(currentUser.getId())) {
            return new ModelAndView("redirect:/lessons");
        }

        List<AnswerResult> answers = resultsService.answersFor(attempt.get());

        ModelAndView view = new ModelAndView("games/results");
        view.addObject("attempt", attempt.get());
        view.addObject("lesson", attempt.get().getLesson());
        view.addObject("answers", answers);
        view.addObject("correctCount", resultsService.correctCount(answers));
        view.addObject("totalCount", answers.size());
        view.addObject("xpEarned", attempt.get().getXpEarned());
        view.addObject("totalXp", currentUser.getXp());
        view.addObject("level", LevelCalculator.levelFor(currentUser.getXp()));
        return view;
    }
}
