package com.quizApp.Quiz.App.dto;

public record GetQuestionDTO(Long questionId, int number, int total, String question, String a, String b, String c, String d) {
}
