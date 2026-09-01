package com.lifeline.auth_service.policy.controller;

import com.lifeline.auth_service.policy.dto.PolicyRequest;
import com.lifeline.auth_service.policy.entity.PrivacyPolicy;
import com.lifeline.auth_service.policy.entity.TermsAndConditions;
import com.lifeline.auth_service.policy.service.PolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    @GetMapping("/terms/active")
    public ResponseEntity<TermsAndConditions> getActiveTerms() {
        return ResponseEntity.ok(policyService.getActiveTerms());
    }

    @GetMapping("/privacy/active")
    public ResponseEntity<PrivacyPolicy> getActivePrivacyPolicy() {
        return ResponseEntity.ok(policyService.getActivePrivacyPolicy());
    }

    @PostMapping("/terms")
    public ResponseEntity<TermsAndConditions> publishTerms(@Valid @RequestBody PolicyRequest request) {
        return ResponseEntity.ok(policyService.publishTerms(request));
    }

    @PostMapping("/privacy")
    public ResponseEntity<PrivacyPolicy> publishPrivacyPolicy(@Valid @RequestBody PolicyRequest request) {
        return ResponseEntity.ok(policyService.publishPrivacyPolicy(request));
    }
}
