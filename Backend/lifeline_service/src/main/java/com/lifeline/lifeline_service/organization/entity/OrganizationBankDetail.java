package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.organization.enums.BankAccountType;
import com.lifeline.lifeline_service.organization.enums.BankVerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "organization_bank_details")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationBankDetail {

    @Id
    @Column(name = "bank_detail_id", columnDefinition = "CHAR(36)", updatable = false)
    private String bankDetailId;

    @Column(name = "organization_id", nullable = false, columnDefinition = "CHAR(36)")
    private String organizationId;

    @Column(name = "account_holder_name", nullable = false, length = 150)
    private String accountHolderName;

    @Column(name = "bank_name", nullable = false, length = 150)
    private String bankName;

    @Column(name = "account_number_encrypted", nullable = false, length = 500)
    private String accountNumberEncrypted;

    @Column(name = "account_number_last4", nullable = false, length = 4)
    private String accountNumberLast4;

    @Column(name = "ifsc_code", nullable = false, length = 20)
    private String ifscCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false)
    private BankAccountType accountType;

    @Column(name = "upi_id", length = 150)
    private String upiId;

    @Enumerated(EnumType.STRING)
    @Column(name = "bank_verification_status", nullable = false)
    private BankVerificationStatus bankVerificationStatus;

    @Column(name = "verification_reference", length = 255)
    private String verificationReference;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "is_primary", nullable = false)
    private boolean isPrimary;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (bankDetailId == null) {
            bankDetailId = UUID.randomUUID().toString();
        }
        if (bankVerificationStatus == null) {
            bankVerificationStatus = BankVerificationStatus.PENDING;
        }
    }
}
