package com.lifeline.lifeline_service.emergency;

import com.lifeline.lifeline_service.emergency.config.TriageConfig;
import com.lifeline.lifeline_service.emergency.dto.EmergencyRequest2;
import com.lifeline.lifeline_service.emergency.enums.EmergencySeverity;
import com.lifeline.lifeline_service.emergency.service.TriageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TriageServiceTest {

    private TriageService triageService;
    private TriageConfig config;

    @BeforeEach
    public void setup() {
        config = new TriageConfig();
        config.setUnconsciousWeight(10);
        config.setNotBreathingWeight(15);
        config.setOxygenNeededWeight(5);
        config.setSevereBleedingKeywordWeight(8);
        config.setChestPainKeywordWeight(7);
        config.setMajorAccidentTypeWeight(10);
        config.setChildOrElderlyWeight(3);
        config.setCriticalThreshold(15);
        config.setMediumThreshold(8);
        
        config.setSevereBleedingKeywords(Arrays.asList("bleeding", "hemorrhage", "wound", "cut"));
        config.setChestPainKeywords(Arrays.asList("chest pain", "heart attack", "cardiac", "stroke"));
        config.setMajorAccidentTypes(Arrays.asList("accident", "crash", "fall", "trauma", "burn"));

        triageService = new TriageService(config);
    }

    @Test
    public void testUnconscious() {
        EmergencyRequest2 req = EmergencyRequest2.builder()
                .isConscious(false)
                .needsOxygen(true) // 10 + 5 = 15 -> Critical
                .build();
        assertEquals(EmergencySeverity.Critical, triageService.calculate(req));
    }

    @Test
    public void testMildSymptomYoungAdult() {
        EmergencyRequest2 req = EmergencyRequest2.builder()
                .isConscious(true)
                .needsOxygen(false)
                .patientAgeAtRequest((short) 25)
                .symptoms("mild headache")
                .emergencyType("Other")
                .build();
        assertEquals(EmergencySeverity.Low, triageService.calculate(req));
    }

    @Test
    public void testElderlyChestPain() {
        EmergencyRequest2 req = EmergencyRequest2.builder()
                .isConscious(true)
                .needsOxygen(false)
                .patientAgeAtRequest((short) 72) // 3
                .symptoms("chest pain and discomfort") // 7
                .emergencyType("Others")
                .build();
        assertEquals(EmergencySeverity.Medium, triageService.calculate(req));
    }
}
