package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.lms.dto.request.PostRequest;
import com.ngodms.lms.dto.request.ThreadRequest;
import com.ngodms.lms.dto.response.PostResponse;
import com.ngodms.lms.dto.response.ThreadResponse;
import com.ngodms.lms.model.Assignment;
import com.ngodms.lms.model.Course;
import com.ngodms.lms.model.DiscussionPost;
import com.ngodms.lms.model.DiscussionThread;
import com.ngodms.lms.repository.AssignmentRepository;
import com.ngodms.lms.repository.DiscussionPostRepository;
import com.ngodms.lms.repository.DiscussionThreadRepository;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.lms.service.interfaces.DiscussionService;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Discussion thread and post logic.
 *
 * Key design decisions:
 *   1. The assignment (if provided in ThreadRequest) must belong to the same course —
 *      otherwise students could link assignment discussions across courses.
 *   2. Only the owner (creator/author) or staff may delete a thread/post.
 *      This is checked here, NOT in a @PreAuthorize, because the check depends
 *      on a database value (who created it), not just the caller's role.
 *   3. Posts are intentionally not editable — the conversation history stays honest.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiscussionServiceImpl implements DiscussionService {

    private final DiscussionThreadRepository threadRepository;
    private final DiscussionPostRepository postRepository;
    private final CourseService courseService;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    // ── Thread reads ─────────────────────────────────────────

    @Override
    public List<ThreadResponse> getThreadsByCourse(Long courseId) {
        courseService.findCourseOrThrow(courseId);
        return threadRepository.findByCourseId(courseId).stream()
                .map(this::toThreadResponse)
                .toList();
    }

    @Override
    public List<ThreadResponse> getCourseThreads(Long courseId) {
        courseService.findCourseOrThrow(courseId);
        return threadRepository.findByCourseIdAndAssignmentIdIsNull(courseId).stream()
                .map(this::toThreadResponse)
                .toList();
    }

    @Override
    public List<ThreadResponse> getAssignmentThreads(Long courseId, Long assignmentId) {
        courseService.findCourseOrThrow(courseId);
        findAssignmentOrThrow(assignmentId);
        return threadRepository.findByCourseIdAndAssignmentId(courseId, assignmentId).stream()
                .map(this::toThreadResponse)
                .toList();
    }

    @Override
    public ThreadResponse getThreadById(Long threadId) {
        return toThreadResponse(findThreadOrThrow(threadId));
    }

    // ── Thread writes ─────────────────────────────────────────

    @Override
    @Transactional
    public ThreadResponse createThread(ThreadRequest request, Long creatorId) {
        Course course = courseService.findCourseOrThrow(request.getCourseId());
        User creator = findUserOrThrow(creatorId);

        DiscussionThread thread = new DiscussionThread();
        thread.setCourse(course);
        thread.setCreatedBy(creator);
        thread.setTitle(request.getTitle().trim());

        // If an assignmentId is provided, verify it belongs to the same course.
        if (request.getAssignmentId() != null) {
            Assignment assignment = findAssignmentOrThrow(request.getAssignmentId());
            if (!assignment.getCourse().getId().equals(request.getCourseId())) {
                throw new BadRequestException(
                        "The assignment does not belong to the specified course.");
            }
            thread.setAssignment(assignment);
        }

        return toThreadResponse(threadRepository.save(thread));
    }

    @Override
    @Transactional
    public void deleteThread(Long threadId, Long requesterId, boolean isStaff) {
        DiscussionThread thread = findThreadOrThrow(threadId);

        // Students can only delete threads THEY created.
        if (!isStaff && !thread.getCreatedBy().getId().equals(requesterId)) {
            throw new AccessDeniedException("You can only delete threads you created.");
        }

        // Delete posts first (children before parent to satisfy FK constraints).
        postRepository.deleteByThreadId(threadId);
        threadRepository.deleteById(threadId);
    }

    // ── Post reads ────────────────────────────────────────────

    @Override
    public List<PostResponse> getPostsByThread(Long threadId) {
        findThreadOrThrow(threadId);
        return postRepository.findByThreadId(threadId).stream()
                .map(this::toPostResponse)
                .toList();
    }

    // ── Post writes ───────────────────────────────────────────

    @Override
    @Transactional
    public PostResponse addPost(Long threadId, PostRequest request, Long authorId) {
        DiscussionThread thread = findThreadOrThrow(threadId);
        User author = findUserOrThrow(authorId);

        DiscussionPost post = new DiscussionPost();
        post.setThread(thread);
        post.setAuthor(author);
        post.setBody(request.getBody().trim());

        return toPostResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    public void deletePost(Long postId, Long requesterId, boolean isStaff) {
        DiscussionPost post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", postId));

        // Students can only delete their OWN posts.
        if (!isStaff && !post.getAuthor().getId().equals(requesterId)) {
            throw new AccessDeniedException("You can only delete your own posts.");
        }

        postRepository.deleteById(postId);
    }

    // ── Helpers ───────────────────────────────────────────────

    private DiscussionThread findThreadOrThrow(Long id) {
        return threadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Discussion thread", id));
    }

    private Assignment findAssignmentOrThrow(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", id));
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private ThreadResponse toThreadResponse(DiscussionThread t) {
        ThreadResponse resp = new ThreadResponse();
        resp.setId(t.getId());
        resp.setCourseId(t.getCourse().getId());
        resp.setCourseTitle(t.getCourse().getTitle());
        if (t.getAssignment() != null) {
            resp.setAssignmentId(t.getAssignment().getId());
            resp.setAssignmentTitle(t.getAssignment().getTitle());
        }
        resp.setCreatedById(t.getCreatedBy().getId());
        resp.setCreatedByName(t.getCreatedBy().getFullName());
        resp.setTitle(t.getTitle());
        resp.setPostCount(postRepository.countByThreadId(t.getId()));
        resp.setCreatedAt(t.getCreatedAt());
        resp.setUpdatedAt(t.getUpdatedAt());
        return resp;
    }

    private PostResponse toPostResponse(DiscussionPost p) {
        PostResponse resp = new PostResponse();
        resp.setId(p.getId());
        resp.setThreadId(p.getThread().getId());
        resp.setAuthorId(p.getAuthor().getId());
        resp.setAuthorName(p.getAuthor().getFullName());
        resp.setBody(p.getBody());
        resp.setCreatedAt(p.getCreatedAt());
        return resp;
    }
}
