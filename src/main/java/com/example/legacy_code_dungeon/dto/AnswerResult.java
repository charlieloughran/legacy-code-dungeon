package com.example.legacy_code_dungeon.dto;

import lombok.Getter;

// One row on the results screen: what was asked, what the learner picked, and the right answer
@Getter
public class AnswerResult {
    private final String prompt;
    private final String chosen;
    private final String correctAnswer;
    private final boolean correct;

    public AnswerResult(String prompt, String chosen, String correctAnswer, boolean correct) {
        this.prompt = prompt;
        this.chosen = chosen;
        this.correctAnswer = correctAnswer;
        this.correct = correct;
    }
}
