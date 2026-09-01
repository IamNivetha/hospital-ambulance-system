package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.AmbulanceDocumentType;
import com.lifeline.lifeline_service.ambulance.enums.DocVerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceDocumentResponse {
    private String documentId;
    private String ambulanceId;
    private AmbulanceDocumentType documentType;
    private String fileName;
    private String documentUrl;
    private String contentType;
    private Long fileSizeBytes;
    private String uploadedByDriverId;
    private DocVerificationStatus verificationStatus;
    private String rejectionReason;
    private LocalDateTime uploadedAt;
    private LocalDateTime verifiedAt;
}
