package com.ngodms.lms.repository;

import com.ngodms.lms.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Attendance data access; status-keyed counts back the course and overall attendance rates. */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByCourseId(Long courseId);

    List<Attendance> findByUserId(Long userId);

    List<Attendance> findByCourseIdAndSessionDate(Long courseId, LocalDate sessionDate);

    Optional<Attendance> findByCourseIdAndUserIdAndSessionDate(Long courseId, Long userId, LocalDate sessionDate);

    long countByCourseId(Long courseId);

    long countByCourseIdAndStatus(Long courseId, String status);

    long countByStatus(String status);

    @Modifying
    void deleteByCourseId(Long courseId);

    @Modifying
    void deleteByUserId(Long userId);
}
