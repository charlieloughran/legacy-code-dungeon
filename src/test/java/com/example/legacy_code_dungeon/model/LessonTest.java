package com.example.legacy_code_dungeon.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LessonTest {

    private Lesson lesson(String categoryName, GameType gameType, Long id) {
        Lesson lesson = new Lesson(new Category(categoryName), gameType, 1);
        lesson.setId(id);
        return lesson;
    }

    @Test
    void displayNameIsCapitalisedCategoryPlusGameType() {
        assertEquals("Food · Multiple choice", lesson("food", GameType.MULTI_CHOICE, 1L).getDisplayName());
        assertEquals("Animals · Match the pairs", lesson("animals", GameType.MATCH_THE_PAIRS, 2L).getDisplayName());
        assertEquals("Drinks · Typing", lesson("drinks", GameType.TYPING, 3L).getDisplayName());
    }

    @Test
    void displayNameFallsBackWhenThereIsNoCategory() {
        Lesson lesson = new Lesson(null, GameType.MULTI_CHOICE, 1);
        assertEquals("Lesson · Multiple choice", lesson.getDisplayName());
    }

    @Test
    void playPathPointsAtEachPlayableGame() {
        assertEquals("/lessons/4/multi-choice", lesson("food", GameType.MULTI_CHOICE, 4L).getPlayPath());
        assertEquals("/lessons/5/match-the-pairs", lesson("food", GameType.MATCH_THE_PAIRS, 5L).getPlayPath());
    }

    @Test
    void playPathIsNullForTypingUntilThatGameExists() {
        assertNull(lesson("food", GameType.TYPING, 6L).getPlayPath());
    }

    @Test
    void playPathIsNullForAnUnsavedLesson() {
        assertNull(lesson("food", GameType.MULTI_CHOICE, null).getPlayPath());
    }
}
