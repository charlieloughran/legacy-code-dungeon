package com.example.legacy_code_dungeon.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// this model refers to teh translations table which items in the
// words table use as a join table so they can match each other.
// this table also holds the category FK so the lesson and this table can ensure they refer to the same
// category of words.

@Data
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "TRANSLATIONS")
public class Translation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;


    public void Translation(Category category){
        this.category = category;
    }
}
