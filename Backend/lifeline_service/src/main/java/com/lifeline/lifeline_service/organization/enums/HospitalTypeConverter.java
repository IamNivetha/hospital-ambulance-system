package com.lifeline.lifeline_service.organization.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * organizations.hospital_type ENUM values are lowercase in the DB
 * ('government','private','trust','corporate','medical_college','esi','military','other').
 * HospitalType's Java constants are uppercase (PRIVATE can't be lowercase "private" -
 * that's a reserved keyword), so every value goes through this converter rather than
 * relying on @Enumerated(STRING) name()-matching.
 */
@Converter
public class HospitalTypeConverter implements AttributeConverter<HospitalType, String> {

    @Override
    public String convertToDatabaseColumn(HospitalType type) {
        return type == null ? null : type.name().toLowerCase();
    }

    @Override
    public HospitalType convertToEntityAttribute(String dbValue) {
        return dbValue == null ? null : HospitalType.valueOf(dbValue.toUpperCase());
    }
}
