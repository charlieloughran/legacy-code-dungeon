package com.example.legacy_code_dungeon.repository;


import com.example.legacy_code_dungeon.model.MultiExercise;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface MultiExerciseRepository extends CrudRepository<MultiExercise, Long> {
    Optional<MultiExercise> findByLessonId(Long lessonId);
}
