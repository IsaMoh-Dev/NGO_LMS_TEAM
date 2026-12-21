package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.controller.docs.DiscussionControllerDocs;
import com.ngodms.lms.dto.request.PostRequest;
import com.ngodms.lms.dto.request.ThreadRequest;
import com.ngodms.lms.dto.response.PostResponse;
import com.ngodms.lms.dto.response.ThreadResponse;
import com.ngodms.lms.service.interfaces.DiscussionService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * DISCUSSIONS controller — course and assignment discussion boards.
 *
 * Study note: ALL authenticated roles (student, instructor, admin) can read
 * threads and posts, and create new ones. Deletion is owner-or-staff only —
 * but that check is a DATA check (who created it?), not a role check, so it
 * lives in the service, not in @PreAuthorize.
 *
 * The ?assignmentId= filter on GET /course/{id} lets one endpoint serve both
 * "general course threads" and "threads for a specific assignment".
 * Swagger docs live in DiscussionControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/discussions")
@RequiredArgsConstructor
public class DiscussionController implements DiscussionControllerDocs {

    private final DiscussionService discussionService;
    private final CurrentUserService currentUserService;

    // ── Thread reads ─────────────────────────────────────────

    // ?assignmentId= is optional:
    //   - omitted → all threads for the course
    //   - provided → threads for that specific assignment only
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<ThreadResponse>>> getThreadsByCourse(
            @PathVariable Long courseId,
            @RequestParam(required = false) Long assignmentId) {
        List<ThreadResponse> threads = assignmentId != null
                ? discussionService.getAssignmentThreads(courseId, assignmentId)
                : discussionService.getThreadsByCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(threads));
    }

    @GetMapping("/{threadId}")
    public ResponseEntity<ApiResponse<ThreadResponse>> getThreadById(
            @PathVariable Long threadId) {
        return ResponseEntity.ok(ApiResponse.success(
                discussionService.getThreadById(threadId)));
    }

    // ── Thread writes ─────────────────────────────────────────

    // Any logged-in user can open a new thread.
    @PostMapping
    public ResponseEntity<ApiResponse<ThreadResponse>> createThread(
            @Valid @RequestBody ThreadRequest request) {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thread created",
                        discussionService.createThread(request, current.getId())));
    }

    // Owner or staff may delete — the ownership check is in the service.
    @DeleteMapping("/{threadId}")
    public ResponseEntity<ApiResponse<Void>> deleteThread(
            @PathVariable Long threadId) {
        User current = currentUserService.requireCurrentUser();
        discussionService.deleteThread(threadId, current.getId(), SecurityUtils.isStaff());
        return ResponseEntity.ok(ApiResponse.success("Thread deleted", null));
    }

    // ── Post reads ────────────────────────────────────────────

    @GetMapping("/{threadId}/posts")
    public ResponseEntity<ApiResponse<List<PostResponse>>> getPostsByThread(
            @PathVariable Long threadId) {
        return ResponseEntity.ok(ApiResponse.success(
                discussionService.getPostsByThread(threadId)));
    }

    // ── Post writes ───────────────────────────────────────────

    // Any logged-in user can reply in a thread.
    @PostMapping("/{threadId}/posts")
    public ResponseEntity<ApiResponse<PostResponse>> addPost(
            @PathVariable Long threadId,
            @Valid @RequestBody PostRequest request) {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Post added",
                        discussionService.addPost(threadId, request, current.getId())));
    }

    // Owner or staff may delete a post.
    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<ApiResponse<Void>> deletePost(
            @PathVariable Long postId) {
        User current = currentUserService.requireCurrentUser();
        discussionService.deletePost(postId, current.getId(), SecurityUtils.isStaff());
        return ResponseEntity.ok(ApiResponse.success("Post deleted", null));
    }
}
