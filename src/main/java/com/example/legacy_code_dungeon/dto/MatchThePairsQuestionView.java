package com.example.legacy_code_dungeon.dto;

import com.example.legacy_code_dungeon.model.Word;
import lombok.Getter;

import java.util.List;

@Getter
public class MatchThePairsQuestionView {
    private Long questionId;
    private String promptWord;
    private List<Word> options;

    public MatchThePairsQuestionView(Long questionId, String promptWord, List<Word> options){
        this.questionId = questionId;
        this.promptWord = promptWord;
        this.options = options;

    }
}
