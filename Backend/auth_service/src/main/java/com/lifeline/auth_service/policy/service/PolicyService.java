package com.lifeline.auth_service.policy.service;

import com.lifeline.auth_service.exception.ResourceNotFoundException;
import com.lifeline.auth_service.policy.dto.PolicyRequest;
import com.lifeline.auth_service.policy.entity.PrivacyPolicy;
import com.lifeline.auth_service.policy.entity.TermsAndConditions;
import com.lifeline.auth_service.policy.repository.PrivacyPolicyRepository;
import com.lifeline.auth_service.policy.repository.TermsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final TermsRepository termsRepository;
    private final PrivacyPolicyRepository privacyPolicyRepository;

    public TermsAndConditions getActiveTerms() {
        return termsRepository.findByIsActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active Terms & Conditions found"));
    }

    public PrivacyPolicy getActivePrivacyPolicy() {
        return privacyPolicyRepository.findByIsActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active Privacy Policy found"));
    }

    @Transactional
    public TermsAndConditions publishTerms(PolicyRequest request) {
        termsRepository.findByIsActiveTrue().ifPresent(existing -> {
            existing.setIsActive(false);
            termsRepository.save(existing);
        });

        TermsAndConditions terms = TermsAndConditions.builder()
                .version(request.getVersion())
                .title(request.getTitle())
                .content(request.getContent())
                .effectiveFrom(request.getEffectiveFrom())
                .isActive(true)
                .build();
        return termsRepository.save(terms);
    }

    @Transactional
    public PrivacyPolicy publishPrivacyPolicy(PolicyRequest request) {
        privacyPolicyRepository.findByIsActiveTrue().ifPresent(existing -> {
            existing.setIsActive(false);
            privacyPolicyRepository.save(existing);
        });

        PrivacyPolicy policy = PrivacyPolicy.builder()
                .version(request.getVersion())
                .title(request.getTitle())
                .content(request.getContent())
                .effectiveFrom(request.getEffectiveFrom())
                .isActive(true)
                .build();
        return privacyPolicyRepository.save(policy);
    }
}
