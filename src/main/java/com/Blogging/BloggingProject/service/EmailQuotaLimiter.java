package com.Blogging.BloggingProject.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;

@Service
public class EmailQuotaLimiter {

    private static final int DAILY_LIMIT = 250;

    private final Deque<Instant> attempts =
            new ArrayDeque<>();

    public synchronized boolean allowEmail() {

        Instant now = Instant.now();

        Instant cutoff = now.minus(Duration.ofHours(24));

        while (!attempts.isEmpty() &&
                !attempts.peekFirst().isAfter(cutoff)) {

            attempts.removeFirst();
        }

        if (attempts.size() >= DAILY_LIMIT) {
            return false;
        }

        attempts.addLast(now);

        return true;
    }
}