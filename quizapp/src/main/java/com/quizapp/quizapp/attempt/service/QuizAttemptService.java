package com.quizapp.quizapp.attempt.service;

import com.quizapp.quizapp.attempt.dto.SubmitQuizRequest;
import com.quizapp.quizapp.attempt.entity.QuizAnswer;
import com.quizapp.quizapp.attempt.entity.QuizAttempt;
import com.quizapp.quizapp.attempt.reposistory.QuizAnswerRepository;
import com.quizapp.quizapp.attempt.reposistory.QuizAttemptRepository;
import com.quizapp.quizapp.quiz.entity.Question;
import com.quizapp.quizapp.quiz.entity.Quiz;
import com.quizapp.quizapp.quiz.reposistory.QuestionRepository;
import com.quizapp.quizapp.quiz.reposistory.QuizRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class QuizAttemptService {

    private final QuizAttemptRepository attemptRepo;
    private final QuizAnswerRepository answerRepo;
    private final QuizRepository quizRepo;
    private final QuestionRepository questionRepo;

    public void startAttempt(Long quizId, Long userId) {

        attemptRepo.findByUserIdAndQuizId(userId, quizId)
                .ifPresent(a -> {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Quiz already attempted"
                    );
                });

        Quiz quiz = quizRepo.findById(quizId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Quiz not found"
                        ));

        attemptRepo.save(
                QuizAttempt.builder()
                        .userId(userId)
                        .quiz(quiz)
                        .submitted(false)
                        .build()
        );
    }

    public int submitQuiz(
            Long quizId,
            Long userId,
            SubmitQuizRequest r) {

        QuizAttempt attempt =
                attemptRepo.findByUserIdAndQuizId(userId, quizId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Attempt not found"
                                ));

        if (attempt.isSubmitted()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quiz already submitted"
            );
        }

        int score = 0;

        for (var entry : r.answers().entrySet()) {

            Long questionId = entry.getKey();
            String selected = entry.getValue();

            Question q = questionRepo.findById(questionId)
                    .orElseThrow();

            if (q.getCorrectOption().equalsIgnoreCase(selected)) {
                score++;
            }

            answerRepo.save(
                    QuizAnswer.builder()
                            .attempt(attempt)
                            .question(q)
                            .selectedOption(selected)
                            .build()
            );
        }

        attempt.submit(score);
        return score;
    }
}
