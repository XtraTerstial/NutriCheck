package com.nutricheck.service;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimiterServiceTest {

    @Test
    void allowsOnlyTwoRequestsPerWindow() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        RateLimiterService service = new RateLimiterService(clock);

        assertTrue(service.isAllowed("127.0.0.1"));
        assertTrue(service.isAllowed("127.0.0.1"));
        assertFalse(service.isAllowed("127.0.0.1"));
    }

    @Test
    void allowsRequestsAgainAfterFiveMinutes() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        RateLimiterService service = new RateLimiterService(clock);

        assertTrue(service.isAllowed("127.0.0.1"));
        assertTrue(service.isAllowed("127.0.0.1"));
        assertFalse(service.isAllowed("127.0.0.1"));

        clock.setInstant(Instant.parse("2026-01-01T00:05:01Z"));

        assertTrue(service.isAllowed("127.0.0.1"));
    }

    static class MutableClock extends Clock {

        private Instant instant;

        MutableClock(Instant initialInstant) {
            this.instant = initialInstant;
        }

        void setInstant(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
