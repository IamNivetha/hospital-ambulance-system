package com.lifeline.lifeline_service.organization.enums;

/** Lowercase constants deliberately - mirrors organizations.org_type ENUM('hospital','ambulance_provider') literally,
 *  so @Enumerated(EnumType.STRING) matches via name() with no converter needed. */
public enum OrgType {
    hospital,
    ambulance_provider
}
