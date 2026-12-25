package com.ngodms.config.security;

import com.ngodms.user.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Creates and reads HS256-signed JWTs.
 *
 * Two token types (distinguished by the "typ" claim):
 *   ACCESS  — short-lived (24 h), used to call API endpoints.
 *   REFRESH — long-lived (7 days), only accepted at POST /api/auth/refresh.
 *
 * Every token carries: email (subject), userId, role, and typ.
 * All read methods return null/false instead of throwing on bad input.
 */
@Component
public class JwtUtil {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROLE    = "role";
    private static final String CLAIM_TYPE    = "typ";
    private static final String TYPE_ACCESS   = "access";
    private static final String TYPE_REFRESH  = "refresh";

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expirationMs;

    @Value("${jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    // HS256 signing key — must be at least 32 bytes; set JWT_SECRET in production.
    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user) {
        return buildToken(user, TYPE_ACCESS, expirationMs);
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, TYPE_REFRESH, refreshExpirationMs);
    }

    private String buildToken(User user, String type, long ttlMs) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + ttlMs);
        return Jwts.builder()
                .subject(user.getEmail())
                .claim(CLAIM_USER_ID, user.getId())
                .claim(CLAIM_ROLE, user.getRole())
                .claim(CLAIM_TYPE, type)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey())
                .compact();
    }

    // Parses and verifies the signature; throws on bad input.
    private Claims extractAllClaims(String token) {
        return Jwts.parser().verifyWith(signingKey()).build()
                .parseSignedClaims(token).getPayload();
    }

    // Null-safe wrapper — returns null instead of throwing.
    private Claims claimsOrNull(String token) {
        try { return extractAllClaims(token); }
        catch (Exception e) { return null; }
    }

    public String extractEmail(String token) {
        Claims c = claimsOrNull(token);
        return c == null ? null : c.getSubject();
    }

    public Date extractExpiration(String token) {
        Claims c = claimsOrNull(token);
        return c == null ? null : c.getExpiration();
    }

    public Long extractUserId(String token) {
        Claims c = claimsOrNull(token);
        if (c == null) return null;
        Object v = c.get(CLAIM_USER_ID);
        return v instanceof Number n ? n.longValue() : null;
    }

    public String extractRole(String token) {
        Claims c = claimsOrNull(token);
        return c == null ? null : c.get(CLAIM_ROLE, String.class);
    }

    public boolean isAccessToken(String token) {
        return TYPE_ACCESS.equals(tokenType(token));
    }

    public boolean isRefreshToken(String token) {
        return TYPE_REFRESH.equals(tokenType(token));
    }

    private String tokenType(String token) {
        Claims c = claimsOrNull(token);
        return c == null ? null : c.get(CLAIM_TYPE, String.class);
    }

    // Valid = correctly signed AND not yet expired.
    public boolean isTokenValid(String token) {
        Claims c = claimsOrNull(token);
        return c != null && c.getExpiration().after(new Date());
    }
}
