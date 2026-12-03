package com.Blogging.BloggingProject.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "goals")
public class Goal {

    public enum Status {
        NOT_STARTED,
        IN_PROGRESS,
        COMPLETED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.NOT_STARTED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "goal",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Milestone> milestones = new ArrayList<>();

    @OneToMany(mappedBy = "goal",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<LearningMistake> mistakes = new ArrayList<>();

    public int getId() {
        return id;
    }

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

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Milestone> getMilestones() {
        return milestones;
    }

    public List<LearningMistake> getMistakes() {
        return mistakes;
    }

    public long getTotalTasks() {
        return milestones.stream()
                .mapToLong(m -> m.getTasks().size())
                .sum();
    }

    public long getCompletedTasks() {
        return milestones.stream()
                .mapToLong(Milestone::getCompletedTasks)
                .sum();
    }

    public int getProgress() {

        long total = getTotalTasks();

        if (total == 0) {
            return 0;
        }

        return (int) (getCompletedTasks() * 100 / total);
    }
}