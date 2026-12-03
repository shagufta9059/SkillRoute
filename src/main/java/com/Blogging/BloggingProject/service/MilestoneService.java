package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.MilestoneRepo;
import com.Blogging.BloggingProject.dto.MilestoneRequest;
import com.Blogging.BloggingProject.model.Goal;
import com.Blogging.BloggingProject.model.Milestone;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MilestoneService {

    private final MilestoneRepo milestoneRepo;
    private final GoalService goalService;

    public MilestoneService(MilestoneRepo milestoneRepo,
                            GoalService goalService) {
        this.milestoneRepo = milestoneRepo;
        this.goalService = goalService;
    }

    @Transactional
    public void createMilestone(int goalId,
                                MilestoneRequest request,
                                String username) {

        Goal goal = goalService.getOwnedGoal(goalId, username);

        Milestone milestone = new Milestone();

        milestone.setTitle(request.getTitle().trim());
        milestone.setDescription(request.getDescription());
        milestone.setGoal(goal);

        milestoneRepo.save(milestone);
    }

    @Transactional(readOnly = true)
    public Milestone getOwnedMilestone(int id, String username) {

        return milestoneRepo
                .findByIdAndGoal_User_Username(id, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Milestone not found"));
    }

    @Transactional
    public int deleteMilestone(int id, String username) {

        Milestone milestone = getOwnedMilestone(id, username);

        int goalId = milestone.getGoal().getId();

        milestoneRepo.delete(milestone);

        return goalId;
    }
}