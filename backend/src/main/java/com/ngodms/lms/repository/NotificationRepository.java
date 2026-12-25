package com.ngodms.lms.repository;

import com.ngodms.lms.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * NOTIFICATION repository.
 *
 * countByUserIdAndReadFalse: drives the unread badge count in the UI
 * without loading full rows — just a COUNT query.
 *
 * markAllRead: a single bulk UPDATE rather than loading every row
 * into Java and saving one by one.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // All notifications for one user, newest first.
    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // Unread count for the notification badge.
    long countByUserIdAndReadFalse(Long userId);

    // Bulk mark-all-read in one SQL statement.
    @Modifying
    @Query("update Notification n set n.read = true where n.user.id = :userId and n.read = false")
    void markAllReadByUserId(@Param("userId") Long userId);

    // Check if a deadline notification for this assignment was already sent today.
    @Query("select count(n) > 0 from Notification n where n.user.id = :userId "
         + "and n.type = 'ASSIGNMENT_DEADLINE' "
         + "and n.link = :link "
         + "and n.createdAt >= :since")
    boolean existsDeadlineNotification(
            @Param("userId") Long userId,
            @Param("link") String link,
            @Param("since") java.time.LocalDateTime since);

    // Cascade: remove all notifications when a user is deleted.
    @Modifying
    void deleteByUserId(Long userId);

    // Remove notifications whose link starts with a course or assignment path.
    // Used in deleteCourse() to clean up stale course/assignment notifications.
    @Modifying
    @Query("delete from Notification n where n.link like :prefix%")
    void deleteByCourseLink(@Param("prefix") String linkPrefix);
}
