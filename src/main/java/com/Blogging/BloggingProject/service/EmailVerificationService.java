package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.EmailVerificationTokenRepo;
import com.Blogging.BloggingProject.BlogRepo.UserRepo;
import com.Blogging.BloggingProject.model.EmailVerificationToken;
import com.Blogging.BloggingProject.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class EmailVerificationService {

    private final EmailVerificationTokenRepo tokenRepo;
    private final VerificationTokenGenerator tokenGenerator;
    private final UserRepo userRepo;

    @Value("${app.verification.expiry-hours}")
    private long expiryHours;

    @Value("${app.verification.resend-cooldown-seconds}")
    private long resendCooldownSeconds;

    public EmailVerificationService(
            EmailVerificationTokenRepo tokenRepo,
            VerificationTokenGenerator tokenGenerator,
            UserRepo userRepo) {

        this.tokenRepo = tokenRepo;
        this.tokenGenerator = tokenGenerator;
        this.userRepo = userRepo;
    }

    @Transactional
    public String createToken(User user) {

        User lockedUser = userRepo
                .findByIdForUpdate(user.getId())
                .orElseThrow();

        if (lockedUser.isEmailVerified()) {
            throw new IllegalArgumentException(
                    "Email is already verified");
        }

        Instant now = Instant.now();

        EmailVerificationToken token = tokenRepo
                .findByUser_Id(lockedUser.getId())
                .orElseGet(EmailVerificationToken::new);

        if (token.getCreatedAt() != null &&
                now.isBefore(token.getCreatedAt()
                        .plusSeconds(resendCooldownSeconds))) {

            throw new IllegalArgumentException(
                    "Please wait before requesting another email");
        }

        String rawToken = tokenGenerator.generate();

        token.setUser(lockedUser);
        token.setTokenHash(tokenGenerator.hash(rawToken));
        token.setCreatedAt(now);
        token.setExpiresAt(
                now.plus(expiryHours, ChronoUnit.HOURS));

        tokenRepo.save(token);

        return rawToken;
    }

    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null ||
                !rawToken.matches("[A-Za-z0-9_-]{43}")) {

            throw new IllegalArgumentException(
                    "Invalid verification token");
        }

        String tokenHash = tokenGenerator.hash(rawToken);

        int userId = tokenRepo
                .findUserIdByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid or already used verification token"));

        User lockedUser = userRepo
                .findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid verification token"));

        EmailVerificationToken token = tokenRepo
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid or already used verification token"));

        if (token.getUser().getId() != userId ||
                lockedUser.isEmailVerified()) {

            throw new IllegalArgumentException(
                    "Invalid or already used verification token");
        }

        if (!Instant.now().isBefore(token.getExpiresAt())) {

            throw new IllegalArgumentException(
                    "Verification link has expired");
        }

        lockedUser.setEmailVerified(true);

        tokenRepo.delete(token);
    }
}