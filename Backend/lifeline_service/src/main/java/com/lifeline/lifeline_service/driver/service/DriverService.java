package com.lifeline.lifeline_service.driver.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.driver.dto.*;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.entity.DriverApprovalHistory;
import com.lifeline.lifeline_service.driver.enums.DriverApprovalAction;
import com.lifeline.lifeline_service.driver.enums.DriverRegistrationStatus;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.mapper.DriverMapper;
import com.lifeline.lifeline_service.driver.repository.DriverApprovalHistoryRepository;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final OrganizationRepository organizationRepository;
    private final DriverMapper mapper;
    private final DriverApprovalHistoryRepository approvalHistoryRepository;

    @Transactional
    public DriverResponse register(Long userId, DriverRequest request) {
        if (driverRepository.existsByUserId(userId)) {
            throw new BadRequestException("Driver profile already exists for current user");
        }

        // Verify organization exists
        Organization org = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + request.getOrganizationId()));

        Driver tempEntity = mapper.toEntity(request, userId);

        // Verify duplicate Aadhar in organization
        if (driverRepository.existsByOrganizationIdAndAadharHash(org.getOrganizationId(), tempEntity.getAadharHash())) {
            throw new BadRequestException("A driver with this Aadhar number is already registered in this organization");
        }

        tempEntity.setRegistrationStatus(DriverRegistrationStatus.PENDING);
        tempEntity.setStatus(DriverStatus.OFFLINE);

        return mapper.toResponse(driverRepository.save(tempEntity));
    }

    @Transactional(readOnly = true)
    public DriverResponse getMyProfile(Long userId) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for current user"));
        return mapper.toResponse(driver);
    }

    @Transactional
    public DriverResponse updateMyProfile(Long userId, DriverRequest request) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for current user"));

        // Verify organization exists if changed
        if (!driver.getOrganizationId().equals(request.getOrganizationId())) {
            organizationRepository.findById(request.getOrganizationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + request.getOrganizationId()));
        }

        mapper.updateEntity(driver, request);
        return mapper.toResponse(driverRepository.save(driver));
    }

    @Transactional
    public DriverResponse updateStatus(Long userId, DriverStatusUpdateRequest request) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for current user"));

        if (driver.getRegistrationStatus() != DriverRegistrationStatus.APPROVED) {
            throw new BadRequestException("Cannot toggle active status until driver profile is approved by your organization admin");
        }

        driver.setStatus(request.getStatus());
        return mapper.toResponse(driverRepository.save(driver));
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> listDrivers(Long adminUserId, DriverStatus status) {
        // Resolve admin's organization
        Organization adminOrg = organizationRepository.findByUserId(adminUserId)
                .orElseThrow(() -> new AccessDeniedException("Only organization administrators can view driver profiles"));

        List<Driver> drivers;
        if (status != null) {
            drivers = driverRepository.findByOrganizationIdAndStatus(adminOrg.getOrganizationId(), status);
        } else {
            drivers = driverRepository.findByOrganizationId(adminOrg.getOrganizationId());
        }

        return drivers.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public DriverResponse approveDriver(Long adminUserId, String driverId, DriverApprovalRequest request) {
        // Resolve admin's organization
        Organization adminOrg = organizationRepository.findByUserId(adminUserId)
                .orElseThrow(() -> new AccessDeniedException("Only organization administrators can approve driver profiles"));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found: " + driverId));

        if (!driver.getOrganizationId().equals(adminOrg.getOrganizationId())) {
            throw new AccessDeniedException("You do not have permission to manage drivers outside your organization");
        }

        if (driver.getRegistrationStatus() == request.getStatus()) {
            return mapper.toResponse(driver);
        }

        driver.setRegistrationStatus(request.getStatus());
        if (request.getStatus() == DriverRegistrationStatus.APPROVED) {
            driver.setRejectionReason(null);
            driver.setAppRegisteredAt(LocalDateTime.now());
        } else {
            driver.setRejectionReason(request.getRejectionReason());
            driver.setStatus(DriverStatus.OFFLINE); // Reset to offline if rejected
        }

        Driver savedDriver = driverRepository.save(driver);

        // Record history
        approvalHistoryRepository.save(DriverApprovalHistory.builder()
                .driverId(driverId)
                .approvedBy(adminUserId)
                .action(request.getStatus() == DriverRegistrationStatus.APPROVED ? DriverApprovalAction.APPROVED : DriverApprovalAction.REJECTED)
                .reason(request.getStatus() == DriverRegistrationStatus.APPROVED ? null : request.getRejectionReason())
                .build());

        return mapper.toResponse(savedDriver);
    }

    @Transactional(readOnly = true)
    public List<DriverApprovalHistoryResponse> getDriverApprovalHistory(Long adminUserId, String driverId) {
        Organization adminOrg = organizationRepository.findByUserId(adminUserId)
                .orElseThrow(() -> new AccessDeniedException("Only organization administrators can view driver approval history"));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found: " + driverId));

        if (!driver.getOrganizationId().equals(adminOrg.getOrganizationId())) {
            throw new AccessDeniedException("You do not have permission to view drivers outside your organization");
        }

        return approvalHistoryRepository.findByDriverIdOrderByActionAtDesc(driverId)
                .stream()
                .map(history -> DriverApprovalHistoryResponse.builder()
                        .approvalId(history.getApprovalId())
                        .driverId(history.getDriverId())
                        .approvedBy(history.getApprovedBy())
                        .action(history.getAction())
                        .reason(history.getReason())
                        .actionAt(history.getActionAt())
                        .build())
                .toList();
    }
}
