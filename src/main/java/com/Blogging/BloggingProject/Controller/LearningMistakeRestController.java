package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.LearningMistakeRequest;
import com.Blogging.BloggingProject.model.LearningMistake;
import com.Blogging.BloggingProject.service.LearningMistakeService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mistakes")
public class LearningMistakeRestController {

    private final LearningMistakeService mistakeService;

    public LearningMistakeRestController(
            LearningMistakeService mistakeService) {
        this.mistakeService = mistakeService;
    }

    @GetMapping("/goal/{goalId}")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMistakes(
            @PathVariable int goalId,
            Principal principal) {

        return mistakeService
                .getGoalMistakes(goalId, principal.getName())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/revisions")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDueRevisions(
            Principal principal) {

        return mistakeService
                .getDueRevisions(principal.getName())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping("/goal/{goalId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void createMistake(
            @PathVariable int goalId,
            @Valid @RequestBody LearningMistakeRequest request,
            Principal principal) {

        mistakeService.createMistake(
                goalId, request, principal.getName()
        );
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMistake(
            @PathVariable int id,
            @Valid @RequestBody LearningMistakeRequest request,
            Principal principal) {

        mistakeService.updateMistake(
                id, request, principal.getName()
        );
    }

    @PutMapping("/{id}/review")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reviewMistake(
            @PathVariable int id,
            @Valid @RequestBody ReviewRequest request,
            Principal principal) {

        mistakeService.reviewMistake(
                id, request.understood(), principal.getName()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMistake(
            @PathVariable int id,
            Principal principal) {

        mistakeService.deleteMistake(
                id, principal.getName()
        );
    }

    private Map<String, Object> toResponse(
            LearningMistake mistake) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("id", mistake.getId());
        response.put("goalId", mistake.getGoal().getId());
        response.put("goalTitle", mistake.getGoal().getTitle());
        response.put("concept", mistake.getConcept());
        response.put("mistake", mistake.getMistake());
        response.put("correction", mistake.getCorrection());
        response.put("revisionCount", mistake.getRevisionCount());
        response.put("mastered", mistake.isMastered());
        response.put("nextRevisionDate", mistake.getNextRevisionDate());
        response.put("lastReviewedDate", mistake.getLastReviewedDate());

        return response;
    }

    public record ReviewRequest(
            @NotNull Boolean understood) {
    }
}