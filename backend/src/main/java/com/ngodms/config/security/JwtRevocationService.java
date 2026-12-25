package com.ngodms.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory blacklist of revoked tokens.
 * Used to block a token immediately (e.g. after a password change)
 * without waiting for it to naturally expire.
 *
 * Note: this is per-JVM only. For multi-instance deployments, replace with Redis.
 */
@Service
@RequiredArgsConstructor
public class JwtRevocationService {

    // Start pruning expired entries once the map reaches this size.
    private static final int PRUNE_THRESHOLD = 1000;

    private final JwtUtil jwtUtil;

    // token → its expiry time
    private final Map<String, Date> revokedTokens = new ConcurrentHashMap<>();

    /** Adds the token to the blacklist. Null, blank or unparseable tokens are ignored. */
    public void revoke(String token) {
        if (token == null || token.isBlank()) return;
        try {
            revokedTokens.put(token, jwtUtil.extractExpiration(token));
        } catch (Exception ignored) {
            // Unparseable tokens can't be used anyway.
        }
        if (revokedTokens.size() > PRUNE_THRESHOLD) pruneExpired();
    }

    /** Returns true if the token is blacklisted and not yet expired. */
    public boolean isRevoked(String token) {
        Date expiry = revokedTokens.get(token);
        if (expiry == null) return false;
        // Safe to remove: JwtUtil already blocks expired tokens at validation time.
        if (expiry.before(new Date())) {
            revokedTokens.remove(token);
            return false;
        }
        return true;
    }

    /** Removes all entries whose tokens have already expired. */
    private void pruneExpired() {
        Date now = new Date();
        revokedTokens.entrySet().removeIf(e -> e.getValue().before(now));
    }
}
