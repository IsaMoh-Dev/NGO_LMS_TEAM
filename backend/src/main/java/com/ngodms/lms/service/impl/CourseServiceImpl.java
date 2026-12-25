package com.ngodms.lms.service.impl;

import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.lms.dto.request.CourseRequest;
import com.ngodms.lms.dto.response.CourseResponse;
import com.ngodms.lms.model.Course;
import com.ngodms.lms.model.DiscussionThread;
import com.ngodms.lms.model.Quiz;
import com.ngodms.lms.model.QuizQuestion;
import com.ngodms.lms.repository.AttendanceRepository;
import com.ngodms.lms.repository.CertificateRepository;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.repository.CourseMaterialRepository;
import com.ngodms.lms.repository.CourseRepository;
import com.ngodms.lms.repository.AssignmentRepository;
import com.ngodms.lms.repository.AssignmentSubmissionRepository;
import com.ngodms.lms.repository.DiscussionPostRepository;
import com.ngodms.lms.repository.DiscussionThreadRepository;
import com.ngodms.lms.repository.NotificationRepository;
import com.ngodms.lms.repository.QuizAttemptAnswerRepository;
import com.ngodms.lms.repository.QuizAttemptRepository;
import com.ngodms.lms.repository.QuizOptionRepository;
import com.ngodms.lms.repository.QuizQuestionRepository;
import com.ngodms.lms.repository.QuizRepository;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.security.SecurityUtils;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import com.ngodms.user.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Handles course catalog CRUD, search, and cascade deletion.
 *
 * "Cascade delete" means: when you delete a course, everything under it is also deleted:
 *   course → quizzes → questions → options
 *                   → attempts → answers
 *         → materials
 *         → enrollments
 *         → attendance records
 *         → certificates
 *         → assignments → submissions
 *
 * This must be done manually in the right order to avoid FK (foreign key) violations.
 * The database would reject deleting a course if quizzes still reference it.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseServiceImpl implements CourseService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("ACTIVE", "DRAFT", "ARCHIVED");

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseMaterialRepository materialRepository;
    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizOptionRepository optionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAttemptAnswerRepository answerRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final CertificateRepository certificateRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository assignmentSubmissionRepository;
    private final DiscussionPostRepository discussionPostRepository;
    private final DiscussionThreadRepository discussionThreadRepository;
    private final NotificationRepository notificationRepository;
    private final CurrentUserService currentUserService;

    @Override
    public PagedResponse<CourseResponse> getAllCourses(Pageable pageable) {
        return toPagedResponse(courseRepository.findAll(pageable));
    }

    @Override
    public PagedResponse<CourseResponse> getCoursesByStatus(String status, Pageable pageable) {
        return toPagedResponse(courseRepository.findByStatus(normalizeStatus(status), pageable));
    }

    @Override
    public PagedResponse<CourseResponse> searchCourses(String keyword, Pageable pageable) {
        return toPagedResponse(
                courseRepository.findByTitleContainingIgnoreCase(keyword.trim(), pageable));
    }

    @Override
    public PagedResponse<CourseResponse> searchCoursesByStatus(String keyword, String status, Pageable pageable) {
        // Normalise status before passing to the repo so the query uses the right value.
        return toPagedResponse(
                courseRepository.findByTitleContainingIgnoreCaseAndStatus(
                        keyword.trim(), normalizeStatus(status), pageable));
    }

    @Override
    public List<CourseResponse> getCoursesByInstructor(Long instructorId) {
        return toResponses(courseRepository.findByInstructorId(instructorId));
    }

    @Override
    public CourseResponse getCourseById(Long id) {
        return toResponse(findCourseOrThrow(id));
    }

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        User instructor = resolveInstructor(request.getInstructorId(), null);
        rejectDuplicateTitle(request.getTitle(), instructor, null);

        Course course = new Course();
        applyCourseRequest(course, request, instructor);
        course.setStatus(request.getStatus() != null ? normalizeStatus(request.getStatus()) : "ACTIVE");

        return toResponse(courseRepository.save(course));
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = findCourseOrThrow(id);
        requireOwnerOrAdmin(course);
        User instructor = resolveInstructor(request.getInstructorId(), course.getInstructor());
        rejectDuplicateTitle(request.getTitle(), instructor, id);

        applyCourseRequest(course, request, instructor);
        if (request.getStatus() != null) {
            course.setStatus(normalizeStatus(request.getStatus()));
        }

        return toResponse(courseRepository.save(course));
    }

    // Applies all editable fields from the request to a course entity.
    private void applyCourseRequest(Course course, CourseRequest request, User instructor) {
        course.setTitle(request.getTitle());
        course.setShortDescription(request.getShortDescription());
        course.setDescription(request.getDescription());
        course.setInstructor(instructor);
        course.setDuration(request.getDuration());
        course.setThumbnailUrl(request.getThumbnailUrl());
        course.setCategory(request.getCategory());
        if (request.getLevel() != null) course.setLevel(request.getLevel().trim().toUpperCase(Locale.ROOT));
        if (request.getLanguage() != null) course.setLanguage(request.getLanguage());
        course.setStartDate(request.getStartDate());
        course.setEndDate(request.getEndDate());
        course.setMaxEnrollments(request.getMaxEnrollments());
        if (request.getCertificateEnabled() != null) course.setCertificateEnabled(request.getCertificateEnabled());
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourseOrThrow(id);
        requireOwnerOrAdmin(course);

        // Delete dependent rows first so no FK constraint is violated:
        // answers -> attempts -> options/questions -> quizzes -> materials/enrollments ->
        // attendance/certificates -> assignments -> discussion posts/threads -> course.
        for (Quiz quiz : quizRepository.findByCourseId(id)) {
            answerRepository.deleteByQuizId(quiz.getId());
            attemptRepository.deleteByQuizId(quiz.getId());
            for (QuizQuestion question : questionRepository.findByQuizIdOrderByQuestionOrder(quiz.getId())) {
                optionRepository.deleteByQuestionId(question.getId());
            }
            questionRepository.deleteByQuizId(quiz.getId());
        }
        quizRepository.deleteByCourseId(id);
        materialRepository.deleteByCourseId(id);
        enrollmentRepository.deleteByCourseId(id);
        attendanceRepository.deleteByCourseId(id);
        certificateRepository.deleteByCourseId(id);
        assignmentSubmissionRepository.deleteByCourseId(id);
        assignmentRepository.deleteByCourseId(id);
        // Delete discussion posts before threads (children before parents).
        List<Long> threadIds = discussionThreadRepository.findByCourseId(id)
                .stream().map(t -> t.getId()).toList();
        if (!threadIds.isEmpty()) {
            discussionPostRepository.deleteByThreadIdIn(threadIds);
        }
        discussionThreadRepository.deleteByCourseId(id);
        // Remove stale notifications that link to this course or its assignments/materials.
        notificationRepository.deleteByCourseLink("/courses/" + id);
        notificationRepository.deleteByCourseLink("/assignments/");
        courseRepository.delete(course);
    }

    @Override
    public Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));
    }

    /**
     * Builds list responses from one grouped count query instead of issuing two
     * count queries per course.
     */
    @Override
    public List<CourseResponse> toResponses(List<Course> courses) {
        Map<Long, long[]> counts = new HashMap<>();
        for (Object[] row : courseRepository.countChildrenPerCourse()) {
            counts.put((Long) row[0], new long[]{
                    ((Number) row[1]).longValue(),
                    ((Number) row[2]).longValue()
            });
        }
        return courses.stream()
                .map(c -> {
                    long[] own = counts.getOrDefault(c.getId(), new long[]{0L, 0L});
                    return toResponse(c, own[0], own[1]);
                })
                .toList();
    }

    private PagedResponse<CourseResponse> toPagedResponse(Page<Course> page) {
        PagedResponse<CourseResponse> resp = new PagedResponse<>();
        resp.setContent(toResponses(page.getContent()));
        resp.setPage(page.getNumber());
        resp.setSize(page.getSize());
        resp.setTotalElements(page.getTotalElements());
        resp.setTotalPages(page.getTotalPages());
        resp.setHasNext(page.hasNext());
        return resp;
    }

    @Override
    public CourseResponse toResponse(Course c) {
        return toResponse(c,
                materialRepository.countByCourseId(c.getId()),
                quizRepository.countByCourseId(c.getId()));
    }

    private CourseResponse toResponse(Course c, long materialCount, long quizCount) {
        CourseResponse resp = new CourseResponse();
        resp.setId(c.getId());
        resp.setTitle(c.getTitle());
        resp.setShortDescription(c.getShortDescription());
        resp.setDescription(c.getDescription());
        resp.setInstructorId(c.getInstructor() != null ? c.getInstructor().getId() : null);
        resp.setInstructorName(c.getInstructor() != null ? c.getInstructor().getFullName() : null);
        resp.setDuration(c.getDuration());
        resp.setStatus(c.getStatus());
        resp.setThumbnailUrl(c.getThumbnailUrl());
        resp.setCategory(c.getCategory());
        resp.setLevel(c.getLevel());
        resp.setLanguage(c.getLanguage());
        resp.setStartDate(c.getStartDate());
        resp.setEndDate(c.getEndDate());
        resp.setMaxEnrollments(c.getMaxEnrollments());
        resp.setCertificateEnabled(c.isCertificateEnabled());
        resp.setMaterialCount(materialCount);
        resp.setQuizCount(quizCount);
        resp.setCreatedAt(c.getCreatedAt());
        resp.setUpdatedAt(c.getUpdatedAt());
        return resp;
    }

    /**
     * Admins can touch any course. Instructors can only touch their OWN courses.
     * This is a DATA-level check (who owns this row?), not just a role check.
     */
    private void requireOwnerOrAdmin(Course course) {
        if (SecurityUtils.hasAnyRole("ADMIN")) return;
        User current = currentUserService.requireCurrentUser();
        if (course.getInstructor() == null
                || !course.getInstructor().getId().equals(current.getId())) {
            throw new AccessDeniedException(
                    "You can only modify courses you own.");
        }
    }

    private String normalizeStatus(String raw) {
        String normalized = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
        if (normalized.isBlank()) {
            return "ACTIVE";
        }
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new BadRequestException(
                    "Unsupported course status: " + raw + ". Allowed values: ACTIVE, DRAFT, ARCHIVED.");
        }
        return normalized;
    }

    private void rejectDuplicateTitle(String title, User instructor, Long excludeCourseId) {
        if (instructor == null) {
            return;
        }
        boolean duplicate = excludeCourseId == null
                ? courseRepository.existsByTitleAndInstructorId(title, instructor.getId())
                : courseRepository.existsByTitleAndInstructorIdAndIdNot(title, instructor.getId(), excludeCourseId);
        if (duplicate) {
            throw new BadRequestException(
                    "This instructor already has a course titled '" + title + "'.");
        }
    }

    private User resolveInstructor(Long instructorId, User fallback) {
        if (instructorId == null) {
            return fallback;
        }
        return userRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", instructorId));
    }
}
