package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.Lesson;
import com.example.legacy_code_dungeon.model.User;
import com.example.legacy_code_dungeon.repository.AttemptRepository;
import com.example.legacy_code_dungeon.repository.LessonRepository;
import com.example.legacy_code_dungeon.repository.UserRepository;
import org.assertj.core.api.Assert;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class AttemptServiceTest {

    @Autowired
    AttemptRepository attemptRepository;

    @Autowired
    AttemptService attemptService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    LessonRepository lessonRepository;

    private User testUser;
    private Lesson exampleLesson;


    @BeforeEach
    public void setup(){

        testUser = new User("test", "testuser@gmail.com");
        userRepository.save(testUser);

        exampleLesson = new Lesson("family","MULTI_CHOICE",1);
        lessonRepository.save(exampleLesson);

    }

    @AfterEach
    public void tearDown(){

        attemptRepository.deleteAll();
        userRepository.deleteAll();
        lessonRepository.deleteAll();

    }


    @Test
    // Saves a row in attempts an adds XpEarned to users in one transaction
    public void attemptRecordedToUser(){
        // XP learned in that lesson
        Integer xpEarned = 50;

        // User's Initial XP
        Integer initialXP = testUser.getXp();


        // Saving the user's attempt results
        Attempt savedAttempt = attemptService.recordAttempt(testUser.getId(), exampleLesson.getId(), xpEarned);


        // Finding the user affected
        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();


        Assertions.assertNotNull(savedAttempt.getId()); // Attempt exists
        Assertions.assertEquals(testUser.getId(), savedAttempt.getUser().getId()); //recent attempt matches whats saved
        Assertions.assertEquals(exampleLesson.getId(), savedAttempt.getLesson().getId()); //recent lesson matches the saved
        Assertions.assertEquals(xpEarned, savedAttempt.getXpEarned()); // recent xp earned matches xp saved
        Assertions.assertEquals(initialXP + xpEarned, updatedUser.getXp()); // user's XP has successfully been updated

    }

}
