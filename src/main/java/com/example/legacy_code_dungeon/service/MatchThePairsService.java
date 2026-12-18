package com.example.legacy_code_dungeon.service;


import com.example.legacy_code_dungeon.model.MatchThePairs;
import com.example.legacy_code_dungeon.model.PairMatch;
import com.example.legacy_code_dungeon.repository.MatchThePairsRepository;
import com.example.legacy_code_dungeon.repository.MtpQuestionRepository;
import com.example.legacy_code_dungeon.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MatchThePairsService {

    @Autowired
    MatchThePairsRepository matchThePairsRepository;
    @Autowired
    MtpQuestionRepository mtpQuestionRepository;
    @Autowired
    WordRepository wordRepository;

    public MatchThePairs findGameByLessonId(Long lessonId){
        Optional<MatchThePairs> game = matchThePairsRepository.findByLessonId(lessonId);
            if (game.isEmpty()){
                return null;
        }
        return game.get();
    }


}
