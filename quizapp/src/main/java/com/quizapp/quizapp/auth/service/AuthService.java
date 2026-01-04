package com.quizapp.quizapp.auth.service;

import com.quizapp.quizapp.auth.dto.Authresponse;
import com.quizapp.quizapp.auth.dto.LoginRequest;
import com.quizapp.quizapp.auth.dto.RegisterRequest;
import com.quizapp.quizapp.security.jwt.JwtUtil;
import com.quizapp.quizapp.user.entity.Role;
import com.quizapp.quizapp.user.entity.User;
import com.quizapp.quizapp.user.reposistory.UserReposistory;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserReposistory userRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshService;

    public void register(RegisterRequest r) {
        try {
            userRepo.save(User.builder()
                    .name(r.name())
                    .email(r.email().toLowerCase())
                    .passwordHash(encoder.encode(r.password()))
                    .role(Role.USER)
                    .build());
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Email already registered"
            );
        }
    }

    public Authresponse login(
            LoginRequest r,
            HttpServletResponse response) {

        User user = userRepo.findByEmail(r.email().toLowerCase())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                UNAUTHORIZED,
                                "Invalid credentials"
                        ));

        if (!encoder.matches(r.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(
                    UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        String accessToken =
                jwtUtil.generateToken(user.getId(), user.getRole().name());

        String refreshToken = refreshService.create(user.getId());

        ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(true)        // controlled via HTTPS in prod
                .sameSite("None")
                .path("/auth/refresh")
                .maxAge(Duration.ofDays(30))
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return new Authresponse(accessToken, user.getRole().name());
    }
}
