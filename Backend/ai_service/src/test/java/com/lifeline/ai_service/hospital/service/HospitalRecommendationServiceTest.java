package com.lifeline.ai_service.hospital.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifeline.ai_service.client.OpenAiClient;
import com.lifeline.ai_service.hospital.dto.HospitalRecommendationRequest;
import com.lifeline.ai_service.hospital.dto.HospitalRecommendationResponse;
import com.lifeline.ai_service.hospital.prompt.HospitalPromptBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class HospitalRecommendationServiceTest {

    private HospitalRecommendationService service;

    @Mock
    private OpenAiClient openAiClient;

    @Mock
    private com.lifeline.ai_service.config.OpenAiConfig config;

    private HospitalPromptBuilder promptBuilder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(config.getApiKey()).thenReturn("test-api-key");
        promptBuilder = new HospitalPromptBuilder(objectMapper);
        service = new HospitalRecommendationService(openAiClient, promptBuilder, objectMapper, config);
    }

    @Test
    void testGetRecommendations_ValidCandidates() {
        // Setup input request
        HospitalRecommendationRequest request = HospitalRecommendationRequest.builder()
                .ticketCode("TKT-123")
                .severity("CRITICAL")
                .emergencyType("Trauma")
                .patientLocation(new HospitalRecommendationRequest.PatientLocation(12.34, 56.78))
                .candidates(List.of(
                        new HospitalRecommendationRequest.HospitalCandidate("H1", 5.0, 3, true, true, true, true, true, true),
                        new HospitalRecommendationRequest.HospitalCandidate("H2", 10.0, 2, true, true, true, true, true, true)
                ))
                .build();

        // Setup AI mock response
        HospitalRecommendationResponse mockAiResponse = HospitalRecommendationResponse.builder()
                .model("gpt-4o")
                .recommendations(List.of(
                        new HospitalRecommendationResponse.RecommendationDto("H2", 1, 95.0, "Better beds"),
                        new HospitalRecommendationResponse.RecommendationDto("H1", 2, 80.0, "Closer")
                ))
                .build();

        try {
            String jsonResponse = objectMapper.writeValueAsString(mockAiResponse);
            when(openAiClient.callChatCompletion(anyString(), anyString())).thenReturn(jsonResponse);
        } catch (Exception e) {
            fail("Serialization failed");
        }

        HospitalRecommendationResponse response = service.getRecommendations(request);

        assertNotNull(response);
        assertEquals(2, response.getRecommendations().size());
        assertEquals("H2", response.getRecommendations().get(0).getOrganizationId());
        assertEquals(1, response.getRecommendations().get(0).getRank());
        assertEquals("H1", response.getRecommendations().get(1).getOrganizationId());
        assertEquals(2, response.getRecommendations().get(1).getRank());
    }

    @Test
    void testGetRecommendations_HallucinatedAndDuplicates() {
        HospitalRecommendationRequest request = HospitalRecommendationRequest.builder()
                .ticketCode("TKT-123")
                .severity("CRITICAL")
                .emergencyType("Trauma")
                .patientLocation(new HospitalRecommendationRequest.PatientLocation(12.34, 56.78))
                .candidates(List.of(
                        new HospitalRecommendationRequest.HospitalCandidate("H1", 5.0, 3, true, true, true, true, true, true),
                        new HospitalRecommendationRequest.HospitalCandidate("H2", 10.0, 2, true, true, true, true, true, true)
                ))
                .build();

        // AI response contains:
        // - H2 (valid)
        // - H3 (hallucinated)
        // - H2 (duplicate)
        HospitalRecommendationResponse mockAiResponse = HospitalRecommendationResponse.builder()
                .model("gpt-4o")
                .recommendations(List.of(
                        new HospitalRecommendationResponse.RecommendationDto("H2", 1, 95.0, "Better beds"),
                        new HospitalRecommendationResponse.RecommendationDto("H3", 2, 90.0, "Hallucinated"),
                        new HospitalRecommendationResponse.RecommendationDto("H2", 3, 85.0, "Duplicate")
                ))
                .build();

        try {
            String jsonResponse = objectMapper.writeValueAsString(mockAiResponse);
            when(openAiClient.callChatCompletion(anyString(), anyString())).thenReturn(jsonResponse);
        } catch (Exception e) {
            fail("Serialization failed");
        }

        HospitalRecommendationResponse response = service.getRecommendations(request);

        assertNotNull(response);
        // Valid candidates list will have H2 first, then H1 appended because it was omitted by AI
        assertEquals(2, response.getRecommendations().size());
        assertEquals("H2", response.getRecommendations().get(0).getOrganizationId());
        assertEquals(1, response.getRecommendations().get(0).getRank());
        
        // H1 was omitted, so it must be appended deterministically
        assertEquals("H1", response.getRecommendations().get(1).getOrganizationId());
        assertEquals(2, response.getRecommendations().get(1).getRank());
        assertEquals(0.0, response.getRecommendations().get(1).getScore());
    }

    @Test
    void testGetRecommendations_SandboxModeWhenKeyNull() {
        // Setup config key to be null to trigger sandbox mode
        when(config.getApiKey()).thenReturn(null);

        HospitalRecommendationRequest request = HospitalRecommendationRequest.builder()
                .ticketCode("TKT-123")
                .severity("CRITICAL")
                .emergencyType("Trauma")
                .patientLocation(new HospitalRecommendationRequest.PatientLocation(12.34, 56.78))
                .candidates(List.of(
                        new HospitalRecommendationRequest.HospitalCandidate("H1", 5.0, 3, true, true, true, true, true, true),
                        new HospitalRecommendationRequest.HospitalCandidate("H2", 10.0, 2, true, true, true, true, true, true)
                ))
                .build();

        HospitalRecommendationResponse response = service.getRecommendations(request);

        assertNotNull(response);
        assertEquals("local-sandbox-simulation", response.getModel());
        assertEquals(2, response.getRecommendations().size());
        // Since both candidates are present in input candidates list, verify they are ranked and processed
        assertNotNull(response.getRecommendations().get(0).getOrganizationId());
        assertEquals(1, response.getRecommendations().get(0).getRank());
        assertEquals(2, response.getRecommendations().get(1).getRank());
    }
}
