package com.ngodms.config.security;

import com.ngodms.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private User user;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "unit-test-secret-that-is-definitely-long-enough");
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", 60_000L);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpirationMs", 600_000L);

        user = new User();
        ReflectionTestUtils.setField(user, "id", 42L);
        user.setEmail("student@example.org");
        user.setRole("STUDENT");
    }

    @Test
    void accessTokenCarriesIdentityClaimsAndType() {
        String token = jwtUtil.generateAccessToken(user);

        assertTrue(jwtUtil.isTokenValid(token));
        assertTrue(jwtUtil.isAccessToken(token));
        assertFalse(jwtUtil.isRefreshToken(token));
        assertEquals("student@example.org", jwtUtil.extractEmail(token));
        assertEquals(42L, jwtUtil.extractUserId(token));
        assertEquals("STUDENT", jwtUtil.extractRole(token));
    }

    @Test
    void refreshTokenIsDistinctFromAccessToken() {
        String token = jwtUtil.generateRefreshToken(user);

        assertTrue(jwtUtil.isTokenValid(token));
        assertTrue(jwtUtil.isRefreshToken(token));
        assertFalse(jwtUtil.isAccessToken(token));
    }

    @Test
    void malformedTokenIsRejected() {
        assertFalse(jwtUtil.isTokenValid("not-a-token"));
        assertFalse(jwtUtil.isAccessToken("not-a-token"));
        assertNull(jwtUtil.extractUserId("not-a-token"));
    }

    @Test
    void legacyRolesMapToCanonicalAuthorities() {
        // Same package as UserDetailsServiceImpl so canonicalRole() is accessible.
        assertEquals("ADMIN",      UserDetailsServiceImpl.canonicalRole("MANAGER"));
        assertEquals("STUDENT",    UserDetailsServiceImpl.canonicalRole("TEACHER"));
        assertEquals("STUDENT",    UserDetailsServiceImpl.canonicalRole("USER"));
        assertEquals("ADMIN",      UserDetailsServiceImpl.canonicalRole("ADMIN"));
        assertEquals("INSTRUCTOR", UserDetailsServiceImpl.canonicalRole("INSTRUCTOR"));
        assertEquals("STUDENT",    UserDetailsServiceImpl.canonicalRole(null));
    }
}
