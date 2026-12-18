package com.example.legacy_code_dungeon.feature;

import com.example.legacy_code_dungeon.BaseFeatureTest;
import com.example.legacy_code_dungeon.model.Category;
import com.example.legacy_code_dungeon.model.GameType;
import com.example.legacy_code_dungeon.model.Lesson;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Import(GamePageTemplateTest.ExampleGameController.class)
public class GamePageTemplateTest extends BaseFeatureTest{
    @Controller
    static class ExampleGameController{
        @GetMapping("/test/game-with-questions")
        String withQuestions(Model model){
            model.addAttribute("lesson", new Lesson(new Category("Greetings"), GameType.TYPING, 1));
            model.addAttribute("questionNumber", 3);
            model.addAttribute("totalQuestions", 10);
            return "games/template";
        }

        @GetMapping("/test/game-without-questions")
        String withoutQuestions(Model model){
            model.addAttribute("lesson", new Lesson(new Category("Greetings"), GameType.MATCH_THE_PAIRS, 1));
            return "games/template";
        }
    }

    @Test
    void gamePageUsesTheSiteLayout(){
        page.navigate("/test/game-with-questions");
        assertThat(page.locator("nav")).containsText("Leaderboard");
        assertThat(page.locator(".game-area")).containsText("Game goes here");
    }

    @Test
    void lessonCategoryIsTheHeading(){
        page.navigate("/test/game-with-questions");
        assertThat(page.locator("h1")).containsText("Greetings");
    }

    @Test
    void progressIsShownWhenTheGameHasQuestions(){
        page.navigate("/test/game-with-questions");
        assertThat(page.locator(".game-progress")).containsText("Question 3 of 10");
    }

    @Test
    void progressIsHiddenWhenTheGameHasNoQuestions(){
        page.navigate("/test/game-without-questions");
        assertThat(page.locator(".game-progress")).hasCount(0);
    }

    @Test
    void quitLinkGoesBackToLessons(){
        page.navigate("/test/game-with-questions");
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Quit lesson"))).hasAttribute("href", "/lessons");
    }
}
