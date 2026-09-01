package com.lifeline.lifeline_service.emergency.service;

import com.lifeline.lifeline_service.emergency.config.TriageConfig;
import com.lifeline.lifeline_service.emergency.dto.EmergencyRequest2;
import com.lifeline.lifeline_service.emergency.enums.EmergencySeverity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TriageService {

    private final TriageConfig config;

    public EmergencySeverity calculate(EmergencyRequest2 req) {
        int score = 0;

        // 1. Consciousness
        if (Boolean.FALSE.equals(req.getIsConscious())) {
            score += config.getUnconsciousWeight();
        }

        // 2. Oxygen Needed
        if (Boolean.TRUE.equals(req.getNeedsOxygen())) {
            score += config.getOxygenNeededWeight();
        }

        // 3. Child or Elderly
        if (req.getPatientAgeAtRequest() != null) {
            int age = req.getPatientAgeAtRequest();
            if (age < 12 || age > 65) {
                score += config.getChildOrElderlyWeight();
            }
        }

        // 4. Symptoms / Emergency Type Keyword matching (case-insensitive)
        String symptoms = req.getSymptoms() != null ? req.getSymptoms().toLowerCase() : "";
        String emergencyType = req.getEmergencyType() != null ? req.getEmergencyType().toLowerCase() : "";

        // Severe bleeding keyword
        if (matchesAnyKeyword(symptoms, emergencyType, config.getSevereBleedingKeywords())) {
            score += config.getSevereBleedingKeywordWeight();
        }

        // Chest pain keyword
        if (matchesAnyKeyword(symptoms, emergencyType, config.getChestPainKeywords())) {
            score += config.getChestPainKeywordWeight();
        }

        // Major accident keyword
        if (matchesAnyKeyword(symptoms, emergencyType, config.getMajorAccidentTypes())) {
            score += config.getMajorAccidentTypeWeight();
        }

        // Not breathing keyword check (e.g. "breath", "respirat", "apnea", "suffocat", "asphyx")
        if (symptoms.contains("breath") || symptoms.contains("respirat") || symptoms.contains("apnea") || symptoms.contains("suffocat") ||
            emergencyType.contains("breath") || emergencyType.contains("respirat") || emergencyType.contains("apnea") || emergencyType.contains("suffocat")) {
            score += config.getNotBreathingWeight();
        }

        // Map score to EmergencySeverity
        EmergencySeverity computed;
        if (score >= config.getCriticalThreshold()) {
            computed = EmergencySeverity.Critical;
        } else if (score >= config.getMediumThreshold()) {
            computed = EmergencySeverity.Medium;
        } else {
            computed = EmergencySeverity.Low;
        }

        // Maximum check with manualSeverityHint (never let client lower it, only raise it)
        if (req.getManualSeverityHint() != null) {
            EmergencySeverity hint = req.getManualSeverityHint();
            if (hint == EmergencySeverity.Critical) {
                computed = EmergencySeverity.Critical;
            } else if (hint == EmergencySeverity.Medium && computed == EmergencySeverity.Low) {
                computed = EmergencySeverity.Medium;
            }
        }

        return computed;
    }

    private boolean matchesAnyKeyword(String symptoms, String emergencyType, java.util.List<String> keywords) {
        if (keywords == null) return false;
        for (String kw : keywords) {
            String kwLower = kw.toLowerCase();
            if (symptoms.contains(kwLower) || emergencyType.contains(kwLower)) {
                return true;
            }
        }
        return false;
    }
}
