package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.*;
import com.Blogging.BloggingProject.dto.LearningTaskRequest;
import com.Blogging.BloggingProject.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LearningTaskServiceTest {

    private LearningTaskRepo taskRepo;
    private MilestoneService milestoneService;
    private LearningTaskService service;

    @BeforeEach
    void setup() {
        taskRepo = mock(LearningTaskRepo.class);
        milestoneService = mock(MilestoneService.class);

        service = new LearningTaskService(
                taskRepo, milestoneService
        );
    }

    private Milestone createMilestone() {
        Goal goal = mock(Goal.class);
        when(goal.getId()).thenReturn(1);

        Milestone milestone = new Milestone();
        milestone.setGoal(goal);

        return milestone;
    }

    private LearningTask createTask() {
        LearningTask task = new LearningTask();
        task.setTitle("Practice ArrayList");
        task.setMilestone(createMilestone());

        when(taskRepo
                .findByIdAndMilestone_Goal_User_Username(1, "user1"))
                .thenReturn(Optional.of(task));

        return task;
    }

    @Test
    void createsTaskUnderOwnedMilestone() {
        Milestone milestone = createMilestone();

        LearningTaskRequest request = new LearningTaskRequest();
        request.setTitle("Practice ArrayList");
        request.setDescription("Complete five exercises");

        when(milestoneService.getOwnedMilestone(1, "user1"))
                .thenReturn(milestone);

        assertEquals(1,
                service.createTask(1, request, "user1"));

        verify(taskRepo).save(argThat(task ->
                task.getTitle().equals("Practice ArrayList") &&
                        task.getMilestone() == milestone
        ));
    }

    @Test
    void completesTaskWithEvidence() {
        LearningTask task = createTask();

        service.completeTask(
                1, "Completed five exercises", "user1"
        );

        assertTrue(task.isCompleted());

        assertEquals(
                "Completed five exercises",
                task.getEvidence()
        );

        assertNotNull(task.getCompletedAt());
    }

    @Test
    void rejectsEmptyEvidence() {
        LearningTask task = createTask();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.completeTask(1, " ", "user1")
        );

        assertEquals(400, exception.getStatusCode().value());
        assertFalse(task.isCompleted());
    }

    @Test
    void reopensCompletedTask() {
        LearningTask task = createTask();

        service.completeTask(1, "Completed exercises", "user1");

        service.reopenTask(1, "user1");

        assertFalse(task.isCompleted());
        assertNull(task.getCompletedAt());
    }

    @Test
    void deletesOwnedTask() {
        LearningTask task = createTask();

        service.deleteTask(1, "user1");

        verify(taskRepo).delete(task);
    }

    @Test
    void preventsUnauthorizedTaskCompletion() {
        when(taskRepo
                .findByIdAndMilestone_Goal_User_Username(1, "user2"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.completeTask(
                        1, "Completed exercises", "user2"
                )
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}