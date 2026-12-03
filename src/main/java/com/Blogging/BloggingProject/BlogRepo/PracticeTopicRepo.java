package com.Blogging.BloggingProject.BlogRepo;

import com.Blogging.BloggingProject.model.PracticeTopic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PracticeTopicRepo
        extends JpaRepository<PracticeTopic, Integer> {

    List<PracticeTopic> findAllByOrderBySequenceOrderAsc();

    Optional<PracticeTopic> findByName(String name);

    Optional<PracticeTopic>
    findFirstBySequenceOrderGreaterThanOrderBySequenceOrderAsc(
            int sequenceOrder
    );
}