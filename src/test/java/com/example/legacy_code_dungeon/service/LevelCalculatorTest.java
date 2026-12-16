package com.example.legacy_code_dungeon.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LevelCalculatorTest {

    @Test
    void zeroXpEqualsLevelOne(){
        assertEquals(1, LevelCalculator.levelFor(0));
    }

    @Test
    void oneBelowLevelIsPreviousLevel(){
        assertEquals(1, LevelCalculator.levelFor(99));
    }

    @Test
    void exactlyOnLevelEqualsLevel(){
        assertEquals(2, LevelCalculator.levelFor(100));
    }

    @Test
    void oneAboveLevelIsCurrentLevel(){
        assertEquals(2, LevelCalculator.levelFor(101));
    }

    @Test
    void zeroXpNeedsAFullLevel(){
        assertEquals(100, LevelCalculator.xpToNextLevel(0));
    }

    @Test
    void oneXpAwayNeedsOneXp(){
        assertEquals(1, LevelCalculator.xpToNextLevel(99));
    }

    @Test
    void onLevelNeedsFullLevel(){
        assertEquals(100, LevelCalculator.xpToNextLevel(100));
    }

    @Test
    void negativeXpRejected(){
        assertThrows(IllegalArgumentException.class, () -> LevelCalculator.levelFor(-1));
    }

    @Test
    void xpToNextLevelRejectsNegativeXp(){
        assertThrows(IllegalArgumentException.class, () -> LevelCalculator.xpToNextLevel(-1));
    }
}
