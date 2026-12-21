package com.example.legacy_code_dungeon.service;


import com.example.legacy_code_dungeon.dto.MatchThePairsQuestionView;
import com.example.legacy_code_dungeon.model.MatchThePairs;
import com.example.legacy_code_dungeon.model.MtpQuestion;
import com.example.legacy_code_dungeon.model.MultipleChoice;
import com.example.legacy_code_dungeon.model.Word;
import com.example.legacy_code_dungeon.repository.MatchThePairsRepository;
import com.example.legacy_code_dungeon.repository.MtpQuestionRepository;
import com.example.legacy_code_dungeon.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class MatchThePairsService {

    @Autowired
    MatchThePairsRepository matchThePairsRepository;
    @Autowired
    MtpQuestionRepository mtpQuestionRepository;
    @Autowired
    WordRepository wordRepository;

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
        int NumOfPairs = 4;
        List<MtpQuestion> picked = new ArrayList<>();
        for (MtpQuestion q : allQuestions) {
            if (picked.size() == NumOfPairs) {
                break;
            }
            picked.add(q);
        }

        //returns the picked questions
        return picked;
    }


    // load left words - this returns the list of left words in the from Language id.
    public List<MatchThePairsQuestionView> loadLeftWords(MatchThePairs game, List<MtpQuestion> questions) {
        Long fromLangId = game.getFromLanguage().getId();
        List<MatchThePairsQuestionView> leftWords = new ArrayList<>();

        for (MtpQuestion q : questions) {
            Optional<Word> word = wordRepository.findByTranslationIdAndLanguageId(
                    q.getTranslation().getId(), fromLangId);
            if (!word.isEmpty()) {
                leftWords.add(new MatchThePairsQuestionView(q.getId(), word.get().getText()));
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
}
