package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.GameType;
import com.example.legacy_code_dungeon.model.Lesson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class LessonRepositoryTest {

    @Autowired
    LessonRepository lessonRepository;

    @Autowired
    CategoryRepository categoryRepository;

    private Category food;
    private Category drinks;
    private Category empty;
    private Lesson firstFoodLesson;
    private Lesson secondFoodLesson;
    private Lesson drinksLesson;

    @BeforeEach
    void setUp() {
        food = categoryRepository.save(new Category("food"));
        drinks = categoryRepository.save(new Category("drinks"));
        empty = categoryRepository.save(new Category("empty"));

        firstFoodLesson = lessonRepository.save(new Lesson(food, GameType.MULTI_CHOICE, 1));
        drinksLesson = lessonRepository.save(new Lesson(drinks, GameType.MULTI_CHOICE, 1));
        secondFoodLesson = lessonRepository.save(new Lesson(food, GameType.MATCH_THE_PAIRS, 2));
    }

    @AfterEach
    void tearDown() {
        lessonRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void findByCategoryReturnsOnlyThatCategorysLessonsInOrder() {
        List<Lesson> lessons = lessonRepository.findByCategoryIdOrderByIdAsc(food.getId());

        assertEquals(List.of(firstFoodLesson.getId(), secondFoodLesson.getId()),
                lessons.stream().map(Lesson::getId).toList());
    }

    @Test
    void findByCategoryWithNoLessonsReturnsAnEmptyList() {
        assertTrue(lessonRepository.findByCategoryIdOrderByIdAsc(empty.getId()).isEmpty());
    }

    @Test
    void findAllReturnsEveryLessonOldestFirst() {
        List<Long> ids = lessonRepository.findAllByOrderByIdAsc().stream().map(Lesson::getId).toList();

        assertEquals(List.of(firstFoodLesson.getId(), drinksLesson.getId(), secondFoodLesson.getId()), ids);
    }

    @Test
    void categoriesComeBackAlphabetically() {
        List<String> names = categoryRepository.findAllByOrderByNameAsc().stream().map(Category::getName).toList();

        assertEquals(List.of("drinks", "empty", "food"), names);
    }
}
