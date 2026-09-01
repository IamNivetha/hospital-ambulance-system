package com.lifeline.lifeline_service.preferences.service;

import com.lifeline.lifeline_service.common.enums.AppRole;
import com.lifeline.lifeline_service.preferences.dto.NotificationPreferenceRequest;
import com.lifeline.lifeline_service.preferences.dto.NotificationPreferenceResponse;
import com.lifeline.lifeline_service.preferences.entity.NotificationPreference;
import com.lifeline.lifeline_service.preferences.mapper.PreferenceMapper;
import com.lifeline.lifeline_service.preferences.repository.NotificationPreferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationPreferenceService {

    private final NotificationPreferenceRepository notificationPreferenceRepository;
    private final PreferenceMapper preferenceMapper;

    @Transactional
    public NotificationPreferenceResponse getOrCreateDefaults(Long userId, AppRole role) {
        NotificationPreference preference = notificationPreferenceRepository.findByUserIdAndRole(userId, role)
                .orElseGet(() -> notificationPreferenceRepository.save(
                        NotificationPreference.builder().userId(userId).role(role).build()
                ));
        return preferenceMapper.toResponse(preference);
    }

    @Transactional
    public NotificationPreferenceResponse update(Long userId, AppRole role, NotificationPreferenceRequest request) {
        NotificationPreference preference = notificationPreferenceRepository.findByUserIdAndRole(userId, role)
                .orElseGet(() -> NotificationPreference.builder().userId(userId).role(role).build());

        if (request.getPushEnabled() != null) {
            preference.setPushEnabled(request.getPushEnabled());
        }
        if (request.getSmsEnabled() != null) {
            preference.setSmsEnabled(request.getSmsEnabled());
        }
        if (request.getEmailEnabled() != null) {
            preference.setEmailEnabled(request.getEmailEnabled());
        }
        if (request.getPromotionalEnabled() != null) {
            preference.setPromotionalEnabled(request.getPromotionalEnabled());
        }

        return preferenceMapper.toResponse(notificationPreferenceRepository.save(preference));
    }
}
