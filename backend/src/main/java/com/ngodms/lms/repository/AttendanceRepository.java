package com.ngodms.lms.repository;

import com.ngodms.lms.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * ATTENDANCE repository.
 *
 * Study note: the three-field finder mirrors the UNIQUE constraint
 * (course + user + session_date) — that is what makes the mark-attendance
 * UPSERT possible: first try to find the existing row, update it or insert.
 *
 * countByCourseIdAndStatus feeds the attendance RATE: count of PRESENT/LATE
 * rows divided by all rows for the course.
 */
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
