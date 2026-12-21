package com.ngodms.lms.repository;

import com.ngodms.lms.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * CERTIFICATE repository.
 *
 * Study note: existsByCourseIdAndUserId enforces "one certificate per
 * student per course" together with the DB unique constraint — the service
 * checks first (friendly error), the database guarantees it (race-safe).
 */
@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    List<Certificate> findByCourseId(Long courseId);

    List<Certificate> findByUserId(Long userId);

    Optional<Certificate> findBySerialNumber(String serialNumber);

    boolean existsByCourseIdAndUserId(Long courseId, Long userId);

    @Modifying
    void deleteByCourseId(Long courseId);

    @Modifying
    void deleteByUserId(Long userId);
}
