package com.lifeline.lifeline_service.preferences.mapper;

import com.lifeline.lifeline_service.preferences.dto.NotificationPreferenceResponse;
import com.lifeline.lifeline_service.preferences.dto.PrivacyPreferenceResponse;
import com.lifeline.lifeline_service.preferences.entity.NotificationPreference;
import com.lifeline.lifeline_service.preferences.entity.PrivacyPreference;
import org.springframework.stereotype.Component;

// One mapper for both preference types - they are small and always change together
// (a role's privacy + notification defaults are provisioned in the same flow).
@Component
public class PreferenceMapper {

    public PrivacyPreferenceResponse toResponse(PrivacyPreference preference) {
        return PrivacyPreferenceResponse.builder()
                .userId(preference.getUserId())
                .role(preference.getRole().name())
                .liveLocationSharing(preference.getLiveLocationSharing())
                .shareMedicalInformation(preference.getShareMedicalInformation())
                .analyticsEnabled(preference.getAnalyticsEnabled())
                .updatedAt(preference.getUpdatedAt())
                .build();
    }

    public NotificationPreferenceResponse toResponse(NotificationPreference preference) {
        return NotificationPreferenceResponse.builder()
                .userId(preference.getUserId())
                .role(preference.getRole().name())
                .pushEnabled(preference.getPushEnabled())
                .smsEnabled(preference.getSmsEnabled())
                .emailEnabled(preference.getEmailEnabled())
                .promotionalEnabled(preference.getPromotionalEnabled())
                .updatedAt(preference.getUpdatedAt())
                .build();
    }
}
