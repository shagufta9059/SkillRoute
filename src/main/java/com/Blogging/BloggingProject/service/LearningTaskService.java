package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.LearningTaskRepo;
import com.Blogging.BloggingProject.dto.LearningTaskRequest;
import com.Blogging.BloggingProject.model.LearningTask;
import com.Blogging.BloggingProject.model.Milestone;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class LearningTaskService {

    private final LearningTaskRepo taskRepo;
    private final MilestoneService milestoneService;

    public LearningTaskService(LearningTaskRepo taskRepo,
                               MilestoneService milestoneService) {
        this.taskRepo = taskRepo;
        this.milestoneService = milestoneService;
    }

    @Transactional
    public int createTask(int milestoneId,
                          LearningTaskRequest request,
                          String username) {

        Milestone milestone = milestoneService
                .getOwnedMilestone(milestoneId, username);

        LearningTask task = new LearningTask();

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setMilestone(milestone);

        taskRepo.save(task);

        return milestone.getGoal().getId();
    }

    @Transactional(readOnly = true)
    public LearningTask getOwnedTask(int id, String username) {

        return taskRepo
                .findByIdAndMilestone_Goal_User_Username(id, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found"));
    }

    @Transactional
    public int completeTask(int id,
                            String evidence,
                            String username) {

        LearningTask task = getOwnedTask(id, username);

        if (evidence == null || evidence.isBlank()
                || evidence.length() > 3000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide learning evidence of up to 3000 characters");
        }

        task.setEvidence(evidence.trim());
        task.setCompleted(true);

        if (task.getCompletedAt() == null) {
            task.setCompletedAt(LocalDateTime.now());
        }

        return task.getMilestone().getGoal().getId();
    }

    @Transactional
    public int reopenTask(int id, String username) {

        LearningTask task = getOwnedTask(id, username);

        task.setCompleted(false);
        task.setCompletedAt(null);

        return task.getMilestone().getGoal().getId();
    }

    @Transactional
    public int deleteTask(int id, String username) {

        LearningTask task = getOwnedTask(id, username);

        int goalId = task.getMilestone().getGoal().getId();

        taskRepo.delete(task);

        return goalId;
    }
}