package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.McPick;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface McPickRepository extends CrudRepository<McPick, Long>{
    List<McPick> findByAttemptId(Long attemptId);
}
