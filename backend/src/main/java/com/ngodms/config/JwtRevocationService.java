package com.ngodms.config;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory deny-list of individual JWTs, consulted by JwtAuthFilter on every
 * request. Its purpose is immediate invalidation of a known token — today the
 * token presented alongside a password change — without waiting for its expiry.
 *
 * Operational notes:
 * - Bound on growth: entries are dropped at their own token expiry, so the map
 *   only ever holds still-valid revoked tokens.
 * - Scope: the registry lives in this JVM. In a multi-instance deployment, back
 *   it with a shared store (e.g., Redis) so revocation applies cluster-wide.
 */
@Service
@RequiredArgsConstructor
public class JwtRevocationService {

    // Housekeeping trigger, not a capacity limit: pruning is amortized over inserts.
    private static final int PRUNE_THRESHOLD = 1000;

    private final JwtUtil jwtUtil;

    /** Token -> that token's own expiration moment. */
    private final Map<String, Date> revokedTokens = new ConcurrentHashMap<>();

    /**
     * Blacklists a token. Null/blank input is tolerated because callers pass the
     * optional Authorization header through unchanged; unparseable tokens are
     * skipped since they can never authenticate anything anyway.
     */
    public void revoke(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        try {
            revokedTokens.put(token, jwtUtil.extractExpiration(token));
        } catch (Exception ignored) {
            // Unparseable tokens cannot be replayed anyway.
        }
        if (revokedTokens.size() > PRUNE_THRESHOLD) {
            pruneExpired();
        }
    }

    /**
     * Reports whether the exact token is still actively revoked. An entry found
     * past its expiry is deleted and reported as not revoked — that is safe by
     * design, because JwtUtil already rejects expired tokens during validation,
     * so the entry protects nothing at that point.
     */
    public boolean isRevoked(String token) {
        Date expiry = revokedTokens.get(token);
        if (expiry == null) {
            return false;
        }
        if (expiry.before(new Date())) {
            revokedTokens.remove(token);
            return false;
        }
        return true;
    }

    /** Drops every entry whose token has already expired. */
    private void pruneExpired() {
        Date now = new Date();
        revokedTokens.entrySet().removeIf(e -> e.getValue().before(now));
    }
}
