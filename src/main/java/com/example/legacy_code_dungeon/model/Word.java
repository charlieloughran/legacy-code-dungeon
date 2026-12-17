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
    @JoinColumn (name = "translation_id")
    private Translation translation;

    @ManyToOne
    @JoinColumn (name = "language_id")
    private Language language;

    private String text;
    private boolean verified = true;

    public Word (Translation translation, Language language, String text){
        this.translation = translation;
        this.language = language;
        this.text = text;
        this.verified = true;
    }
}
