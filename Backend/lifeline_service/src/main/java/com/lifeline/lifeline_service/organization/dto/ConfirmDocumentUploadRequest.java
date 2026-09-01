package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.OrgDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Body sent by the frontend AFTER it has successfully PUT the file straight to S3, confirming the upload. */
@Data
public class ConfirmDocumentUploadRequest {

    @NotNull
    private OrgDocumentType documentType;

    @NotBlank
    private String fileKey;

    private String fileName;
    private String contentType;
    private Long fileSizeBytes;
    private String checksum;
}
