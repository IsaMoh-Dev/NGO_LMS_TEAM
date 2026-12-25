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

import java.time.LocalDateTime;

/**
 * Maps to the "discussion_posts" table.
 * A post is one message inside a DiscussionThread.
 *
 * Who can post: any authenticated user.
 * Who can delete a post: the author of the post, or a staff member.
 * Posts cannot be edited via the API — the edited flag is a future toggle
 * kept for auditability if editing is ever enabled.
 */
@Entity
@Table(name = "discussion_posts")
@Getter @Setter
@NoArgsConstructor
public class DiscussionPost extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thread_id", nullable = false)
    private DiscussionThread thread;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    // True if the post body was changed after the original submission.
    @Column(nullable = false)
    private boolean edited = false;

    // When the post was last edited (null if never edited).
    @Column(name = "edited_at")
    private LocalDateTime editedAt;
}
