package com.lifeline.lifeline_service.ambulance.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AmbulanceTypeConverter implements AttributeConverter<AmbulanceType, String> {

    @Override
    public String convertToDatabaseColumn(AmbulanceType attribute) {
        if (attribute == null) return null;
        return switch (attribute) {
            case BLS -> "BLS";
            case ALS -> "ALS";
            case ICU -> "ICU";
            case NEONATAL -> "Neonatal";
            case CARDIAC -> "Cardiac";
            case PATIENT_TRANSPORT -> "Patient Transport";
            case PTA -> "PTA";
            case OTHER -> "Other";
        };
    }

    @Override
    public AmbulanceType convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case "BLS" -> AmbulanceType.BLS;
            case "ALS" -> AmbulanceType.ALS;
            case "ICU" -> AmbulanceType.ICU;
            case "Neonatal" -> AmbulanceType.NEONATAL;
            case "Cardiac" -> AmbulanceType.CARDIAC;
            case "Patient Transport" -> AmbulanceType.PATIENT_TRANSPORT;
            case "PTA" -> AmbulanceType.PTA;
            case "Other" -> AmbulanceType.OTHER;
            default -> throw new IllegalArgumentException("Unknown ambulance type: " + dbData);
        };
    }
}
