package com.lifeline.lifeline_service.driver.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.driver.dto.DriverLicenseRequest;
import com.lifeline.lifeline_service.driver.dto.DriverLicenseResponse;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.entity.DriverLicense;
import com.lifeline.lifeline_service.driver.enums.LicenseVerificationStatus;
import com.lifeline.lifeline_service.driver.repository.DriverLicenseRepository;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DriverLicenseService {

    private final DriverLicenseRepository licenseRepository;
    private final DriverRepository driverRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional
    public DriverLicenseResponse submitLicense(Long userId, DriverLicenseRequest request) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for current user"));

        if (licenseRepository.findByDriverId(driver.getDriverId()).isPresent()) {
            throw new BadRequestException("Driver license already exists");
        }

        if (licenseRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new BadRequestException("License number already registered");
        }

        DriverLicense license = DriverLicense.builder()
                .driverId(driver.getDriverId())
                .licenseNumber(request.getLicenseNumber())
                .vehicleClass(request.getVehicleClass())
                .issueDate(request.getIssueDate())
                .expiryDate(request.getExpiryDate())
                .issuingAuthority(request.getIssuingAuthority())
                .verificationStatus(LicenseVerificationStatus.PENDING)
                .build();

        return toResponse(licenseRepository.save(license));
    }

    @Transactional(readOnly = true)
    public DriverLicenseResponse getMyLicense(Long userId) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for current user"));

        DriverLicense license = licenseRepository.findByDriverId(driver.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver license not found for current user"));

        return toResponse(license);
    }

    @Transactional(readOnly = true)
    public DriverLicenseResponse getDriverLicenseForAdmin(Long adminUserId, String driverId) {
        Organization adminOrg = organizationRepository.findByUserId(adminUserId)
                .orElseThrow(() -> new AccessDeniedException("Only organization administrators can view driver licenses"));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found: " + driverId));

        if (!driver.getOrganizationId().equals(adminOrg.getOrganizationId())) {
            throw new AccessDeniedException("You do not have permission to manage drivers outside your organization");
        }

        DriverLicense license = licenseRepository.findByDriverId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver license not found for driver: " + driverId));

        return toResponse(license);
    }

    @Transactional
    public DriverLicenseResponse verifyLicense(Long adminUserId, String driverId, boolean approve) {
        Organization adminOrg = organizationRepository.findByUserId(adminUserId)
                .orElseThrow(() -> new AccessDeniedException("Only organization administrators can verify driver licenses"));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found: " + driverId));

        if (!driver.getOrganizationId().equals(adminOrg.getOrganizationId())) {
            throw new AccessDeniedException("You do not have permission to manage drivers outside your organization");
        }

        DriverLicense license = licenseRepository.findByDriverId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver license not found for driver: " + driverId));

        license.setVerificationStatus(approve ? LicenseVerificationStatus.APPROVED : LicenseVerificationStatus.REJECTED);
        return toResponse(licenseRepository.save(license));
    }

    private DriverLicenseResponse toResponse(DriverLicense license) {
        return DriverLicenseResponse.builder()
                .licenseId(license.getLicenseId())
                .driverId(license.getDriverId())
                .licenseNumber(license.getLicenseNumber())
                .vehicleClass(license.getVehicleClass())
                .issueDate(license.getIssueDate())
                .expiryDate(license.getExpiryDate())
                .issuingAuthority(license.getIssuingAuthority())
                .verificationStatus(license.getVerificationStatus())
                .createdAt(license.getCreatedAt())
                .build();
    }
}
