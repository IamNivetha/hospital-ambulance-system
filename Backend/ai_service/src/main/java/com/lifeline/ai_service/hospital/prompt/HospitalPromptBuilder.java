package com.lifeline.ai_service.hospital.prompt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifeline.ai_service.hospital.dto.HospitalRecommendationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HospitalPromptBuilder {

    private final ObjectMapper objectMapper;

    public String buildUserPrompt(HospitalRecommendationRequest request) {
        String candidatesJson;
        try {
            candidatesJson = objectMapper.writeValueAsString(request.getCandidates());
        } catch (JsonProcessingException e) {
            candidatesJson = "[]";
        }

        String locationStr = request.getPatientLocation() != null ? 
            String.format("Latitude: %f, Longitude: %f", request.getPatientLocation().getLatitude(), request.getPatientLocation().getLongitude()) : "N/A";

        return String.format(
            "Ticket Code: %s\n" +
            "Severity: %s\n" +
            "Emergency Type: %s\n" +
            "Patient Location: %s\n\n" +
            "Candidate Hospitals (JSON array):\n%s\n\n" +
            "Please rank these candidates based on medical suitability (severity, emergency/ICU beds, specialization match, department match) first, " +
            "and distance as a tie-breaker. Output only JSON matching the requested structure.",
            request.getTicketCode(),
            request.getSeverity(),
            request.getEmergencyType(),
            locationStr,
            candidatesJson
        );
    }

    public String buildSystemPrompt() {
        return "You are an expert AI hospital recommendation engine for the LIFELINE Smart Dispatch system.\n" +
               "The backend has already filtered candidates for eligibility. You are only ranking the provided candidates.\n" +
               "Rules:\n" +
               "1. Rank ONLY candidate organizationIds supplied in the request.\n" +
               "2. Never invent organization IDs. If a candidate ID was not provided in the request, do not include it.\n" +
               "3. Return every candidate at most once.\n" +
               "4. Prefer medical suitability (specializationMatch, departmentMatch, icuAvailable, emergencyAvailable, stabilizationCapable) before distance.\n" +
               "5. For Critical emergencies, ICU and emergency capability should be strongly preferred.\n" +
               "6. Specialization match should be preferred when relevant.\n" +
               "7. Bed availability matters (more beds is better for buffer).\n" +
               "8. Distance is a tie-breaker after safety/capability.\n" +
               "9. Do not make the final reservation decision. You are only scoring and ranking.\n" +
               "10. Do not provide medical diagnosis.\n" +
               "11. Explain ranking briefly in the 'reason' field of each recommendation.\n" +
               "12. You must return a ranked list in JSON format containing a list of recommendations, each having: organizationId (string), rank (integer starting at 1), score (double between 0 and 100), and reason (string).\n" +
               "Your response must be a JSON object with this structure:\n" +
               "{\n" +
               "  \"recommendations\": [\n" +
               "    { \"organizationId\": \"id1\", \"rank\": 1, \"score\": 95.0, \"reason\": \"explanation\" },\n" +
               "    { \"organizationId\": \"id2\", \"rank\": 2, \"score\": 80.0, \"reason\": \"explanation\" }\n" +
               "  ]\n" +
               "}";
    }
}
