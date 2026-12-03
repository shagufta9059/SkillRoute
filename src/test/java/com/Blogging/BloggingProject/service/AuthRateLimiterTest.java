package com.Blogging.BloggingProject.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthRateLimiterTest {

    private AuthRateLimiter rateLimiter;

    @BeforeEach
    void setup() {
        rateLimiter = new AuthRateLimiter();
    }

    @Test
    void allowsRequestsWithinLimit() {

        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimiter.allow("register:ip1", 5));
        }
    }

    @Test
    void blocksRequestsAboveLimit() {

        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimiter.allow("register:ip1", 5));
        }

        assertFalse(rateLimiter.allow("register:ip1", 5));
    }

    @Test
    void keepsDifferentIpAddressesSeparate() {

        assertTrue(rateLimiter.allow("register:ip1", 1));
        assertFalse(rateLimiter.allow("register:ip1", 1));

        assertTrue(rateLimiter.allow("register:ip2", 1));
    }

    @Test
    void keepsDifferentActionsSeparate() {

        assertTrue(rateLimiter.allow("register:ip1", 1));
        assertFalse(rateLimiter.allow("register:ip1", 1));

        assertTrue(rateLimiter.allow("resend:ip1", 1));
        assertTrue(rateLimiter.allow("login:ip1", 1));
    }
}