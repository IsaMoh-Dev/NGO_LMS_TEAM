package com.ngodms.lms.service.interfaces;

import com.ngodms.lms.dto.request.EnrollmentRequest;
import com.ngodms.lms.dto.response.EnrollmentResponse;

import java.util.List;

/**
 * ENROLLMENT service contract — the student/course lifecycle:
 * enroll -> (status changes) -> COMPLETED or unenroll.
 * The Impl enforces duplicates, reactivation of dropped rows, and the
 * course-status prerequisite for enrollment.
 */
public interface CourseEnrollmentService {

    List<EnrollmentResponse> getEnrollmentsByCourse(Long courseId);

    List<EnrollmentResponse> getEnrollmentsByUser(Long userId);

    EnrollmentResponse getEnrollmentById(Long id);

    EnrollmentResponse enroll(EnrollmentRequest request);

    EnrollmentResponse updateStatus(Long id, String status);

    void unenroll(Long id);
}
