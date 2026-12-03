package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.RegisterRequest;
import com.Blogging.BloggingProject.service.UserService;
import com.Blogging.BloggingProject.service.EmailVerificationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final UserService userService;
    private final EmailVerificationService verificationService;

    public AuthRestController(
            UserService userService,
            EmailVerificationService verificationService) {

        this.userService = userService;
        this.verificationService = verificationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody RegisterRequest request) {

        try {
            userService.registerUser(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message",
                            "Registration successful. Please verify your email."
                    ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));

        } catch (DataIntegrityViolationException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "message",
                            "Registration conflicts with existing data"
                    ));
        }
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request) {

        try {
            verificationService.verifyEmail(request.token());

            return ResponseEntity.ok(Map.of(
                    "message", "Email verified successfully"
            ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<Map<String, String>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {

        userService.resendVerificationEmail(request.email());

        return ResponseEntity.ok(Map.of(
                "message",
                "If eligible, a verification email will be sent."
        ));
    }

    @GetMapping("/me")
    public Map<String, String> currentUser(Principal principal) {

        return Map.of(
                "username", principal.getName()
        );
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {

        return Map.of(
                "token", token.getToken(),
                "headerName", token.getHeaderName()
        );
    }

    public record VerifyEmailRequest(
            @NotBlank
            @Size(min = 43, max = 43)
            String token
    ) {}

    public record ResendVerificationRequest(
            @NotBlank
            @Email
            @Size(max = 254)
            String email
    ) {}
}