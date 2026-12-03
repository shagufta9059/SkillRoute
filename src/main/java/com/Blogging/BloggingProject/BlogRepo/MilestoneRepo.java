package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MilestoneRepo
        extends JpaRepository<Milestone, Integer> {

    Optional<Milestone> findByIdAndGoal_User_Username(
            int id, String username);
}