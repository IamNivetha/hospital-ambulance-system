package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.DocVerificationStatus;
import com.lifeline.lifeline_service.organization.enums.OrgDocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationDocumentResponse {
    private String documentId;
    private String registrationRequestId;
    private OrgDocumentType documentType;
    private String fileName;
    private String documentUrl;
    private String contentType;
    private Long fileSizeBytes;
    private DocVerificationStatus verificationStatus;
    private String rejectionReason;
    private LocalDateTime uploadedAt;
    private LocalDateTime verifiedAt;
}
