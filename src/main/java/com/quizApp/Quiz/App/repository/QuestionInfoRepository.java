package com.quizApp.Quiz.App.repository;

import com.quizApp.Quiz.App.model.QuestionInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionInfoRepository extends JpaRepository<QuestionInfo, Long> {
}
