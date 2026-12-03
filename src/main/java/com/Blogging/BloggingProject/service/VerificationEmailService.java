package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

@Service
public class VerificationEmailService {

    private final EmailService emailService;
    private final EmailVerificationService verificationService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public VerificationEmailService(
            EmailService emailService,
            EmailVerificationService verificationService) {

        this.emailService = emailService;
        this.verificationService = verificationService;
    }

    public void sendVerificationEmail(User user) {

        String token = verificationService.createToken(user);

        String verificationLink = frontendUrl
                + "/verify-email#token=" + token;

        String content = """
                <h2>Welcome to SkillRoute!</h2>

                <p>Thank you for creating your account.</p>

                <p>Please verify your email address
                to activate your account.</p>

                <p>
                    <a href="%s"
                       style="background:#4f46e5;
                              color:white;
                              padding:12px 24px;
                              text-decoration:none;
                              border-radius:6px;">
                        Verify email address
                    </a>
                </p>

                <p>This verification link expires in 24 hours.</p>

                <p>If you did not create this account,
                you can ignore this email.</p>

                <p>Team SkillRoute</p>
                """.formatted(
                HtmlUtils.htmlEscape(verificationLink));

        emailService.sendEmail(
                user.getEmail(),
                "Verify your SkillRoute account",
                content
        );
    }
}