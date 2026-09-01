package com.lifeline.lifeline_service.exception;

/** Thrown when a requested entity (patient, organization, driver, trip, ...) doesn't exist. Maps to 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
