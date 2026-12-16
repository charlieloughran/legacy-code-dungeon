package com.example.legacy_code_dungeon.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;


// this model holds the categories for the words that are referenced in the lesson, meaning that when a user is picking
// a lesson they can choose to pick the category family for example and this table will be referenced for the category
// of words for a game. (eg. food or family)
@Data
@Entity
@Setter
@Getter
@NoArgsConstructor
@Table(name = "CATEGORIES")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    public Category(String name) {
        this.name = name;
    }
}
