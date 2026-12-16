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
@Table(name = "WORDS")
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn (name = "meaning_id")
    private Meaning meaning;

    @ManyToOne
    @JoinColumn (name = "language_id")
    private Language language;

    private String text;
    private boolean verified = true;

    public Word (Meaning meaning, Language language, String text){
        this.meaning = meaning;
        this.language = language;
        this.text = text;
        this.verified = true;
    }
}
