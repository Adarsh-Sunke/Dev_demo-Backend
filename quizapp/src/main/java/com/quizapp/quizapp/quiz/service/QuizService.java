package com.quizapp.quizapp.quiz.service;

import com.quizapp.quizapp.quiz.dto.AddQuestionRequest;
import com.quizapp.quizapp.quiz.dto.CreateQuizRequest;
import com.quizapp.quizapp.quiz.entity.Question;
import com.quizapp.quizapp.quiz.entity.Quiz;
import com.quizapp.quizapp.quiz.entity.QuizStatus;
import com.quizapp.quizapp.quiz.reposistory.QuestionRepository;
import com.quizapp.quizapp.quiz.reposistory.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class QuizService {

    private final QuizRepository quizRepo;
    private final QuestionRepository questionRepo;

    public Quiz createQuiz(CreateQuizRequest r) {
        return quizRepo.save(
                Quiz.builder()
                        .title(r.title())
                        .description(r.description())
                        .status(QuizStatus.DRAFT)
                        .build()
        );
    }

    public void addQuestion(Long quizId, AddQuestionRequest r) {

        Quiz quiz = quizRepo.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz not found"
                ));

        questionRepo.save(
                Question.builder()
                        .quiz(quiz)
                        .questionText(r.questionText())
                        .optionA(r.optionA())
                        .optionB(r.optionB())
                        .optionC(r.optionC())
                        .optionD(r.optionD())
                        .correctOption(r.correctOption())
                        .build()
        );
    }

    @Transactional(readOnly = true)
    public List<Quiz> getPublishedQuizzes() {
        return quizRepo.findByStatus(QuizStatus.PUBLISHED);
    }

    @Transactional
    public void publishQuiz(Long quizId) {

        Quiz quiz = quizRepo.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz not found"
                ));

        if (quiz.getStatus() == QuizStatus.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quiz already published"
            );
        }

        quiz.publish(); // ✅ correct
    }


}
