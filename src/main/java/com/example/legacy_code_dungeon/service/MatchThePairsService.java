package com.example.legacy_code_dungeon.service;



import com.example.legacy_code_dungeon.model.*;
import com.example.legacy_code_dungeon.repository.MatchThePairsRepository;
import com.example.legacy_code_dungeon.repository.MtpQuestionRepository;
import com.example.legacy_code_dungeon.repository.PairMatchRepository;
import com.example.legacy_code_dungeon.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MatchThePairsService {

    @Autowired
    MatchThePairsRepository matchThePairsRepository;
    @Autowired
    MtpQuestionRepository mtpQuestionRepository;
    @Autowired
    WordRepository wordRepository;
    @Autowired
    AttemptService attemptService;
    @Autowired
    PairMatchRepository pairMatchRepository;

    public MatchThePairs findGameByLessonId(Long lessonId) {
        Optional<MatchThePairs> game = matchThePairsRepository.findByLessonId(lessonId);
        if (game.isEmpty()) {
            return null;
        }
        return game.get();
    }

    public List<MtpQuestion> pickQuestions(MatchThePairs game) {
        // list of all questions with that game id
        List<MtpQuestion> allQuestions = mtpQuestionRepository.findByGameId(game.getId());
        Collections.shuffle(allQuestions);


        // loop that iterates over All Questions List and then populates 'picked' with 4 questions
        int numOfPairs = 4;
        List<MtpQuestion> picked = new ArrayList<>();
        for (MtpQuestion q : allQuestions) {
            if (picked.size() == numOfPairs) {
                break;
            }
            picked.add(q);
        }

        //returns the picked questions
        return picked;
    }


    // load left words - this returns the list of left words in the from Language id.
    public List<Word> loadLeftWords(MatchThePairs game, List<MtpQuestion> questions) {
        Long fromLangId = game.getFromLanguage().getId();
        List<Word> leftWords = new ArrayList<>();

        for (MtpQuestion q : questions) {
            Optional<Word> word = wordRepository.findByTranslationIdAndLanguageId(
                    q.getTranslation().getId(), fromLangId);
            if (!word.isEmpty()) {
                leftWords.add(word.get());
            }
        }

        Collections.shuffle(leftWords);
        return leftWords;
    }


    // the same but in reverse for hte right words - "toLang" the same 4 but in the partner language shuffled"
    public List<Word> loadRightWords(MatchThePairs game, List<MtpQuestion> questions) {
        Long toLangId = game.getToLanguage().getId();
        List<Word> rightWords = new ArrayList<>();

        for (MtpQuestion q : questions) {
            Optional<Word> word = wordRepository.findByTranslationIdAndLanguageId(
                    q.getTranslation().getId(), toLangId);
            if (!word.isEmpty()) {
                rightWords.add(word.get());
            }
        }

        Collections.shuffle(rightWords);
        return rightWords;
    }

    // grade and Save the attempt with resutls
    public Attempt gradeAndSave(Long userId, Long lessonId,
                                List<MtpQuestion> questions,
                                List<Word> leftWords,
                                List<Word> rightWords,
                                Map<Long, Long> pairs) {

        Map<Long, Word> rightById = new HashMap<>();
        for (Word word : rightWords) {
            rightById.put(word.getId(), word);
        }

        Map<Long, MtpQuestion> questionByTranslationId = new HashMap<>();
        for (MtpQuestion q : questions) {
            questionByTranslationId.put(q.getTranslation().getId(), q);
        }

        // Count correct pairs so we know how much XP to record on the Attempt
        int correctCount = 0;
        for (Word leftWord : leftWords) {
            Long rightWordId = pairs.get(leftWord.getId());
            Word rightWord = rightById.get(rightWordId);
            if (rightWord != null
                    && leftWord.getTranslation().getId().equals(rightWord.getTranslation().getId())) {
                correctCount++;
            }
        }

        int xpEarned = correctCount * 10;
        Attempt attempt = attemptService.recordAttempt(userId, lessonId, xpEarned);

        // Save one PairMatch row per pair (linked to the saved Attempt)
        for (Word leftWord : leftWords) {
            Long rightWordId = pairs.get(leftWord.getId());
            Word rightWord = rightById.get(rightWordId);
            MtpQuestion question = questionByTranslationId.get(leftWord.getTranslation().getId());

            if (rightWord != null && question != null) {
                boolean correct = leftWord.getTranslation().getId().equals(rightWord.getTranslation().getId());
                pairMatchRepository.save(new PairMatch(attempt, question, rightWord, correct));
            }
        }

        return attempt;
    }
}
