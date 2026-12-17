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
    @JoinColumn(name = "translation_id")
    private Translation translation;

    public MtpQuestion(MatchThePairs game, Translation translation) {
        this.game = game;
        this.translation = translation;
    }
}
