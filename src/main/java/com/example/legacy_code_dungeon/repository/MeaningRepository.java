package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.translation;
import org.springframework.data.repository.CrudRepository;


import java.util.List;

public interface translationRepository extends CrudRepository<translation, Long> {
    List<translation> findByCategory(Category category);
}
