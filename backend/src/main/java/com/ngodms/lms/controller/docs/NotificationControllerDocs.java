package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.response.NotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** Swagger docs for NotificationController. Interface holds only
 *  @Operation/@ApiResponse; controller implements it; tag + security in SwaggerConfig. */
@Tag(name = "Notifications")
public interface NotificationControllerDocs {

    @Operation(summary = "My notifications — paged, newest first")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Notification list")
    ResponseEntity<ApiResponse<PagedResponse<NotificationResponse>>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size);

    @Operation(summary = "Unread notification count — drives the UI badge")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Count")
    ResponseEntity<ApiResponse<Long>> countUnread();

    @Operation(summary = "Mark one notification as read")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Marked read")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not your notification")
    ResponseEntity<ApiResponse<Void>> markRead(@PathVariable Long id);

    @Operation(summary = "Mark all notifications as read")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "All marked read")
    ResponseEntity<ApiResponse<Void>> markAllRead();
}
