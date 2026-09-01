package com.lifeline.lifeline_service.hospital.service;

import tools.jackson.databind.ObjectMapper;
import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.enums.EmergencySeverity;
import com.lifeline.lifeline_service.hospital.client.AiHospitalServiceClient;
import com.lifeline.lifeline_service.hospital.dto.AiHospitalRecommendationRequest;
import com.lifeline.lifeline_service.hospital.dto.AiHospitalRecommendationResponse;
import com.lifeline.lifeline_service.hospital.dto.HospitalRankingRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalRankingResult;
import com.lifeline.lifeline_service.hospital.dto.HospitalRecommendation;
import com.lifeline.lifeline_service.hospital.dto.RankingSource;
import com.lifeline.lifeline_service.organization.entity.Organization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AiHospitalRankingServiceTest {

    private AiHospitalRankingService rankingService;

    @Mock
    private AiHospitalServiceClient aiClient;

    @Mock
    private HospitalRankingService mockHospitalRankingService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        rankingService = new AiHospitalRankingService(
                aiClient,
                objectMapper,
                mockHospitalRankingService
        );
    }

    @Test
    void testRank_Success() {
        EmergencyRequest emergency = new EmergencyRequest();
        emergency.setRequestId("req-123");
        emergency.setSeverity(EmergencySeverity.Critical);
        emergency.setPickupLat(BigDecimal.valueOf(12.34));
        emergency.setPickupLng(BigDecimal.valueOf(56.78));

        Organization hospital1 = new Organization();
        hospital1.setOrganizationId("H1");
        hospital1.setLatitude(BigDecimal.valueOf(12.35));
        hospital1.setLongitude(BigDecimal.valueOf(56.79));

        List<Organization> candidates = List.of(hospital1);

        AiHospitalRecommendationResponse mockResponse = AiHospitalRecommendationResponse.builder()
                .model("gpt-4o")
                .recommendations(List.of(
                        AiHospitalRecommendationResponse.RecommendationDto.builder()
                                .organizationId("H1")
                                .rank(1)
                                .score(95.0)
                                .reason("Top choice")
                                .build()
                ))
                .build();
        when(aiClient.getRecommendations(any(AiHospitalRecommendationRequest.class))).thenReturn(mockResponse);

        HospitalRankingRequest rankRequest = HospitalRankingRequest.builder()
                .emergencyRequest(emergency)
                .candidateHospitals(candidates)
                .ticketCode("TKT-12345678")
                .availableBedsMap(Map.of("H1", 5))
                .emergencyAvailableMap(Map.of("H1", true))
                .icuAvailableMap(Map.of("H1", true))
                .build();

        HospitalRankingResult result = rankingService.rank(rankRequest);

        assertNotNull(result);
        assertEquals(RankingSource.OPENAI, result.getRankingSource());
        assertEquals("gpt-4o", result.getModelName());
        assertEquals(1, result.getRecommendations().size());
        assertEquals("H1", result.getRecommendations().get(0).getHospital().getOrganizationId());
        assertEquals(95.0, result.getRecommendations().get(0).getScore());
        assertEquals("Top choice", result.getRecommendations().get(0).getReason());
    }

    @Test
    void testRank_FallbackOnTimeout() {
        EmergencyRequest emergency = new EmergencyRequest();
        emergency.setRequestId("req-123");
        emergency.setSeverity(EmergencySeverity.Critical);

        Organization hospital1 = new Organization();
        hospital1.setOrganizationId("H1");
        List<Organization> candidates = List.of(hospital1);

        when(aiClient.getRecommendations(any(AiHospitalRecommendationRequest.class)))
                .thenThrow(new RuntimeException("Timeout calling AI service"));

        HospitalRankingResult mockFallbackResponse = HospitalRankingResult.builder()
                .recommendations(List.of(
                        HospitalRecommendation.builder()
                                .hospital(hospital1)
                                .score(50.0)
                                .reason("Fallback reason")
                                .build()
                ))
                .rankingSource(RankingSource.MOCK_FALLBACK)
                .build();
        HospitalRankingRequest rankRequest = HospitalRankingRequest.builder()
                .emergencyRequest(emergency)
                .candidateHospitals(candidates)
                .build();
        when(mockHospitalRankingService.rank(rankRequest)).thenReturn(mockFallbackResponse);

        HospitalRankingResult result = rankingService.rank(rankRequest);

        assertNotNull(result);
        assertEquals(RankingSource.MOCK_FALLBACK, result.getRankingSource());
        assertNotNull(result.getFailureReason());
        assertTrue(result.getFailureReason().contains("Timeout calling AI service"));
        assertEquals(1, result.getRecommendations().size());
        assertEquals("H1", result.getRecommendations().get(0).getHospital().getOrganizationId());
        assertEquals(50.0, result.getRecommendations().get(0).getScore());
        assertEquals("Fallback reason", result.getRecommendations().get(0).getReason());

        verify(mockHospitalRankingService, times(1)).rank(rankRequest);
    }
}
