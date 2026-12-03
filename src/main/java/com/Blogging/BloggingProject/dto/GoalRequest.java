package com.Blogging.BloggingProject.dto;

import com.Blogging.BloggingProject.model.Goal;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class GoalRequest {

    @NotBlank(message = "Goal title is required")
    @Size(max = 150)
    private String title;

    @Size(max = 2000)
    private String description;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate targetDate;

    @NotNull(message = "Status is required")
    private Goal.Status status = Goal.Status.NOT_STARTED;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public Goal.Status getStatus() {
        return status;
    }

    public void setStatus(Goal.Status status) {
        this.status = status;
    }
}