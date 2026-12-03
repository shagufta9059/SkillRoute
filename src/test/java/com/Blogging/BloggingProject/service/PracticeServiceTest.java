package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.*;
import com.Blogging.BloggingProject.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.Blogging.BloggingProject.model.PracticeProgress.Status.*;

class PracticeServiceTest {

    private PracticeTopicRepo topicRepo;
    private PracticeProblemRepo problemRepo;
    private PracticeProgressRepo progressRepo;
    private UserRepo userRepo;
    private PracticeService service;

    @BeforeEach
    void setup() {
        topicRepo = mock(PracticeTopicRepo.class);
        problemRepo = mock(PracticeProblemRepo.class);
        progressRepo = mock(PracticeProgressRepo.class);
        userRepo = mock(UserRepo.class);

        service = new PracticeService(
                topicRepo,
                problemRepo,
                progressRepo,
                userRepo
        );
    }

    private PracticeProblem problem(int id) {
        PracticeProblem problem = mock(PracticeProblem.class);
        when(problem.getId()).thenReturn(id);
        return problem;
    }

    private PracticeProgress progress(
            PracticeProblem problem,
            PracticeProgress.Status status) {

        PracticeProgress progress = new PracticeProgress();
        progress.setProblem(problem);
        progress.setStatus(status);

        return progress;
    }

    private void setupTopic(PracticeProblem problem) {
        PracticeTopic topic = new PracticeTopic();
        topic.setSequenceOrder(1);

        when(topicRepo.findById(1))
                .thenReturn(Optional.of(topic));

        when(problemRepo.findByTopic_IdOrderBySequenceOrderAsc(1))
                .thenReturn(List.of(problem));
    }

    @Test
    void emptyTopicHasZeroProgress() {
        when(problemRepo.countByTopic_Id(1))
                .thenReturn(0L);

        assertEquals(
                0,
                service.getTopicProgress(1, "testuser")
        );
    }

    @Test
    void independentlySolvedProblemIncreasesProgress() {
        PracticeProblem problem = problem(1);

        PracticeProgress record =
                progress(problem, SOLVED_INDEPENDENTLY);

        when(problemRepo.countByTopic_Id(1))
                .thenReturn(5L);

        when(progressRepo.findByUser_UsernameAndProblem_Topic_Id(
                "testuser", 1
        )).thenReturn(List.of(record));

        assertEquals(
                20,
                service.getTopicProgress(1, "testuser")
        );
    }

    @Test
    void recommendsFirstUnsolvedProblem() {
        PracticeProblem problem = problem(1);

        setupTopic(problem);

        when(progressRepo.findByUser_UsernameAndProblem_Topic_Id(
                "testuser", 1
        )).thenReturn(List.of());

        assertEquals(
                problem,
                service.getNextProblem(1, "testuser")
                        .orElseThrow()
        );
    }

    @Test
    void solvedWithHelpRequiresRevision() {
        PracticeProblem problem = problem(1);

        setupTopic(problem);

        PracticeProgress record =
                progress(problem, SOLVED_WITH_HELP);

        when(progressRepo.findByUser_UsernameAndProblem_Topic_Id(
                "testuser", 1
        )).thenReturn(List.of(record));

        assertEquals(
                List.of(problem),
                service.getRevisionProblems(1, "testuser")
        );
    }

    @Test
    void createsNewProgressRecord() {
        User user = new User();

        PracticeTopic topic = mock(PracticeTopic.class);
        when(topic.getId()).thenReturn(1);

        PracticeProblem problem = new PracticeProblem();
        problem.setTopic(topic);

        when(userRepo.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(problemRepo.findById(1))
                .thenReturn(Optional.of(problem));

        when(progressRepo.findByUser_UsernameAndProblem_Id(
                "testuser", 1
        )).thenReturn(Optional.empty());

        assertEquals(
                1,
                service.updateProgress(
                        1,
                        SOLVED_INDEPENDENTLY,
                        "testuser"
                )
        );

        verify(progressRepo).save(argThat(record ->
                record.getUser() == user &&
                        record.getProblem() == problem &&
                        record.getStatus() == SOLVED_INDEPENDENTLY
        ));
    }

    @Test
    void updatesExistingProgressRecord() {
        User user = new User();

        PracticeTopic topic = mock(PracticeTopic.class);
        when(topic.getId()).thenReturn(1);

        PracticeProblem problem = new PracticeProblem();
        problem.setTopic(topic);

        PracticeProgress existing =
                progress(problem, SOLVED_WITH_HELP);

        when(userRepo.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(problemRepo.findById(1))
                .thenReturn(Optional.of(problem));

        when(progressRepo.findByUser_UsernameAndProblem_Id(
                "testuser", 1
        )).thenReturn(Optional.of(existing));

        service.updateProgress(
                1,
                SOLVED_INDEPENDENTLY,
                "testuser"
        );

        assertEquals(
                SOLVED_INDEPENDENTLY,
                existing.getStatus()
        );

        verify(progressRepo).save(same(existing));
    }

    @Test
    void recommendsNextTopicAfterCompletion() {
        PracticeProblem problem = problem(1);

        setupTopic(problem);

        PracticeTopic nextTopic = new PracticeTopic();
        nextTopic.setSequenceOrder(2);

        PracticeProgress record =
                progress(problem, SOLVED_INDEPENDENTLY);

        when(progressRepo.findByUser_UsernameAndProblem_Topic_Id(
                "testuser", 1
        )).thenReturn(List.of(record));

        when(topicRepo
                .findFirstBySequenceOrderGreaterThanOrderBySequenceOrderAsc(1))
                .thenReturn(Optional.of(nextTopic));

        assertEquals(
                nextTopic,
                service.getNextTopic(1, "testuser")
                        .orElseThrow()
        );
    }

    @Test
    void incompleteTopicDoesNotRecommendNextTopic() {
        PracticeProblem problem = problem(1);

        setupTopic(problem);

        when(progressRepo.findByUser_UsernameAndProblem_Topic_Id(
                "testuser", 1
        )).thenReturn(List.of());

        assertTrue(
                service.getNextTopic(1, "testuser")
                        .isEmpty()
        );
    }

    @Test
    void progressIsRequestedForCorrectUser() {
        PracticeProblem problem = problem(1);

        PracticeProgress record =
                progress(problem, SOLVED_INDEPENDENTLY);

        when(problemRepo.countByTopic_Id(1))
                .thenReturn(1L);

        when(progressRepo.findByUser_UsernameAndProblem_Topic_Id(
                "user1", 1
        )).thenReturn(List.of(record));

        when(progressRepo.findByUser_UsernameAndProblem_Topic_Id(
                "user2", 1
        )).thenReturn(List.of());

        assertEquals(
                100,
                service.getTopicProgress(1, "user1")
        );

        assertEquals(
                0,
                service.getTopicProgress(1, "user2")
        );
    }
}