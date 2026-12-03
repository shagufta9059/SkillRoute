package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.MilestoneRepo;
import com.Blogging.BloggingProject.dto.MilestoneRequest;
import com.Blogging.BloggingProject.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MilestoneServiceTest {

    private MilestoneRepo milestoneRepo;
    private GoalService goalService;
    private MilestoneService service;

    @BeforeEach
    void setup() {
        milestoneRepo = mock(MilestoneRepo.class);
        goalService = mock(GoalService.class);

        service = new MilestoneService(
                milestoneRepo, goalService
        );
    }

    @Test
    void createsMilestoneUnderOwnedGoal() {
        Goal goal = new Goal();

        MilestoneRequest request = new MilestoneRequest();
        request.setTitle("Java Collections");
        request.setDescription("Learn collection framework");

        when(goalService.getOwnedGoal(1, "user1"))
                .thenReturn(goal);

        service.createMilestone(1, request, "user1");

        verify(milestoneRepo).save(argThat(milestone ->
                milestone.getGoal() == goal &&
                        milestone.getTitle().equals("Java Collections")
        ));
    }

    @Test
    void deletesOwnedMilestone() {
        Goal goal = mock(Goal.class);
        when(goal.getId()).thenReturn(1);

        Milestone milestone = new Milestone();
        milestone.setGoal(goal);

        when(milestoneRepo.findByIdAndGoal_User_Username(
                1, "user1"
        )).thenReturn(Optional.of(milestone));

        assertEquals(
                1,
                service.deleteMilestone(1, "user1")
        );

        verify(milestoneRepo).delete(milestone);
    }

    @Test
    void preventsUnauthorizedMilestoneDeletion() {
        when(milestoneRepo.findByIdAndGoal_User_Username(
                1, "user2"
        )).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteMilestone(1, "user2")
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(milestoneRepo, never())
                .delete(any(Milestone.class));
    }
}