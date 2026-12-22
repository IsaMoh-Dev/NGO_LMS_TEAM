package com.ngodms.lms.service.interfaces;

import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.response.NotificationResponse;

/**
 * Notification service contract.
 *
 * create() is called from other services (AssignmentServiceImpl,
 * CertificateServiceImpl, etc.) whenever something worth notifying happens.
 * The scheduler calls createDeadlineNotifications() hourly.
 */
public interface NotificationService {

    /** Creates and persists a notification for one user. */
    void create(Long userId, String type, String title, String message, String link);

    /** Returns the caller's notifications paged, newest first. */
    PagedResponse<NotificationResponse> getMyNotifications(Long userId, int page, int size);

    /** Unread count — drives the UI badge number. */
    long countUnread(Long userId);

    /** Marks one notification as read. Throws 403 if it doesn't belong to the caller. */
    void markRead(Long notificationId, Long userId);

    /** Marks every notification for the caller as read in one query. */
    void markAllRead(Long userId);

    /** Scans for assignments due in the next 24 h and creates deadline alerts. */
    void createDeadlineNotifications();
}
