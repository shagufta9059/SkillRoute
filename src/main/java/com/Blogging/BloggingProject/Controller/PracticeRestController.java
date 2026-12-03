package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.model.PracticeProblem;
import com.Blogging.BloggingProject.model.PracticeProgress;
import com.Blogging.BloggingProject.service.PracticeService;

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
@RequestMapping("/api/practice")
public class PracticeRestController {

    private final PracticeService practiceService;

    public PracticeRestController(
            PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @GetMapping("/topics")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTopics(
            Principal principal) {

        return practiceService.getTopics()
                .stream()
                .map(topic -> {

                    Map<String, Object> response =
                            new LinkedHashMap<>();

                    response.put("id", topic.getId());
                    response.put("name", topic.getName());
                    response.put("sequenceOrder",
                            topic.getSequenceOrder());
                    response.put("progress",
                            practiceService.getTopicProgress(
                                    topic.getId(),
                                    principal.getName()));

                    return response;

                }).toList();
    }

    @GetMapping("/topics/{topicId}")
    @Transactional(readOnly = true)
    public Map<String, Object> getTopic(
            @PathVariable int topicId,
            Principal principal) {

        String username = principal.getName();

        var topic = practiceService.getTopic(topicId);
        var problems = practiceService.getProblems(topicId);
        var progress = practiceService.getProgress(
                topicId, username);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("id", topic.getId());
        response.put("name", topic.getName());

        response.put("progressPercentage",
                practiceService.getTopicProgress(
                        topicId, username));

        response.put("problems",
                problems.stream()
                        .map(problem -> toResponse(
                                problem, progress))
                        .toList());

        response.put("nextProblem",
                practiceService.getNextProblem(
                                topicId, username)
                        .map(problem -> toResponse(
                                problem, progress))
                        .orElse(null));

        response.put("revisionProblems",
                practiceService.getRevisionProblems(
                                topicId, username)
                        .stream()
                        .map(problem -> toResponse(
                                problem, progress))
                        .toList());

        response.put("nextTopic",
                practiceService.getNextTopic(
                                topicId, username)
                        .map(next -> Map.of(
                                "id", next.getId(),
                                "name", next.getName()))
                        .orElse(null));

        return response;
    }

    @PutMapping("/progress/{problemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProgress(
            @PathVariable int problemId,
            @Valid @RequestBody ProgressRequest request,
            Principal principal) {

        practiceService.updateProgress(
                problemId,
                request.status(),
                principal.getName()
        );
    }

    private Map<String, Object> toResponse(
            PracticeProblem problem,
            Map<Integer, PracticeProgress.Status> progress) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("id", problem.getId());
        response.put("problemNumber",
                problem.getProblemNumber());
        response.put("title", problem.getTitle());
        response.put("difficulty", problem.getDifficulty());
        response.put("practiceUrl", problem.getPracticeUrl());
        response.put("sequenceOrder",
                problem.getSequenceOrder());

        response.put("status",
                progress.getOrDefault(
                        problem.getId(),
                        PracticeProgress.Status.NOT_STARTED));

        return response;
    }

    public record ProgressRequest(
            @NotNull PracticeProgress.Status status) {
    }
}