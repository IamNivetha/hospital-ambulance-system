package com.lifeline.auth_service.policy.repository;

import com.lifeline.auth_service.policy.entity.TermsAndConditions;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TermsRepository extends JpaRepository<TermsAndConditions, String> {
    Optional<TermsAndConditions> findByIsActiveTrue();
}
