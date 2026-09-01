package com.lifeline.lifeline_service.exception;

/**
 * Thrown when identity itself is missing/invalid at the point of use
 * (e.g. a controller method needs SecurityUtils.getCurrentUserId() but
 * it came back null). Most "no token" cases are already caught earlier by
 * SecurityConfig's authenticationEntryPoint — this is for the rarer case
 * where code deeper in a service needs to assert identity again. Maps to 401.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
