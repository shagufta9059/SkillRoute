package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.PracticeProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PracticeProgressRepo
        extends JpaRepository<PracticeProgress, Integer> {

    Optional<PracticeProgress>
    findByUser_UsernameAndProblem_Id(
            String username, int problemId
    );

    List<PracticeProgress>
    findByUser_UsernameAndProblem_Topic_Id(
            String username, int topicId
    );

    List<PracticeProgress>
    findByUser_Username(String username);
}