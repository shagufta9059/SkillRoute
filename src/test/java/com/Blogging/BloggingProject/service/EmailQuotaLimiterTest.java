package com.Blogging.BloggingProject.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailQuotaLimiterTest {

    private EmailQuotaLimiter quotaLimiter;

    @BeforeEach
    void setup() {
        quotaLimiter = new EmailQuotaLimiter();
    }

    @Test
    void allowsEmailsWithinDailyLimit() {

        for (int i = 0; i < 250; i++) {
            assertTrue(quotaLimiter.allowEmail());
        }
    }

    @Test
    void blocksEmailsAboveDailyLimit() {

        for (int i = 0; i < 250; i++) {
            assertTrue(quotaLimiter.allowEmail());
        }

        assertFalse(quotaLimiter.allowEmail());
    }

    @Test
    void continuesBlockingAfterQuotaIsReached() {

        for (int i = 0; i < 250; i++) {
            assertTrue(quotaLimiter.allowEmail());
        }

        for (int i = 0; i < 10; i++) {
            assertFalse(quotaLimiter.allowEmail());
        }
    }
}