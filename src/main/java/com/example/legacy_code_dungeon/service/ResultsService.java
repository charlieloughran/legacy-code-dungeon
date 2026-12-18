package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.dto.AnswerResult;
import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.GameType;
import com.example.legacy_code_dungeon.model.Language;
import com.example.legacy_code_dungeon.model.McPick;
import com.example.legacy_code_dungeon.model.McQuestion;
import com.example.legacy_code_dungeon.model.MtpQuestion;
import com.example.legacy_code_dungeon.model.PairMatch;
import com.example.legacy_code_dungeon.model.Word;
import com.example.legacy_code_dungeon.repository.McPickRepository;
import com.example.legacy_code_dungeon.repository.PairMatchRepository;
import com.example.legacy_code_dungeon.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Builds the answer list for the shared results screen, whichever game the attempt was for.
// Each game saves one row per answer (mc_picks, pair_matches); this reads the right table.
@Service
public class ResultsService {

    @Autowired
    McPickRepository mcPickRepository;

    @Autowired
    PairMatchRepository pairMatchRepository;

    @Autowired
    WordRepository wordRepository;

    public List<AnswerResult> answersFor(Attempt attempt) {
        GameType gameType = attempt.getLesson().getGameType();
        List<AnswerResult> results = new ArrayList<>();

        if (gameType == GameType.MULTI_CHOICE) {
            List<McPick> picks = new ArrayList<>(mcPickRepository.findByAttemptId(attempt.getId()));
            picks.sort(Comparator.comparing(McPick::getId));
            for (McPick pick : picks) {
                McQuestion question = pick.getQuestion();
                results.add(toResult(question.getTranslation().getId(),
                        question.getGame().getFromLanguage(), question.getGame().getToLanguage(),
                        pick.getChosenWord(), pick.isCorrect()));
            }
        } else if (gameType == GameType.MATCH_THE_PAIRS) {
            List<PairMatch> matches = new ArrayList<>(pairMatchRepository.findByAttemptId(attempt.getId()));
            matches.sort(Comparator.comparing(PairMatch::getId));
            for (PairMatch match : matches) {
                MtpQuestion question = match.getQuestion();
                results.add(toResult(question.getTranslation().getId(),
                        question.getGame().getFromLanguage(), question.getGame().getToLanguage(),
                        match.getChosenWord(), match.isCorrect()));
            }
        }
        // Typing plugs in here once its answer table exists

        return results;
    }

    public int correctCount(List<AnswerResult> answers) {
        int count = 0;
        for (AnswerResult answer : answers) {
            if (answer.isCorrect()) {
                count++;
            }
        }
        return count;
    }

    private AnswerResult toResult(Long translationId, Language from, Language to, Word chosen, boolean correct) {
        String prompt = textFor(translationId, from);
        String correctAnswer = textFor(translationId, to);
        return new AnswerResult(prompt, chosen.getText(), correctAnswer, correct);
    }

    private String textFor(Long translationId, Language language) {
        return wordRepository.findByTranslationIdAndLanguageId(translationId, language.getId())
                .map(Word::getText)
                .orElse("?");
    }
}
