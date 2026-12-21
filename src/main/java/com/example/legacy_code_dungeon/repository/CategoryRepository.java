package com.example.legacy_code_dungeon.repository;

import java.util.List;
import com.example.legacy_code_dungeon.model.Category;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CategoryRepository extends CrudRepository<Category, Long> {
    List<Category> findAllByOrderByNameAsc();
    Optional<Category> findByName (String name);
}
