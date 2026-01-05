package com.quizapp.quizapp.quiz.dto;

public record AddQuestionRequest(
        String questionText,
        String optionA,
        String optionB,
        String optionC,
        String optionD,
        String correctOption
) {}
