package com.quizapp.quizapp.auth.dto;

public record AuthMeResponse(Long id ,
                             String name,
                             String email,
                             String role)
{
}
