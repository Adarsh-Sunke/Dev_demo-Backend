package com.quizapp.quizapp.auth.dto;

public record Authresponse(
        String token,
        String role
) {
}
