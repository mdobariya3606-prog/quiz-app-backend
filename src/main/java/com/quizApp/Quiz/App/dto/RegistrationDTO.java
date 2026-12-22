package com.quizApp.Quiz.App.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationDTO(@NotBlank @Size(max = 50) String userName) {
}
