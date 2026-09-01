package com.lifeline.lifeline_service.exception;

/**
 * Thrown for state conflicts — e.g. trying to create a second
 * patient_medical_information row for a patient who already has one
 * (UNIQUE patient_id), or double-booking a bed reservation. Maps to 409.
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
