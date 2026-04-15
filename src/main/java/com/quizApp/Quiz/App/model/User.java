package com.quizApp.Quiz.App.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Entity
@Table(name = "user_info")
public class User {

    @Id
    private Long userId;
    private String userName;
    private int score;
    private int total;
    private HashSet<Long> questionIdSet = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<QuestionInfo> questionsList = new ArrayList<>();

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

//    public HashSet<Long> getQuestionId() {
//        return questionIdSet;
//    }

    public void setQuestionId(HashSet<Long> questionId) {
        this.questionIdSet = questionId;
    }

    public List<QuestionInfo> getQuestionsList() {
        return questionsList;
    }

    public void setQuestionsList(List<QuestionInfo> questionsList) {
        this.questionsList = questionsList;
    }

    public void addQuestion(QuestionInfo questionInfo) {
        this.questionsList.add(questionInfo);
        questionInfo.setUser(this);
    }

    public void increaseScore() {
        this.score++;
    }

    public void addQuestionId(Long questionId) {
        this.questionIdSet.add(questionId);
    }

    public void increaseTotal() {
        this.total++;
    }

    public HashSet<Long> QuestionIdSet() {
        return questionIdSet;
    }
}