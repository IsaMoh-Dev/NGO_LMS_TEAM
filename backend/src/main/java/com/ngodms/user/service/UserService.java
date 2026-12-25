package com.ngodms.user.service;

import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.lms.repository.AttendanceRepository;
import com.ngodms.lms.repository.CertificateRepository;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.repository.CourseRepository;
import com.ngodms.lms.repository.AssignmentSubmissionRepository;
import com.ngodms.lms.repository.DiscussionPostRepository;
import com.ngodms.lms.repository.DiscussionThreadRepository;
import com.ngodms.lms.repository.NotificationRepository;
import com.ngodms.lms.repository.QuizAttemptAnswerRepository;
import com.ngodms.lms.repository.QuizAttemptRepository;
import com.ngodms.user.dto.UserRequest;
import com.ngodms.user.dto.UserResponse;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.PasswordResetTokenRepository;
import com.ngodms.user.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * ADMIN-driven account management: paged listing with role filtering, creation,
 * partial updates, and FK-safe deletion.
 *
 * Valid roles: ADMIN, INSTRUCTOR, STUDENT.
 * The legacy MANAGER spelling is still accepted as an alias for ADMIN.
 *
 * "FK-safe deletion" = when deleting a user, the service manually deletes all
 * rows in other tables that reference this user (quiz answers, attempts,
 * enrollments, attendance, certificates, submissions) BEFORE deleting the user.
 * Without this, the database would reject the delete with a FK constraint error.
 */
@Service
@Transactional(readOnly = true)
public class UserService {

    /** The three valid roles. MANAGER is the only accepted legacy spelling (→ ADMIN). */
    private static final Set<String> CANONICAL_ROLES = Set.of("ADMIN", "INSTRUCTOR", "STUDENT");

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAttemptAnswerRepository answerRepository;
    private final AttendanceRepository attendanceRepository;
    private final CertificateRepository certificateRepository;
    private final AssignmentSubmissionRepository assignmentSubmissionRepository;
    private final DiscussionPostRepository discussionPostRepository;
    private final DiscussionThreadRepository discussionThreadRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       CourseRepository courseRepository,
                       CourseEnrollmentRepository enrollmentRepository,
                       QuizAttemptRepository attemptRepository,
                       QuizAttemptAnswerRepository answerRepository,
                       AttendanceRepository attendanceRepository,
                       CertificateRepository certificateRepository,
                       AssignmentSubmissionRepository assignmentSubmissionRepository,
                       DiscussionPostRepository discussionPostRepository,
                       DiscussionThreadRepository discussionThreadRepository,
                       NotificationRepository notificationRepository,
                       PasswordResetTokenRepository resetTokenRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.attendanceRepository = attendanceRepository;
        this.certificateRepository = certificateRepository;
        this.assignmentSubmissionRepository = assignmentSubmissionRepository;
        this.discussionPostRepository = discussionPostRepository;
        this.discussionThreadRepository = discussionThreadRepository;
        this.notificationRepository = notificationRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public PagedResponse<UserResponse> getAllUsers(String role, Pageable pageable) {
        Page<com.ngodms.user.model.User> page = role != null
                ? userRepository.findByRole(normalizeRole(role), pageable)
                : userRepository.findAll(pageable);
        PagedResponse<UserResponse> resp = new PagedResponse<>();
        resp.setContent(page.getContent().stream().map(UserResponse::from).toList());
        resp.setPage(page.getNumber());
        resp.setSize(page.getSize());
        resp.setTotalElements(page.getTotalElements());
        resp.setTotalPages(page.getTotalPages());
        resp.setHasNext(page.hasNext());
        return resp;
    }

    public UserResponse getUserById(Long id) {
        return UserResponse.from(findOrThrow(id));
    }

    /** Returns the profile of the currently authenticated caller. */
    public UserResponse getMyProfile(String email) {
        return UserResponse.from(userRepository.findByEmail(email)
                .orElseThrow(() -> new com.ngodms.common.exception.ResourceNotFoundException(
                        "Account not found.")));
    }

