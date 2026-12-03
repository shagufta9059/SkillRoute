package com.Blogging.BloggingProject;

import com.Blogging.BloggingProject.service.EmailService;

import org.junit.jupiter.api.Test;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthRateLimitIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmailService emailService;

    @Test
    void blocksExcessiveLoginRequests() throws Exception {

        String path = "/api/auth/login";

        for (int i = 0; i < 10; i++) {

            mockMvc.perform(post(path)
                            .servletPath(path)
                            .with(csrf())
                            .with(request -> {
                                request.setRemoteAddr("192.0.2.101");
                                return request;
                            })
                            .param("username", "rate_limit_test_user")
                            .param("password", "invalid-password"))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post(path)
                        .servletPath(path)
                        .with(csrf())
                        .with(request -> {
                            request.setRemoteAddr("192.0.2.101");
                            return request;
                        })
                        .param("username", "rate_limit_test_user")
                        .param("password", "invalid-password"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "60"))
                .andExpect(jsonPath("$.message").value(
                        "Too many requests. Please try again later."
                ));
    }

    @Test
    void blocksExcessiveResendRequests() throws Exception {

        String path = "/api/auth/resend-verification";

        for (int i = 0; i < 3; i++) {

            mockMvc.perform(post(path)
                            .servletPath(path)
                            .with(csrf())
                            .with(request -> {
                                request.setRemoteAddr("192.0.2.102");
                                return request;
                            })
                            .contentType("application/json")
                            .content("""
                                    {
                                        "email": "rate-limit@example.com"
                                    }
                                    """))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post(path)
                        .servletPath(path)
                        .with(csrf())
                        .with(request -> {
                            request.setRemoteAddr("192.0.2.102");
                            return request;
                        })
                        .contentType("application/json")
                        .content("""
                                {
                                    "email": "rate-limit@example.com"
                                }
                                """))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "60"));
    }

    @Test
    void rejectsRequestsWithoutCsrfToken() throws Exception {

        String path = "/api/auth/login";

        mockMvc.perform(post(path)
                        .servletPath(path)
                        .param("username", "test-user")
                        .param("password", "invalid-password"))
                .andExpect(status().isForbidden());
    }
}