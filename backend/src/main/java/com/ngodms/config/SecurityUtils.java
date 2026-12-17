package com.ngodms.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Static helpers for asking about the CURRENT request's authenticated principal
 * and its role. Controllers and services use these instead of touching
 * SecurityContextHolder directly.
 *
 * Thread-safety note: the security context is thread-local, so these helpers are
 * meaningful only while executing on the request thread (filters, controllers,
 * services called from them) — never from background jobs.
 */
public final class SecurityUtils {

    /**
     * Roles treated as staff for content-authority decisions. Includes the legacy
     * MANAGER name as defense-in-depth: authorities are canonicalized by
     * UserDetailsServiceImpl, but any authority still minted from a raw legacy role
     * must classify as staff rather than as a learner.
     */
    private static final String[] STAFF_ROLES = {"ADMIN", "MANAGER", "INSTRUCTOR"};

    private SecurityUtils() {
    }

    /** Email acting as the principal's username; null when not authenticated. */
    public static String currentEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        return auth.getName();
    }

    /**
     * True when the caller holds ANY of the given roles. Compares against the
     * "ROLE_<name>" authority shape produced by UserDetailsServiceImpl — the same
     * shape required by hasRole()/hasAnyRole() in @PreAuthorize checks.
     */
    public static boolean hasAnyRole(String... roles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        for (String role : roles) {
            String expected = "ROLE_" + role;
            boolean has = auth.getAuthorities().stream()
                    .anyMatch(a -> expected.equals(a.getAuthority()));
            if (has) {
                return true;
            }
        }
        return false;
    }

    /** True for ADMIN, MANAGER, TEACHER and INSTRUCTOR accounts. */
    public static boolean isStaff() {
        return hasAnyRole(STAFF_ROLES);
    }

    /**
     * True for STUDENT and any other non-staff account. Defined as "not staff" on
     * purpose so unknown or future roles fail closed: they get learner-level access
     * and have request payloads bound to their own user id.
     */
    public static boolean isStudent() {
        return !isStaff();
    }
}
