package com.Blogging.BloggingProject;

import com.Blogging.BloggingProject.service.EmailService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.Blogging.BloggingProject.BlogRepo.*;
import com.Blogging.BloggingProject.model.*;
import com.Blogging.BloggingProject.service.GoalService;
import com.Blogging.BloggingProject.service.PracticeService;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DatabaseIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private GoalRepo goalRepo;

    @Autowired
    private MilestoneRepo milestoneRepo;

    @Autowired
    private LearningTaskRepo taskRepo;

    @Autowired
    private PracticeProblemRepo problemRepo;

    @Autowired
    private PracticeProgressRepo progressRepo;

    @Autowired
    private GoalService goalService;

    @Autowired
    private PracticeService practiceService;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private EmailService emailService;

    @BeforeEach
    void verifyTestDatabase() throws Exception {

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT DATABASE(), CURRENT_USER()")) {

            assertTrue(result.next());

            assertEquals(
                    "bloggingproject_test",
                    result.getString(1)
            );

            assertEquals(
                    "skillroute_test@localhost",
                    result.getString(2)
            );
        }
    }

    private User createUser() {

        String username = "test_" +
                UUID.randomUUID().toString().substring(0, 12);

        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword("unused-test-password");

        return userRepo.saveAndFlush(user);
    }

    private Goal createGoal(User user) {

        Goal goal = new Goal();
        goal.setTitle("Learn Java");
        goal.setUser(user);

        return goalRepo.saveAndFlush(goal);
    }

    private PracticeProblem getPracticeProblem() {

        return problemRepo.findByProblemNumber(88)
                .orElseThrow();
    }

    private PracticeProgress createProgress(
            User user, PracticeProblem problem) {

        PracticeProgress progress = new PracticeProgress();
        progress.setUser(user);
        progress.setProblem(problem);
        progress.setStatus(
                PracticeProgress.Status.SOLVED_INDEPENDENTLY
        );

        return progress;
    }

    @Test
    void preventsAccessToAnotherUsersGoal() {

        User owner = createUser();
        User anotherUser = createUser();

        Goal goal = createGoal(owner);

        entityManager.clear();

        assertEquals(
                goal.getId(),
                goalService.getOwnedGoal(
                        goal.getId(), owner.getUsername()
                ).getId()
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> goalService.getOwnedGoal(
                        goal.getId(), anotherUser.getUsername()
                )
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void keepsPracticeProgressSeparateForEachUser() {

        User user1 = createUser();
        User user2 = createUser();

        PracticeProblem problem = getPracticeProblem();

        practiceService.updateProgress(
                problem.getId(),
                PracticeProgress.Status.SOLVED_INDEPENDENTLY,
                user1.getUsername()
        );

        entityManager.flush();
        entityManager.clear();

        assertTrue(
                progressRepo.findByUser_UsernameAndProblem_Id(
                        user1.getUsername(), problem.getId()
                ).isPresent()
        );

        assertTrue(
                progressRepo.findByUser_UsernameAndProblem_Id(
                        user2.getUsername(), problem.getId()
                ).isEmpty()
        );
    }

    @Test
    void preventsDuplicatePracticeProgress() {

        User user = createUser();
        PracticeProblem problem = getPracticeProblem();

        progressRepo.saveAndFlush(
                createProgress(user, problem)
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> progressRepo.saveAndFlush(
                        createProgress(user, problem)
                )
        );
    }

    @Test
    void deletingGoalAlsoDeletesMilestonesAndTasks() {

        User user = createUser();
        Goal goal = createGoal(user);

        Milestone milestone = new Milestone();
        milestone.setTitle("Java Collections");
        milestone.setGoal(goal);

        milestoneRepo.saveAndFlush(milestone);

        LearningTask task = new LearningTask();
        task.setTitle("Practice ArrayList");
        task.setMilestone(milestone);

        taskRepo.saveAndFlush(task);

        int goalId = goal.getId();
        int milestoneId = milestone.getId();
        int taskId = task.getId();

        entityManager.clear();

        goalService.deleteGoal(goalId, user.getUsername());

        entityManager.flush();
        entityManager.clear();

        assertFalse(goalRepo.existsById(goalId));
        assertFalse(milestoneRepo.existsById(milestoneId));
        assertFalse(taskRepo.existsById(taskId));
    }
}