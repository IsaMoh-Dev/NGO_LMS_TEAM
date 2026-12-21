package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.controller.docs.QuizControllerDocs;
import com.ngodms.lms.dto.request.QuizAttemptRequest;
import com.ngodms.lms.dto.request.QuizRequest;
import com.ngodms.lms.dto.request.QuizSubmitRequest;
import com.ngodms.lms.dto.response.QuizAttemptResponse;
import com.ngodms.lms.dto.response.QuizResponse;
import com.ngodms.lms.service.interfaces.QuizService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * QUIZ controller — quizzes plus the student attempt flow.
 *
 * Study note: the trickiest security idea lives here — the ANSWER KEY leak.
 * Quiz responses contain which options are correct; students must NOT see that.
 * So getQuizById passes SecurityUtils.isStaff() and the service strips the
 * isCorrect flags for students. Attempts are also ownership-checked so a
 * student can never submit or read another student's attempt.
 * Swagger docs live in QuizControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/quizzes")
@RequiredArgsConstructor
public class QuizController implements QuizControllerDocs {

    // Whitelisted sort columns for paged quiz listing.
    private static final Set<String> SORTABLE_PROPERTIES =
            Set.of("id", "title", "type", "createdAt", "updatedAt");
    private final QuizService quizService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<QuizResponse>>> getAllQuizzes(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE_PROPERTIES);
        return ResponseEntity.ok(ApiResponse.success(quizService.getAllQuizzes(type, pageable)));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<QuizResponse>>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(quizService.getQuizzesByCourse(courseId)));
    }

    // isStaff=true keeps correct-answer flags in the response;
    // isStaff=false makes the service hide them from students.
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuizResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                quizService.getQuizById(id, SecurityUtils.isStaff())));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<QuizResponse>> createQuiz(
            @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Quiz created", quizService.createQuiz(request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<QuizResponse>> updateQuiz(
            @PathVariable Long id,
            @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Quiz updated", quizService.updateQuiz(id, request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok(ApiResponse.success("Quiz deleted", null));
    }

    // ── Attempt flow: start -> answer -> submit (graded) ─────

    // Student identity comes from the JWT, never from the request body.
    @PostMapping("/attempts/start")
    public ResponseEntity<ApiResponse<QuizAttemptResponse>> startAttempt(
            @Valid @RequestBody QuizAttemptRequest request) {
        if (SecurityUtils.isStudent()) {
            request.setUserId(currentUserService.requireCurrentUser().getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attempt started", quizService.startAttempt(request)));
    }

    // Ownership check before submit: students may only submit their OWN attempt.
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

    // ── Attempt reads: students see only their own rows ──────

    // All attempts across all quizzes — staff analytics only.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/attempts")
    public ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAllAttempts() {
        return ResponseEntity.ok(ApiResponse.success(quizService.getAllAttempts()));
    }

    // One attempt by id — hidden from students unless it is theirs.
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

    // A user's attempt history — same ownership rule as above.
    @GetMapping("/attempts/user/{userId}")
    public ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAttemptsByUser(
            @PathVariable Long userId) {
        if (SecurityUtils.isStudent()) {
            User current = currentUserService.requireCurrentUser();
            if (!current.getId().equals(userId)) {
                throw new AccessDeniedException("You can only view your own quiz attempts.");
            }
        }
        return ResponseEntity.ok(ApiResponse.success(quizService.getAttemptsByUser(userId)));
    }

    // Everyone's attempts for ONE quiz — grading overview for staff.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/{quizId}/attempts")
    public ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAttemptsByQuiz(
            @PathVariable Long quizId) {
        return ResponseEntity.ok(ApiResponse.success(quizService.getAttemptsByQuiz(quizId)));
    }
}
