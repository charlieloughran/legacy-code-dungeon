package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.PairMatch;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface PairMatchRepository extends CrudRepository<PairMatch, Long> {
    List<PairMatch> findByAttemptId(Long attemptId);git
}
