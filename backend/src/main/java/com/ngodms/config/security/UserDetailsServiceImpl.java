package com.ngodms.config.security;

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
 * Loads a user by email and converts their role into a Spring Security authority.
 * Called on every authenticated request (by JwtAuthFilter) and during login.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // Deactivated accounts are treated as unknown — same error, no information leak.
        if (Boolean.FALSE.equals(user.getActive())) {
            throw new UsernameNotFoundException("User not found: " + email);
        }

        // Fully qualified because our domain class is also named "User".
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())                              // BCrypt hash
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + canonicalRole(user.getRole()))))
                .build();
    }

    /**
     * Maps any role string to ADMIN, INSTRUCTOR or STUDENT.
     * MANAGER → ADMIN (legacy). Unknown/null → STUDENT (least privilege).
     */
    static String canonicalRole(String role) {
        if (role == null) return "STUDENT";
        return switch (role.trim().toUpperCase()) {
            case "ADMIN", "MANAGER" -> "ADMIN";
            case "INSTRUCTOR"       -> "INSTRUCTOR";
            default                 -> "STUDENT";
        };
    }
}
