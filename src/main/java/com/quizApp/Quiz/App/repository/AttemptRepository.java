package com.quizApp.Quiz.App.repository;

import com.quizApp.Quiz.App.model.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    List<Attempt> findByUserUserIdOrderById(String userId);
}
