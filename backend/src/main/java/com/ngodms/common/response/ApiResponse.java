package com.ngodms.common.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * The uniform envelope every REST endpoint returns: {success, message, data,
 * timestamp}. Clients therefore parse one response shape across the whole API, and
 * GlobalExceptionHandler reuses the same shape for error bodies.
 *
 * @param <T> payload type carried in "data"; Void for operations returning nothing
 */
@Getter
@Setter
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    private ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    /** Success with a caller-provided, human-readable message. */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /** Success with the conventional default message "Operation successful". */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Operation successful", data);
    }

    /** Failure body: success=false, no data, message explains what went wrong. */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    /** Failure body carrying structured details (e.g., field -> validation error). */
    public static <T> ApiResponse<T> validationError(String message, T details) {
        return new ApiResponse<>(false, message, details);
    }
}
