package com.ngodms.config.security;

import com.ngodms.common.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory rate limiter — blocks an IP or email after too many
 * failures within a rolling time window.
 *
 * Used on /login and /forgot-password to prevent brute-force and
 * account enumeration attacks. 10 failures per minute per key → 1-minute lockout.
 *
 * Production note: like JwtRevocationService this is per-JVM. For multi-instance
 * deployments replace the ConcurrentHashMap with a Redis counter (INCR + EXPIRE).
 */
@Component
public class RateLimiter {

    private static final int MAX_ATTEMPTS = 10;
    private static final long WINDOW_SECONDS = 60;

    // key → [attempt count, window-start epoch-second]
    private final Map<String, long[]> attempts = new ConcurrentHashMap<>();

    /**
     * Records one failed attempt for the key (email or IP).
     * Throws BadRequestException if the limit has been reached.
     */
    public void recordFailure(String key) {
        long now = Instant.now().getEpochSecond();
        long[] entry = attempts.compute(key, (k, v) -> {
            if (v == null || now - v[1] > WINDOW_SECONDS) {
                // No prior entry or window has expired — start fresh.
                return new long[]{1, now};
            }
            v[0]++;
            return v;
        });
        if (entry[0] >= MAX_ATTEMPTS) {
            long remaining = WINDOW_SECONDS - (now - entry[1]);
            throw new BadRequestException(
                    "Too many attempts. Please try again in " + remaining + " seconds.");
        }
    }

    /** Clears the counter on a successful action (e.g. successful login). */
    public void reset(String key) {
        attempts.remove(key);
    }

    /** Throws if this key is currently over the limit without recording a new attempt. */
    public void checkLimit(String key) {
        long now = Instant.now().getEpochSecond();
        long[] entry = attempts.get(key);
        if (entry != null && now - entry[1] <= WINDOW_SECONDS && entry[0] >= MAX_ATTEMPTS) {
            long remaining = WINDOW_SECONDS - (now - entry[1]);
            throw new BadRequestException(
                    "Too many attempts. Please try again in " + remaining + " seconds.");
        }
    }
}
