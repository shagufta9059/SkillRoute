package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.GoalRequest;
import com.Blogging.BloggingProject.model.Goal;
import com.Blogging.BloggingProject.service.GoalService;
import org.springframework.context.annotation.Profile;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@Profile("!prod")
@RequestMapping("/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public String viewGoals(Model model, Principal principal) {

        model.addAttribute("goals",
                goalService.getMyGoals(principal.getName()));

        return "goals";
    }

    @GetMapping("/new")
    public String newGoal(Model model) {

        model.addAttribute("goalRequest", new GoalRequest());

        return "new_goal";
    }

    @PostMapping("/save")
    public String saveGoal(
            @Valid @ModelAttribute("goalRequest") GoalRequest request,
            BindingResult result,
            Principal principal) {

        if (result.hasErrors()) {
            return "new_goal";
        }

        goalService.createGoal(request, principal.getName());

        return "redirect:/goals";
    }

    @GetMapping("/edit/{id}")
    public String editGoal(@PathVariable int id,
                           Model model,
                           Principal principal) {

        Goal goal = goalService.getOwnedGoal(id, principal.getName());

        GoalRequest request = new GoalRequest();

        request.setTitle(goal.getTitle());
        request.setDescription(goal.getDescription());
        request.setTargetDate(goal.getTargetDate());
        request.setStatus(goal.getStatus());

        model.addAttribute("goalRequest", request);
        model.addAttribute("goalId", id);

        return "edit_goal";
    }

    @PostMapping("/update/{id}")
    public String updateGoal(
            @PathVariable int id,
            @Valid @ModelAttribute("goalRequest") GoalRequest request,
            BindingResult result,
            Model model,
            Principal principal) {

        goalService.getOwnedGoal(id, principal.getName());

        if (result.hasErrors()) {
            model.addAttribute("goalId", id);
            return "edit_goal";
        }

        goalService.updateGoal(id, request, principal.getName());

        return "redirect:/goals";
    }

    @GetMapping("/{id}")
    public String viewGoalDetails(@PathVariable int id,
                                  Model model,
                                  Principal principal) {

        Goal goal = goalService.getOwnedGoal(
                id, principal.getName());

        model.addAttribute("goal", goal);

        return "goal_details";
    }

    @PostMapping("/delete/{id}")
    public String deleteGoal(@PathVariable int id,
                             Principal principal) {

        goalService.deleteGoal(id, principal.getName());

        return "redirect:/goals";
    }
}