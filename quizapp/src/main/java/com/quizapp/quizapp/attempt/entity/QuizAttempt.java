package com.quizapp.quizapp.attempt.entity;

import com.quizapp.quizapp.quiz.entity.Quiz;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "quiz_attempts",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"user_id", "quiz_id"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(nullable = false)
    private boolean submitted;

    private Integer score;

    private Instant startedAt;
    private Instant submittedAt;

    @PrePersist
    void onStart() {
        this.startedAt = Instant.now();
    }

    public void submit(int score) {
        this.score = score;
        this.submitted = true;
        this.submittedAt = Instant.now();
    }
}
