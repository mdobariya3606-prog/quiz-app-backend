package com.quizApp.Quiz.App.controller;

import com.quizApp.Quiz.App.dto.RegistrationDTO;
import com.quizApp.Quiz.App.model.User;
import com.quizApp.Quiz.App.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService service;

    @GetMapping
    public List<User> findAll() {
        return service.findAll();
    }

    @PostMapping("/start")
    public Object save(@RequestBody RegistrationDTO dto) {
        return service.save(dto);
    }
}
