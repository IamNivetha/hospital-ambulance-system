package com.lifeline.ai_service.hospital.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifeline.ai_service.client.OpenAiClient;
import com.lifeline.ai_service.config.OpenAiConfig;
import com.lifeline.ai_service.exception.AiServiceException;
import com.lifeline.ai_service.hospital.dto.HospitalRecommendationRequest;
import com.lifeline.ai_service.hospital.dto.HospitalRecommendationResponse;
import com.lifeline.ai_service.hospital.prompt.HospitalPromptBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HospitalRecommendationService {

    private final OpenAiClient openAiClient;
    private final HospitalPromptBuilder promptBuilder;
    private final ObjectMapper objectMapper;
    private final OpenAiConfig config;

    public HospitalRecommendationResponse getRecommendations(HospitalRecommendationRequest request) {
        if (request.getCandidates() == null || request.getCandidates().isEmpty()) {
            throw new IllegalArgumentException("Candidates list cannot be empty");
        }

        String rawJson;
        if (config.getApiKey() == null || config.getApiKey().trim().isEmpty() || "CONFIGURE_DEFAULT_MODEL".equals(config.getApiKey())) {
            log.warn("OpenAI API key is missing or not configured. Running in local mock recommendation sandbox mode.");
            try {
                List<Map<String, Object>> recList = new ArrayList<>();
                int rank = 1;
                for (HospitalRecommendationRequest.HospitalCandidate cand : request.getCandidates()) {
                    Map<String, Object> rec = new HashMap<>();
                    rec.put("organizationId", cand.getOrganizationId());
                    rec.put("rank", rank++);
                    double score = 100.0 - cand.getDistanceKm() * 4.0;
                    if (cand.isSpecializationMatch()) score += 10.0;
                    if (cand.isIcuAvailable()) score += 15.0;
                    score = Math.max(0.0, Math.min(100.0, score));
                    rec.put("score", score);
                    rec.put("reason", "Local sandbox simulation: Ranked based on distance and clinical capabilities (ICU/Specialization matches)");
                    recList.add(rec);
                }

                // Sort by score descending to represent mock smart ranking
                recList.sort((a, b) -> Double.compare((Double) b.get("score"), (Double) a.get("score")));
                for (int i = 0; i < recList.size(); i++) {
                    recList.get(i).put("rank", i + 1);
                }

                Map<String, Object> mockResponse = new HashMap<>();
                mockResponse.put("model", "local-sandbox-simulation");
                mockResponse.put("recommendations", recList);
                rawJson = objectMapper.writeValueAsString(mockResponse);
            } catch (Exception e) {
                throw new AiServiceException("Failed to generate mock recommendation: " + e.getMessage(), e);
            }
        } else {
            String systemPrompt = promptBuilder.buildSystemPrompt();
            String userPrompt = promptBuilder.buildUserPrompt(request);
            rawJson = openAiClient.callChatCompletion(systemPrompt, userPrompt);
        }

        HospitalRecommendationResponse response;
        try {
            response = objectMapper.readValue(rawJson, HospitalRecommendationResponse.class);
        } catch (Exception e) {
            log.error("Failed to parse OpenAI response JSON: {}", rawJson, e);
            throw new AiServiceException("Malformed ranking response from AI: " + e.getMessage(), e);
        }

        if (response == null || response.getRecommendations() == null) {
            throw new AiServiceException("AI response contains empty recommendations.");
        }

        Set<String> inputIds = request.getCandidates().stream()
                .map(HospitalRecommendationRequest.HospitalCandidate::getOrganizationId)
                .collect(Collectors.toSet());

        List<HospitalRecommendationResponse.RecommendationDto> validatedRecommendations = new ArrayList<>();
        Set<String> processedIds = new HashSet<>();

        for (HospitalRecommendationResponse.RecommendationDto rec : response.getRecommendations()) {
            String orgId = rec.getOrganizationId();

            if (orgId == null) {
                continue;
            }

            // Reject hallucinated organization IDs
            if (!inputIds.contains(orgId)) {
                log.warn("AI returned hallucinated organization ID: {}", orgId);
                continue;
            }

            // Reject duplicate organization IDs in response
            if (processedIds.contains(orgId)) {
                log.warn("AI returned duplicate organization ID in recommendations: {}", orgId);
                continue;
            }

            processedIds.add(orgId);
            validatedRecommendations.add(rec);
        }

        for (int i = 0; i < validatedRecommendations.size(); i++) {
            validatedRecommendations.get(i).setRank(i + 1);
        }

        // If the AI omitted some valid candidates, append them at the end using a deterministic fallback ordering
        List<HospitalRecommendationRequest.HospitalCandidate> omittedCandidates = request.getCandidates().stream()
                .filter(cand -> !processedIds.contains(cand.getOrganizationId()))
                .sorted(Comparator.comparing(HospitalRecommendationRequest.HospitalCandidate::getDistanceKm)
                        .thenComparing(HospitalRecommendationRequest.HospitalCandidate::getOrganizationId))
                .collect(Collectors.toList());

        int rankOffset = validatedRecommendations.size() + 1;
        for (HospitalRecommendationRequest.HospitalCandidate omitted : omittedCandidates) {
            validatedRecommendations.add(HospitalRecommendationResponse.RecommendationDto.builder()
                    .organizationId(omitted.getOrganizationId())
                    .rank(rankOffset++)
                    .score(0.0)
                    .reason("Appended at the end as fallback (omitted by AI service)")
                    .build());
        }

        return HospitalRecommendationResponse.builder()
                .model(response.getModel())
                .recommendations(validatedRecommendations)
                .build();
    }
}
