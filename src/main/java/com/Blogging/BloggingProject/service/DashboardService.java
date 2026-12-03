package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.PracticeProblemRepo;
import com.Blogging.BloggingProject.BlogRepo.PracticeProgressRepo;
import com.Blogging.BloggingProject.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final GoalService goalService;
    private final LearningMistakeService mistakeService;
    private final PracticeService practiceService;
    private final PracticeProblemRepo problemRepo;
    private final PracticeProgressRepo progressRepo;

    public DashboardService(
            GoalService goalService,
            LearningMistakeService mistakeService,
            PracticeService practiceService,
            PracticeProblemRepo problemRepo,
            PracticeProgressRepo progressRepo) {

        this.goalService = goalService;
        this.mistakeService = mistakeService;
        this.practiceService = practiceService;
        this.problemRepo = problemRepo;
        this.progressRepo = progressRepo;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboard(String username) {

        List<Goal> goals = goalService.getMyGoals(username);

        long activeGoals = goals.stream()
                .filter(goal ->
                        goal.getStatus() != Goal.Status.COMPLETED)
                .count();

        long totalTasks = goals.stream()
                .mapToLong(Goal::getTotalTasks)
                .sum();

        long completedTasks = goals.stream()
                .mapToLong(Goal::getCompletedTasks)
                .sum();

        int dueRevisions = mistakeService
                .getDueRevisions(username).size();

        List<PracticeProgress> progress =
                progressRepo.findByUser_Username(username);

        long solvedProblems = progress.stream()
                .filter(record -> record.getStatus() ==
                        PracticeProgress.Status.SOLVED_INDEPENDENTLY)
                .count();

        long totalProblems = problemRepo.count();

        PracticeProblem nextProblem = null;

        for (PracticeTopic topic : practiceService.getTopics()) {

            nextProblem = practiceService
                    .getNextProblem(topic.getId(), username)
                    .orElse(null);

            if (nextProblem != null) {
                break;
            }
        }

        Map<String, Object> dashboard = new HashMap<>();

        dashboard.put("activeGoals", activeGoals);
        dashboard.put("totalTasks", totalTasks);
        dashboard.put("completedTasks", completedTasks);
        dashboard.put("dueRevisions", dueRevisions);
        dashboard.put("solvedProblems", solvedProblems);
        dashboard.put("totalProblems", totalProblems);

        dashboard.put("nextProblemTitle",
                nextProblem == null ? null : nextProblem.getTitle());

        dashboard.put("nextTopicId",
                nextProblem == null ? null : nextProblem.getTopic().getId());

        return dashboard;
    }
}