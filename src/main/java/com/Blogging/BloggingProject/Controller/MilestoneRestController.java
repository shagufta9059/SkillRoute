package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.MilestoneRequest;
import com.Blogging.BloggingProject.service.MilestoneService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/milestones")
public class MilestoneRestController {

    private final MilestoneService milestoneService;

    public MilestoneRestController(
            MilestoneService milestoneService) {
        this.milestoneService = milestoneService;
    }

    @PostMapping("/goal/{goalId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void createMilestone(
            @PathVariable int goalId,
            @Valid @RequestBody MilestoneRequest request,
            Principal principal) {

        milestoneService.createMilestone(
                goalId, request, principal.getName()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMilestone(
            @PathVariable int id,
            Principal principal) {

        milestoneService.deleteMilestone(
                id, principal.getName()
        );
    }
}