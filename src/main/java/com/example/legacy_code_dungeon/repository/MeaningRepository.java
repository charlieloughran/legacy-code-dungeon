package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.Meaning;
import org.springframework.data.repository.CrudRepository;


import java.util.List;

public interface MeaningRepository extends CrudRepository<Meaning, Long> {
    List<Meaning> FindByCategory(Category category);
}
