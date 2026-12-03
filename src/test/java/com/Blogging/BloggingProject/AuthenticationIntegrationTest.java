package com.Blogging.BloggingProject;

import com.Blogging.BloggingProject.BlogRepo.UserRepo;
import com.Blogging.BloggingProject.service.EmailService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;

import org.mockito.ArgumentCaptor;
import org.json.JSONObject;

import javax.sql.DataSource;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private EmailService emailService;

    private String username;

    private static final String PASSWORD = "TestPassword123!";

    private record CsrfData(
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

        username = "auth_" +
                UUID.randomUUID().toString().substring(0, 8);
    }

    @AfterEach
    void cleanup() {

        userRepo.findByUsername(username).ifPresent(user -> {

            jdbcTemplate.update(
                    "DELETE FROM email_verification_tokens WHERE user_id = ?",
                    user.getId()
            );

            userRepo.delete(user);
        });
    }

    private CsrfData getCsrf(MockHttpSession session)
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

        return new CsrfData(
                (MockHttpSession) result.getRequest().getSession(),
                json.getString("headerName"),
                json.getString("token")
        );
    }

    private String registrationJson() {

        return new JSONObject()
                .put("username", username)
                .put("email", username + "@example.com")
                .put("password", PASSWORD)
                .toString();
    }

    private String extractVerificationToken() {

        ArgumentCaptor<String> contentCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(emailService).sendEmail(
                eq(username + "@example.com"),
                eq("Verify your SkillRoute account"),
                contentCaptor.capture()
        );

        var matcher = Pattern
                .compile("#token=([A-Za-z0-9_-]{43})")
                .matcher(contentCaptor.getValue());

        assertTrue(matcher.find(),
                "Verification token missing from email");

        return matcher.group(1);
    }

    @Test
    void unauthenticatedUserShouldReceive401()
            throws Exception {

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationWithoutCsrfShouldFail()
            throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(emailService);
    }

    @Test
    void authenticationLifecycle() throws Exception {

        CsrfData csrf = getCsrf(null);

        // Register account
        mockMvc.perform(post("/api/auth/register")
                        .session(csrf.session())
                        .header(csrf.header(), csrf.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson()))
                .andExpect(status().isCreated());

        assertFalse(userRepo.findByUsername(username)
                .orElseThrow().isEmailVerified());

        // Capture token from mocked email
        String token = extractVerificationToken();

        // Duplicate registration
        mockMvc.perform(post("/api/auth/register")
                        .session(csrf.session())
                        .header(csrf.header(), csrf.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson()))
                .andExpect(status().isBadRequest());

        // Unverified login must fail
        mockMvc.perform(post("/api/auth/login")
                        .session(csrf.session())
                        .header(csrf.header(), csrf.token())
                        .contentType(
                                MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", username)
                        .param("password", PASSWORD))
                .andExpect(status().isUnauthorized());

        String verificationJson = new JSONObject()
                .put("token", token)
                .toString();

        // Verify email
        mockMvc.perform(post("/api/auth/verify-email")
                        .session(csrf.session())
                        .header(csrf.header(), csrf.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verificationJson))
                .andExpect(status().isOk());

        assertTrue(userRepo.findByUsername(username)
                .orElseThrow().isEmailVerified());

        // Confirm token was deleted
        int userId = userRepo.findByUsername(username)
                .orElseThrow().getId();

        Integer tokenCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM email_verification_tokens
                WHERE user_id = ?
                """,
                Integer.class,
                userId
        );

        assertEquals(0, tokenCount);

        // Reusing verification token must fail
        mockMvc.perform(post("/api/auth/verify-email")
                        .session(csrf.session())
                        .header(csrf.header(), csrf.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verificationJson))
                .andExpect(status().isBadRequest());

        // Incorrect password
        mockMvc.perform(post("/api/auth/login")
                        .session(csrf.session())
                        .header(csrf.header(), csrf.token())
                        .contentType(
                                MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", username)
                        .param("password", "wrong-password"))
                .andExpect(status().isUnauthorized());

        // Verified user can log in
        var login = mockMvc.perform(post("/api/auth/login")
                        .session(csrf.session())
                        .header(csrf.header(), csrf.token())
                        .contentType(
                                MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", username)
                        .param("password", PASSWORD))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) login.getRequest().getSession();

        // Confirm authenticated user
        mockMvc.perform(get("/api/auth/me")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));

        // Refresh CSRF after login
        CsrfData authenticatedCsrf = getCsrf(session);

        // Logout
        mockMvc.perform(post("/api/auth/logout")
                        .session(authenticatedCsrf.session())
                        .header(authenticatedCsrf.header(),
                                authenticatedCsrf.token()))
                .andExpect(status().isNoContent());

        assertTrue(session.isInvalid());

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        // Only one email should have been requested
        verifyNoMoreInteractions(emailService);
    }
}