    /**
     * Updates only the caller's own fullName and phoneNumber. Email and role changes
     * require admin access and go through updateUser().
     */
    @Transactional
    public UserResponse updateMyProfile(String email, UserRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new com.ngodms.common.exception.ResourceNotFoundException(
                        "Account not found."));
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getProfileImageUrl() != null) user.setProfileImageUrl(request.getProfileImageUrl());
        if (request.getOrganization() != null) user.setOrganization(request.getOrganization());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse createUser(UserRequest request) {
        if (request.getFullName() == null || request.getFullName().isBlank()) {
            throw new BadRequestException("Full name is required.");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BadRequestException("Email is required.");
        }
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("A user with this email already exists.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadRequestException("Password is required when creating a user.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(normalizeRole(request.getRole()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setBio(request.getBio());
        user.setProfileImageUrl(request.getProfileImageUrl());
        user.setOrganization(request.getOrganization());
        user.setActive(request.getActive() == null || request.getActive());
        return persist(user, "A user with this email already exists.");
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = findOrThrow(id);

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getEmail() != null) {
            String email = normalizeEmail(request.getEmail());
            if (!email.equalsIgnoreCase(user.getEmail())
                    && userRepository.existsByEmail(email)) {
                throw new BadRequestException("Another user already uses that email.");
            }
            user.setEmail(email);
        }
        if (request.getRole() != null) {
            user.setRole(normalizeRole(request.getRole()));
        }
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getProfileImageUrl() != null) user.setProfileImageUrl(request.getProfileImageUrl());
        if (request.getOrganization() != null) user.setOrganization(request.getOrganization());
        if (request.getActive() != null) user.setActive(request.getActive());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        return persist(user, "Another user already uses that email.");
    }

    /**
     * Deletes the account and every row that references it, so no FK constraint is
     * violated: quiz attempts, enrollments, and finally the course instructor links
     * (courses are kept, with their instructor cleared).
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = findOrThrow(id);

        // Answers reference attempts, so remove them before the attempts themselves.
        // Attendance and certificates also reference the user directly.
        answerRepository.deleteByUserId(id);
        attemptRepository.deleteByUserId(id);
        enrollmentRepository.deleteByUserId(id);
        attendanceRepository.deleteByUserId(id);
        certificateRepository.deleteByUserId(id);
        // Clear graded_by FK first (staff who graded submissions), then delete student submissions.
        assignmentSubmissionRepository.clearGradedByForUser(id);
        assignmentSubmissionRepository.deleteByUserId(id);
        // Remove posts the user authored, then threads they started.
        discussionPostRepository.deleteByAuthorId(id);
        discussionThreadRepository.deleteByCreatedById(id);
        // Remove all notifications for this user.
        notificationRepository.deleteByUserId(id);
        // Remove any pending password-reset codes — without this the FK on
        // password_reset_tokens.user_id would reject the user delete.
        resetTokenRepository.deleteByUserId(id);
        courseRepository.findByInstructorId(id).forEach(course -> course.setInstructor(null));

        userRepository.delete(user);
    }

    /** Returns all INSTRUCTOR accounts. */
    public List<UserResponse> getInstructors() {
        return userRepository.findByRole("INSTRUCTOR").stream()
                .map(UserResponse::from)
                .toList();
    }

    private UserResponse persist(User user, String duplicateEmailMessage) {
        try {
            return UserResponse.from(userRepository.save(user));
        } catch (DataIntegrityViolationException e) {
            // Covers the concurrent-request window where the exists-check passes twice
            // but the unique index on users.email rejects the second write.
            throw new BadRequestException(duplicateEmailMessage);
        }
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "STUDENT";
        }
        String normalized = role.trim().toUpperCase();
        // MANAGER is kept as a tolerated legacy spelling of ADMIN.
        if ("MANAGER".equals(normalized)) {
            normalized = "ADMIN";
        }
        if (!CANONICAL_ROLES.contains(normalized)) {
            throw new BadRequestException("Unsupported role: " + role
                    + ". Allowed values: ADMIN, INSTRUCTOR, STUDENT.");
        }
        return normalized;
    }
}
