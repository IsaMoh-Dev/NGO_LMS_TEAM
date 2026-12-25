package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.lms.dto.request.EnrollmentRequest;
import com.ngodms.lms.dto.response.EnrollmentResponse;
import com.ngodms.lms.model.Course;
import com.ngodms.lms.model.CourseEnrollment;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.service.interfaces.CourseEnrollmentService;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.lms.service.interfaces.NotificationService;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Handles enrollment, status transitions, and soft-delete unenrollment.
 *
 * Key rule — the unique constraint (course + student):
 *   Each student can only have ONE row per course ever.
 *   "Drop" sets status=DROPPED (not delete).
 *   "Re-enroll" reactivates the same row (not a new one).
 *   This keeps history and prevents duplicate rows.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseEnrollmentServiceImpl implements CourseEnrollmentService {

    // Only these statuses are accepted — prevents garbage values in the DB
    private static final Set<String> ALLOWED_STATUSES = Set.of("ENROLLED", "COMPLETED", "DROPPED");

    private final CourseEnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    public List<EnrollmentResponse> getEnrollmentsByCourse(Long courseId) {
        courseService.findCourseOrThrow(courseId);
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<EnrollmentResponse> getEnrollmentsByUser(Long userId) {
        return enrollmentRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public EnrollmentResponse getEnrollmentById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public EnrollmentResponse enroll(EnrollmentRequest request) {
        Course course = courseService.findCourseOrThrow(request.getCourseId());
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        CourseEnrollment existing = enrollmentRepository
                .findByCourseIdAndUserId(request.getCourseId(), request.getUserId())
                .orElse(null);

        if (existing != null) {
            if (!"DROPPED".equals(existing.getStatus())) {
                throw new BadRequestException(
                        "User " + request.getUserId() + " is already enrolled in course " + request.getCourseId());
            }
            // Re-enrollment after a drop: reactivate the existing row so the
            // course/user unique constraint is respected.
            existing.setStatus("ENROLLED");
            existing.setEnrollmentDate(LocalDate.now());
            existing.setCompletionDate(null);
            EnrollmentResponse resp = toResponse(enrollmentRepository.save(existing));
            // Also notify on re-enrollment.
            notificationService.create(
                    user.getId(),
                    "ENROLLED",
                    "Re-enrolled in: " + course.getTitle(),
                    "You have been re-enrolled in \"" + course.getTitle() + "\".",
                    "/courses/" + course.getId()
            );
            return resp;
        }

        CourseEnrollment enrollment = new CourseEnrollment();
        enrollment.setCourse(course);
        enrollment.setUser(user);
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setStatus("ENROLLED");

        try {
            EnrollmentResponse resp = toResponse(enrollmentRepository.save(enrollment));
            // Welcome notification for the newly enrolled student.
            notificationService.create(
                    user.getId(),
                    "ENROLLED",
                    "Enrolled in: " + course.getTitle(),
                    "You have been successfully enrolled in \"" + course.getTitle() + "\".",
                    "/courses/" + course.getId()
            );
            return resp;
        } catch (DataIntegrityViolationException e) {
            // Covers the concurrent-request window where the exists-check passes for
            // two requests but the uq_course_user constraint rejects the second insert.
            throw new BadRequestException(
                    "User " + request.getUserId() + " is already enrolled in course " + request.getCourseId());
        }
    }

    @Override
    @Transactional
    public EnrollmentResponse updateStatus(Long id, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new BadRequestException(
                    "Unsupported enrollment status: " + status + ". Allowed values: ENROLLED, COMPLETED, DROPPED.");
        }

        CourseEnrollment enrollment = findOrThrow(id);
        enrollment.setStatus(normalized);
        // Keep the completion date consistent with the status.
        enrollment.setCompletionDate("COMPLETED".equals(normalized) ? LocalDate.now() : null);
        EnrollmentResponse resp = toResponse(enrollmentRepository.save(enrollment));
        // Notify the student when their course is marked as completed.
        if ("COMPLETED".equals(normalized)) {
            notificationService.create(
                    enrollment.getUser().getId(),
                    "ENROLLMENT_COMPLETED",
                    "Course completed: " + enrollment.getCourse().getTitle(),
                    "Congratulations! You have completed \"" + enrollment.getCourse().getTitle() + "\".",
                    "/courses/" + enrollment.getCourse().getId()
            );
        }
        return resp;
    }

    /**
     * Soft-deletes the enrollment (status DROPPED) so history is preserved and the
     * user can re-enroll later without violating the course/user unique constraint.
     */
    @Override
    @Transactional
    public void unenroll(Long id) {
        CourseEnrollment enrollment = findOrThrow(id);
        enrollment.setStatus("DROPPED");
        enrollmentRepository.save(enrollment);
    }

    private CourseEnrollment findOrThrow(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", id));
    }

    private EnrollmentResponse toResponse(CourseEnrollment e) {
        EnrollmentResponse resp = new EnrollmentResponse();
        resp.setId(e.getId());
        resp.setCourseId(e.getCourse().getId());
        resp.setCourseTitle(e.getCourse().getTitle());
        resp.setUserId(e.getUser().getId());
        resp.setUserName(e.getUser().getFullName());
        resp.setEnrollmentDate(e.getEnrollmentDate());
        resp.setStatus(e.getStatus());
        resp.setCompletionDate(e.getCompletionDate());
        return resp;
    }
}
