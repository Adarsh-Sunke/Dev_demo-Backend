package com.quizapp.quizapp.quiz.reposistory;

import com.quizapp.quizapp.quiz.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository
        extends JpaRepository<Question, Long> {

    List<Question> findByQuizId(Long quizId);
}
