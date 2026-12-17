package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.dto.request.QuizAttemptRequest;
import com.ngodms.lms.dto.request.QuizRequest;
import com.ngodms.lms.dto.request.QuizSubmitRequest;
import com.ngodms.lms.dto.response.QuizAttemptResponse;
import com.ngodms.lms.dto.response.QuizResponse;
import com.ngodms.lms.service.interfaces.QuizService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * Quiz lifecycle and learner attempts. Quiz/question management is staff-only;
 * attempt routes are learner-facing with students bound to their own accounts, and
 * the answer key is stripped from any quiz view served to a learner.
 */
@Tag(name = "Quizzes & attempts", description = "Quiz authoring, enrollment-gated attempts, grading and attempt history.")
@RestController
@RequestMapping("/api/lms/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private static final Set<String> SORTABLE_PROPERTIES = Set.of("id", "title", "type", "createdAt", "updatedAt");

    private final QuizService quizService;
    private final CurrentUserService currentUserService;

    @Operation(summary = "List quizzes, optionally filtered by type, paged")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged quiz list")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<QuizResponse>>> getAllQuizzes(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE_PROPERTIES);
        return ResponseEntity.ok(ApiResponse.success(quizService.getAllQuizzes(type, pageable)));
    }

    @Operation(summary = "List one course's quizzes")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<QuizResponse>>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(quizService.getQuizzesByCourse(courseId)));
    }

    /**
     * The answer key (per-option isCorrect flags) is only revealed to staff.
     * Students receive the quiz without correct-answer markers.
     */
    @Operation(summary = "Fetch one quiz with questions",
            description = "Learners receive options without correct-answer markers; staff receive the full answer key.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz detail")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No quiz with that id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuizResponse>> getById(@PathVariable Long id) {
        QuizResponse quiz = quizService.getQuizById(id, SecurityUtils.isStaff());
        return ResponseEntity.ok(ApiResponse.success(quiz));
    }

    @Operation(summary = "Create a quiz with its questions (staff only)",
            description = "Validates question shape (>=2 options, exactly one correct), question-type whitelist "
                    + "and that question marks do not exceed total marks.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Quiz created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed, bad question shape or marks exceed total")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<QuizResponse>> createQuiz(
            @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Quiz created", quizService.createQuiz(request)));
    }

    @Operation(summary = "Update a quiz (staff only)",
            description = "Supplying the questions array REPLACES all existing questions, options and "
                    + "previously persisted attempt answers; attempt scores stay as snapshots.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No quiz with that id")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<QuizResponse>> updateQuiz(
            @PathVariable Long id,
            @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Quiz updated", quizService.updateQuiz(id, request)));
    }

    @Operation(summary = "Delete a quiz and its attempts (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No quiz with that id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Void>> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok(ApiResponse.success("Quiz deleted", null));
    }

    /**
     * Students can only start attempts for their own account; staff may start
     * attempts on behalf of any user.
     */
    @Operation(summary = "Start an attempt",
            description = "Learners must be enrolled in the quiz's course and may hold only one "
                    + "in-progress attempt; retakes require the quiz's retakesAllowed flag.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Attempt started")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Not enrolled, attempt in progress, or retakes disallowed")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Unknown quiz or learner")
    @PostMapping("/attempts/start")
    public ResponseEntity<ApiResponse<QuizAttemptResponse>> startAttempt(
            @Valid @RequestBody QuizAttemptRequest request) {
        if (SecurityUtils.isStudent()) {
            User current = currentUserService.requireCurrentUser();
            request.setUserId(current.getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attempt started", quizService.startAttempt(request)));
    }

    @Operation(summary = "Submit an attempt for grading",
            description = "Enforces the quiz duration window, verifies student callers own the attempt, "
                    + "persists every selected option for auditing, and returns the graded outcome.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Graded attempt"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Already submitted, time expired, or foreign option id"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student token submitting another learner's attempt")
    })
    @PostMapping("/attempts/submit")
    public ResponseEntity<ApiResponse<QuizAttemptResponse>> submitAttempt(
            @Valid @RequestBody QuizSubmitRequest request) {
        if (SecurityUtils.isStudent()) {
            QuizAttemptResponse attempt = quizService.getAttemptById(request.getAttemptId());
            User current = currentUserService.requireCurrentUser();
            if (!current.getId().equals(attempt.getUserId())) {
                throw new AccessDeniedException("You can only submit your own quiz attempts.");
            }
        }
        return ResponseEntity.ok(ApiResponse.success("Quiz submitted", quizService.submitAttempt(request)));
    }

    @Operation(summary = "List every attempt across all quizzes (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    @GetMapping("/attempts")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAllAttempts() {
        return ResponseEntity.ok(ApiResponse.success(quizService.getAllAttempts()));
    }

    @Operation(summary = "Fetch one attempt",
            description = "Students may only read their own attempts.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student token reading another learner's attempt")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No attempt with that id")
    @GetMapping("/attempts/{attemptId}")
    public ResponseEntity<ApiResponse<QuizAttemptResponse>> getAttemptById(@PathVariable Long attemptId) {
        QuizAttemptResponse attempt = quizService.getAttemptById(attemptId);
        if (SecurityUtils.isStudent()) {
            User current = currentUserService.requireCurrentUser();
            if (!current.getId().equals(attempt.getUserId())) {
                throw new AccessDeniedException("You can only view your own quiz attempts.");
            }
        }
        return ResponseEntity.ok(ApiResponse.success(attempt));
    }

    @Operation(summary = "List one learner's attempts",
            description = "Students may only list their own attempts.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student token listing another learner's attempts")
    @GetMapping("/attempts/user/{userId}")
    public ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAttemptsByUser(@PathVariable Long userId) {
        if (SecurityUtils.isStudent()) {
            User current = currentUserService.requireCurrentUser();
            if (!current.getId().equals(userId)) {
                throw new AccessDeniedException("You can only view your own quiz attempts.");
            }
        }
        return ResponseEntity.ok(ApiResponse.success(quizService.getAttemptsByUser(userId)));
    }

    @Operation(summary = "List all attempts recorded for one quiz (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    @GetMapping("/{quizId}/attempts")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAttemptsByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(ApiResponse.success(quizService.getAttemptsByQuiz(quizId)));
    }
}
