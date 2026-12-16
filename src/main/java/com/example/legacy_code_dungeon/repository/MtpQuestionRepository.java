package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.MtpQuestion;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface MtpQuestionRepository extends CrudRepository<MtpQuestion, Long> {
    List <MtpQuestion> findByGameId(Long, gameId);
}
