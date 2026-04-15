package com.quizApp.Quiz.App.service;

import com.quizApp.Quiz.App.dto.RegistrationDTO;
import com.quizApp.Quiz.App.model.User;
import com.quizApp.Quiz.App.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class UserService {
    @Autowired
    private UserRepository repository;

    public Object save(RegistrationDTO dto) {
        if (repository.existsByUserName(dto.getUserName())) {
            return repository.findByUserName(dto.getUserName());
        }

        Long userId;

        do {
            userId = ThreadLocalRandom.current().nextLong(100, 1000);
        } while (repository.existsById(userId));

        User user = new User();
        user.setUserId(userId);
        user.setUserName(dto.getUserName());

        repository.save(user);

        return userId;
    }

    public List<User> findAll() {
        return repository.findAll();
    }
}