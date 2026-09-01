package com.lifeline.lifeline_service.common.exception;

/** Thrown when a required auth context (userId / role claim) is missing or invalid. */
public class AuthenticationRequiredException extends RuntimeException {
    public AuthenticationRequiredException(String message) {
        super(message);
    }
}
