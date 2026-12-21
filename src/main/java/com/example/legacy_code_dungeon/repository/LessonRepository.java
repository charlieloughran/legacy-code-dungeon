package com.example.legacy_code_dungeon.repository;

import java.util.List;
import com.example.legacy_code_dungeon.model.Lesson;
import org.springframework.data.repository.CrudRepository;

public interface LessonRepository extends CrudRepository<Lesson, Long> {
    List<Lesson> findAllByOrderByIdAsc();
    List<Lesson> findByCategoryIdOrderByIdAsc(Long categoryId);

}
