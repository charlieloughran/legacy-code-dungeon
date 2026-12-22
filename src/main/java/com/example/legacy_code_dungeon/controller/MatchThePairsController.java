package com.example.legacy_code_dungeon.controller;

import com.example.legacy_code_dungeon.model.*;
import com.example.legacy_code_dungeon.service.CurrentUserService;
import com.example.legacy_code_dungeon.service.MatchThePairsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MatchThePairsController {

    @Autowired
    MatchThePairsService matchThePairsService;
    @Autowired
    CurrentUserService currentUserService;

    @GetMapping("/lessons/{lessonId}/match-the-pairs")
    public ModelAndView showGame(@PathVariable Long lessonId, HttpSession session) {
        MatchThePairs game = matchThePairsService.findGameByLessonId(lessonId);
        if (game == null) {
            return new ModelAndView("redirect:/lessons");
        }

        Long sessionLessonId = (Long) session.getAttribute("mtpLessonId");
        if (!lessonId.equals(sessionLessonId)) {
            List<MtpQuestion> questions = matchThePairsService.pickQuestions(game);
            List<Word> leftWords = matchThePairsService.loadLeftWords(game, questions);
            List<Word> rightWords = matchThePairsService.loadRightWords(game, questions);

            session.setAttribute("mtpQuestions",questions);
            session.setAttribute("mtpLessonId", lessonId);
            session.setAttribute("mtpLeftWords", leftWords);
            session.setAttribute("mtpRightWords", rightWords);
            session.setAttribute("mtpSelectedLeftId", null);
            session.setAttribute("mtpPairs", new HashMap<Long, Long>());
        }

        ModelAndView view = new ModelAndView("games/match-pairs");
        view.addObject("lessonId", lessonId);
        view.addObject("lesson", game.getLesson());
        view.addObject("leftWords", session.getAttribute("mtpLeftWords"));
        view.addObject("rightWords", session.getAttribute("mtpRightWords"));
        view.addObject("selectedLeftId", session.getAttribute("mtpSelectedLeftId"));
        view.addObject("pairs", session.getAttribute("mtpPairs"));
        return view;
    }

    @PostMapping("/lessons/{lessonId}/match-the-pairs/select-left")
    public ModelAndView selectLeft(@PathVariable Long lessonId,
                                   @RequestParam Long leftWordId,
                                   HttpSession session) {
        session.setAttribute("mtpSelectedLeftId", leftWordId);
        return new ModelAndView("redirect:/lessons/" + lessonId + "/match-the-pairs");
    }

    @PostMapping("/lessons/{lessonId}/match-the-pairs/select-right")
    @SuppressWarnings("unchecked")
    public ModelAndView selectRight(@PathVariable Long lessonId,
                                    @RequestParam Long rightWordId,
                                    HttpSession session) {
        Long selectedLeftId = (Long) session.getAttribute("mtpSelectedLeftId");
        Map<Long, Long> pairs = (Map<Long, Long>) session.getAttribute("mtpPairs");

        if (selectedLeftId != null && pairs != null) {
            pairs.put(selectedLeftId, rightWordId);
            session.setAttribute("mtpSelectedLeftId", null);
        }

        return new ModelAndView("redirect:/lessons/" + lessonId + "/match-the-pairs");
    }

    @PostMapping("/lessons/{lessonId}/match-the-pairs/submit")
    @SuppressWarnings("unchecked")
    public ModelAndView submit(@PathVariable Long lessonId, HttpSession session) {
        User currentUser = currentUserService.getCurrentUser();
        List<MtpQuestion> questions = (List<MtpQuestion>) session.getAttribute("mtpQuestions");
        List<Word> leftWords = (List<Word>) session.getAttribute("mtpLeftWords");
        List<Word> rightWords = (List<Word>) session.getAttribute("mtpRightWords");
        Map<Long, Long> pairs = (Map<Long, Long>) session.getAttribute("mtpPairs");

        if (currentUser == null || questions == null || leftWords == null
                || rightWords == null || pairs == null) {
            return new ModelAndView("redirect:/lessons");
        }

        Attempt attempt = matchThePairsService.gradeAndSave(
                currentUser.getId(), lessonId, questions, leftWords, rightWords, pairs);

        // Clear the session so "Play again" deals a fresh round
        session.removeAttribute("mtpLessonId");
        session.removeAttribute("mtpQuestions");
        session.removeAttribute("mtpLeftWords");
        session.removeAttribute("mtpRightWords");
        session.removeAttribute("mtpSelectedLeftId");
        session.removeAttribute("mtpPairs");

        return new ModelAndView("redirect:/attempts/" + attempt.getId() + "/results");
    }
}