package com.lifeline.lifeline_service.common.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Maps AppRole.AMBULANCE_PROVIDER <-> the DB literal "AMBULANCE-PROVIDER"
 * (lifeline_db's privacy_preferences / notification_preferences role ENUM
 * uses a hyphen, which is not a legal Java identifier character). Every other
 * constant maps 1:1 via name(). Applied explicitly per-field with
 * @Convert(converter = RoleConverter.class) - NOT autoApply, so it never
 * touches unrelated enum columns elsewhere in the service.
 */
@Converter
public class RoleConverter implements AttributeConverter<AppRole, String> {

    private static final String AMBULANCE_PROVIDER_DB_VALUE = "AMBULANCE-PROVIDER";

    @Override
    public String convertToDatabaseColumn(AppRole role) {
        if (role == null) {
            return null;
        }
        return role == AppRole.AMBULANCE_PROVIDER ? AMBULANCE_PROVIDER_DB_VALUE : role.name();
    }

    @Override
    public AppRole convertToEntityAttribute(String dbValue) {
        if (dbValue == null) {
            return null;
        }
        return AMBULANCE_PROVIDER_DB_VALUE.equals(dbValue) ? AppRole.AMBULANCE_PROVIDER : AppRole.valueOf(dbValue);
    }
}
