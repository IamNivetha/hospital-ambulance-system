package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.OrgDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DocumentUploadUrlRequest {

    @NotNull
    private OrgDocumentType documentType;

    @NotBlank
    private String fileName;

    @NotBlank
    private String contentType;
}
