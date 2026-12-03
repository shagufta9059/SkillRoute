package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.*;
import com.Blogging.BloggingProject.dto.GoalRequest;
import com.Blogging.BloggingProject.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GoalServiceTest {

    private GoalRepo goalRepo;
    private UserRepo userRepo;
    private GoalService service;

    @BeforeEach
    void setup() {
        goalRepo = mock(GoalRepo.class);
        userRepo = mock(UserRepo.class);

        service = new GoalService(goalRepo, userRepo);
    }

    @Test
    void createsGoalForCorrectUser() {
        User user = new User();

        GoalRequest request = new GoalRequest();
        request.setTitle("Learn Java");
        request.setDescription("Master Java collections");

        when(userRepo.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        service.createGoal(request, "user1");

        verify(goalRepo).save(argThat(goal ->
                goal.getUser() == user &&
                        goal.getTitle().equals("Learn Java") &&
                        goal.getStatus() == Goal.Status.NOT_STARTED
        ));
    }

    @Test
    void returnsOnlyRequestedUsersGoals() {
        Goal goal = new Goal();
        goal.setTitle("Learn Java");

        when(goalRepo
                .findByUser_UsernameOrderByCreatedAtDesc("user1"))
                .thenReturn(List.of(goal));

        when(goalRepo
                .findByUser_UsernameOrderByCreatedAtDesc("user2"))
                .thenReturn(List.of());

        assertEquals(List.of(goal),
                service.getMyGoals("user1"));

        assertTrue(service.getMyGoals("user2").isEmpty());
    }

    @Test
    void preventsAccessToAnotherUsersGoal() {
        when(goalRepo.findByIdAndUser_Username(1, "user2"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getOwnedGoal(1, "user2")
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void updatesOwnedGoal() {
        Goal goal = new Goal();

        GoalRequest request = new GoalRequest();
        request.setTitle("Master Spring Boot");
        request.setDescription("Build REST APIs");
        request.setStatus(Goal.Status.IN_PROGRESS);

        when(goalRepo.findByIdAndUser_Username(1, "user1"))
                .thenReturn(Optional.of(goal));

        service.updateGoal(1, request, "user1");

        assertEquals("Master Spring Boot", goal.getTitle());
        assertEquals(Goal.Status.IN_PROGRESS, goal.getStatus());
    }

    @Test
    void deletesOwnedGoal() {
        Goal goal = new Goal();

        when(goalRepo.findByIdAndUser_Username(1, "user1"))
                .thenReturn(Optional.of(goal));

        service.deleteGoal(1, "user1");

        verify(goalRepo).delete(goal);
    }

    @Test
    void preventsUnauthorizedDeletion() {
        when(goalRepo.findByIdAndUser_Username(1, "user2"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> service.deleteGoal(1, "user2")
        );

        verify(goalRepo, never()).delete(any(Goal.class));
    }
}