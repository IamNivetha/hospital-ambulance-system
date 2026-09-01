package com.lifeline.lifeline_service.preferences.dto;

import lombok.Data;

@Data
public class PrivacyPreferenceRequest {
    private Boolean liveLocationSharing;
    private Boolean shareMedicalInformation;
    private Boolean analyticsEnabled;
}
