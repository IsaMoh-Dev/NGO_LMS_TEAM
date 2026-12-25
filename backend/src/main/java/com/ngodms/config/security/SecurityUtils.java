package com.ngodms.config.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Static shortcuts for reading the current caller's identity and role.
 * Valid only on the request thread — not safe to call from background tasks.
 */
public final class SecurityUtils {

    // Canonical staff roles. MANAGER is intentionally excluded: UserDetailsServiceImpl
    // converts MANAGER → ADMIN at login time, so the authority is always ROLE_ADMIN.
    // Including MANAGER here would check for ROLE_MANAGER which can never exist.
    private static final String[] STAFF_ROLES = {"ADMIN", "INSTRUCTOR"};

    private SecurityUtils() {}

    /** Returns the caller's email, or null if not authenticated. */
    public static String currentEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth == null || !auth.isAuthenticated()) ? null : auth.getName();
    }

    /** Returns true if the caller holds any of the given roles. */
    public static boolean hasAnyRole(String... roles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        for (String role : roles) {
            String expected = "ROLE_" + role;
            if (auth.getAuthorities().stream().anyMatch(a -> expected.equals(a.getAuthority()))) {
                return true;
            }
        }
        return false;
    }

    /** True for ADMIN and INSTRUCTOR accounts. */
    public static boolean isStaff() {
        return hasAnyRole(STAFF_ROLES);
    }

    /**
     * True for STUDENT and any unknown role.
     * Defined as "not staff" so unrecognised roles default to learner access.
     */
    public static boolean isStudent() {
        return !isStaff();
    }
}
