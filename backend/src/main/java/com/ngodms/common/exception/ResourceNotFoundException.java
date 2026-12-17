package com.ngodms.common.exception;

/**
 * Signals that an entity addressed by id (or serial number) does not exist.
 * GlobalExceptionHandler translates it into HTTP 404 inside the ApiResponse
 * envelope.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /** Convenience for the common "RESOURCE not found with id: N" message. */
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id: " + id);
    }
}
