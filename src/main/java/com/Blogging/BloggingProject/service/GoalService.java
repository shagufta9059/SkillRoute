package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.GoalRepo;
import com.Blogging.BloggingProject.BlogRepo.UserRepo;
import com.Blogging.BloggingProject.dto.GoalRequest;
import com.Blogging.BloggingProject.model.Goal;
import com.Blogging.BloggingProject.model.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class GoalService {

    private final GoalRepo goalRepo;
    private final UserRepo userRepo;

    public GoalService(GoalRepo goalRepo, UserRepo userRepo) {
        this.goalRepo = goalRepo;
        this.userRepo = userRepo;
    }

    @Transactional(readOnly = true)
    public List<Goal> getMyGoals(String username) {
        return goalRepo.findByUser_UsernameOrderByCreatedAtDesc(username);
    }

    @Transactional
    public void createGoal(GoalRequest request, String username) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Goal goal = new Goal();

        goal.setTitle(request.getTitle().trim());
        goal.setDescription(request.getDescription());
        goal.setTargetDate(request.getTargetDate());
        goal.setStatus(Goal.Status.NOT_STARTED);
        goal.setUser(user);

        goalRepo.save(goal);
    }

    @Transactional(readOnly = true)
    public Goal getOwnedGoal(int id, String username) {

        return goalRepo.findByIdAndUser_Username(id, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Goal not found"));
    }

    @Transactional
    public void updateGoal(int id, GoalRequest request, String username) {

        Goal goal = getOwnedGoal(id, username);

        goal.setTitle(request.getTitle().trim());
        goal.setDescription(request.getDescription());
        goal.setTargetDate(request.getTargetDate());
        goal.setStatus(request.getStatus());

        goalRepo.save(goal);
    }

    @Transactional
    public void deleteGoal(int id, String username) {

        Goal goal = getOwnedGoal(id, username);

        goalRepo.delete(goal);
    }
}