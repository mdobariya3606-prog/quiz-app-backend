package com.quizApp.Quiz.App.dto;

import java.util.List;

public record ResultDTO(String userName, long score, int total, boolean finished, List<Line> answers) {
    public record Line(String question, String yourAnswer, String correctAnswer, boolean correct) {
    }
}
