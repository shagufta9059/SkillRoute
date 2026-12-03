package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.LearningTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LearningTaskRepo
        extends JpaRepository<LearningTask, Integer> {

    Optional<LearningTask>
    findByIdAndMilestone_Goal_User_Username(
            int id, String username);
}