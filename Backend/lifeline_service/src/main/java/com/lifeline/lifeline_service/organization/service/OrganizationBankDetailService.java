package com.lifeline.lifeline_service.organization.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.EncryptionUtils;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.dto.OrganizationBankDetailRequest;
import com.lifeline.lifeline_service.organization.dto.OrganizationBankDetailResponse;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.entity.OrganizationBankDetail;
import com.lifeline.lifeline_service.organization.enums.BankVerificationStatus;
import com.lifeline.lifeline_service.organization.repository.OrganizationBankDetailRepository;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizationBankDetailService {

    private final OrganizationBankDetailRepository bankDetailRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional
    public OrganizationBankDetailResponse addBankDetail(Long userId, OrganizationBankDetailRequest request) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found for current user"));

        String rawAcc = request.getAccountNumber();
        String last4 = rawAcc.substring(Math.max(0, rawAcc.length() - 4));

        OrganizationBankDetail bankDetail = OrganizationBankDetail.builder()
                .organizationId(org.getOrganizationId())
                .accountHolderName(request.getAccountHolderName())
                .bankName(request.getBankName())
                .accountNumberEncrypted(EncryptionUtils.encrypt(rawAcc))
                .accountNumberLast4(last4)
                .ifscCode(request.getIfscCode())
                .accountType(request.getAccountType())
                .upiId(request.getUpiId())
                .bankVerificationStatus(BankVerificationStatus.PENDING)
                .isPrimary(false)
                .build();

        return toResponse(bankDetailRepository.save(bankDetail));
    }

    @Transactional(readOnly = true)
    public List<OrganizationBankDetailResponse> getMyBankDetails(Long userId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found for current user"));

        return bankDetailRepository.findByOrganizationId(org.getOrganizationId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrganizationBankDetailResponse> getBankDetailsForAdmin(Long adminUserId, String organizationId) {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can view organization bank details");
        }

        return bankDetailRepository.findByOrganizationId(organizationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrganizationBankDetailResponse updateBankDetail(Long userId, String bankDetailId, OrganizationBankDetailRequest request) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found for current user"));

        OrganizationBankDetail bankDetail = bankDetailRepository.findById(bankDetailId)
                .orElseThrow(() -> new ResourceNotFoundException("Bank details not found: " + bankDetailId));

        if (!bankDetail.getOrganizationId().equals(org.getOrganizationId())) {
            throw new AccessDeniedException("You do not have permission to modify this bank detail");
        }

        if (bankDetail.isPrimary() && bankDetail.getBankVerificationStatus() == BankVerificationStatus.VERIFIED) {
            throw new BadRequestException("Cannot edit a verified primary bank account. Add a new account first.");
        }

        String rawAcc = request.getAccountNumber();
        String last4 = rawAcc.substring(Math.max(0, rawAcc.length() - 4));

        bankDetail.setAccountHolderName(request.getAccountHolderName());
        bankDetail.setBankName(request.getBankName());
        bankDetail.setAccountNumberEncrypted(EncryptionUtils.encrypt(rawAcc));
        bankDetail.setAccountNumberLast4(last4);
        bankDetail.setIfscCode(request.getIfscCode());
        bankDetail.setAccountType(request.getAccountType());
        bankDetail.setUpiId(request.getUpiId());
        bankDetail.setBankVerificationStatus(BankVerificationStatus.PENDING); // Reset verification status on edit

        return toResponse(bankDetailRepository.save(bankDetail));
    }

    @Transactional
    public OrganizationBankDetailResponse makePrimary(Long userId, String bankDetailId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found for current user"));

        OrganizationBankDetail bankDetail = bankDetailRepository.findById(bankDetailId)
                .orElseThrow(() -> new ResourceNotFoundException("Bank details not found: " + bankDetailId));

        if (!bankDetail.getOrganizationId().equals(org.getOrganizationId())) {
            throw new AccessDeniedException("You do not have permission to modify this bank detail");
        }

        if (bankDetail.getBankVerificationStatus() != BankVerificationStatus.VERIFIED) {
            throw new BadRequestException("Only a VERIFIED bank account can become the active primary payout account");
        }

        // Transactionally clear primary for other accounts and set this one primary
        bankDetailRepository.clearPrimaryStatusForOrganization(org.getOrganizationId());
        bankDetail.setPrimary(true);

        return toResponse(bankDetailRepository.save(bankDetail));
    }

    @Transactional
    public OrganizationBankDetailResponse verifyBankDetail(Long adminUserId, String bankDetailId, boolean approve, String reference, String reason) {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can verify bank details");
        }

        OrganizationBankDetail bankDetail = bankDetailRepository.findById(bankDetailId)
                .orElseThrow(() -> new ResourceNotFoundException("Bank details not found: " + bankDetailId));

        if (approve) {
            bankDetail.setBankVerificationStatus(BankVerificationStatus.VERIFIED);
            bankDetail.setVerificationReference(reference);
            bankDetail.setRejectionReason(null);
        } else {
            bankDetail.setBankVerificationStatus(BankVerificationStatus.REJECTED);
            bankDetail.setRejectionReason(reason);
            bankDetail.setVerificationReference(null);
            // If it was primary, clear primary status
            if (bankDetail.isPrimary()) {
                bankDetail.setPrimary(false);
            }
        }

        return toResponse(bankDetailRepository.save(bankDetail));
    }

    private OrganizationBankDetailResponse toResponse(OrganizationBankDetail bd) {
        return OrganizationBankDetailResponse.builder()
                .bankDetailId(bd.getBankDetailId())
                .organizationId(bd.getOrganizationId())
                .accountHolderName(bd.getAccountHolderName())
                .bankName(bd.getBankName())
                .accountNumberMasked("XXXX XXXX " + bd.getAccountNumberLast4())
                .ifscCode(bd.getIfscCode())
                .accountType(bd.getAccountType())
                .upiId(bd.getUpiId())
                .bankVerificationStatus(bd.getBankVerificationStatus())
                .verificationReference(bd.getVerificationReference())
                .rejectionReason(bd.getRejectionReason())
                .isPrimary(bd.isPrimary())
                .createdAt(bd.getCreatedAt())
                .updatedAt(bd.getUpdatedAt())
                .build();
    }
}
