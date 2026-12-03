package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.LearningMistake;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LearningMistakeRepo
        extends JpaRepository<LearningMistake, Integer> {

    List<LearningMistake>
    findByGoal_IdAndGoal_User_UsernameOrderByCreatedAtDesc(
            int goalId, String username);

    Optional<LearningMistake>
    findByIdAndGoal_User_Username(
            int id, String username);

    List<LearningMistake>
    findByGoal_User_UsernameAndMasteredFalseAndNextRevisionDateLessThanEqualOrderByNextRevisionDateAsc(
            String username, LocalDate date);
}