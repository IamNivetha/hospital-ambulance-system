package com.lifeline.lifeline_service.common.enums;

/**
 * Application-wide role enum. Shared by every module that needs to key data
 * off "which role is this user acting as" - today that's privacy_preferences
 * and notification_preferences, but any future per-role table should reuse it
 * instead of redefining its own role enum.
 *
 * Mirrors auth_service_db.roles: PATIENT, DRIVER, AMBULANCE_PROVIDER,
 * HOSPITAL_PROVIDER, SYSTEM_ADMIN. BYSTANDER is lifeline-only (no matching
 * auth_service role - never gets a real app_users row).
 *
 * AMBULANCE_PROVIDER is mapped to the DB literal "AMBULANCE-PROVIDER" via
 * RoleConverter because Java enum constants can't contain a hyphen; every
 * other constant, including HOSPITAL_PROVIDER, maps 1:1 via name().
 *
 * NOTE: lifeline_db's privacy_preferences/notification_preferences.role
 * ENUM must say 'HOSPITAL_PROVIDER', not the old 'HOSPITAL_ADMIN' literal -
 * run the ALTER TABLE migration alongside this change or JPA writes will
 * fail against a stale ENUM definition.
 */
public enum AppRole {
    PATIENT,
    BYSTANDER,
    DRIVER,
    AMBULANCE_PROVIDER,
    HOSPITAL_PROVIDER,
    SYSTEM_ADMIN
}
