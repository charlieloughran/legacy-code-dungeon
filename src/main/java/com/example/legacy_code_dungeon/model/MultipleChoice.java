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
@Table(name="multi_exercise")
public class MultipleChoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lesson_id",nullable = false)
    private Lesson lesson;


    @ManyToOne(optional = false)
    @JoinColumn(name = "from_language_id",nullable = false)
    private Language fromLanguage;

    @ManyToOne(optional = false)
    @JoinColumn(name = "to_language_id",nullable = false)
    private Language toLanguage;

    public MultipleChoice(Lesson lesson, Language fromLanguage, Language toLanguage){
        this.lesson = lesson;
        this.fromLanguage = fromLanguage;
        this.toLanguage = toLanguage;
    }



}

