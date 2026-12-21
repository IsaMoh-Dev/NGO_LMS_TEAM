package com.ngodms.lms.repository;

import com.ngodms.lms.model.DiscussionPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DISCUSSION POST repository.
 *
 * Study note: deleteByThreadIdIn uses SQL "WHERE thread_id IN (...)" to bulk-delete
 * all posts for multiple threads in one query — far faster than looping and deleting
 * one thread's posts at a time. This is used in the course cascade delete.
 *
 * deleteByAuthorId participates in the user cascade delete chain.
 */
@Repository
public interface DiscussionPostRepository extends JpaRepository<DiscussionPost, Long> {

    List<DiscussionPost> findByThreadId(Long threadId);

    // Count posts per thread — feeds the thread list response.
    long countByThreadId(Long threadId);

    // Bulk delete posts for many threads at once (used in course/assignment cascade).
    @Modifying
    @Query("delete from DiscussionPost p where p.thread.id in :threadIds")
    void deleteByThreadIdIn(@Param("threadIds") java.util.Collection<Long> threadIds);

    @Modifying
    void deleteByThreadId(Long threadId);

    // Remove all posts authored by a user being deleted.
    @Modifying
    void deleteByAuthorId(Long userId);
}
