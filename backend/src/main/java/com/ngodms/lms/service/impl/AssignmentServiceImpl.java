package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.AssignmentRequest;
import com.ngodms.lms.dto.request.GradeSubmissionRequest;
import com.ngodms.lms.dto.request.SubmissionRequest;
import com.ngodms.lms.dto.response.AssignmentResponse;
import com.ngodms.lms.dto.response.SubmissionResponse;
import com.ngodms.lms.model.Assignment;
import com.ngodms.lms.model.AssignmentSubmission;
import com.ngodms.lms.repository.AssignmentRepository;
import com.ngodms.lms.repository.AssignmentSubmissionRepository;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.repository.DiscussionPostRepository;
import com.ngodms.lms.repository.DiscussionThreadRepository;
import com.ngodms.lms.service.impl.MaterialStorageService;
import com.ngodms.lms.service.interfaces.AssignmentService;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.lms.service.interfaces.NotificationService;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Handles assignment CRUD and submission grading.
 *
 * Student submission rules:
 *   - Assignment must be OPEN (not CLOSED or ARCHIVED)
 *   - Current time must be before the due date (if set)
 *   - At least submissionText or fileUrl must be provided
 *   - Re-submission updates the SAME row (not a new row)
 *
 * Staff grading rules:
 *   - Score must not exceed assignment.maxScore
 *   - Grading moves the submission status from SUBMITTED → GRADED
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentServiceImpl implements AssignmentService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("OPEN", "CLOSED", "ARCHIVED");

    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final DiscussionPostRepository discussionPostRepository;
    private final DiscussionThreadRepository discussionThreadRepository;
    private final MaterialStorageService storageService;
    private final CourseService courseService;
    private final UserRepository userRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final NotificationService notificationService;

    @Override
    public PagedResponse<AssignmentResponse> getAssignmentsByCourse(Long courseId, Pageable pageable) {
        courseService.findCourseOrThrow(courseId);
        Page<Assignment> page = assignmentRepository.findByCourseId(courseId, pageable);
        PagedResponse<AssignmentResponse> resp = new PagedResponse<>();
        resp.setContent(page.getContent().stream().map(this::toResponse).toList());
        resp.setPage(page.getNumber());
        resp.setSize(page.getSize());
        resp.setTotalElements(page.getTotalElements());
        resp.setTotalPages(page.getTotalPages());
        resp.setHasNext(page.hasNext());
        return resp;
    }

    @Override
    public AssignmentResponse getAssignmentById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public AssignmentResponse createAssignment(AssignmentRequest request) {
        Assignment a = new Assignment();
        a.setCourse(courseService.findCourseOrThrow(request.getCourseId()));
        apply(a, request);
        return toResponse(assignmentRepository.save(a));
    }

    @Override
    @Transactional
    public AssignmentResponse updateAssignment(Long id, AssignmentRequest request) {
        Assignment a = findOrThrow(id);
        a.setCourse(courseService.findCourseOrThrow(request.getCourseId()));
        apply(a, request);
        return toResponse(assignmentRepository.save(a));
    }

    @Override
    @Transactional
    public void deleteAssignment(Long id) {
        findOrThrow(id);
        submissionRepository.deleteByAssignmentId(id);
        // Delete discussion posts before threads (FK order: children first).
        List<Long> threadIds = discussionThreadRepository.findByAssignmentId(id)
                .stream().map(t -> t.getId()).toList();
        if (!threadIds.isEmpty()) {
            discussionPostRepository.deleteByThreadIdIn(threadIds);
        }
        discussionThreadRepository.deleteByAssignmentId(id);
        assignmentRepository.deleteById(id);
    }

    @Override
    @Transactional
    public SubmissionResponse submit(Long assignmentId, Long studentId, SubmissionRequest request) {
        Assignment assignment = findOrThrow(assignmentId);

        if ("CLOSED".equals(assignment.getStatus()) || "ARCHIVED".equals(assignment.getStatus())) {
            throw new BadRequestException("This assignment is no longer accepting submissions.");
        }
        if (assignment.getDueDate() != null
                && LocalDateTime.now().isAfter(assignment.getDueDate())) {
            throw new BadRequestException("The submission deadline has passed.");
        }
        if ((request.getSubmissionText() == null || request.getSubmissionText().isBlank())
                && (request.getFileUrl() == null || request.getFileUrl().isBlank())) {
            throw new BadRequestException(
                    "Provide at least a submission text or a file URL.");
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User", studentId));

        // Student must be enrolled in the course — same guard as quiz attempts.
        if (!enrollmentRepository.existsByCourseIdAndUserId(assignment.getCourse().getId(), studentId)) {
            throw new BadRequestException(
                    "You must be enrolled in the course to submit this assignment.");
        }

        // Allow re-submission: update existing row if one already exists.
        AssignmentSubmission sub = submissionRepository
                .findByAssignmentIdAndStudentId(assignmentId, studentId)
                .orElse(new AssignmentSubmission());

        sub.setAssignment(assignment);
        sub.setStudent(student);
        sub.setSubmissionText(request.getSubmissionText());
        sub.setFileUrl(request.getFileUrl());
        sub.setSubmittedAt(LocalDateTime.now());
        sub.setStatus("SUBMITTED");

        try {
            SubmissionResponse resp = toSubmissionResponse(submissionRepository.save(sub));
            // Notify the course instructor that a student submitted.
            notificationService.create(
                    assignment.getCourse().getInstructor() != null
                            ? assignment.getCourse().getInstructor().getId()
                            : null,
                    "ASSIGNMENT_SUBMITTED",
                    student.getFullName() + " submitted: " + assignment.getTitle(),
                    "A new submission is ready to grade for \"" + assignment.getTitle() + "\".",
                    "/assignments/" + assignmentId + "/submissions"
            );
            return resp;
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("A submission already exists for this assignment.");
        }
    }

    @Override
    @Transactional
    public SubmissionResponse submitFile(Long assignmentId, Long studentId, MultipartFile file) {
        // Store the file first so we have a URL to point at.
        // MaterialStorageService validates extension + blocks path traversal.
        String storedName = storageService.store(file);

        // Build a SubmissionRequest whose fileUrl points at our download endpoint.
        SubmissionRequest req = new SubmissionRequest();
        req.setFileUrl("/api/lms/assignments/submissions/files/" + storedName);

        // Delegate to the same upsert rules as the text/URL submit path.
        return submit(assignmentId, studentId, req);
    }

    @Override
    public List<SubmissionResponse> getSubmissionsByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId).stream()
                .map(this::toSubmissionResponse)
                .toList();
    }

    @Override
    public List<SubmissionResponse> getSubmissionsByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId).stream()
                .map(this::toSubmissionResponse)
                .toList();
    }

    @Override
    public SubmissionResponse getMySubmission(Long assignmentId, Long studentId) {
        return toSubmissionResponse(
                submissionRepository.findByAssignmentIdAndStudentId(assignmentId, studentId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "No submission found for this assignment.")));
    }

    @Override
    @Transactional
    public SubmissionResponse grade(Long submissionId, Long gradedById, GradeSubmissionRequest request) {
        AssignmentSubmission sub = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission", submissionId));

        if (request.getScore().compareTo(sub.getAssignment().getMaxScore()) > 0) {
            throw new BadRequestException(
                    "Score " + request.getScore() + " exceeds the assignment max score "
                            + sub.getAssignment().getMaxScore() + ".");
        }

        User grader = userRepository.findById(gradedById)
                .orElseThrow(() -> new ResourceNotFoundException("User", gradedById));

        sub.setScore(request.getScore());
        sub.setFeedback(request.getFeedback());
        sub.setGradedAt(LocalDateTime.now());
        sub.setGradedBy(grader);
        sub.setStatus("GRADED");
        SubmissionResponse resp = toSubmissionResponse(submissionRepository.save(sub));
        // Notify the student their work has been graded.
        notificationService.create(
                sub.getStudent().getId(),
                "SUBMISSION_GRADED",
                "Assignment graded: " + sub.getAssignment().getTitle(),
                "Your submission for \"" + sub.getAssignment().getTitle()
                        + "\" has been graded. Score: "
                        + request.getScore().stripTrailingZeros().toPlainString()
                        + " / " + sub.getAssignment().getMaxScore().stripTrailingZeros().toPlainString(),
                "/assignments/" + sub.getAssignment().getId() + "/my-submission"
        );
        return resp;
    }

    private void apply(Assignment a, AssignmentRequest request) {
        a.setTitle(request.getTitle());
        a.setDescription(request.getDescription());
        a.setInstructions(request.getInstructions());
        a.setDueDate(request.getDueDate());
        if (request.getMaxScore() != null) a.setMaxScore(request.getMaxScore());
        if (request.getSubmissionType() != null) {
            String st = request.getSubmissionType().trim().toUpperCase(Locale.ROOT);
            if (!Set.of("TEXT","FILE","BOTH").contains(st)) {
                throw new BadRequestException("Unsupported submissionType: " + request.getSubmissionType()
                        + ". Allowed: TEXT, FILE, BOTH.");
            }
            a.setSubmissionType(st);
        }
        if (request.getStatus() != null) {
            String normalized = request.getStatus().trim().toUpperCase(Locale.ROOT);
            if (!ALLOWED_STATUSES.contains(normalized)) {
                throw new BadRequestException(
                        "Unsupported status: " + request.getStatus()
                                + ". Allowed: OPEN, CLOSED, ARCHIVED.");
            }
            a.setStatus(normalized);
        }
    }

    private Assignment findOrThrow(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", id));
    }

    private AssignmentResponse toResponse(Assignment a) {
        AssignmentResponse resp = new AssignmentResponse();
        resp.setId(a.getId());
        resp.setCourseId(a.getCourse().getId());
        resp.setCourseTitle(a.getCourse().getTitle());
        resp.setTitle(a.getTitle());
        resp.setDescription(a.getDescription());
        resp.setInstructions(a.getInstructions());
        resp.setDueDate(a.getDueDate());
        resp.setMaxScore(a.getMaxScore());
        resp.setStatus(a.getStatus());
        resp.setSubmissionType(a.getSubmissionType());
        resp.setSubmissionCount(submissionRepository.countByAssignmentId(a.getId()));
        resp.setCreatedAt(a.getCreatedAt());
        resp.setUpdatedAt(a.getUpdatedAt());
        return resp;
    }

    private SubmissionResponse toSubmissionResponse(AssignmentSubmission s) {
        SubmissionResponse resp = new SubmissionResponse();
        resp.setId(s.getId());
        resp.setAssignmentId(s.getAssignment().getId());
        resp.setAssignmentTitle(s.getAssignment().getTitle());
        resp.setStudentId(s.getStudent().getId());
        resp.setStudentName(s.getStudent().getFullName());
        resp.setSubmissionText(s.getSubmissionText());
        resp.setFileUrl(s.getFileUrl());
        resp.setSubmittedAt(s.getSubmittedAt());
        resp.setScore(s.getScore());
        resp.setMaxScore(s.getAssignment().getMaxScore());
        resp.setFeedback(s.getFeedback());
        resp.setGradedAt(s.getGradedAt());
        resp.setGradedByName(s.getGradedBy() != null ? s.getGradedBy().getFullName() : null);
        resp.setStatus(s.getStatus());
        resp.setCreatedAt(s.getCreatedAt());
        return resp;
    }
}
