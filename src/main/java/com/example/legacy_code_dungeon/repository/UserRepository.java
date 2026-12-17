package com.example.legacy_code_dungeon.repository;

import com.example.legacy_code_dungeon.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    public Optional<User> findUserByEmail(String Email);

    List<User> findByNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(String name, String username);

    User getReferenceById(Long requesterId);

    Optional<User> findUserByUsername(String currentUsername);
}
