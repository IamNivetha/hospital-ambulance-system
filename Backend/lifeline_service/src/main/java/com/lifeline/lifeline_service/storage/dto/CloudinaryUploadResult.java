package com.lifeline.lifeline_service.storage.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudinaryUploadResult {

    private String publicId;

    private String secureUrl;

    private String format;

    private Long bytes;

    private String resourceType;
}