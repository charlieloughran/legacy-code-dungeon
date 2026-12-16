package com.example.legacy_code_dungeon.service;

public final class LevelCalculator {

    public static final int xp_per_level = 100;
    public static final int starting_level = 1;

    private LevelCalculator() {}
        public static int levelFor(int xp){
            checkNotNegative(xp);
            return xp / xp_per_level + starting_level;
        }

        public static int xpToNextLevel(int xp) {
            checkNotNegative(xp);
            return xp_per_level - (xp % xp_per_level);
        }

        public static void checkNotNegative(int xp){
            if (xp < 0){
                throw new IllegalArgumentException("XP cannot be negative. Current XP " + xp);
            }
        }
    }
