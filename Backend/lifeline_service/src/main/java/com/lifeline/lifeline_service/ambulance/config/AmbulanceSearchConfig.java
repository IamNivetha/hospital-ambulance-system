package com.lifeline.lifeline_service.ambulance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "dispatch.ambulance")
@Data
public class AmbulanceSearchConfig {
    private int offerTimeoutSeconds = 30;
    private int maxLocationAgeSeconds = 120;
    private int maxRoutingCandidates = 10;
    
    private TierConfig critical;
    private TierConfig medium;
    private TierConfig low;

    @Data
    public static class TierConfig {
        private List<Integer> radiusStagesKm;
        private List<String> preferredTypes;
        private List<String> secondaryFallbackTypes;
        private List<String> lowestFallbackTypes;
    }
}
