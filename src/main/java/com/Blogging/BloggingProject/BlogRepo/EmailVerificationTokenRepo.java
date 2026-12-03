package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmailVerificationTokenRepo
        extends JpaRepository<EmailVerificationToken, Long> {

    @Query("""
            SELECT t.user.id
            FROM EmailVerificationToken t
            WHERE t.tokenHash = :tokenHash
            """)
    Optional<Integer> findUserIdByTokenHash(
            @Param("tokenHash") String tokenHash);

    @Query(value = """
            SELECT *
            FROM email_verification_tokens
            WHERE token_hash = :tokenHash
            FOR UPDATE
            """, nativeQuery = true)
    Optional<EmailVerificationToken> findByTokenHash(
            @Param("tokenHash") String tokenHash);

    @Query(value = """
            SELECT *
            FROM email_verification_tokens
            WHERE user_id = :userId
            FOR UPDATE
            """, nativeQuery = true)
    Optional<EmailVerificationToken> findByUser_Id(
            @Param("userId") int userId);
}