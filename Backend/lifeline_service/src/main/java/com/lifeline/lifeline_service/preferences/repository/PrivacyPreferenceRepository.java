package com.lifeline.lifeline_service.preferences.repository;

import com.lifeline.lifeline_service.common.enums.AppRole;
import com.lifeline.lifeline_service.preferences.entity.PrivacyPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PrivacyPreferenceRepository extends JpaRepository<PrivacyPreference, Long> {
    Optional<PrivacyPreference> findByUserIdAndRole(Long userId, AppRole role);
}
