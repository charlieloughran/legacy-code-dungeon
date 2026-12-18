package com.example.legacy_code_dungeon.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name="LESSONS")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "game_type")
    private GameType gameType;

    private Integer difficulty;


    public Lesson(Category category, GameType gameType, Integer difficulty){
        this.category = category;
        this.gameType = gameType;
        this.difficulty = difficulty;
    }

    // Lessons don't have their own name, so show the category and the game, e.g. "Food · Multiple choice"
    public String getDisplayName() {
        String categoryName = (category == null || category.getName() == null || category.getName().isEmpty())
                ? "Lesson"
                : Character.toUpperCase(category.getName().charAt(0)) + category.getName().substring(1);
        return categoryName + " · " + getGameTypeLabel();
    }

    public String getGameTypeLabel() {
        if (gameType == null) {
            return "";
        }
        return switch (gameType) {
            case MULTI_CHOICE -> "Multiple choice";
            case MATCH_THE_PAIRS -> "Match the pairs";
            case TYPING -> "Typing";
        };
    }

    // Where the Start and Play again buttons send people. Null for games that can't be played yet.
    public String getPlayPath() {
        if (gameType == null || id == null) {
            return null;
        }
        return switch (gameType) {
            case MULTI_CHOICE -> "/lessons/" + id + "/multi-choice";
            case MATCH_THE_PAIRS -> "/lessons/" + id + "/match-the-pairs";
            case TYPING -> null;
        };
    }
}
