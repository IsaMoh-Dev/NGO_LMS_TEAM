package com.ngodms.config;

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
 * Creates and verifies the HS256-signed JSON Web Tokens used for authentication.
 *
 * Token design:
 * - The subject is the user's email; userId and role are also carried as claims so
 *   callers can identify the principal without an extra database round-trip.
 * - Two token kinds exist, distinguished by the "typ" claim: short-lived ACCESS
 *   tokens authenticate API calls, long-lived REFRESH tokens are only exchangeable
 *   at POST /api/auth/refresh. A refresh token can therefore never authorize a call.
 *
 * All read helpers are null-safe (or return false) for malformed, unsigned, or
 * expired input; callers never need to catch jjwt parser exceptions.
 */
@Component
public class JwtUtil {

    // Claim names embedded in every token we issue.
    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_TYPE = "typ";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    @Value("${jwt.secret}")
    private String secret;

    /** Access-token lifetime in milliseconds (jwt.expiration property). */
    @Value("${jwt.expiration}")
    private long expirationMs;

    /** Refresh-token lifetime in milliseconds (jwt.refresh-expiration-ms property). */
    @Value("${jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    /** HMAC-SHA signing key; jjwt requires a secret of at least 32 bytes (256 bits). */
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
        Date now = new Date();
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

    /** Parses and signature-verifies a token; throws on malformed or forged input. */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Null-safe variant used by every public reader below. */
    private Claims claimsOrNull(String token) {
        try {
            return extractAllClaims(token);
        } catch (Exception e) {
            return null;
        }
    }

    public String extractEmail(String token) {
        Claims claims = claimsOrNull(token);
        return claims == null ? null : claims.getSubject();
    }

    public Date extractExpiration(String token) {
        Claims claims = claimsOrNull(token);
        return claims == null ? null : claims.getExpiration();
    }

    public Long extractUserId(String token) {
        Claims claims = claimsOrNull(token);
        if (claims == null) {
            return null;
        }
        Object value = claims.get(CLAIM_USER_ID);
        return value instanceof Number number ? number.longValue() : null;
    }

    public String extractRole(String token) {
        Claims claims = claimsOrNull(token);
        return claims == null ? null : claims.get(CLAIM_ROLE, String.class);
    }

    public boolean isAccessToken(String token) {
        return TYPE_ACCESS.equals(tokenType(token));
    }

    public boolean isRefreshToken(String token) {
        return TYPE_REFRESH.equals(tokenType(token));
    }

    private String tokenType(String token) {
        Claims claims = claimsOrNull(token);
        return claims == null ? null : claims.get(CLAIM_TYPE, String.class);
    }

    /** Valid means correctly signed AND not yet expired; anything else is false. */
    public boolean isTokenValid(String token) {
        Claims claims = claimsOrNull(token);
        return claims != null && claims.getExpiration().after(new Date());
    }
}
