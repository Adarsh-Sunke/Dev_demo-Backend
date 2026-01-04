package com.quizapp.quizapp.user.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue
    private Long id;

    private Long userId;

    @Column(unique = true, nullable = false)
    private String token;

    private Instant expiry;

    private boolean revoked;
}
