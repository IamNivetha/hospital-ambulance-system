package com.lifeline.lifeline_service.hospital.client;

import com.lifeline.lifeline_service.hospital.dto.AiHospitalRecommendationRequest;
import com.lifeline.lifeline_service.hospital.dto.AiHospitalRecommendationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiHospitalServiceClient {

    @Value("${ai.service.base-url:http://localhost:8082}")
    private String baseUrl;

    @Value("${ai.service.timeout-seconds:5}")
    private int timeoutSeconds;

    public AiHospitalRecommendationResponse getRecommendations(AiHospitalRecommendationRequest request) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutSeconds * 1000);
        factory.setReadTimeout(timeoutSeconds * 1000);
        RestTemplate restTemplate = new RestTemplate(factory);

        String url = baseUrl + "/api/ai/hospitals/recommend";
        log.info("Sending HTTP request to AI Service at {}", url);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AiHospitalRecommendationRequest> entity = new HttpEntity<>(request, headers);
        return restTemplate.postForObject(url, entity, AiHospitalRecommendationResponse.class);
    }
}
