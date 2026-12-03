package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Integer> {

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    @Query(value = """
            SELECT *
            FROM users
            WHERE id = :id
            FOR UPDATE
            """, nativeQuery = true)
    Optional<User> findByIdForUpdate(@Param("id") int id);
}