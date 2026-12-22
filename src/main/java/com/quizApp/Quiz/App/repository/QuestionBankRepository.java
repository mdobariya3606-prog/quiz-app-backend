package com.quizApp.Quiz.App.repository;

import com.quizApp.Quiz.App.model.QuestionBank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuestionBankRepository extends JpaRepository<QuestionBank, Long> {

    @Query("select q.questionId from QuestionBank q where q.questionId not in "
            + "(select a.question.questionId from Attempt a where a.user.userId = ?1)")
    List<Long> findUnseenIds(String userId);
}
