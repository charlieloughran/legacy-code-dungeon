package com.example.legacy_code_dungeon.dto;

import com.example.legacy_code_dungeon.model.Word;

import lombok.Getter;

import java.util.List;
import java.util.Optional;


// this Data Transfer Object helps to bundle the data from the question the prompt and the options from multiple
//database tables to serve them up to thymeleaf.
@Getter
public class McQuestionView {
    private final Long questionId;
    private final String promptWord;
    private final String questionText;
    private final List<Word> options;

    public McQuestionView(Long questionId, String promptWord, List<Word> options, String questionText){
        this.questionId = questionId;
        this.promptWord = promptWord;
        this.options = options;
        this.questionText = questionText;
    }
}
