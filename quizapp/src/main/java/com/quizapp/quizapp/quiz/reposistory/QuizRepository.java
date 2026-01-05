package com.quizapp.quizapp.quiz.reposistory;

import com.quizapp.quizapp.quiz.entity.Quiz;
import com.quizapp.quizapp.quiz.entity.QuizStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByStatus(QuizStatus status);
}
