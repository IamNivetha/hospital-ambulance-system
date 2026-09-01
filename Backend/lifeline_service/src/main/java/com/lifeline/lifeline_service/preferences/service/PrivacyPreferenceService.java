package com.lifeline.lifeline_service.preferences.service;

import com.lifeline.lifeline_service.common.enums.AppRole;
import com.lifeline.lifeline_service.preferences.dto.PrivacyPreferenceRequest;
import com.lifeline.lifeline_service.preferences.dto.PrivacyPreferenceResponse;
import com.lifeline.lifeline_service.preferences.entity.PrivacyPreference;
import com.lifeline.lifeline_service.preferences.mapper.PreferenceMapper;
import com.lifeline.lifeline_service.preferences.repository.PrivacyPreferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Role-agnostic on purpose: works identically for PATIENT, DRIVER,
// AMBULANCE_PROVIDER, HOSPITAL_PROVIDER and SYSTEM_ADMIN callers - the caller's
// role just comes along as a parameter instead of the module being duplicated
// per role.
@Service
@RequiredArgsConstructor
public class PrivacyPreferenceService {

    private final PrivacyPreferenceRepository privacyPreferenceRepository;
    private final PreferenceMapper preferenceMapper;

    @Transactional
    public PrivacyPreferenceResponse getOrCreateDefaults(Long userId, AppRole role) {
        PrivacyPreference preference = privacyPreferenceRepository.findByUserIdAndRole(userId, role)
                .orElseGet(() -> privacyPreferenceRepository.save(
                        PrivacyPreference.builder().userId(userId).role(role).build()
                ));
        return preferenceMapper.toResponse(preference);
    }

    @Transactional
    public PrivacyPreferenceResponse update(Long userId, AppRole role, PrivacyPreferenceRequest request) {
        PrivacyPreference preference = privacyPreferenceRepository.findByUserIdAndRole(userId, role)
                .orElseGet(() -> PrivacyPreference.builder().userId(userId).role(role).build());

        if (request.getLiveLocationSharing() != null) {
            preference.setLiveLocationSharing(request.getLiveLocationSharing());
        }
        if (request.getShareMedicalInformation() != null) {
            preference.setShareMedicalInformation(request.getShareMedicalInformation());
        }
        if (request.getAnalyticsEnabled() != null) {
            preference.setAnalyticsEnabled(request.getAnalyticsEnabled());
        }

        return preferenceMapper.toResponse(privacyPreferenceRepository.save(preference));
    }
}
