package com.example.legacy_code_dungeon.repository;


import com.example.legacy_code_dungeon.model.Word;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface WordRepository extends CrudRepository<Word, Long> {
    Optional<Word> findBytranslationIdAndLanguageId(Long translationId, Long languageId);
    List<Word> findBytranslationId(Long translationId);
}
