package com.Blogging.BloggingProject;

import com.Blogging.BloggingProject.BlogRepo.UserRepo;
import com.Blogging.BloggingProject.model.User;
import com.Blogging.BloggingProject.service.EmailService;
import com.Blogging.BloggingProject.service.EmailVerificationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import javax.sql.DataSource;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EmailVerificationIntegrationTest {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private EmailVerificationService verificationService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @MockitoBean
    private EmailService emailService;

    private User user;

    @BeforeEach
    void setup() throws Exception {

        try (var connection = dataSource.getConnection()) {

            assertEquals(
                    "bloggingproject_test",
                    connection.getCatalog()
            );
        }

        String username = "verify_" +
                UUID.randomUUID().toString().substring(0, 8);

        user = new User();

        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword("unused-test-password");
        user.setEmailVerified(false);

        user = userRepo.saveAndFlush(user);
    }

    @AfterEach
    void cleanup() {

        if (user == null) {
            return;
        }

        jdbcTemplate.update(
                """
                DELETE FROM email_verification_tokens
                WHERE user_id = ?
                """,
                user.getId()
        );

        userRepo.deleteById(user.getId());
    }

    private boolean isVerified() {

        return userRepo.findById(user.getId())
                .orElseThrow()
                .isEmailVerified();
    }

    @Test
    void rejectsInvalidToken() {

        assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.verifyEmail("invalid")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.verifyEmail("A".repeat(43))
        );

        assertFalse(isVerified());
    }

    @Test
    void rejectsExpiredToken() {

        String token = verificationService.createToken(user);

        jdbcTemplate.update(
                """
                UPDATE email_verification_tokens
                SET expires_at = UTC_TIMESTAMP(6) - INTERVAL 1 HOUR
                WHERE user_id = ?
                """,
                user.getId()
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.verifyEmail(token)
        );

        assertEquals(
                "Verification link has expired",
                exception.getMessage()
        );

        assertFalse(isVerified());
    }

    @Test
    void preventsImmediateResend() {

        String token = verificationService.createToken(user);

        assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.createToken(user)
        );

        // Original token must remain valid.
        verificationService.verifyEmail(token);

        assertTrue(isVerified());
    }

    @Test
    void resendInvalidatesPreviousToken() {

        String oldToken = verificationService.createToken(user);

        jdbcTemplate.update(
                """
                UPDATE email_verification_tokens
                SET created_at = UTC_TIMESTAMP(6) - INTERVAL 2 MINUTE
                WHERE user_id = ?
                """,
                user.getId()
        );

        String newToken = verificationService.createToken(user);

        assertNotEquals(oldToken, newToken);

        assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.verifyEmail(oldToken)
        );

        verificationService.verifyEmail(newToken);

        assertTrue(isVerified());
    }

    @Test
    void allowsOnlyOneConcurrentVerification() throws Exception {

        String token = verificationService.createToken(user);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        var executor = Executors.newFixedThreadPool(2);

        try {

            var first = executor.submit(() ->
                    attemptVerification(token, ready, start));

            var second = executor.submit(() ->
                    attemptVerification(token, ready, start));

            assertTrue(ready.await(5, TimeUnit.SECONDS));

            start.countDown();

            boolean firstResult =
                    first.get(15, TimeUnit.SECONDS);

            boolean secondResult =
                    second.get(15, TimeUnit.SECONDS);

            // Exactly one request must succeed.
            assertNotEquals(firstResult, secondResult);

            assertTrue(isVerified());

            Integer remainingTokens = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM email_verification_tokens
                    WHERE user_id = ?
                    """,
                    Integer.class,
                    user.getId()
            );

            assertEquals(0, remainingTokens);

        } finally {

            start.countDown();
            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(20, TimeUnit.SECONDS)
            );
        }
    }

    private boolean attemptVerification(
            String token,
            CountDownLatch ready,
            CountDownLatch start) throws InterruptedException {

        ready.countDown();

        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "Concurrent test did not start");
        }

        try {

            verificationService.verifyEmail(token);

            return true;

        } catch (IllegalArgumentException exception) {

            return false;
        }
    }
}