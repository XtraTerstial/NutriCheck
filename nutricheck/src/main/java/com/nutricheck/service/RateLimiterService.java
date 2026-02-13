package com.nutricheck.service;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private static final int MAX_REQUESTS = 2;
    private static final Duration WINDOW = Duration.ofMinutes(5);

    private final Map<String, Deque<Instant>> requestLog = new ConcurrentHashMap<>();
    private final Clock clock;

    public RateLimiterService() {
        this(Clock.systemUTC());
    }

    RateLimiterService(Clock clock) {
        this.clock = clock;
    }

    public boolean isAllowed(String clientKey) {
        Deque<Instant> timestamps = requestLog.computeIfAbsent(clientKey, key -> new ArrayDeque<>());

        synchronized (timestamps) {
            Instant now = Instant.now(clock);
            Instant threshold = now.minus(WINDOW);

            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(threshold)) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= MAX_REQUESTS) {
                return false;
            }

            timestamps.addLast(now);
            return true;
        }
    }
}
