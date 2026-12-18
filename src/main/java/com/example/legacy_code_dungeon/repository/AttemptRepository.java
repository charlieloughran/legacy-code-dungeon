package com.example.legacy_code_dungeon.repository;

import java.util.List;
import com.example.legacy_code_dungeon.model.Attempt;
import org.springframework.data.repository.CrudRepository;

public interface AttemptRepository extends CrudRepository<Attempt, Long> {
    // A user's attempts, newest first
    List<Attempt> findByUserIdOrderByCreatedAtDesc(Long userId);

}
