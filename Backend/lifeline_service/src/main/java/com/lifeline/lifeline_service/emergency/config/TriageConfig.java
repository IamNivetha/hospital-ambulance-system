package com.lifeline.lifeline_service.emergency.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "triage")
@Data
public class TriageConfig {
    private int unconsciousWeight;
    private int notBreathingWeight;
    private int oxygenNeededWeight;
    private int severeBleedingKeywordWeight;
    private int chestPainKeywordWeight;
    private int majorAccidentTypeWeight;
    private int childOrElderlyWeight;
    private int criticalThreshold;
    private int mediumThreshold;
    
    private List<String> severeBleedingKeywords;
    private List<String> chestPainKeywords;
    private List<String> majorAccidentTypes;
}
