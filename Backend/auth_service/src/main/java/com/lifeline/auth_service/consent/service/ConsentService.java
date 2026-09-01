package com.lifeline.auth_service.consent.service;

import com.lifeline.auth_service.consent.dto.ConsentRequest;
import com.lifeline.auth_service.consent.entity.UserConsent;
import com.lifeline.auth_service.consent.repository.UserConsentRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsentService {

    private final UserConsentRepository consentRepository;

    public UserConsent recordConsent(ConsentRequest request, HttpServletRequest httpRequest) {
        UserConsent consent = UserConsent.builder()
                .userId(request.getUserId())
                .termsVersion(request.getTermsVersion())
                .privacyVersion(request.getPrivacyVersion())
                .ipAddress(httpRequest.getRemoteAddr())
                .deviceInfo(request.getDeviceInfo())
                .build();
        return consentRepository.save(consent);
    }

    public List<UserConsent> getHistoryForUser(Long userId) {
        return consentRepository.findByUserIdOrderByAcceptedAtDesc(userId);
    }
}
