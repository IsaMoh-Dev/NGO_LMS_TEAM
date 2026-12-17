package com.ngodms.user.service;

import com.ngodms.config.SecurityUtils;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolves the CURRENT request's authenticated principal into its domain User
 * entity. Quiz, enrollment, attendance and certificate controllers call this to
 * bind student requests to the caller's own account, so user identifiers supplied
 * in request bodies are never trusted for identity decisions.
 */
@Service
@RequiredArgsConstructor
// Read-only: the only operation is a single email lookup.
@Transactional(readOnly = true)
public class CurrentUserService {

    private final UserRepository userRepository;

    /**
     * Resolves the User entity behind the current JWT principal. Both failure paths
     * are safety nets on routes that are already authenticated and therefore report
     * as access failures (HTTP 403, mapped by GlobalExceptionHandler) rather than as
     * client-input problems; the account-active check itself is enforced earlier,
     * in UserDetailsServiceImpl, before this lookup can ever succeed.
     */
    public User requireCurrentUser() {
        String email = SecurityUtils.currentEmail();
        if (email == null) {
            throw new AccessDeniedException("No authenticated account found.");
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Authenticated account no longer exists."));
    }
}
