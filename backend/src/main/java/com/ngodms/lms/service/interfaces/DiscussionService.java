package com.ngodms.lms.service.interfaces;

import com.ngodms.lms.dto.request.PostRequest;
import com.ngodms.lms.dto.request.ThreadRequest;
import com.ngodms.lms.dto.response.PostResponse;
import com.ngodms.lms.dto.response.ThreadResponse;

import java.util.List;

/**
 * DISCUSSION service contract — thread and post management.
 *
 * Threads can be course-level (general Q&A) or assignment-level (questions
 * about a specific task). Posts are messages inside a thread.
 *
 * Security rules enforced in the Impl:
 *   - Delete thread: only the creator or a staff member.
 *   - Delete post:   only the author or a staff member.
 */
public interface DiscussionService {

    // ── Thread operations ─────────────────────────────────────

    /** All threads for a course (general + assignment-linked). */
    List<ThreadResponse> getThreadsByCourse(Long courseId);

    /** General course threads only (no assignment link). */
    List<ThreadResponse> getCourseThreads(Long courseId);

    /** Threads linked to a specific assignment. */
    List<ThreadResponse> getAssignmentThreads(Long courseId, Long assignmentId);

    ThreadResponse getThreadById(Long threadId);

    ThreadResponse createThread(ThreadRequest request, Long creatorId);

    /** Only the thread creator or staff may delete; others get 403. */
    void deleteThread(Long threadId, Long requesterId, boolean isStaff);

    // ── Post operations ───────────────────────────────────────

    List<PostResponse> getPostsByThread(Long threadId);

    PostResponse addPost(Long threadId, PostRequest request, Long authorId);

    /** Only the post author or staff may delete; others get 403. */
    void deletePost(Long postId, Long requesterId, boolean isStaff);
}
