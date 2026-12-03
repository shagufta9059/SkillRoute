package com.Blogging.BloggingProject.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthRateLimiter {

    private static final long WINDOW_MS = 60_000;
    private static final int MAX_ENTRIES = 10_000;

    private final Map<String, RequestWindow> requests =
            new HashMap<>();

    public synchronized boolean allow(String key, int limit) {

        long now = System.currentTimeMillis();

        requests.entrySet().removeIf(entry ->
                now - entry.getValue().startedAt >= WINDOW_MS);

        RequestWindow window = requests.get(key);

        if (window == null) {

            if (requests.size() >= MAX_ENTRIES) {
                return false;
            }

            requests.put(key, new RequestWindow(now));
            return true;
        }

        if (window.count >= limit) {
            return false;
        }

        window.count++;

        return true;
    }

    private static class RequestWindow {

        private final long startedAt;
        private int count = 1;

        private RequestWindow(long startedAt) {
            this.startedAt = startedAt;
        }
    }
}