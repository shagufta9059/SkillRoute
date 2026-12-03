
package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.model.PracticeProgress;
import com.Blogging.BloggingProject.service.PracticeService;
import org.springframework.context.annotation.Profile;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@Profile("!prod")
@RequestMapping("/practice")
public class PracticeController {

    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @GetMapping
    public String viewTopics(Model model) {

        model.addAttribute("topics",
                practiceService.getTopics());

        return "practice_topics";
    }

    @GetMapping("/topic/{topicId}")
    public String viewProblems(
            @PathVariable int topicId,
            Model model,
            Principal principal) {

        String username = principal.getName();

        model.addAttribute("topic",
                practiceService.getTopic(topicId));

        model.addAttribute("problems",
                practiceService.getProblems(topicId));

        model.addAttribute("progress",
                practiceService.getProgress(topicId, username));

        model.addAttribute("nextProblem",
                practiceService.getNextProblem(topicId, username)
                        .orElse(null));

        model.addAttribute("revisionProblems",
                practiceService.getRevisionProblems(
                        topicId, username));

        model.addAttribute("nextTopic",
                practiceService.getNextTopic(topicId, username)
                        .orElse(null));

        model.addAttribute("progressPercentage",
                practiceService.getTopicProgress(
                        topicId, username));

        return "practice_problems";
    }

    @PostMapping("/progress/{problemId}")
    public String updateProgress(
            @PathVariable int problemId,
            @RequestParam PracticeProgress.Status status,
            Principal principal) {

        int topicId = practiceService.updateProgress(
                problemId,
                status,
                principal.getName());

        return "redirect:/practice/topic/" + topicId;
    }
}
