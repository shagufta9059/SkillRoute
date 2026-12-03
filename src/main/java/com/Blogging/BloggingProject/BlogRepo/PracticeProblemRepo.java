package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.PracticeProblem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PracticeProblemRepo
        extends JpaRepository<PracticeProblem, Integer> {

    List<PracticeProblem>
    findByTopic_IdOrderBySequenceOrderAsc(int topicId);

    Optional<PracticeProblem>
    findByProblemNumber(int problemNumber);

    long countByTopic_Id(int topicId);
}