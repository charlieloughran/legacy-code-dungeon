package com.example.legacy_code_dungeon.support;

import com.example.legacy_code_dungeon.model.*;
import com.example.legacy_code_dungeon.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

// Seeds a small set of words, lessons and games for tests that need real game data.
// Call create() in @BeforeEach and deleteAll() in @AfterEach (before deleting users).
@Component
public class GameTestData {

    @Autowired LanguageRepository languageRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired TranslationRepository translationRepository;
    @Autowired WordRepository wordRepository;
    @Autowired LessonRepository lessonRepository;
    @Autowired MultipleChoiceRepository multipleChoiceRepository;
    @Autowired MatchThePairsRepository matchThePairsRepository;
    @Autowired McQuestionRepository mcQuestionRepository;
    @Autowired MtpQuestionRepository mtpQuestionRepository;
    @Autowired McPickRepository mcPickRepository;
    @Autowired PairMatchRepository pairMatchRepository;
    @Autowired AttemptRepository attemptRepository;

    public Language english;
    public Language french;
    public Category food;

    public Translation bread;
    public Translation apple;
    public Translation cheese;

    public Lesson multiChoiceLesson;
    public Lesson matchThePairsLesson;
    public Lesson typingLesson;

    public MultipleChoice multiChoiceGame;
    public MatchThePairs matchThePairsGame;

    public McQuestion breadQuestion;
    public McQuestion appleQuestion;
    public McQuestion cheeseQuestion;
    public MtpQuestion breadPair;
    public MtpQuestion applePair;

    public void create() {
        english = languageRepository.findByCode("en")
                .orElseGet(() -> languageRepository.save(new Language("en", "English")));
        french = languageRepository.findByCode("fr")
                .orElseGet(() -> languageRepository.save(new Language("fr", "French")));

        food = categoryRepository.save(new Category("food"));
        bread = pair("bread", "pain");
        apple = pair("apple", "pomme");
        cheese = pair("cheese", "fromage");

        multiChoiceLesson = lessonRepository.save(new Lesson(food, GameType.MULTI_CHOICE, 1));
        matchThePairsLesson = lessonRepository.save(new Lesson(food, GameType.MATCH_THE_PAIRS, 1));
        typingLesson = lessonRepository.save(new Lesson(food, GameType.TYPING, 1));

        multiChoiceGame = multipleChoiceRepository.save(new MultipleChoice(multiChoiceLesson, english, french));
        breadQuestion = mcQuestionRepository.save(new McQuestion(multiChoiceGame, bread));
        appleQuestion = mcQuestionRepository.save(new McQuestion(multiChoiceGame, apple));
        cheeseQuestion = mcQuestionRepository.save(new McQuestion(multiChoiceGame, cheese));

        matchThePairsGame = matchThePairsRepository.save(new MatchThePairs(matchThePairsLesson, english, french));
        breadPair = mtpQuestionRepository.save(new MtpQuestion(matchThePairsGame, bread));
        applePair = mtpQuestionRepository.save(new MtpQuestion(matchThePairsGame, apple));
    }

    private Translation pair(String englishText, String frenchText) {
        Translation translation = translationRepository.save(new Translation(food));
        wordRepository.save(new Word(translation, english, englishText));
        wordRepository.save(new Word(translation, french, frenchText));
        return translation;
    }

    public Word frenchWord(Translation translation) {
        return wordRepository.findByTranslationIdAndLanguageId(translation.getId(), french.getId()).orElseThrow();
    }

    public Attempt attempt(User user, Lesson lesson, int xpEarned) {
        return attemptRepository.save(new Attempt(user, lesson, xpEarned));
    }

    public McPick pick(Attempt attempt, McQuestion question, Translation chosen) {
        boolean correct = question.getTranslation().getId().equals(chosen.getId());
        return mcPickRepository.save(new McPick(attempt, question, frenchWord(chosen), correct));
    }

    public PairMatch match(Attempt attempt, MtpQuestion question, Translation chosen) {
        boolean correct = question.getTranslation().getId().equals(chosen.getId());
        return pairMatchRepository.save(new PairMatch(attempt, question, frenchWord(chosen), correct));
    }

    public void deleteAll() {
        mcPickRepository.deleteAll();
        pairMatchRepository.deleteAll();
        attemptRepository.deleteAll();
        mcQuestionRepository.deleteAll();
        mtpQuestionRepository.deleteAll();
        multipleChoiceRepository.deleteAll();
        matchThePairsRepository.deleteAll();
        wordRepository.deleteAll();
        translationRepository.deleteAll();
        lessonRepository.deleteAll();
        categoryRepository.deleteAll();
    }
}
