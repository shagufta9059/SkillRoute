package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GoalRepo extends JpaRepository<Goal, Integer> {

    List<Goal> findByUser_UsernameOrderByCreatedAtDesc(String username);

    Optional<Goal> findByIdAndUser_Username(int id, String username);
}