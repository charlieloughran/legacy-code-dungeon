package com.example.legacy_code_dungeon.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Entity
@NoArgsConstructor
@Setter
@Getter
@Table(name = "MTP_QUESTIONS")
public class MtpQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "game_id")
    private MatchThePairs game;

    @ManyToOne(optional = false)
    @JoinColumn(name = "meaning_id")
    private Meaning meaning;

    public MtpQuestion(MatchThePairs game, Meaning meaning) {
        this.game = game;
        this.meaning = meaning;
    }
}
