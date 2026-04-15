package com.quizApp.Quiz.App.controller;

import com.quizApp.Quiz.App.dto.SubmitAnswerDTO;
import com.quizApp.Quiz.App.model.QuestionBank;
import com.quizApp.Quiz.App.service.QuestionBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/questionBank")
public class QuestionBankController {
    @Autowired
    private QuestionBankService service;

    @GetMapping
    List<QuestionBank> findAll() {
        return service.findAll();
    }

    @PostMapping
    public List<QuestionBank> saveAll(@RequestBody List<QuestionBank> questions) {
        return service.saveAll(questions);
    }

    @GetMapping("/{userId}")
    public Object getQuestion(@PathVariable Long userId) {
        return service.getQuestion(userId);
    }

    @PutMapping("/submit")
    public boolean checkAns(@RequestBody SubmitAnswerDTO dto) {
        return service.checkAns(dto);
    }
}