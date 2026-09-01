package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.BankAccountType;
import com.lifeline.lifeline_service.organization.enums.BankVerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationBankDetailResponse {
    private String bankDetailId;
    private String organizationId;
    private String accountHolderName;
    private String bankName;
    private String accountNumberMasked;
    private String ifscCode;
    private BankAccountType accountType;
    private String upiId;
    private BankVerificationStatus bankVerificationStatus;
    private String verificationReference;
    private String rejectionReason;
    private boolean isPrimary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
