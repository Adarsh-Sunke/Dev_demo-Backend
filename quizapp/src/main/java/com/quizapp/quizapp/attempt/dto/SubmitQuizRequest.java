package com.quizapp.quizapp.attempt.dto;

import java.util.Map;

public record SubmitQuizRequest(
        Map<Long, String> answers // questionId -> option
) {}
