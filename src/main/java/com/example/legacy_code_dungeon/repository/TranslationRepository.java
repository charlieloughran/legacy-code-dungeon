package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.Translation;
import org.springframework.data.repository.CrudRepository;


import java.util.List;

public interface TranslationRepository extends CrudRepository<Translation, Long> {
    List<Translation> findByCategory(Category category);
}
