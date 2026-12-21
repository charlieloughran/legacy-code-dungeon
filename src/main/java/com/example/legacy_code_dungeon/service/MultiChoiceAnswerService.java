package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.model.Attempt;
import com.example.legacy_code_dungeon.model.McPick;
import com.example.legacy_code_dungeon.model.McQuestion;
import com.example.legacy_code_dungeon.model.Word;
import com.example.legacy_code_dungeon.repository.McPickRepository;
import com.example.legacy_code_dungeon.repository.McQuestionRepository;
import com.example.legacy_code_dungeon.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class MultiChoiceAnswerService {
    @Autowired
    McQuestionRepository mcQuestionRepository;
    @Autowired
    WordRepository wordRepository;
    @Autowired
    McPickRepository mcPickRepository;
    @Autowired
    AttemptService attemptService;


//1. Read the answers. Turn q_42=16 into question ID 42
// and chosen word ID 16. Read only the q_ fields.
//2. Validate and mark them. Check that the submission
// has one answer per question in the quiz and that the
// chosen words were offered for those questions.
// A choice is correct when its meaning matches the question’s meaning and it’s in the target language.
//3. Calculate XP. Multiply the number of correct answers by the team’s agreed XP rate.
//4. Save the result. Call AttemptService.recordAttempt(...) once, then use the returned
// attempt to save one McPick per question. Put @Transactional on submitAnswers
// so the attempt, XP update, and picks are saved together.

    public List<McPick> submitAnswers( Long lessonId, Map<String, String> submittedAnswers) {

        List<McPick> picks = new ArrayList<>();

        for (String answer : submittedAnswers.keySet()) {
            if (answer.startsWith("q_")) {
                Long questionId = Long.valueOf(answer.substring(2));
                Long chosenWordId = Long.valueOf(submittedAnswers.get(answer));

                McQuestion question = mcQuestionRepository.findById(questionId).orElseThrow();
                Word chosenWord = wordRepository.findById(chosenWordId).orElseThrow();

                Long questionTranslationId = question.getTranslation().getId();
                Long chosenWordTranslationId = chosenWord.getTranslation().getId();

                boolean isCorrect = questionTranslationId.equals(chosenWordTranslationId);
                picks.add(new McPick(null, question, chosenWord, isCorrect));
            }
        }
//        compare answer using question.tensaltonid found in question table with
//        chosenword.translationid found in word table
//        then save question, chosenword and if its correct in mc pick table


        return picks;
    }

    public int calculateXp(List<McPick> picks) {
        int xpEarned = 0;

        for (McPick pick : picks) {
            if (pick.isCorrect()) {
                xpEarned += 5;
            }
        }

        return xpEarned;
    }

    public void savePicks(Attempt attempt, List<McPick> picks) {
        for (McPick pick : picks) {
            pick.setAttempt(attempt);
            mcPickRepository.save(pick);
        }
    }

    @Transactional
    public Attempt completeQuiz(
            Long userId, Long lessonId, Map<String, String> submittedAnswers) {

        List<McPick> picks = submitAnswers(lessonId, submittedAnswers);
        int xp = calculateXp(picks);

        Attempt attempt = attemptService.recordAttempt(userId, lessonId, xp);
        savePicks(attempt, picks);

        return attempt;
    }

}

//Validate means checking that the player’s submission fits the quiz you showed them.
//Mark means checking which of those answers are correct.
//
//Say the quiz showed questions 42 and 43, and question 42 offered word IDs 16, 17, 18, and 19.
//
// 1. Check that every question has an answer. Compare the submitted question IDs
//with the question IDs you showed. {42 → 16, 43 → 21} covers both questions. {42 → 16, 99 → 21}
//also has two answers, but it’s missing question 43 and includes a question from outside the quiz.
//
// 2. Check that each chosen word was an option for that question. 42 → 17 is a valid choice because
// 17 was offered for question 42. 42 → 99 is invalid because 99 wasn’t one of its four options.

// 3. Mark each valid choice. If 16 is the correct translation, 42 → 16 is correct and 42 → 17 is
// incorrect. Both are valid submissions because both choices were offered.

//Your chosenWordIdByQuestionId map tells you what the player picked. Use the quiz list you saved w
// hen the page first loaded to check what they were shown. Calling loadQuestions() again could generate
// different choices, so validate against the saved list for that run.