package com.quizapp.quizapp.auth.service;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import io.github.bucket4j.Bucket4j;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String ip = extractClientIp(request);
        String path = request.getRequestURI();

        Bucket bucket = resolveBucket(ip, path);

        if (!bucket.tryConsume(1)) {
            response.setStatus(429);
            response.getWriter().write("Too many requests");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private Bucket resolveBucket(String ip, String path) {

        String key = ip + ":" + path;

        return cache.computeIfAbsent(key, k -> {

            // Login → 5 requests / minute
            if (path.contains("/auth/login")) {
                return newBucket(5);
            }

            // Register → 3 requests / minute
            if (path.contains("/auth/register")) {
                return newBucket(3);
            }

            // Refresh → 10 requests / minute
            if (path.contains("/auth/refresh")) {
                return newBucket(10);
            }

            // Default → 100 requests / minute
            return newBucket(100);
        });
    }

    private Bucket newBucket(int limit) {

        Refill refill = Refill.greedy(limit, Duration.ofMinutes(1));
        Bandwidth bandwidth = Bandwidth.classic(limit, refill);

        return Bucket4j.builder()
                .addLimit(bandwidth)
                .build();
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return forwarded != null ? forwarded.split(",")[0] : request.getRemoteAddr();
    }
}
