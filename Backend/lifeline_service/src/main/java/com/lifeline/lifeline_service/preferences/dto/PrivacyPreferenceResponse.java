package com.lifeline.lifeline_service.preferences.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrivacyPreferenceResponse {
    private Long userId;
    private String role;
    private Boolean liveLocationSharing;
    private Boolean shareMedicalInformation;
    private Boolean analyticsEnabled;
    private LocalDateTime updatedAt;
}
