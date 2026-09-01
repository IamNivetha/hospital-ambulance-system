package com.lifeline.auth_service.policy.repository;

import com.lifeline.auth_service.policy.entity.PrivacyPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PrivacyPolicyRepository extends JpaRepository<PrivacyPolicy, String> {
    Optional<PrivacyPolicy> findByIsActiveTrue();
}
