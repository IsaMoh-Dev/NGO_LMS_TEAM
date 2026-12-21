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
 * Maps to the "discussion_posts" table.
 * A post is one message inside a DiscussionThread.
 *
 * Who can post: any authenticated user.
 * Who can delete a post: the author of the post, or a staff member.
 * Posts cannot be edited — same design choice as most real LMS platforms
 * (keeps the conversation history honest).
 */
@Entity
@Table(name = "discussion_posts")
@Getter @Setter
@NoArgsConstructor
public class DiscussionPost extends BaseEntity {

    // The thread this message belongs to.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thread_id", nullable = false)
    private DiscussionThread thread;

    // The user who wrote this message.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    // The message body — stored as TEXT so there is no length limit.
    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;
}
