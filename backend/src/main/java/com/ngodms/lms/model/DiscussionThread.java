package com.ngodms.lms.model;

import com.ngodms.common.entity.BaseEntity;
import com.ngodms.user.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps to the "discussion_threads" table.
 * A thread is the top-level container for a conversation.
 *
 * Every thread belongs to a COURSE (always set).
 * If the discussion is about a specific assignment, assignmentId is also set;
 * otherwise it is null and the thread is a general course discussion.
 *
 * Who can create a thread: any authenticated user (student or staff).
 * Who can delete a thread: the creator or a staff member.
 */
@Entity
@Table(name = "discussion_threads")
@Getter @Setter
@NoArgsConstructor
public class DiscussionThread extends BaseEntity {

    // The course this discussion belongs to (always required).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    // Set only for assignment discussions; null for general course discussions.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id")
    private Assignment assignment;

    // The user who opened the thread.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 300)
    private String title;
}
