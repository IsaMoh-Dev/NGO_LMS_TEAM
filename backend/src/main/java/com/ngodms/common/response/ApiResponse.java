package com.ngodms.common.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Every API endpoint returns this exact shape:
 *   { "success": true/false, "message": "...", "data": {...}, "timestamp": "..." }
 *
 * This means the frontend always knows what to expect — one format for success,
 * one format for errors. No surprises.
 *
 * <T> is a generic type — it means "data can be anything": a User, a List of Courses, etc.
 * When there is nothing to return, we use Void (which serialises to null).
 */
@Getter
@Setter
public class ApiResponse<T> {

    private boolean success;   // true = all good, false = something went wrong
    private String message;    // human-readable outcome, e.g. "Course created"
    private T data;            // the actual payload (could be null on errors)
    private LocalDateTime timestamp;  // when the response was produced

    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    private ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    // Use when the operation succeeded and you want a custom message.
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    // Use when the operation succeeded and the default "Operation successful" message is fine.
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Operation successful", data);
    }

    // Use when something went wrong — sets success=false and returns no data.
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    // Use when @Valid validation fails — data contains a map of field → error message.
    public static <T> ApiResponse<T> validationError(String message, T details) {
        return new ApiResponse<>(false, message, details);
    }
}
