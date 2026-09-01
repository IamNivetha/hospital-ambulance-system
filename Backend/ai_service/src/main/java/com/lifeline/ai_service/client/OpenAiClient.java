package com.lifeline.ai_service.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifeline.ai_service.config.OpenAiConfig;
import com.lifeline.ai_service.exception.AiServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OpenAiClient {

    private final OpenAiConfig config;
    private final ObjectMapper objectMapper;

    public String callChatCompletion(String systemPrompt, String userPrompt) {
        if (config.getApiKey() == null || config.getApiKey().trim().isEmpty() || "CONFIGURE_DEFAULT_MODEL".equals(config.getApiKey())) {
            throw new AiServiceException("OpenAI API key is missing or not configured.");
        }

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(config.getTimeoutSeconds() * 1000);
        factory.setReadTimeout(config.getTimeoutSeconds() * 1000);
        RestTemplate restTemplate = new RestTemplate(factory);

        String url = "https://api.openai.com/v1/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(config.getApiKey());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", config.getModel());

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));
        requestBody.put("messages", messages);
        requestBody.put("response_format", Map.of("type", "json_object"));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            log.info("Calling OpenAI Chat Completion using model: {}", config.getModel());
            Map<String, Object> response = restTemplate.postForObject(url, entity, Map.class);
            if (response == null || !response.containsKey("choices")) {
                throw new AiServiceException("Empty response or missing 'choices' from OpenAI API.");
            }

            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new AiServiceException("No choices returned from OpenAI API.");
            }

            Map<String, Object> choice = choices.get(0);
            Map<String, Object> message = (Map<String, Object>) choice.get("message");
            if (message == null || !message.containsKey("content")) {
                throw new AiServiceException("Missing message content from OpenAI choice.");
            }

            return (String) message.get("content");
        } catch (Exception e) {
            log.error("Error communicating with OpenAI API: {}", e.getMessage(), e);
            throw new AiServiceException("Failed to call OpenAI API: " + e.getMessage(), e);
        }
    }
}
