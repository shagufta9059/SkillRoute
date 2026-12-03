package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.LearningTaskRequest;
import com.Blogging.BloggingProject.service.LearningTaskService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/tasks")
public class LearningTaskRestController {

    private final LearningTaskService taskService;

    public LearningTaskRestController(
            LearningTaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/milestone/{milestoneId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void createTask(
            @PathVariable int milestoneId,
            @Valid @RequestBody LearningTaskRequest request,
            Principal principal) {

        taskService.createTask(
                milestoneId, request, principal.getName()
        );
    }

    @PutMapping("/{id}/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeTask(
            @PathVariable int id,
            @RequestBody CompletionRequest request,
            Principal principal) {

        taskService.completeTask(
                id, request.evidence(), principal.getName()
        );
    }

    @PutMapping("/{id}/reopen")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reopenTask(
            @PathVariable int id,
            Principal principal) {

        taskService.reopenTask(id, principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(
            @PathVariable int id,
            Principal principal) {

        taskService.deleteTask(id, principal.getName());
    }

    public record CompletionRequest(String evidence) {
    }
}