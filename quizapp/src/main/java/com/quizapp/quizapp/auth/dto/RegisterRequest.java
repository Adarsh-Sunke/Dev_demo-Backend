package com.quizapp.quizapp.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Name is required")
        String name,

        @Email(message = "Invalid Email")
        @NotBlank(message = "Email is required")
        String email,

        @Size(min =8 , message = "Password must be atleast 8 characters")
        String password
                              )
{ }
