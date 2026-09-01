package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.organization.enums.DocVerificationStatus;
import com.lifeline.lifeline_service.organization.enums.OrgDocumentType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "organization_documents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationDocument {

    @Id
    @Column(name = "document_id", columnDefinition = "CHAR(36)", updatable = false)
    private String documentId;

    @Column(name = "organization_id", nullable = false, columnDefinition = "CHAR(36)")
    private String organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private OrgDocumentType documentType;

    @Column(name = "file_name")
    private String fileName;

    // Set once the file has been uploaded to Cloudinary - see
    // OrganizationService#uploadDocument. cloudinaryPublicId is needed to delete
    // the file later; cloudinaryUrl is the secure, publicly servable URL.
    @Column(name = "cloudinary_public_id")
    private String cloudinaryPublicId;

    @Column(name = "cloudinary_url")
    private String cloudinaryUrl;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "checksum")
    private String checksum;

    // Cross-service reference: auth_service_db.app_users.user_id - intentionally no FK.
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

    @org.hibernate.annotations.CreationTimestamp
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
