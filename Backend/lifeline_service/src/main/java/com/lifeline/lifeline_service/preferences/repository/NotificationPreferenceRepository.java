package com.lifeline.lifeline_service.preferences.repository;

import com.lifeline.lifeline_service.common.enums.AppRole;
import com.lifeline.lifeline_service.preferences.entity.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {
    Optional<NotificationPreference> findByUserIdAndRole(Long userId, AppRole role);
}
