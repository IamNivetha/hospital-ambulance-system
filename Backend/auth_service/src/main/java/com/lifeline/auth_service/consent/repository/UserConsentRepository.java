package com.lifeline.auth_service.consent.repository;

import com.lifeline.auth_service.consent.entity.UserConsent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserConsentRepository extends JpaRepository<UserConsent, Long> {
    List<UserConsent> findByUserIdOrderByAcceptedAtDesc(Long userId);
}
