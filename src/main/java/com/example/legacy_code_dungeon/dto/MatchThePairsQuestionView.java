package com.example.legacy_code_dungeon.dto;

import com.example.legacy_code_dungeon.model.Word;
import lombok.Getter;

import java.util.List;

@Getter
public class MatchThePairsQuestionView {
    private Long questionId;
    private String Word;


    public MatchThePairsQuestionView(Long questionId, String Word){
        this.questionId = questionId;
        this.Word = Word;

    }
}
