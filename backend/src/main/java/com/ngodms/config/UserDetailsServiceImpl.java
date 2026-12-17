package com.ngodms.config;

import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Resolves an email to the Spring Security principal, and is the single place where
 * a stored role string becomes an authority. Called by both the login flow (DAO
 * authentication provider) and every authenticated request (JWT auth filter).
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // Deactivated accounts must not keep authenticating with outstanding tokens:
        // treat them exactly like unknown emails so the JWT filter stays unauthenticated
        // and the security chain returns the standard unauthorized response.
        if (Boolean.FALSE.equals(user.getActive())) {
            throw new UsernameNotFoundException("User not found: " + email);
        }

        // Spring's principal builder type; fully qualified because the domain model
        // is ALSO named User and is imported above.
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                // Password is the stored BCrypt hash; the DAO provider compares it
                // through the PasswordEncoder, never in plain text.
                .password(user.getPassword())
                // The "ROLE_" prefix is required: hasRole()/hasAnyRole() checks in
                // controllers match against authorities of exactly this shape.
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + canonicalRole(user.getRole()))))
                .build();
    }

    /**
     * Maps role names onto the canonical ADMIN / INSTRUCTOR / STUDENT taxonomy.
     * The legacy MANAGER value still maps to ADMIN so pre-existing accounts keep
     * working; anything else unknown — including null — collapses to STUDENT,
     * the least-privileged default.
     */
    static String canonicalRole(String role) {
        if (role == null) {
            return "STUDENT";
        }
        return switch (role.trim().toUpperCase()) {
            case "ADMIN", "MANAGER" -> "ADMIN";
            case "INSTRUCTOR" -> "INSTRUCTOR";
            default -> "STUDENT";
        };
    }
}
