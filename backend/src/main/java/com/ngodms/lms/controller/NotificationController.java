package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.controller.docs.NotificationControllerDocs;
import com.ngodms.lms.dto.response.NotificationResponse;
import com.ngodms.lms.service.interfaces.NotificationService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Notifications controller — every authenticated user can read and
 * dismiss their own notifications.
 *
 * User id always comes from the JWT, not the URL, so a user can never
 * read or mark someone else's notifications. Swagger docs live in
 * NotificationControllerDocs.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController implements NotificationControllerDocs {

    private final NotificationService notificationService;
    private final CurrentUserService currentUserService;

    // Paged list, newest first. Use ?page=0&size=20.
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<NotificationResponse>>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.getMyNotifications(current.getId(), page, size)));
    }

    // Unread count — the number displayed on the bell icon in the UI.
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> countUnread() {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.countUnread(current.getId())));
    }

    // Mark one notification as read (e.g. when the user clicks on it).
    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markRead(@PathVariable Long id) {
        User current = currentUserService.requireCurrentUser();
        notificationService.markRead(id, current.getId());
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read.", null));
    }

    // Mark everything as read — "clear all" button.
    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllRead() {
        User current = currentUserService.requireCurrentUser();
        notificationService.markAllRead(current.getId());
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read.", null));
    }
}
