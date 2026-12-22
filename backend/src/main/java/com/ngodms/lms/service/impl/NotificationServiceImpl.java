package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.response.NotificationResponse;
import com.ngodms.lms.model.Assignment;
import com.ngodms.lms.model.CourseEnrollment;
import com.ngodms.lms.model.Notification;
import com.ngodms.lms.repository.AssignmentRepository;
import com.ngodms.lms.repository.AssignmentSubmissionRepository;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.repository.NotificationRepository;
import com.ngodms.lms.service.interfaces.NotificationService;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Creates, reads, and marks notifications. Also contains the deadline scanner
 * called by DeadlineNotificationScheduler every hour.
 *
 * Key design:
 *   - create() is intentionally lightweight — no checks, just insert.
 *     The caller (CertificateServiceImpl etc.) is responsible for deciding
 *     when and what to notify.
 *   - createDeadlineNotifications() is idempotent: it checks whether a
 *     DEADLINE notification for the same assignment+user already exists
 *     today before inserting, so running it multiple times is safe.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void create(Long userId, String type, String title, String message, String link) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setLink(link);
        notificationRepository.save(n);
    }

    @Override
    public PagedResponse<NotificationResponse> getMyNotifications(Long userId, int page, int size) {
        // Clamp page size to prevent huge queries.
        int safeSize = Math.min(size, 100);
        Page<Notification> p = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, safeSize));
        PagedResponse<NotificationResponse> resp = new PagedResponse<>();
        resp.setContent(p.getContent().stream().map(this::toResponse).toList());
        resp.setPage(p.getNumber());
        resp.setSize(p.getSize());
        resp.setTotalElements(p.getTotalElements());
        resp.setTotalPages(p.getTotalPages());
        resp.setHasNext(p.hasNext());
        return resp;
    }

    @Override
    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public void markRead(Long notificationId, Long userId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        // A user can only mark their OWN notification as read.
        if (!n.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You can only mark your own notifications as read.");
        }
        n.setRead(true);
        notificationRepository.save(n);
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        // Single bulk UPDATE — far cheaper than loading every row.
        notificationRepository.markAllReadByUserId(userId);
    }

    /**
     * Scans for OPEN assignments due in the next 24 hours.
     * For each enrolled student who has not yet submitted, creates one
     * ASSIGNMENT_DEADLINE notification — but only if none was created today,
     * so repeated runs don't spam the student.
     */
    @Override
    @Transactional
    public void createDeadlineNotifications() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.plusHours(24);

        // Load all assignments — small dataset for most NGOs.
        List<Assignment> assignments = assignmentRepository.findAll().stream()
                .filter(a -> "OPEN".equals(a.getStatus()))
                .filter(a -> a.getDueDate() != null
                        && a.getDueDate().isAfter(now)
                        && a.getDueDate().isBefore(cutoff))
                .toList();

        int created = 0;
        for (Assignment assignment : assignments) {
            Long courseId = assignment.getCourse().getId();
            // All active students in this course.
            List<CourseEnrollment> enrollments = enrollmentRepository
                    .findByCourseId(courseId).stream()
                    .filter(e -> "ENROLLED".equals(e.getStatus()))
                    .toList();

            for (CourseEnrollment enrollment : enrollments) {
                Long studentId = enrollment.getUser().getId();

                // Skip if already submitted.
                if (submissionRepository.findByAssignmentIdAndStudentId(
                        assignment.getId(), studentId).isPresent()) {
                    continue;
                }

                // Skip if we already sent a deadline notification for this
                // assignment today (idempotency guard).
                boolean alreadyNotified = notificationRepository
                        .findByUserIdOrderByCreatedAtDesc(studentId, PageRequest.of(0, 100))
                        .getContent().stream()
                        .anyMatch(n -> "ASSIGNMENT_DEADLINE".equals(n.getType())
                                && n.getLink() != null
                                && n.getLink().contains("/assignments/" + assignment.getId())
                                && n.getCreatedAt() != null
                                && n.getCreatedAt().isAfter(now.toLocalDate().atStartOfDay()));

                if (!alreadyNotified) {
                    create(
                        studentId,
                        "ASSIGNMENT_DEADLINE",
                        "Assignment due soon: " + assignment.getTitle(),
                        "Your assignment \"" + assignment.getTitle()
                                + "\" in " + assignment.getCourse().getTitle()
                                + " is due in less than 24 hours.",
                        "/assignments/" + assignment.getId()
                    );
                    created++;
                }
            }
        }
        log.info("Deadline scan complete — {} notification(s) created.", created);
    }

    private NotificationResponse toResponse(Notification n) {
        NotificationResponse resp = new NotificationResponse();
        resp.setId(n.getId());
        resp.setType(n.getType());
        resp.setTitle(n.getTitle());
        resp.setMessage(n.getMessage());
        resp.setLink(n.getLink());
        resp.setRead(n.isRead());
        resp.setCreatedAt(n.getCreatedAt());
        return resp;
    }
}
