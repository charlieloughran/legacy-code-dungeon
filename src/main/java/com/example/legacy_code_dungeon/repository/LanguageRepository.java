package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.Language;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface LanguageRepository extends CrudRepository<Language, Long> {
    Optional<Language> findByCode (String code);
}
