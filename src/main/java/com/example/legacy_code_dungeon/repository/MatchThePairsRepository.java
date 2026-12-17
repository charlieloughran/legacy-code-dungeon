package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.MatchThePairs;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface MatchThePairsRepository extends CrudRepository<MatchThePairs, Long> {
    Optional<MatchThePairs> findByLessonId(Long lessonId);
}