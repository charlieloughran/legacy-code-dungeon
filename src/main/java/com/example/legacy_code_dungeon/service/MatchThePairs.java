package com.example.legacy_code_dungeon.service;


import com.example.legacy_code_dungeon.model.PairMatch;
import com.example.legacy_code_dungeon.repository.MatchThePairsRepository;
import com.example.legacy_code_dungeon.repository.MtpQuestionRepository;
import com.example.legacy_code_dungeon.repository.TranslationRepository;
import com.example.legacy_code_dungeon.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MatchThePairs {

    @Autowired
    MatchThePairsRepository matchThePairsRepository;
    @Autowired
    MtpQuestionRepository mtpQuestionRepository;
    @Autowired
    WordRepository wordRepository;

    public PairMatch findGameByLessonId(Long lessonId){

    }
}
