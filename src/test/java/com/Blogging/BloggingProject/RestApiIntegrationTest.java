package com.Blogging.BloggingProject;

import com.Blogging.BloggingProject.service.EmailService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.Blogging.BloggingProject.BlogRepo.UserRepo;
import com.Blogging.BloggingProject.model.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import org.json.JSONObject;
import org.json.JSONArray;

import javax.sql.DataSource;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RestApiIntegrationTest {

    @MockitoBean
    private EmailService emailService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DataSource dataSource;

    @PersistenceContext
    private EntityManager entityManager;

    private String owner;
    private String otherUser;

    private static final String PASSWORD = "TestPassword123!";

    private record SessionData(
            MockHttpSession session,
            String header,
            String token) {
    }

    @BeforeEach
    void setup() throws Exception {

        try (var connection = dataSource.getConnection()) {
            assertEquals(
                    "bloggingproject_test",
                    connection.getCatalog()
            );
        }

        owner = createUser();
        otherUser = createUser();
    }

    private void refreshPersistenceContext() {
        entityManager.flush();
        entityManager.clear();
    }

    private String createUser() {

        String username = "rest_" +
                UUID.randomUUID().toString().substring(0, 8);

        User user = new User();

        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword(passwordEncoder.encode(PASSWORD));
        user.setEmailVerified(true);

        userRepo.saveAndFlush(user);

        return username;
    }

    private SessionData getCsrf(MockHttpSession session)
            throws Exception {

        var request = get("/api/auth/csrf");

        if (session != null) {
            request.session(session);
        }

        var result = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andReturn();

        JSONObject json = new JSONObject(
                result.getResponse().getContentAsString());

        return new SessionData(
                (MockHttpSession) result.getRequest().getSession(),
                json.getString("headerName"),
                json.getString("token")
        );
    }

    private SessionData login(String username)
            throws Exception {

        SessionData csrf = getCsrf(null);

        var result = mockMvc.perform(post("/api/auth/login")
                        .session(csrf.session())
                        .header(csrf.header(), csrf.token())
                        .contentType(
                                MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", username)
                        .param("password", PASSWORD))
                .andExpect(status().isOk())
                .andReturn();

        return getCsrf(
                (MockHttpSession) result.getRequest().getSession()
        );
    }

    private int createGoal(SessionData auth)
            throws Exception {

        mockMvc.perform(post("/api/goals")
                        .session(auth.session())
                        .header(auth.header(), auth.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Learn Java",
                                  "description": "Java collections"
                                }
                                """))
                .andExpect(status().isCreated());

        refreshPersistenceContext();

        var result = mockMvc.perform(get("/api/goals")
                        .session(auth.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andReturn();

        return new JSONArray(
                result.getResponse().getContentAsString())
                .getJSONObject(0)
                .getInt("id");
    }

    @Test
    void goalCrudAndOwnership() throws Exception {

        SessionData auth = login(owner);
        SessionData outsider = login(otherUser);

        int goalId = createGoal(auth);

        mockMvc.perform(get("/api/goals/" + goalId)
                        .session(auth.session()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/goals/" + goalId)
                        .session(auth.session())
                        .header(auth.header(), auth.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Master Java",
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isNoContent());

        refreshPersistenceContext();

        mockMvc.perform(get("/api/goals/" + goalId)
                        .session(auth.session()))
                .andExpect(jsonPath("$.title")
                        .value("Master Java"));

        mockMvc.perform(get("/api/goals/" + goalId)
                        .session(outsider.session()))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/goals/" + goalId)
                        .session(outsider.session())
                        .header(outsider.header(), outsider.token()))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/goals/" + goalId)
                        .session(auth.session())
                        .header(auth.header(), auth.token()))
                .andExpect(status().isNoContent());

        refreshPersistenceContext();

        mockMvc.perform(get("/api/goals/" + goalId)
                        .session(auth.session()))
                .andExpect(status().isNotFound());
    }

    @Test
    void milestoneAndTaskCompletion() throws Exception {

        SessionData auth = login(owner);

        int goalId = createGoal(auth);

        mockMvc.perform(post("/api/milestones/goal/" + goalId)
                        .session(auth.session())
                        .header(auth.header(), auth.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Collections"
                                }
                                """))
                .andExpect(status().isCreated());

        refreshPersistenceContext();

        var roadmap = mockMvc.perform(
                        get("/api/goals/" + goalId + "/roadmap")
                                .session(auth.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.milestones.length()").value(1))
                .andReturn();

        int milestoneId = new JSONObject(
                roadmap.getResponse().getContentAsString())
                .getJSONArray("milestones")
                .getJSONObject(0)
                .getInt("id");

        mockMvc.perform(post("/api/tasks/milestone/" + milestoneId)
                        .session(auth.session())
                        .header(auth.header(), auth.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Learn ArrayList"
                                }
                                """))
                .andExpect(status().isCreated());

        refreshPersistenceContext();

        roadmap = mockMvc.perform(
                        get("/api/goals/" + goalId + "/roadmap")
                                .session(auth.session()))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.milestones[0].tasks.length()")
                                .value(1))
                .andReturn();

        int taskId = new JSONObject(
                roadmap.getResponse().getContentAsString())
                .getJSONArray("milestones")
                .getJSONObject(0)
                .getJSONArray("tasks")
                .getJSONObject(0)
                .getInt("id");

        mockMvc.perform(put("/api/tasks/" + taskId + "/complete")
                        .session(auth.session())
                        .header(auth.header(), auth.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "evidence": "Implemented ArrayList operations"
                                }
                                """))
                .andExpect(status().isNoContent());

        refreshPersistenceContext();

        mockMvc.perform(get("/api/goals/" + goalId)
                        .session(auth.session()))
                .andExpect(jsonPath("$.progress").value(100));

        mockMvc.perform(put("/api/tasks/" + taskId + "/reopen")
                        .session(auth.session())
                        .header(auth.header(), auth.token()))
                .andExpect(status().isNoContent());

        refreshPersistenceContext();

        mockMvc.perform(get("/api/goals/" + goalId)
                        .session(auth.session()))
                .andExpect(jsonPath("$.progress").value(0));
    }

    @Test
    void journalShouldBePrivate() throws Exception {

        SessionData auth = login(owner);
        SessionData outsider = login(otherUser);

        mockMvc.perform(post("/api/posts")
                        .session(auth.session())
                        .header(auth.header(), auth.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java revision",
                                  "content": "Learned REST APIs"
                                }
                                """))
                .andExpect(status().isCreated());

        refreshPersistenceContext();

        var result = mockMvc.perform(get("/api/posts")
                        .session(auth.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andReturn();

        int postId = new JSONArray(
                result.getResponse().getContentAsString())
                .getJSONObject(0)
                .getInt("id");

        mockMvc.perform(get("/api/posts")
                        .session(outsider.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(delete("/api/posts/" + postId)
                        .session(outsider.session())
                        .header(outsider.header(), outsider.token()))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/posts/" + postId)
                        .session(auth.session())
                        .header(auth.header(), auth.token()))
                .andExpect(status().isNoContent());

        refreshPersistenceContext();

        mockMvc.perform(get("/api/posts")
                        .session(auth.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void mistakeCreationAndOwnership() throws Exception {

        SessionData auth = login(owner);
        SessionData outsider = login(otherUser);

        int goalId = createGoal(auth);

        mockMvc.perform(post("/api/mistakes/goal/" + goalId)
                        .session(auth.session())
                        .header(auth.header(), auth.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "concept": "HashMap",
                                  "mistake": "Incorrect key handling",
                                  "correction": "Check key existence"
                                }
                                """))
                .andExpect(status().isCreated());

        refreshPersistenceContext();

        mockMvc.perform(get("/api/mistakes/goal/" + goalId)
                        .session(auth.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/mistakes/goal/" + goalId)
                        .session(outsider.session()))
                .andExpect(status().isNotFound());
    }
}