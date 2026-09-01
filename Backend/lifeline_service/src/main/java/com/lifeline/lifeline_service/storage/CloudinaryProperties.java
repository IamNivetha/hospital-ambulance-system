package com.lifeline.lifeline_service.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "cloudinary")
public class CloudinaryProperties {

    private String cloudName;

    private String apiKey;

    private String apiSecret;

    /**
     * Root folder for all LifeLine files.
     */
    private String rootFolder = "lifeline";

    /**
     * Maximum size of a single uploaded file.
     *
     * Default: 10 MB
     */
    private long maxFileSizeBytes = 10L * 1024 * 1024;
}