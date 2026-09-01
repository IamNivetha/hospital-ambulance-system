package com.lifeline.lifeline_service.hospital.enums;

/** Lowercase constants deliberately - mirrors hospital_beds.ward_type / hospital_bed_availability.ward_type ENUM literally. */
public enum WardType {
    icu,
    emergency,
    general_ward,
    nicu,
    ccu,
    hdu,
    maternity,
    pediatric,
    isolation,
    recovery,
    dialysis,
    day_care,
    other
}
