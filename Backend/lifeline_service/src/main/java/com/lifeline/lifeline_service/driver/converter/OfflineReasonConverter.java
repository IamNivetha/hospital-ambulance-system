package com.lifeline.lifeline_service.driver.converter;

import com.lifeline.lifeline_service.driver.enums.OfflineReason;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OfflineReasonConverter implements AttributeConverter<OfflineReason, String> {

    @Override
    public String convertToDatabaseColumn(OfflineReason attribute) {
        if (attribute == null) return null;
        return switch (attribute) {
            case AMBULANCE_PROBLEM -> "Ambulance problem";
            case PERSONAL_REASON -> "Personal reason";
            case OTHER -> "Other";
        };
    }

    @Override
    public OfflineReason convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case "Ambulance problem" -> OfflineReason.AMBULANCE_PROBLEM;
            case "Personal reason" -> OfflineReason.PERSONAL_REASON;
            case "Other" -> OfflineReason.OTHER;
            default -> throw new IllegalArgumentException("Unknown database value for OfflineReason: " + dbData);
        };
    }
}
