package com.ngodms.common.exception;

/**
 * Thrown when the client sends bad data or breaks a business rule.
 * Examples: "Email already exists", "Score cannot exceed max", "Quiz is closed".
 *
 * GlobalExceptionHandler catches this and returns HTTP 400 with the message.
 * Use this instead of throwing IllegalArgumentException, which would become a 500.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
