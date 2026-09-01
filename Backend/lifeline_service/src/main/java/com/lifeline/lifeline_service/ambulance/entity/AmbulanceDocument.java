package com.lifeline.lifeline_service.ambulance.entity;

import com.lifeline.lifeline_service.ambulance.enums.AmbulanceDocumentType;
import com.lifeline.lifeline_service.ambulance.enums.DocVerificationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ambulance_documents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceDocument {

    @Id
    @Column(name = "document_id", columnDefinition = "CHAR(36)", updatable = false)
    private String documentId;

    @Column(name = "ambulance_id", nullable = false, columnDefinition = "CHAR(36)")
    private String ambulanceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private AmbulanceDocumentType documentType;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "checksum")
    private String checksum;

    @Column(name = "uploaded_by_driver_id", nullable = false, columnDefinition = "CHAR(36)")
    private String uploadedByDriverId;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    @Builder.Default
    private DocVerificationStatus verificationStatus = DocVerificationStatus.PENDING;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "cloudinary_public_id", nullable = false)
    private String cloudinaryPublicId;

    @Column(name = "cloudinary_url", nullable = false)
    private String cloudinaryUrl;

    @PrePersist
    public void ensureId() {
        if (documentId == null) {
            documentId = UUID.randomUUID().toString();
        }
    }
}
