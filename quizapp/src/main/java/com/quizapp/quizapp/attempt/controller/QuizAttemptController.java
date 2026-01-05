package com.quizapp.quizapp.attempt.controller;

import com.quizapp.quizapp.attempt.dto.SubmitQuizRequest;
import com.quizapp.quizapp.attempt.service.QuizAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/attempts")
@RequiredArgsConstructor
public class QuizAttemptController {

    private final QuizAttemptService attemptService;

    @PostMapping("/{quizId}/start")
    public void start(@PathVariable Long quizId,
                      Authentication auth) {

        Long userId = (Long) auth.getPrincipal();
        attemptService.startAttempt(quizId, userId);
    }

    @PostMapping("/{quizId}/submit")
    public ResponseEntity<?> submit(
            @PathVariable Long quizId,
            @RequestBody SubmitQuizRequest r,
            Authentication auth) {

        Long userId = (Long) auth.getPrincipal();

        int score =
                attemptService.submitQuiz(quizId, userId, r);

        return ResponseEntity.ok(
                Map.of("score", score)
        );
    }
}
