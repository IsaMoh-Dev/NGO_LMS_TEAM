package com.ngodms.user.repository;

import com.ngodms.user.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/** Password-reset token data access. */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByCodeAndUsedFalse(String code);

    /** Cleans up all expired or already-used tokens (call before issuing a new one). */
    @Modifying
    @Query("delete from PasswordResetToken t where t.user.id = :userId")
    void deleteByUserId(Long userId);

    /** Maintenance: remove tokens that expired more than a day ago. */
    @Modifying
    @Query("delete from PasswordResetToken t where t.expiresAt < :cutoff")
    void deleteExpiredBefore(LocalDateTime cutoff);
}
