package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.Lesson;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.AttemptRepository;
import com.example.legacy_code_dungeon.repository.LessonRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;

public class AttemptService {

    @Autowired
    static AttemptRepository attemptRepository;

    @Autowired
    static UserRepository userRepository;

    @Autowired
    static LessonRepository lessonRepository;

    public static Attempt recordAttempt(Long userId, Long lessonId, int xpEarned) {

        User user = userRepository.findById(userId).orElseThrow();
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow();

        Attempt attempt = new Attempt(user, lesson, xpEarned);
        attemptRepository.save(attempt);

        return attempt; // to be used on the lesson complete screen
    }
}
