package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.organization.enums.DocVerificationStatus;
import com.lifeline.lifeline_service.organization.enums.OrgDocumentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "organization_registration_documents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationRegistrationDocument {

    @Id
    @Column(name = "document_id", columnDefinition = "CHAR(36)", updatable = false)
    private String documentId;

    @Column(name = "registration_request_id", nullable = false, columnDefinition = "CHAR(36)")
    private String registrationRequestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private OrgDocumentType documentType;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "cloudinary_public_id", nullable = false)
    private String cloudinaryPublicId;

    @Column(name = "cloudinary_url", nullable = false)
    private String cloudinaryUrl;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "checksum")
    private String checksum;

    @Column(name = "uploaded_by")
    private Long uploadedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    @Builder.Default
    private DocVerificationStatus verificationStatus = DocVerificationStatus.PENDING;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @CreationTimestamp
    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @PrePersist
    public void ensureId() {
        if (documentId == null) {
            documentId = UUID.randomUUID().toString();
        }
    }
}
