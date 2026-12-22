package com.quizApp.Quiz.App.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SubmitAnswerDTO(@NotBlank String userId, @NotNull Long questionId,
                              @NotNull @Pattern(regexp = "[abcd]", message = "must be a, b, c or d") String userAnswer) {
}
