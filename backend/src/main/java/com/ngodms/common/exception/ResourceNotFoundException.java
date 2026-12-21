package com.ngodms.common.exception;

/**
 * Thrown when a record the client asked for does not exist.
 * Example: GET /api/lms/courses/999 and there is no course with id 999.
 *
 * GlobalExceptionHandler catches this and returns HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    // Convenience constructor — builds the message "Course not found with id: 42"
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id: " + id);
    }
}
