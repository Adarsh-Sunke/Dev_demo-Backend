package com.quizapp.quizapp.auth.service;

import com.quizapp.quizapp.user.entity.RefreshToken;
import com.quizapp.quizapp.user.reposistory.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository repository;

    @Transactional
    public void revoke(String token) {
        repository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            repository.save(rt);
        });
    }

    @Transactional
    public String create(Long userId) {
        repository.deleteByUserId(userId);

        String token = UUID.randomUUID().toString();

        repository.save(
                RefreshToken.builder()
                        .userId(userId)
                        .token(token)
                        .expiry(Instant.now().plus(30, ChronoUnit.DAYS))
                        .revoked(false)
                        .build()
        );

        return token;
    }

    @Transactional(readOnly = true)
    public RefreshToken validate(String token) {
        RefreshToken rt = repository.findByToken(token)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED)
                );

        if (rt.isRevoked() || rt.getExpiry().isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return rt;
    }
}
