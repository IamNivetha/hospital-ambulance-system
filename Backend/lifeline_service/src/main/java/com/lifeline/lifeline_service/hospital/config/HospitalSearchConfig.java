package com.lifeline.lifeline_service.hospital.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "dispatch.hospital")
@Data
public class HospitalSearchConfig {
    private TierConfig critical;
    private TierConfig medium;
    private TierConfig low;
    private int maxSearchRadiusKm = 100;

    @Data
    public static class TierConfig {
        private List<Integer> radiusStagesKm;
    }
}
