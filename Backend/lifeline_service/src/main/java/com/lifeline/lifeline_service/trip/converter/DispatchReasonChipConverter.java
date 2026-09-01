package com.lifeline.lifeline_service.trip.converter;

import com.lifeline.lifeline_service.trip.enums.DispatchReasonChip;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Maps DispatchReasonChip enum to the DB ENUM strings that contain spaces
 * and apostrophes, exactly as defined in the trip_dispatch_logs DDL.
 */
@Converter(autoApply = true)
public class DispatchReasonChipConverter implements AttributeConverter<DispatchReasonChip, String> {

    @Override
    public String convertToDatabaseColumn(DispatchReasonChip attribute) {
        if (attribute == null) return null;
        return switch (attribute) {
            case WAS_ON_A_CALL           -> "Was on a call";
            case VEHICLE_ISSUE           -> "Vehicle issue";
            case DIDNT_SEE_THE_ALERT     -> "Didn't see the alert";
            case UNABLE_TO_TAKE_THIS_CASE -> "Unable to take this case";
            case OTHER                   -> "Other";
        };
    }

    @Override
    public DispatchReasonChip convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case "Was on a call"            -> DispatchReasonChip.WAS_ON_A_CALL;
            case "Vehicle issue"            -> DispatchReasonChip.VEHICLE_ISSUE;
            case "Didn't see the alert"     -> DispatchReasonChip.DIDNT_SEE_THE_ALERT;
            case "Unable to take this case" -> DispatchReasonChip.UNABLE_TO_TAKE_THIS_CASE;
            case "Other"                    -> DispatchReasonChip.OTHER;
            default -> throw new IllegalArgumentException(
                    "Unknown DB value for DispatchReasonChip: " + dbData);
        };
    }
}
