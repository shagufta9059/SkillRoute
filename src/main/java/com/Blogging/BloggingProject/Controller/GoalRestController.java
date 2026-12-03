package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.GoalRequest;
import com.Blogging.BloggingProject.model.Goal;
import com.Blogging.BloggingProject.service.GoalService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
public class GoalRestController {

    private final GoalService goalService;

    public GoalRestController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getGoals(
            Principal principal) {

        return goalService.getMyGoals(principal.getName())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public Map<String, Object> getGoal(
            @PathVariable int id,
            Principal principal) {

        return toResponse(
                goalService.getOwnedGoal(
                        id, principal.getName()
                )
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createGoal(
            @Valid @RequestBody GoalRequest request,
            Principal principal) {

        goalService.createGoal(
                request, principal.getName()
        );
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateGoal(
            @PathVariable int id,
            @Valid @RequestBody GoalRequest request,
            Principal principal) {

        goalService.updateGoal(
                id, request, principal.getName()
        );
    }

    @GetMapping("/{id}/roadmap")
    @Transactional(readOnly = true)
    public Map<String, Object> getRoadmap(
            @PathVariable int id,
            Principal principal) {

        Goal goal = goalService.getOwnedGoal(
                id, principal.getName()
        );

        Map<String, Object> response = toResponse(goal);

        response.put("milestones",
                goal.getMilestones().stream().map(milestone -> {

                    Map<String, Object> m = new LinkedHashMap<>();

                    m.put("id", milestone.getId());
                    m.put("title", milestone.getTitle());
                    m.put("description", milestone.getDescription());
                    m.put("progress", milestone.getProgress());

                    m.put("tasks",
                            milestone.getTasks().stream().map(task -> {

                                Map<String, Object> t =
                                        new LinkedHashMap<>();

                                t.put("id", task.getId());
                                t.put("title", task.getTitle());
                                t.put("description", task.getDescription());
                                t.put("completed", task.isCompleted());
                                t.put("evidence", task.getEvidence());
                                t.put("completedAt", task.getCompletedAt());

                                return t;

                            }).toList());

                    return m;

                }).toList());

        return response;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGoal(
            @PathVariable int id,
            Principal principal) {

        goalService.deleteGoal(
                id, principal.getName()
        );
    }

    private Map<String, Object> toResponse(Goal goal) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("id", goal.getId());
        response.put("title", goal.getTitle());
        response.put("description", goal.getDescription());
        response.put("targetDate", goal.getTargetDate());
        response.put("status", goal.getStatus());
        response.put("totalTasks", goal.getTotalTasks());
        response.put("completedTasks", goal.getCompletedTasks());
        response.put("progress", goal.getProgress());

        return response;
    }
}