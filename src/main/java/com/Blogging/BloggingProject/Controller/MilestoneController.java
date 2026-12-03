package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.MilestoneRequest;
import com.Blogging.BloggingProject.service.MilestoneService;
import org.springframework.context.annotation.Profile;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@Profile("!prod")
@RequestMapping("/milestones")
public class MilestoneController {

    private final MilestoneService milestoneService;

    public MilestoneController(MilestoneService milestoneService) {
        this.milestoneService = milestoneService;
    }

    @PostMapping("/create/{goalId}")
    public String createMilestone(
            @PathVariable int goalId,
            @Valid @ModelAttribute MilestoneRequest request,
            BindingResult result,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Enter valid milestone details");
        } else {
            milestoneService.createMilestone(
                    goalId, request, principal.getName());
        }

        return "redirect:/goals/" + goalId;
    }

    @GetMapping("/{id}/goal")
    public String redirectToGoal(@PathVariable int id,
                                 Principal principal) {

        int goalId = milestoneService
                .getOwnedMilestone(id, principal.getName())
                .getGoal().getId();

        return "redirect:/goals/" + goalId;
    }

    @PostMapping("/delete/{id}")
    public String deleteMilestone(@PathVariable int id,
                                  Principal principal) {

        int goalId = milestoneService.deleteMilestone(
                id, principal.getName());

        return "redirect:/goals/" + goalId;
    }
}