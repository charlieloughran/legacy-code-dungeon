package com.example.legacy_code_dungeon.repository;


import com.example.legacy_code_dungeon.model.MultipleChoice;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface MultipleChoiceRepository extends CrudRepository<MultipleChoice, Long> {
    Optional<MultipleChoice> findByLessonId(Long lessonId);
}
