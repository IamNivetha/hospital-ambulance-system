package com.lifeline.lifeline_service.trip.enums;

public enum TripStatus {
    requested,
    assigned,
    en_route_patient,
    arrived_patient,
    patient_onboard,
    en_route_hospital,
    arrived_hospital,
    handed_over,
    payment_pending,
    completed,
    cancelled
}
