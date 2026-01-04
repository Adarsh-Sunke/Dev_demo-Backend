package com.quizapp.quizapp.auth.controller;

import com.quizapp.quizapp.auth.dto.Authresponse;
import com.quizapp.quizapp.auth.dto.LoginRequest;
import com.quizapp.quizapp.auth.dto.RegisterRequest;
import com.quizapp.quizapp.auth.service.AuthService;
import com.quizapp.quizapp.auth.service.RefreshTokenService;
import com.quizapp.quizapp.security.jwt.JwtUtil;
import com.quizapp.quizapp.user.entity.RefreshToken;
import com.quizapp.quizapp.user.entity.User;
import com.quizapp.quizapp.user.reposistory.UserReposistory;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshService;
    private final JwtUtil jwtUtil;
    private final UserReposistory userRepo;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest r) {
        authService.register(r);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public Authresponse login(
            @RequestBody LoginRequest r,
            HttpServletResponse response) {
        return authService.login(r, response);
    }

    @PostMapping("/refresh")
    public Authresponse refresh(
            @CookieValue(value = "refreshToken", required = false) String token) {

        if (token == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token missing");
        }

        RefreshToken rt = refreshService.validate(token);
        User user = userRepo.findById(rt.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        return new Authresponse(
                jwtUtil.generateToken(user.getId(), user.getRole().name()),
                user.getRole().name()
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(value = "refreshToken", required = false) String token,
            HttpServletResponse response) {

        if (token != null) {
            refreshService.revoke(token);
        }

        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/auth/refresh")
                .maxAge(0)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok("Logged out successfully");
    }
}
