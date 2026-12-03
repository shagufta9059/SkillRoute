package com.Blogging.BloggingProject.config;

import com.Blogging.BloggingProject.service.AuthRateLimiter;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CsrfFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurity(
            HttpSecurity http,
            AuthRateLimiter rateLimiter) {

        http.securityMatcher("/api/**");

        http.addFilterAfter(
                new AuthRateLimitFilter(rateLimiter),
                CsrfFilter.class
        );

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/api/auth/csrf",
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/auth/verify-email",
                        "/api/auth/resend-verification"
                ).permitAll()
                .anyRequest().authenticated()
        );

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/api/auth/login")
                .successHandler((request, response, authentication) ->
                        response.setStatus(200))
                .failureHandler((request, response, exception) ->
                        response.setStatus(401))
        );

        http.logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((request, response, authentication) ->
                        response.setStatus(204))
        );

        http.exceptionHandling(exception -> exception
                .authenticationEntryPoint(
                        new HttpStatusEntryPoint(
                                HttpStatus.UNAUTHORIZED))
        );

        http.requestCache(cache -> cache.disable());

        return http.build();
    }

    @Bean
    @Order(2)
    @Profile("!prod")
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthRateLimiter rateLimiter) {

        http.addFilterAfter(
                new AuthRateLimitFilter(rateLimiter),
                CsrfFilter.class
        );

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/register", "/login")
                .permitAll()
                .anyRequest().authenticated()
        );

        http.formLogin(form -> form
                .defaultSuccessUrl("/dashboard", true)
                .permitAll()
        );

        return http.build();
    }

    @Bean
    @Order(2)
    @Profile("prod")
    public SecurityFilterChain productionSecurity(
            HttpSecurity http) {

        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR)
                .permitAll()
                .requestMatchers(
                        HttpMethod.GET,
                        "/",
                        "/index.html",
                        "/assets/**",
                        "/login",
                        "/register",
                        "/verify-email",
                        "/resend-verification",
                        "/dashboard",
                        "/goals",
                        "/goals/*",
                        "/goals/*/mistakes",
                        "/practice",
                        "/practice/topics/*",
                        "/revisions",
                        "/journal"
                ).permitAll()
                .anyRequest().denyAll()
        );

        http.requestCache(cache -> cache.disable());

        return http.build();
    }
}