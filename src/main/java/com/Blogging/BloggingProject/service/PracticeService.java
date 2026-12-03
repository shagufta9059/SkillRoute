
package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.*;
import com.Blogging.BloggingProject.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.*;

@Service
public class PracticeService {

    private final PracticeTopicRepo topicRepo;
    private final PracticeProblemRepo problemRepo;
    private final PracticeProgressRepo progressRepo;
    private final UserRepo userRepo;

    public PracticeService(
            PracticeTopicRepo topicRepo,
            PracticeProblemRepo problemRepo,
            PracticeProgressRepo progressRepo,
            UserRepo userRepo) {

        this.topicRepo = topicRepo;
        this.problemRepo = problemRepo;
        this.progressRepo = progressRepo;
        this.userRepo = userRepo;
    }

    @Transactional(readOnly = true)
    public List<PracticeTopic> getTopics() {
        return topicRepo.findAllByOrderBySequenceOrderAsc();
    }

    @Transactional(readOnly = true)
    public PracticeTopic getTopic(int topicId) {

        return topicRepo.findById(topicId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Topic not found"));
    }

    @Transactional(readOnly = true)
    public List<PracticeProblem> getProblems(int topicId) {

        getTopic(topicId);

        return problemRepo
                .findByTopic_IdOrderBySequenceOrderAsc(topicId);
    }

    @Transactional(readOnly = true)
    public Map<Integer, PracticeProgress.Status> getProgress(
            int topicId, String username) {

        Map<Integer, PracticeProgress.Status> progress =
                new HashMap<>();

        List<PracticeProgress> records = progressRepo
                .findByUser_UsernameAndProblem_Topic_Id(
                        username, topicId);

        for (PracticeProgress record : records) {
            progress.put(
                    record.getProblem().getId(),
                    record.getStatus()
            );
        }

        return progress;
    }

    @Transactional
    public int updateProgress(
            int problemId,
            PracticeProgress.Status status,
            String username) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        PracticeProblem problem = problemRepo.findById(problemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Problem not found"));

        PracticeProgress progress = progressRepo
                .findByUser_UsernameAndProblem_Id(
                        username, problemId)
                .orElseGet(PracticeProgress::new);

        progress.setUser(user);
        progress.setProblem(problem);
        progress.setStatus(status);

        progressRepo.save(progress);

        return problem.getTopic().getId();
    }

    @Transactional(readOnly = true)
    public Optional<PracticeProblem> getNextProblem(
            int topicId, String username) {

        List<PracticeProblem> problems = getProblems(topicId);

        Map<Integer, PracticeProgress.Status> progress =
                getProgress(topicId, username);

        return problems.stream()
                .filter(problem -> progress.getOrDefault(
                        problem.getId(),
                        PracticeProgress.Status.NOT_STARTED
                ) == PracticeProgress.Status.NOT_STARTED)
                .findFirst();
    }

    @Transactional(readOnly = true)
    public List<PracticeProblem> getRevisionProblems(
            int topicId, String username) {

        Map<Integer, PracticeProgress.Status> progress =
                getProgress(topicId, username);

        return getProblems(topicId).stream()
                .filter(problem -> {

                    PracticeProgress.Status status =
                            progress.get(problem.getId());

                    return status ==
                            PracticeProgress.Status.SOLVED_WITH_HELP
                            || status ==
                            PracticeProgress.Status.NEEDS_REVISION;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<PracticeTopic> getNextTopic(
            int topicId, String username) {

        PracticeTopic topic = getTopic(topicId);

        if (getProblems(topicId).isEmpty()
                || getNextProblem(topicId, username).isPresent()
                || !getRevisionProblems(topicId, username).isEmpty()) {

            return Optional.empty();
        }

        return topicRepo
                .findFirstBySequenceOrderGreaterThanOrderBySequenceOrderAsc(
                        topic.getSequenceOrder());
    }

    @Transactional(readOnly = true)
    public int getTopicProgress(int topicId, String username) {

        long total = problemRepo.countByTopic_Id(topicId);

        if (total == 0) {
            return 0;
        }

        long completed = getProgress(topicId, username)
                .values()
                .stream()
                .filter(status -> status ==
                        PracticeProgress.Status.SOLVED_INDEPENDENTLY)
                .count();

        return (int) (completed * 100 / total);
    }
}
