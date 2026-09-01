package com.lifeline.lifeline_service.exception;

/** Thrown for malformed or semantically invalid input that isn't caught by bean validation. Maps to 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
