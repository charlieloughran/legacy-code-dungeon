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
@Table(name = "PAIR_MATCHES")
public class PairMatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "attempt_id")
    private Attempt attempt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id")
    private MtpQuestion question;

    @ManyToOne(optional = false)
    @JoinColumn(name = "chosen_word_id")
    private Word chosenWord;

    @Column(name = "is_correct")
    private boolean correct = false;

    public PairMatch(Attempt attempt, MtpQuestion question, Word chosenWord, boolean correct){
        this.attempt = attempt;
        this.question = question;
        this.chosenWord = chosenWord;
        this.correct = correct;
    }


}
