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
    @JoinColumn(name = "translation_id")
    private translation translation;

    public McQuestion(MultipleChoice game, translation translation){
        this.game = game;
        this.translation = translation;
    }
}
