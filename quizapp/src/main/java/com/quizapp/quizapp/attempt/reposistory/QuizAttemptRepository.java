package com.quizapp.quizapp.attempt.reposistory;

import com.quizapp.quizapp.attempt.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QuizAttemptRepository
        extends JpaRepository<QuizAttempt, Long> {

    Optional<QuizAttempt> findByUserIdAndQuizId(
            Long userId, Long quizId
    );
}
