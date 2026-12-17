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
@Table(name = "MC_QUESTIONS")
public class McQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "game_id")
    private MultipleChoice game;

    @ManyToOne(optional = false)
    @JoinColumn(name = "meaning_id")
    private Meaning meaning;

    public McQuestion(MultipleChoice game, Meaning meaning){
        this.game = game;
        this.meaning = meaning;
    }
}
