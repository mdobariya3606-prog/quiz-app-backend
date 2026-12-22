package com.quizApp.Quiz.App.controller;

import com.quizApp.Quiz.App.dto.*;
import com.quizApp.Quiz.App.model.QuestionBank;
import com.quizApp.Quiz.App.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@RestController
public class QuizController {

    private final QuizService service;
    private final byte[] adminKey;

    public QuizController(QuizService service, @Value("${quiz.admin-key}") String adminKey) {
        this.service = service;
        this.adminKey = adminKey.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping("/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public List<QuestionBank> addQuestions(
            @RequestHeader(name = "X-Admin-Key", defaultValue = "") String key,
            @RequestBody List<@Valid QuestionBank> questions) {
        if (!MessageDigest.isEqual(adminKey, key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A valid X-Admin-Key header is needed");
        }

        return service.addQuestions(questions);
    }

    @PostMapping("/quiz/start")
    @ResponseStatus(HttpStatus.CREATED)
    public StartedDTO start(@Valid @RequestBody RegistrationDTO request) {
        return service.start(request.userName());
    }

    @PostMapping("/quiz/{userId}/next")
    public GetQuestionDTO next(@PathVariable String userId) {
        return service.nextQuestion(userId);
    }

    @PostMapping("/quiz/answer")
    public AnswerResultDTO answer(@Valid @RequestBody SubmitAnswerDTO request) {
        return service.submit(request);
    }

    @GetMapping("/quiz/{userId}/result")
    public ResultDTO result(@PathVariable String userId) {
        return service.result(userId);
    }
}
