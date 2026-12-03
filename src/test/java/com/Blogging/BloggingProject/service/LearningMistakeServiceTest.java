package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.LearningMistakeRepo;
import com.Blogging.BloggingProject.dto.LearningMistakeRequest;
import com.Blogging.BloggingProject.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LearningMistakeServiceTest {

    private LearningMistakeRepo mistakeRepo;
    private GoalService goalService;
    private LearningMistakeService service;

    @BeforeEach
    void setup() {
        mistakeRepo = mock(LearningMistakeRepo.class);
        goalService = mock(GoalService.class);

        service = new LearningMistakeService(
                mistakeRepo, goalService
        );
    }

    private LearningMistake createDueMistake() {
        Goal goal = mock(Goal.class);
        when(goal.getId()).thenReturn(1);

        LearningMistake mistake = new LearningMistake();
        mistake.setGoal(goal);
        mistake.setNextRevisionDate(LocalDate.now());

        when(mistakeRepo.findByIdAndGoal_User_Username(
                1, "user1"
        )).thenReturn(Optional.of(mistake));

        return mistake;
    }

    @Test
    void createsMistakeWithRevisionDate() {
        Goal goal = new Goal();

        LearningMistakeRequest request =
                new LearningMistakeRequest();

        request.setConcept("ArrayList");
        request.setMistake("Incorrect index");
        request.setCorrection("Check index boundaries");

        when(goalService.getOwnedGoal(1, "user1"))
                .thenReturn(goal);

        service.createMistake(1, request, "user1");

        verify(mistakeRepo).save(argThat(mistake ->
                mistake.getGoal() == goal &&
                        mistake.getConcept().equals("ArrayList") &&
                        mistake.getRevisionCount() == 0 &&
                        mistake.getNextRevisionDate()
                                .equals(LocalDate.now().plusDays(1))
        ));
    }

    @Test
    void successfulRevisionSchedulesNextReview() {
        LearningMistake mistake = createDueMistake();

        service.reviewMistake(1, true, "user1");

        assertEquals(1, mistake.getRevisionCount());

        assertEquals(
                LocalDate.now().plusDays(3),
                mistake.getNextRevisionDate()
        );

        assertFalse(mistake.isMastered());
    }

    @Test
    void unsuccessfulRevisionResetsProgress() {
        LearningMistake mistake = createDueMistake();
        mistake.setRevisionCount(2);

        service.reviewMistake(1, false, "user1");

        assertEquals(0, mistake.getRevisionCount());

        assertEquals(
                LocalDate.now().plusDays(1),
                mistake.getNextRevisionDate()
        );

        assertFalse(mistake.isMastered());
    }

    @Test
    void fourthSuccessfulRevisionCompletesCycle() {
        LearningMistake mistake = createDueMistake();
        mistake.setRevisionCount(3);

        service.reviewMistake(1, true, "user1");

        assertEquals(4, mistake.getRevisionCount());
        assertTrue(mistake.isMastered());
        assertNull(mistake.getNextRevisionDate());
    }

    @Test
    void preventsRepeatedReviewOnSameDay() {
        LearningMistake mistake = createDueMistake();

        mistake.setRevisionCount(1);
        mistake.setLastReviewedDate(LocalDate.now());

        service.reviewMistake(1, true, "user1");

        assertEquals(1, mistake.getRevisionCount());
    }

    @Test
    void preventsUnauthorizedReview() {
        when(mistakeRepo.findByIdAndGoal_User_Username(
                1, "user2"
        )).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.reviewMistake(1, true, "user2")
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}