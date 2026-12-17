package com.example.legacy_code_dungeon.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name="MATCH_THE_PAIRS")

public class MatchThePairs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="lesson_id", nullable = false)
    private Lesson lesson;


    @ManyToOne
    @JoinColumn(name="from_language_id", nullable = false)
    private Language fromLanguage;

    @ManyToOne
    @JoinColumn(name="to_language_id", nullable = false)
    private Language toLanguage;

    public MatchThePairs(Lesson lesson, Language fromLanguage, Language toLanguage){
     this.lesson = lesson;
     this.fromLanguage = fromLanguage;
     this.toLanguage = toLanguage;
    }


}

