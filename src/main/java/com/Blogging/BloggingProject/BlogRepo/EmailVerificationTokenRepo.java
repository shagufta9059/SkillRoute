package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.EmailVerificationToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailVerificationToken> findByTokenHash(
            String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailVerificationToken> findByUser_Id(int userId);
}