package com.lifeline.lifeline_service.exception;

/**
 * Thrown when the caller IS authenticated but isn't allowed to do this
 * particular thing — e.g. a patient trying to read another patient's
 * record, or a driver role hitting a hospital-only endpoint. Maps to 403.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
