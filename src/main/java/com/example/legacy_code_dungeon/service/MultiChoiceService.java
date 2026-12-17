package com.example.legacy_code_dungeon.service;

import com.example.legacy_code_dungeon.dto.McQuestionView;
import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.McQuestion;
import com.example.legacy_code_dungeon.model.translation;
import com.example.legacy_code_dungeon.model.MultipleChoice;
import com.example.legacy_code_dungeon.model.Word;
import com.example.legacy_code_dungeon.repository.McQuestionRepository;
import com.example.legacy_code_dungeon.repository.translationRepository;
import com.example.legacy_code_dungeon.repository.MultipleChoiceRepository;
import com.example.legacy_code_dungeon.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class MultiChoiceService {

    @Autowired
    MultipleChoiceRepository multipleChoiceRepository;
    @Autowired
    McQuestionRepository mcQuestionRepository;
    @Autowired
    translationRepository translationRepository;
    @Autowired
    WordRepository wordRepository;

    public MultipleChoice findGameByLessonId(Long lessonId) {
        Optional<MultipleChoice> game = multipleChoiceRepository.findByLessonId(lessonId);
        if (game.isEmpty()) {
            return null;
        }
        return game.get();
    }

    public List<McQuestionView> loadQuestions(MultipleChoice game) {
        //grabs a list of questions byt the game id
        List<McQuestion> questions = mcQuestionRepository.findByGameId(game.getId());

        Category category = game.getLesson().getCategory();

        // this returns a list of all the translations "bread - pain" pairs that match the category
        List<translation> alltranslations = translationRepository.findByCategory(category);

        // get the questions template and get language to
        List<String> templates = shuffledPromptTemplates();
        String targetLanguage = game.getToLanguage().getName();

        // collects the To and From languages from the game to determine, for example english to french
        Long fromLangId = game.getFromLanguage().getId();
        Long toLangId = game.getToLanguage().getId();

        //create the 'view' which holds the data transfer objects to return in a list
        List<McQuestionView> views = new ArrayList<>();

        //loop where we assign the correctTranslationId - the id of answer that we select as correct
        // we then grab the words in the From and To LangUAges.
        for (McQuestion q : questions) {
            Long correcttranslationId = q.gettranslation().getId();

            Optional<Word> promptWord = wordRepository.findBytranslationIdAndLanguageId(correcttranslationId, fromLangId);
            Optional<Word> correctWord = wordRepository.findBytranslationIdAndLanguageId(correcttranslationId, toLangId);
            if (promptWord.isEmpty() || correctWord.isEmpty()) {
                continue;
            }
            // options holds the Answer and teh 3 red herrings
            List<Word> options = new ArrayList<>();
            options.add(correctWord.get());

            //establish redHerrings
            List<translation> othertranslations = new ArrayList<>();
            // loop through the other Pairs that are incorrect and share the same translation established in alltranslations
            for (translation m : alltranslations) {
                if (!m.getId().equals(correcttranslationId)) {
                    othertranslations.add(m);
                }
            }
            Collections.shuffle(othertranslations);

            //loop through the list of othertranslations we created first a check to see it equals 4 with the answer we added
            // to the list already and if not we check its the right exit language then adds the word to the options List
            for (translation wrong : othertranslations) {
                if (options.size() == 4) {
                    break;
                }
                Optional<Word> wrongWord = wordRepository.findBytranslationIdAndLanguageId(wrong.getId(), toLangId);
                if (!wrongWord.isEmpty()) {
                    options.add(wrongWord.get());
                }
            }

            Collections.shuffle(options);

            String questionText = templates.get(views.size() % templates.size()).formatted(promptWord.get().getText(), targetLanguage);
            // add the to the view DataTransferObject that holds QuestionId, the prompt to slot into a question
            // the list 'options' which hold the 4 option Word Objects.
            views.add(new McQuestionView(q.getId(), promptWord.get().getText(), options, questionText));
        }
        //retrun the list of DTOs
        return views;
    }

    private List<String> shuffledPromptTemplates() {
        List<String> templates = new ArrayList<>(List.of(
                "How do you say ‘%s’ in %s?",
                "Translate ‘%s’ into %s.",
                "What is the translation of ‘%s’ in %s?",
                "Which word means ‘%s’ in %s?"
        ));
        Collections.shuffle(templates);
        return templates;
    }

}