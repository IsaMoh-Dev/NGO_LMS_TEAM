package com.ngodms.common.exception;

/**
 * Signals a client-fixable problem (invalid value, violated business rule, duplicate
 * record). GlobalExceptionHandler translates it into HTTP 400 with the message in
 * the ApiResponse envelope. Throw it instead of IllegalArgumentException so the
 * message reaches the client rather than a generic 500.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
