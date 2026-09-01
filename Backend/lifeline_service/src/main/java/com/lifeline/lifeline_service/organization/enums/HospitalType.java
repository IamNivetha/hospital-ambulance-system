package com.lifeline.lifeline_service.organization.enums;

/** Mirrors organizations.hospital_type ENUM. Only set when org_type = hospital.
 *  NOTE: "private" is a reserved Java keyword, so the constant is named PRIVATE and mapped
 *  to the literal DB value "private" via HospitalTypeConverter - see that class. */
public enum HospitalType {
    GOVERNMENT,
    PRIVATE,
    TRUST,
    CORPORATE,
    MEDICAL_COLLEGE,
    ESI,
    MILITARY,
    OTHER
}
