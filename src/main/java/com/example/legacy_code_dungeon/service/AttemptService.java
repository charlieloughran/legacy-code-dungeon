package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.Lesson;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.AttemptRepository;
import com.example.legacy_code_dungeon.repository.LessonRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;

    public AttemptService(AttemptRepository attemptRepository, UserRepository userRepository, LessonRepository lessonRepository){
        this.attemptRepository = attemptRepository;
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
    }
    public Attempt recordAttempt(Long userId, Long lessonId, int xpEarned) {
        if (xpEarned < 0){
            throw new IllegalArgumentException("XP cannot be less than 0");
        }
        User user = userRepository.findById(userId).orElseThrow();
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow();

        // Add XP to User
        int totalXp = user.getXp() + xpEarned;

        user.setXp(totalXp);
        userRepository.save(user);

        Attempt attempt = new Attempt(user, lesson, xpEarned);
        attemptRepository.save(attempt);

        return attempt; // to be used on the lesson complete screen
    }
}
