package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.LearningTaskRequest;
import com.Blogging.BloggingProject.service.LearningTaskService;
import org.springframework.context.annotation.Profile;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@Profile("!prod")
@RequestMapping("/tasks")
public class LearningTaskController {

    private final LearningTaskService taskService;

    public LearningTaskController(LearningTaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/create/{milestoneId}")
    public String createTask(
            @PathVariable int milestoneId,
            @Valid @ModelAttribute LearningTaskRequest request,
            BindingResult result,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        String username = principal.getName();

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Enter valid task details");

            return "redirect:/milestones/" + milestoneId + "/goal";
        }

        int goalId = taskService.createTask(
                milestoneId, request, username);

        return "redirect:/goals/" + goalId;
    }

    @PostMapping("/complete/{id}")
    public String completeTask(@PathVariable int id,
                               @RequestParam String evidence,
                               Principal principal) {

        int goalId = taskService.completeTask(
                id, evidence, principal.getName());

        return "redirect:/goals/" + goalId;
    }

    @PostMapping("/reopen/{id}")
    public String reopenTask(@PathVariable int id,
                             Principal principal) {

        int goalId = taskService.reopenTask(
                id, principal.getName());

        return "redirect:/goals/" + goalId;
    }

    @PostMapping("/delete/{id}")
    public String deleteTask(@PathVariable int id,
                             Principal principal) {

        int goalId = taskService.deleteTask(
                id, principal.getName());

        return "redirect:/goals/" + goalId;
    }
}