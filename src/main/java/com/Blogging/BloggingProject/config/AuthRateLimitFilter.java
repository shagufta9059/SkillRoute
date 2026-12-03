package com.Blogging.BloggingProject.config;

import com.Blogging.BloggingProject.service.AuthRateLimiter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class AuthRateLimitFilter extends OncePerRequestFilter {

    private final AuthRateLimiter rateLimiter;

    public AuthRateLimitFilter(AuthRateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        if (!"POST".equalsIgnoreCase(request.getMethod())) {

            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getServletPath();

        String action;
        int limit;

        switch (path) {

            case "/register", "/api/auth/register" -> {
                action = "register";
                limit = 5;
            }

            case "/api/auth/resend-verification" -> {
                action = "resend";
                limit = 3;
            }

            case "/api/auth/verify-email" -> {
                action = "verify";
                limit = 10;
            }

            case "/login", "/api/auth/login" -> {
                action = "login";
                limit = 10;
            }

            default -> {
                filterChain.doFilter(request, response);
                return;
            }
        }

        String key = action + ":" + request.getRemoteAddr();

        if (!rateLimiter.allow(key, limit)) {

            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write("""
                    {
                        "message": "Too many requests. Please try again later."
                    }
                    """);

            return;
        }

        filterChain.doFilter(request, response);
    }
}