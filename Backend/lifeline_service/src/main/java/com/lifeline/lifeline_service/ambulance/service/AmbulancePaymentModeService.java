package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeRequest;
import com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeResponse;
import com.lifeline.lifeline_service.ambulance.entity.AmbulancePaymentMode;
import com.lifeline.lifeline_service.ambulance.enums.PaymentMode;
import com.lifeline.lifeline_service.ambulance.mapper.AmbulanceMapper;
import com.lifeline.lifeline_service.ambulance.repository.AmbulancePaymentModeRepository;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AmbulancePaymentModeService {

    private final OrganizationRepository organizationRepository;
    private final AmbulancePaymentModeRepository paymentModeRepository;
    private final AmbulanceMapper mapper;

    // ============================================================
    // CREATE
    // ============================================================

    @Transactional
    public AmbulancePaymentModeResponse create(
            Long userId,
            AmbulancePaymentModeRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);
        validateRequest(request);

        if (paymentModeRepository.existsByOrganizationIdAndPaymentMode(org.getOrganizationId(), request.getPaymentMode())) {
            throw new BadRequestException("Payment mode " + request.getPaymentMode() + " is already configured for this organization");
        }

        AmbulancePaymentMode entity = mapper.toEntity(request, org.getOrganizationId());
        return mapper.toResponse(paymentModeRepository.save(entity));
    }

    // ============================================================
    // READ
    // ============================================================

    @Transactional(readOnly = true)
    public List<AmbulancePaymentModeResponse> list(Long userId) {
        Organization org = resolveAuthorizedProvider(userId);

        return paymentModeRepository.findByOrganizationId(org.getOrganizationId())
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @Transactional
    public AmbulancePaymentModeResponse update(
            Long userId,
            Long paymentModeId,
            AmbulancePaymentModeRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);
        validateRequest(request);

        AmbulancePaymentMode entity = paymentModeRepository
                .findByOrganizationIdAndPaymentModeId(org.getOrganizationId(), paymentModeId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment mode not found: " + paymentModeId));

        if (entity.getPaymentMode() != request.getPaymentMode() &&
                paymentModeRepository.existsByOrganizationIdAndPaymentMode(org.getOrganizationId(), request.getPaymentMode())) {
            throw new BadRequestException("Payment mode " + request.getPaymentMode() + " is already configured for this organization");
        }

        mapper.updateEntity(entity, request);
        return mapper.toResponse(paymentModeRepository.save(entity));
    }

    // ============================================================
    // DELETE
    // ============================================================

    @Transactional
    public void delete(Long userId, Long paymentModeId) {
        Organization org = resolveAuthorizedProvider(userId);

        AmbulancePaymentMode entity = paymentModeRepository
                .findByOrganizationIdAndPaymentModeId(org.getOrganizationId(), paymentModeId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment mode not found: " + paymentModeId));

        paymentModeRepository.delete(entity);
    }

    // ============================================================
    // AUTHORIZATION & HELPERS
    // ============================================================

    private Organization resolveAuthorizedProvider(Long userId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No organization registered for current user"));

        if (org.getOrgType() == OrgType.hospital) {
            if (!Boolean.TRUE.equals(org.getHasAmbulanceService())) {
                throw new IllegalArgumentException("This hospital does not provide ambulance services");
            }
        } else if (org.getOrgType() != OrgType.ambulance_provider) {
            throw new IllegalArgumentException("Only ambulance providers or hospitals with ambulance services can own ambulances");
        }

        return org;
    }

    private void validateRequest(AmbulancePaymentModeRequest request) {
        if (request.getPaymentMode() == PaymentMode.OTHER) {
            if (request.getOtherPaymentMode() == null || request.getOtherPaymentMode().trim().isEmpty()) {
                throw new BadRequestException("otherPaymentMode is required when paymentMode is OTHER");
            }
        } else {
            request.setOtherPaymentMode(null);
        }
    }
}
