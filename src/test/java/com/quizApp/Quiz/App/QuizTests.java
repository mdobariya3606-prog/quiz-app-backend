package com.quizApp.Quiz.App;

import com.quizApp.Quiz.App.dto.GetQuestionDTO;
import com.quizApp.Quiz.App.dto.SubmitAnswerDTO;
import com.quizApp.Quiz.App.model.QuestionBank;
import com.quizApp.Quiz.App.repository.AttemptRepository;
import com.quizApp.Quiz.App.repository.QuestionBankRepository;
import com.quizApp.Quiz.App.service.QuizService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class QuizTests {

    @Autowired QuizService quiz;
    @Autowired QuestionBankRepository questions;
    @Autowired AttemptRepository attempts;
    @Autowired WebApplicationContext context;
    private String player;

    @BeforeEach
    void setUp() {
        attempts.deleteAll();
        questions.deleteAll();
        quiz.addQuestions(IntStream.rangeClosed(1, 4).mapToObj(this::question).toList());
        player = quiz.start("Asha").userId();
    }

    @Test
    void aRoundHasDifferentQuestionsAndAScore() {
        Set<Long> seen = new HashSet<>();

        for (int i = 1; i <= 3; i++) {
            GetQuestionDTO question = quiz.nextQuestion(player);
            seen.add(question.questionId());
            assertThat(question.number()).isEqualTo(i);
            quiz.submit(new SubmitAnswerDTO(player, question.questionId(), i == 1 ? "a" : "b"));
        }

        assertThat(seen).hasSize(3);
        assertThat(quiz.result(player).score()).isEqualTo(2);
        assertThat(quiz.result(player).finished()).isTrue();
        assertThatThrownBy(() -> quiz.nextQuestion(player)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void anAnswerCountsOnce() {
        long id = quiz.nextQuestion(player).questionId();
        quiz.submit(new SubmitAnswerDTO(player, id, "b"));

        assertThatThrownBy(() -> quiz.submit(new SubmitAnswerDTO(player, id, "b"))).isInstanceOf(ResponseStatusException.class);
        assertThat(quiz.result(player).score()).isEqualTo(1);
    }

    @Test
    void onlyQuestionsThatWereAskedCanBeAnswered() {
        long asked = quiz.nextQuestion(player).questionId();
        long other = questions.findAll().stream().map(QuestionBank::getQuestionId).filter(id -> id != asked).findFirst().orElseThrow();

        assertThatThrownBy(() -> quiz.submit(new SubmitAnswerDTO(player, other, "b"))).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void refreshingDoesNotSkipAQuestion() {
        assertThat(quiz.nextQuestion(player)).isEqualTo(quiz.nextQuestion(player));
    }

    @Test
    void answersStayHiddenAndAddingQuestionsNeedsTheKey() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String body = "[{\"question\":\"2+2?\",\"a\":\"3\",\"b\":\"4\",\"c\":\"5\",\"d\":\"6\",\"answer\":\"b\"}]";

        mvc.perform(post("/questions").contentType("application/json").content(body)).andExpect(status().isForbidden());
        mvc.perform(post("/questions").header("X-Admin-Key", "test-key").contentType("application/json").content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$[0].answer").doesNotExist());
        mvc.perform(post("/questions").header("X-Admin-Key", "test-key").contentType("application/json").content(body.replace("\"b\"}", "\"z\"}")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/quiz/" + player + "/next")).andExpect(status().isOk()).andExpect(jsonPath("$.answer").doesNotExist());
        mvc.perform(post("/quiz/unknown/next")).andExpect(status().isNotFound());
    }

    private QuestionBank question(int number) {
        QuestionBank question = new QuestionBank();
        question.setQuestion("Question " + number);
        question.setA("Wrong");
        question.setB("Right");
        question.setC("Wrong too");
        question.setD("Also wrong");
        question.setAnswer("b");

        return question;
    }
}
