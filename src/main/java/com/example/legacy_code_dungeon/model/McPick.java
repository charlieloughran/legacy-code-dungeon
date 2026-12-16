package com.example.legacy_code_dungeon.model;


import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Entity
@Setter
@Getter
@NoArgsConstructor
@Table(name = "MC_PICKS")
public class McPick {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "attempt_id")
    private Attempt attempt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id")
    private McQuestion question;

    @ManyToOne(optional = false)
    @JoinColumn(name = "chosen_word_id")
    private Word chosenWord;

    @Column(name = "is_correct")
    private boolean correct = false;

    public McPick(Attempt attempt, McQuestion question, Word chosenWord, boolean correct){
        this.attempt = attempt;
        this.question = question;
        this.chosenWord = chosenWord;
        this.correct = correct;
    }
}
