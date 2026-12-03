package com.Blogging.BloggingProject.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;

@Service
public class EmailService {

    private final RestClient restClient;
    private final EmailQuotaLimiter quotaLimiter;

    @Value("${brevo.api.key}")
    private String apiKey;

    @Value("${brevo.sender.email}")
    private String senderEmail;

    @Value("${brevo.sender.name}")
    private String senderName;

    public EmailService(EmailQuotaLimiter quotaLimiter) {

        this.quotaLimiter = quotaLimiter;

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl("https://api.brevo.com/v3")
                .requestFactory(factory)
                .build();
    }

    public void sendEmail(
            String to,
            String subject,
            String content) {

        if (apiKey.isBlank() || senderEmail.isBlank()) {

            throw new IllegalStateException(
                    "Email configuration is missing");
        }

        if (!quotaLimiter.allowEmail()) {

            throw new IllegalStateException(
                    "Daily email quota reached");
        }

        Map<String, Object> request = Map.of(
                "sender", Map.of(
                        "name", senderName,
                        "email", senderEmail
                ),
                "to", new Object[]{
                        Map.of("email", to)
                },
                "subject", subject,
                "htmlContent", content
        );

        restClient.post()
                .uri("/smtp/email")
                .header("api-key", apiKey)
                .header("Content-Type", "application/json")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}