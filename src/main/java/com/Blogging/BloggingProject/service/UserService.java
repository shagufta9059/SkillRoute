package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.model.User;
import com.Blogging.BloggingProject.BlogRepo.UserRepo;
import com.Blogging.BloggingProject.dto.RegisterRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class UserService {

    private static final Logger log =
            LoggerFactory.getLogger(UserService.class);

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final VerificationEmailService verificationEmailService;

    public UserService(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder,
            VerificationEmailService verificationEmailService) {

        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.verificationEmailService = verificationEmailService;
    }

    public void registerUser(RegisterRequest request) {

        if (userRepo.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username already exists");
        }

        if (userRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email already exists");
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Password is too long");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setEmailVerified(false);

        User savedUser = userRepo.save(user);

        sendVerificationSafely(savedUser);
    }

    public void resendVerificationEmail(String email) {

        userRepo.findByEmail(email)
                .filter(user -> !user.isEmailVerified())
                .ifPresent(this::sendVerificationSafely);
    }

    private void sendVerificationSafely(User user) {

        try {
            verificationEmailService.sendVerificationEmail(user);

        } catch (RuntimeException e) {

            log.warn(
                    "Verification email request unsuccessful for user ID {}",
                    user.getId()
            );
        }
    }
}