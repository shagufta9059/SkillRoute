package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.LearningMistakeRequest;
import com.Blogging.BloggingProject.service.LearningMistakeService;
import com.Blogging.BloggingProject.service.GoalService;
import org.springframework.context.annotation.Profile;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@Profile("!prod")
@RequestMapping("/mistakes")
public class LearningMistakeController {

    private final LearningMistakeService mistakeService;
    private final GoalService goalService;

    public LearningMistakeController(
            LearningMistakeService mistakeService,
            GoalService goalService) {

        this.mistakeService = mistakeService;
        this.goalService = goalService;
    }

    @GetMapping("/goal/{goalId}")
    public String viewMistakes(
            @PathVariable int goalId,
            Model model,
            Principal principal) {

        String username = principal.getName();

        model.addAttribute("goal",
                goalService.getOwnedGoal(goalId, username));

        model.addAttribute("mistakes",
                mistakeService.getGoalMistakes(goalId, username));

        model.addAttribute("today", LocalDate.now());

        return "mistakes";
    }

    @PostMapping("/create/{goalId}")
    public String createMistake(
            @PathVariable int goalId,
            @Valid @ModelAttribute LearningMistakeRequest request,
            BindingResult result,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        goalService.getOwnedGoal(goalId, principal.getName());

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Enter valid mistake details");

        } else {

            mistakeService.createMistake(
                    goalId, request, principal.getName());
        }

        return "redirect:/mistakes/goal/" + goalId;
    }

    @GetMapping("/revisions")
    public String viewRevisions(
            Model model, Principal principal) {

        model.addAttribute("revisions",
                mistakeService.getDueRevisions(principal.getName()));

        return "revisions";
    }

    @PostMapping("/review/{id}")
    public String reviewMistake(
            @PathVariable int id,
            @RequestParam boolean understood,
            Principal principal) {

        int goalId = mistakeService.reviewMistake(
                id, understood, principal.getName());

        return "redirect:/mistakes/goal/" + goalId;
    }

    @PostMapping("/update/{id}")
    public String updateMistake(
            @PathVariable int id,
            @Valid @ModelAttribute LearningMistakeRequest request,
            BindingResult result,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        String username = principal.getName();

        int goalId = mistakeService
                .getOwnedMistake(id, username)
                .getGoal().getId();

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Enter valid mistake details");

        } else {

            mistakeService.updateMistake(id, request, username);
        }

        return "redirect:/mistakes/goal/" + goalId;
    }

    @PostMapping("/delete/{id}")
    public String deleteMistake(
            @PathVariable int id,
            Principal principal) {

        int goalId = mistakeService.deleteMistake(
                id, principal.getName());

        return "redirect:/mistakes/goal/" + goalId;
    }
}