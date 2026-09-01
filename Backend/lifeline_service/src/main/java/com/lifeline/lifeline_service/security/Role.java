package com.lifeline.lifeline_service.security;

/**
 * Mirrors the `role` ENUM used in lifeline_db.privacy_preferences and
 * lifeline_db.notification_preferences:
 *   'PATIENT','BYSTANDER','DRIVER','AMBULANCE-PROVIDER','HOSPITAL_ADMIN','SYSTEM_ADMIN'
 *
 * NOTE: the DB value for the ambulance-provider role uses a HYPHEN
 * ("AMBULANCE-PROVIDER"), which isn't a legal Java enum constant name.
 * AMBULANCE_PROVIDER (underscore) is the Java-side name; use
 * toDbValue()/fromDbValue() (or a JPA AttributeConverter built on top of
 * these, once the entity for these tables exists) to translate — never
 * compare Role.name() directly against the DB column.
 */
public enum Role {

    PATIENT("PATIENT"),
    BYSTANDER("BYSTANDER"),
    DRIVER("DRIVER"),
    AMBULANCE_PROVIDER("AMBULANCE-PROVIDER"),
    HOSPITAL_ADMIN("HOSPITAL_ADMIN"),
    SYSTEM_ADMIN("SYSTEM_ADMIN");

    private final String dbValue;

    Role(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static Role fromDbValue(String dbValue) {
        for (Role role : values()) {
            if (role.dbValue.equalsIgnoreCase(dbValue)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role DB value: " + dbValue);
    }

    /** For roles arriving on the JWT's "roles" claim from auth_service (plain names, no hyphen). */
    public static Role fromJwtRole(String jwtRole) {
        String normalized = jwtRole.startsWith("ROLE_") ? jwtRole.substring(5) : jwtRole;
        return Role.valueOf(normalized.toUpperCase());
    }
}
