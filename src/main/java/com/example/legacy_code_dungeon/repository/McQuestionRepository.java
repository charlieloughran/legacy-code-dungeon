package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.McQuestion;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface McQuestionRepository extends CrudRepository<McQuestion, Long> {
    List<McQuestion> findByGameId(Long gameId);
}
