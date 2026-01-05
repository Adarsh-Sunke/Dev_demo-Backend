package com.quizapp.quizapp.quiz.controller;

import com.quizapp.quizapp.quiz.dto.AddQuestionRequest;
import com.quizapp.quizapp.quiz.dto.CreateQuizRequest;
import com.quizapp.quizapp.quiz.entity.Quiz;
import com.quizapp.quizapp.quiz.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Quiz create(@RequestBody CreateQuizRequest r) {
        return quizService.createQuiz(r);
    }

    @PostMapping("/{id}/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public void addQuestion(
            @PathVariable Long id,
            @RequestBody AddQuestionRequest r
    ) {
        quizService.addQuestion(id, r);
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> publish(@PathVariable Long id) {

        quizService.publishQuiz(id);
        return ResponseEntity.ok("Quiz published successfully");
    }


    // USER + ADMIN
    @GetMapping
    public List<Quiz> published() {
        return quizService.getPublishedQuizzes();
    }
}
