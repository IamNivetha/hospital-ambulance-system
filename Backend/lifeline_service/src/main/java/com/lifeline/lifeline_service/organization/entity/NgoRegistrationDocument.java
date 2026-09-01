package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.organization.enums.NgoDocumentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ngo_registration_documents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NgoRegistrationDocument {

    @Id
    @Column(name = "document_id", columnDefinition = "CHAR(36)", updatable = false)
    private String documentId;

    @Column(name = "registration_request_id", nullable = false, columnDefinition = "CHAR(36)")
    private String registrationRequestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private NgoDocumentType documentType;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "uploaded_by")
    private Long uploadedBy;

    @CreationTimestamp
    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "cloudinary_url", nullable = false, length = 1000)
    private String cloudinaryUrl;

    @PrePersist
    public void ensureId() {
        if (documentId == null) {
            documentId = UUID.randomUUID().toString();
        }
    }
}
