package com.lifeline.lifeline_service.organization.service;

import com.lifeline.lifeline_service.common.exception.DuplicateResourceException;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.dto.*;
import com.lifeline.lifeline_service.organization.entity.*;
import com.lifeline.lifeline_service.organization.enums.*;
import com.lifeline.lifeline_service.organization.mapper.OrganizationMapper;
import com.lifeline.lifeline_service.organization.repository.*;
import com.lifeline.lifeline_service.storage.CloudinaryStorageService;
import com.lifeline.lifeline_service.storage.dto.CloudinaryUploadResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private static final String STORAGE_CATEGORY = "organizations";
    private static final String REG_STORAGE_CATEGORY = "organization-registrations";
    private static final String ADMIN_ROLE = "SYSTEM_ADMIN";

    private final OrganizationRepository organizationRepository;
    private final OrganizationDocumentRepository documentRepository;
    private final OrganizationApprovalHistoryRepository approvalHistoryRepository;
    private final OrganizationAuditLogRepository auditLogRepository;
    private final OrganizationMapper mapper;
    private final CloudinaryStorageService cloudinaryStorageService;

    // Registration Repositories
    private final OrganizationRegistrationRequestRepository registrationRequestRepository;
    private final OrganizationRegistrationDocumentRepository registrationDocumentRepository;
    private final OrganizationRegistrationReviewHistoryRepository registrationReviewHistoryRepository;

    // Registration Ambulance Repositories
    private final OrganizationRegistrationAmbulanceServiceConfigRepository registrationAmbulanceServiceConfigRepository;
    private final OrganizationRegistrationPaymentModeRepository registrationPaymentModeRepository;
    private final OrganizationRegistrationFleetCountRepository registrationFleetCountRepository;
    private final OrganizationRegistrationServiceAreaRepository registrationServiceAreaRepository;

    // Final Ambulance Repositories
    private final com.lifeline.lifeline_service.ambulance.repository.AmbulanceServiceConfigRepository ambulanceServiceConfigRepository;
    private final com.lifeline.lifeline_service.ambulance.repository.AmbulancePaymentModeRepository ambulancePaymentModeRepository;
    private final com.lifeline.lifeline_service.ambulance.repository.AmbulanceFleetCountRepository ambulanceFleetCountRepository;
    private final com.lifeline.lifeline_service.ambulance.repository.AmbulanceServiceAreaRepository ambulanceServiceAreaRepository;
    private final com.lifeline.lifeline_service.email.service.EmailService emailService;

    // NGO Repositories
    private final com.lifeline.lifeline_service.organization.repository.NgoRegistrationRequestRepository ngoRegistrationRequestRepository;
    private final com.lifeline.lifeline_service.organization.repository.NgoRegistrationDocumentRepository ngoRegistrationDocumentRepository;
    private final com.lifeline.lifeline_service.organization.repository.NgoDetailRepository ngoDetailRepository;
    private final com.lifeline.lifeline_service.organization.repository.NgoServiceDetailRepository ngoServiceDetailRepository;

    // ==================================================================
    // 1. REGISTRATION REQUEST CRUD (USER FLOW)
    // ==================================================================

    @Transactional
    public OrganizationRegistrationResponse createRegistrationRequest(Long userId, OrganizationRequest request) {
        if (registrationRequestRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("A registration request already exists for this user");
        }
        if (organizationRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("An approved organization already exists for this user");
        }

        validateOrgTypeFields(request);

        String requestId = UUID.randomUUID().toString();
        OrganizationRegistrationRequest reqEntity = mapper.toRegistrationEntity(request, userId);
        reqEntity.setRegistrationRequestId(requestId);
        reqEntity.setStatus(RegistrationStatus.DRAFT);

        OrganizationRegistrationRequest saved = registrationRequestRepository.save(reqEntity);

        // Save NGO pre-approval parameters
        saveNgoRegistrationRequest(requestId, request);

        // Save ambulance details if hasAmbulanceService is true or orgType is ambulance_provider
        if (Boolean.TRUE.equals(saved.getHasAmbulanceService()) || saved.getOrgType() == OrgType.ambulance_provider) {
            saveRegistrationAmbulanceDetails(requestId, request);
        }

        return populateRegistrationDetails(saved);
    }

    @Transactional(readOnly = true)
    public OrganizationRegistrationResponse getMyRegistrationRequest(Long userId) {
        OrganizationRegistrationRequest request = registrationRequestRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No registration request found for current user"));
        return populateRegistrationDetails(request);
    }

    @Transactional
    public OrganizationRegistrationResponse updateMyRegistrationRequest(Long userId, OrganizationRequest request) {
        OrganizationRegistrationRequest reqEntity = registrationRequestRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No registration request found for current user"));

        if (reqEntity.getStatus() == RegistrationStatus.SUBMITTED || reqEntity.getStatus() == RegistrationStatus.UNDER_REVIEW) {
            throw new BadRequestException("Cannot edit a registration request that is submitted or under review");
        }

        validateOrgTypeFields(request);
        mapper.updateRegistrationEntity(reqEntity, request);

        if (reqEntity.getStatus() == RegistrationStatus.REJECTED) {
            reqEntity.setStatus(RegistrationStatus.DRAFT);
        }

        OrganizationRegistrationRequest saved = registrationRequestRepository.save(reqEntity);
        String requestId = saved.getRegistrationRequestId();

        // Update NGO pre-approval parameters
        saveNgoRegistrationRequest(requestId, request);

        if (Boolean.TRUE.equals(saved.getHasAmbulanceService()) || saved.getOrgType() == OrgType.ambulance_provider) {
            saveRegistrationAmbulanceDetails(requestId, request);
        } else {
            clearRegistrationAmbulanceDetails(requestId);
        }

        return populateRegistrationDetails(saved);
    }

    @Transactional
    public OrganizationRegistrationResponse submitRegistrationRequest(Long userId) {
        OrganizationRegistrationRequest reqEntity = registrationRequestRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No registration request found for current user"));

        if (reqEntity.getStatus() == RegistrationStatus.APPROVED) {
            throw new BadRequestException("Registration is already approved");
        }

        if (reqEntity.getName() == null || reqEntity.getName().isBlank() ||
            reqEntity.getEmail() == null || reqEntity.getEmail().isBlank() ||
            reqEntity.getPrimaryPhone() == null || reqEntity.getPrimaryPhone().isBlank() ||
            reqEntity.getLatitude() == null || reqEntity.getLongitude() == null) {
            throw new BadRequestException("Missing required organization details (name, email, phone, location coordinates)");
        }

        if (reqEntity.getOrgType() == OrgType.hospital && reqEntity.getHospitalType() == null) {
            throw new BadRequestException("Hospital type is required for hospital registration");
        }

        if (reqEntity.getOrgType() == OrgType.ambulance_provider && reqEntity.getProviderSubtype() == null) {
            throw new BadRequestException("Provider subtype is required for independent ambulance provider");
        }

        // Validate ambulance configuration details if applicable
        if (Boolean.TRUE.equals(reqEntity.getHasAmbulanceService()) || reqEntity.getOrgType() == OrgType.ambulance_provider) {
            validateAmbulanceConfigComplete(reqEntity.getRegistrationRequestId());
        }

        List<OrganizationRegistrationDocument> docs = registrationDocumentRepository
                .findByRegistrationRequestIdAndIsDeletedFalse(reqEntity.getRegistrationRequestId());
        if (docs.isEmpty()) {
            throw new BadRequestException("At least one registration document must be uploaded before submission");
        }

        reqEntity.setStatus(RegistrationStatus.SUBMITTED);
        reqEntity.setRejectionReason(null);

        OrganizationRegistrationRequest saved = registrationRequestRepository.save(reqEntity);
        return populateRegistrationDetails(saved);
    }

    // ==================================================================
    // 2. REGISTRATION REQUEST DOCUMENTS
    // ==================================================================

    @Transactional
    public RegistrationDocumentResponse uploadRegistrationDocument(
            Long userId,
            OrgDocumentType documentType,
            MultipartFile file
    ) {
        if (documentType == null || file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Document type and non-empty file are required");
        }

        OrganizationRegistrationRequest reqEntity = registrationRequestRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No registration request found for current user"));

        if (reqEntity.getStatus() == RegistrationStatus.SUBMITTED || reqEntity.getStatus() == RegistrationStatus.UNDER_REVIEW) {
            throw new BadRequestException("Cannot upload documents when registration is submitted or under review");
        }

        CloudinaryUploadResult uploadResult = cloudinaryStorageService.uploadFile(
                REG_STORAGE_CATEGORY,
                reqEntity.getRegistrationRequestId(),
                documentType.name(),
                file
        );

        OrganizationRegistrationDocument document = OrganizationRegistrationDocument.builder()
                .registrationRequestId(reqEntity.getRegistrationRequestId())
                .documentType(documentType)
                .fileName(file.getOriginalFilename())
                .cloudinaryPublicId(uploadResult.getPublicId())
                .cloudinaryUrl(uploadResult.getSecureUrl())
                .contentType(file.getContentType())
                .fileSizeBytes(file.getSize())
                .checksum(computeChecksum(file))
                .uploadedBy(userId)
                .verificationStatus(DocVerificationStatus.PENDING)
                .isDeleted(false)
                .build();

        OrganizationRegistrationDocument saved;
        try {
            saved = registrationDocumentRepository.save(document);
        } catch (RuntimeException ex) {
            try {
                cloudinaryStorageService.deleteFile(uploadResult.getPublicId());
            } catch (Exception ignored) {}
            throw ex;
        }

        return mapper.toRegistrationDocumentResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RegistrationDocumentResponse> listMyRegistrationDocuments(Long userId) {
        OrganizationRegistrationRequest reqEntity = registrationRequestRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No registration request found"));

        return registrationDocumentRepository
                .findByRegistrationRequestIdAndIsDeletedFalse(reqEntity.getRegistrationRequestId())
                .stream()
                .map(mapper::toRegistrationDocumentResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteRegistrationDocument(Long userId, String documentId) {
        OrganizationRegistrationRequest reqEntity = registrationRequestRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No registration request found"));

        if (reqEntity.getStatus() == RegistrationStatus.SUBMITTED || reqEntity.getStatus() == RegistrationStatus.UNDER_REVIEW) {
            throw new BadRequestException("Cannot delete documents when registration is submitted or under review");
        }

        OrganizationRegistrationDocument document = registrationDocumentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));

        if (!document.getRegistrationRequestId().equals(reqEntity.getRegistrationRequestId())) {
            throw new AccessDeniedException("This document does not belong to your registration request");
        }

        cloudinaryStorageService.deleteFile(document.getCloudinaryPublicId());

        document.setIsDeleted(true);
        document.setDeletedAt(LocalDateTime.now());
        registrationDocumentRepository.save(document);
    }

    // ==================================================================
    // 3. ADMIN REVIEW FLOW
    // ==================================================================

    @Transactional(readOnly = true)
    public List<OrganizationRegistrationResponse> getRegistrationRequests(RegistrationStatus status) {
        requireAdmin();
        if (status != null) {
            return registrationRequestRepository.findAll().stream()
                    .filter(r -> r.getStatus() == status)
                    .map(this::populateRegistrationDetails)
                    .collect(Collectors.toList());
        }
        return registrationRequestRepository.findAll().stream()
                .map(this::populateRegistrationDetails)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrganizationRegistrationResponse getRegistrationById(String requestId) {
        requireAdmin();
        OrganizationRegistrationRequest req = registrationRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration request not found: " + requestId));
        return populateRegistrationDetails(req);
    }

    @Transactional(readOnly = true)
    public List<RegistrationDocumentResponse> getRegistrationDocuments(String requestId) {
        requireAdmin();
        return registrationDocumentRepository.findByRegistrationRequestIdAndIsDeletedFalse(requestId)
                .stream()
                .map(mapper::toRegistrationDocumentResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrganizationResponse approveRegistration(String requestId, ApprovalActionRequest request) {
        requireAdmin();

        OrganizationRegistrationRequest regRequest = registrationRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration request not found: " + requestId));

        if (regRequest.getStatus() != RegistrationStatus.SUBMITTED && regRequest.getStatus() != RegistrationStatus.UNDER_REVIEW) {
            throw new BadRequestException("Request is not in a submittable or under-review state for approval");
        }

        List<OrganizationRegistrationDocument> regDocs = registrationDocumentRepository
                .findByRegistrationRequestIdAndIsDeletedFalse(requestId);
        if (regDocs.isEmpty()) {
            throw new BadRequestException("Cannot approve registration request with no documents");
        }

        if (Boolean.TRUE.equals(regRequest.getHasAmbulanceService()) || regRequest.getOrgType() == OrgType.ambulance_provider) {
            validateAmbulanceConfigComplete(requestId);
        }

        // Generate the final organizationId
        String organizationId = UUID.randomUUID().toString();

        if (regRequest.getOrgCode() == null) {
            regRequest.setOrgCode("ORG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        // Create the real Organization record
        Organization organization = mapper.toOrganizationFromRegistration(regRequest, organizationId);
        organization.setVerificationStatus(OrgVerificationStatus.approved);
        Organization savedOrg = organizationRepository.save(organization);

        // Promote NGO pre-approval parameters to permanent tables
        if (regRequest.getProviderSubtype() == ProviderSubtype.ngo) {
            promoteNgoRegistrationToDetails(requestId, organizationId);
        }

        // Copy ambulance configurations into active system tables
        if (Boolean.TRUE.equals(regRequest.getHasAmbulanceService()) || regRequest.getOrgType() == OrgType.ambulance_provider) {
            
            // 1. Copy service config
            registrationAmbulanceServiceConfigRepository.findByRegistrationRequestId(requestId)
                    .ifPresent(regConfig -> {
                        com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceConfig config =
                                mapper.toAmbulanceServiceConfig(regConfig, organizationId);
                        ambulanceServiceConfigRepository.save(config);
                    });

            // 2. Copy payment modes
            List<OrganizationRegistrationPaymentMode> regModes = registrationPaymentModeRepository.findByRegistrationRequestId(requestId);
            for (OrganizationRegistrationPaymentMode regMode : regModes) {
                com.lifeline.lifeline_service.ambulance.entity.AmbulancePaymentMode mode =
                        mapper.toAmbulancePaymentMode(regMode, organizationId);
                ambulancePaymentModeRepository.save(mode);
            }

            // 3. Copy fleet counts
            List<OrganizationRegistrationFleetCount> regFleets = registrationFleetCountRepository.findByRegistrationRequestId(requestId);
            for (OrganizationRegistrationFleetCount regFleet : regFleets) {
                com.lifeline.lifeline_service.ambulance.entity.AmbulanceFleetCount fleet =
                        mapper.toAmbulanceFleetCount(regFleet, organizationId);
                ambulanceFleetCountRepository.save(fleet);
            }

            // 4. Copy service area
            registrationServiceAreaRepository.findByRegistrationRequestId(requestId)
                    .ifPresent(regArea -> {
                        com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceArea area =
                                mapper.toAmbulanceServiceArea(regArea, organizationId);
                        ambulanceServiceAreaRepository.save(area);
                    });
        }

        // Update Request status
        regRequest.setStatus(RegistrationStatus.APPROVED);
        regRequest.setApprovedOrganizationId(organizationId);
        registrationRequestRepository.save(regRequest);

        // Map registration documents to real organization documents (Safe migration / copy)
        for (OrganizationRegistrationDocument regDoc : regDocs) {
            regDoc.setVerificationStatus(DocVerificationStatus.APPROVED);
            regDoc.setVerifiedAt(LocalDateTime.now());
            registrationDocumentRepository.save(regDoc);

            OrganizationDocument orgDoc = OrganizationDocument.builder()
                    .organizationId(organizationId)
                    .documentType(regDoc.getDocumentType())
                    .fileName(regDoc.getFileName())
                    .cloudinaryPublicId(regDoc.getCloudinaryPublicId())
                    .cloudinaryUrl(regDoc.getCloudinaryUrl())
                    .contentType(regDoc.getContentType())
                    .fileSizeBytes(regDoc.getFileSizeBytes())
                    .checksum(regDoc.getChecksum())
                    .uploadedBy(regDoc.getUploadedBy())
                    .verificationStatus(DocVerificationStatus.APPROVED)
                    .isDeleted(false)
                    .verifiedAt(LocalDateTime.now())
                    .build();
            documentRepository.save(orgDoc);
        }

        Long adminId = SecurityUtils.currentUserId();

        // Write Review History
        registrationReviewHistoryRepository.save(OrganizationRegistrationReviewHistory.builder()
                .registrationRequestId(requestId)
                .reviewedBy(adminId)
                .action(ReviewAction.APPROVED)
                .reason(request != null ? request.getReason() : "Approved by administrator")
                .build());

        // Write Organization Approval History
        writeApprovalHistory(organizationId, adminId, ApprovalAction.APPROVED, request != null ? request.getReason() : null);

        // Write Audit Log
        writeAuditLog(organizationId, adminId, "APPROVE", "Organization approved and created from registration: " + requestId);

        // Send Email notification
        com.lifeline.lifeline_service.email.service.EmailService.EmailSendResult mailResult =
                emailService.sendApprovalEmail(regRequest.getEmail(), savedOrg.getName(), organizationId);

        OrganizationResponse response = mapper.toResponse(savedOrg);
        response.setEmailSent(mailResult.isSuccess());
        response.setEmailError(mailResult.getErrorMessage());

        return response;
    }

    @Transactional
    public OrganizationRegistrationResponse rejectRegistration(String requestId, ApprovalActionRequest request) {
        requireAdmin();

        if (request == null || request.getReason() == null || request.getReason().isBlank()) {
            throw new IllegalArgumentException("A reason is required when rejecting a registration request");
        }

        OrganizationRegistrationRequest regRequest = registrationRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration request not found: " + requestId));

        if (regRequest.getStatus() != RegistrationStatus.SUBMITTED && regRequest.getStatus() != RegistrationStatus.UNDER_REVIEW) {
            throw new BadRequestException("Request is not in a state that can be rejected");
        }

        regRequest.setStatus(RegistrationStatus.REJECTED);
        regRequest.setRejectionReason(request.getReason());
        OrganizationRegistrationRequest saved = registrationRequestRepository.save(regRequest);

        Long adminId = SecurityUtils.currentUserId();

        // Write Review History
        registrationReviewHistoryRepository.save(OrganizationRegistrationReviewHistory.builder()
                .registrationRequestId(requestId)
                .reviewedBy(adminId)
                .action(ReviewAction.REJECTED)
                .reason(request.getReason())
                .build());

        return populateRegistrationDetails(saved);
    }

    // ==================================================================
    // 4. EXISTING APPROVED ORGANIZATION GET/UPDATE (PRESERVED)
    // ==================================================================

    @Transactional(readOnly = true)
    public OrganizationResponse getMyOrganization(Long userId) {
        Organization organization = findByUserId(userId);
        return mapper.toResponse(organization);
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getById(String organizationId) {
        Organization organization = findById(organizationId);
        OrganizationResponse response = mapper.toResponse(organization);

        Long currentUserId = SecurityUtils.currentUserId();
        boolean isAdmin = SecurityUtils.hasRole("SYSTEM_ADMIN") || SecurityUtils.hasRole("ROLE_SYSTEM_ADMIN");
        boolean isOwner = organization.getUserId() != null && organization.getUserId().equals(currentUserId);

        if (!isAdmin && !isOwner) {
            response.setRegistrationNumber(null);
            response.setGstNumber(null);
            response.setOrgCode(null);
            response.setRejectionReason(null);
            response.setEmailSent(null);
            response.setEmailError(null);
        }
        return response;
    }

    @Transactional
    public OrganizationResponse updateMyOrganization(Long userId, OrganizationRequest request) {
        validateOrgTypeFields(request);
        Organization organization = findByUserId(userId);
        mapper.updateEntity(organization, request);

        Organization saved = organizationRepository.save(organization);
        writeAuditLog(saved.getOrganizationId(), userId, "UPDATE", "Organization profile updated");

        return mapper.toResponse(saved);
    }

    // ==================================================================
    // 5. INTERNAL HELPERS & AUDITING (PRESERVED)
    // ==================================================================

    protected Organization findByUserId(Long userId) {
        return organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No approved organization registered for current user"));
    }

    protected Organization findById(String organizationId) {
        return organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));
    }

    private void validateOrgTypeFields(OrganizationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Organization request is required");
        }
        if (request.getOrgType() == null) {
            throw new IllegalArgumentException("orgType is required");
        }

        if (request.getOrgType() == OrgType.hospital) {
            if (request.getHospitalType() == null) {
                throw new IllegalArgumentException("hospitalType is required when orgType is 'hospital'");
            }
            if (request.getProviderSubtype() != null) {
                throw new IllegalArgumentException("providerSubtype must not be set when orgType is 'hospital'");
            }
        } else if (request.getOrgType() == OrgType.ambulance_provider) {
            if (request.getProviderSubtype() == null) {
                throw new IllegalArgumentException("providerSubtype is required when orgType is 'ambulance_provider'");
            }
            if (request.getHospitalType() != null || request.getHospitalSpecialization() != null) {
                throw new IllegalArgumentException("hospitalType/hospitalSpecialization must not be set when orgType is 'ambulance_provider'");
            }
        }
    }

    private void saveRegistrationAmbulanceDetails(String requestId, OrganizationRequest request) {
        // 1. Ambulance Service Config
        if (request.getAmbulanceServiceConfig() != null) {
            OrganizationRegistrationAmbulanceServiceConfig config = mapper.toRegistrationAmbulanceConfigEntity(
                    request.getAmbulanceServiceConfig(), requestId);
            registrationAmbulanceServiceConfigRepository.findByRegistrationRequestId(requestId)
                    .ifPresent(existing -> config.setServiceConfigId(existing.getServiceConfigId()));
            registrationAmbulanceServiceConfigRepository.save(config);
        }

        // 2. Payment Modes
        if (request.getPaymentModes() != null) {
            List<OrganizationRegistrationPaymentMode> existingModes = registrationPaymentModeRepository.findByRegistrationRequestId(requestId);
            if (!existingModes.isEmpty()) {
                registrationPaymentModeRepository.deleteAll(existingModes);
            }
            for (com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeRequest modeReq : request.getPaymentModes()) {
                OrganizationRegistrationPaymentMode paymentMode = mapper.toRegistrationPaymentModeEntity(modeReq, requestId);
                registrationPaymentModeRepository.save(paymentMode);
            }
        }

        // 3. Fleet Counts
        if (request.getFleetCounts() != null) {
            List<OrganizationRegistrationFleetCount> existingFleets = registrationFleetCountRepository.findByRegistrationRequestId(requestId);
            if (!existingFleets.isEmpty()) {
                registrationFleetCountRepository.deleteAll(existingFleets);
            }
            for (com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountRequest fleetReq : request.getFleetCounts()) {
                OrganizationRegistrationFleetCount fleetCount = mapper.toRegistrationFleetCountEntity(fleetReq, requestId);
                registrationFleetCountRepository.save(fleetCount);
            }
        }

        // 4. Service Area
        if (request.getServiceArea() != null) {
            OrganizationRegistrationServiceArea area = mapper.toRegistrationServiceAreaEntity(
                    request.getServiceArea(), requestId);
            registrationServiceAreaRepository.findByRegistrationRequestId(requestId)
                    .ifPresent(existing -> area.setServiceAreaId(existing.getServiceAreaId()));
            registrationServiceAreaRepository.save(area);
        }
    }

    private void clearRegistrationAmbulanceDetails(String requestId) {
        registrationAmbulanceServiceConfigRepository.findByRegistrationRequestId(requestId)
                .ifPresent(registrationAmbulanceServiceConfigRepository::delete);

        List<OrganizationRegistrationPaymentMode> modes = registrationPaymentModeRepository.findByRegistrationRequestId(requestId);
        if (!modes.isEmpty()) {
            registrationPaymentModeRepository.deleteAll(modes);
        }

        List<OrganizationRegistrationFleetCount> fleets = registrationFleetCountRepository.findByRegistrationRequestId(requestId);
        if (!fleets.isEmpty()) {
            registrationFleetCountRepository.deleteAll(fleets);
        }

        registrationServiceAreaRepository.findByRegistrationRequestId(requestId)
                .ifPresent(registrationServiceAreaRepository::delete);
    }

    private void validateAmbulanceConfigComplete(String requestId) {
        OrganizationRegistrationAmbulanceServiceConfig config = registrationAmbulanceServiceConfigRepository.findByRegistrationRequestId(requestId)
                .orElseThrow(() -> new BadRequestException("Ambulance service configuration is required"));
        if (config.getAmbulanceEmergencyHelpline() == null || config.getAmbulanceEmergencyHelpline().isBlank()) {
            throw new BadRequestException("Ambulance emergency helpline is required");
        }

        List<OrganizationRegistrationPaymentMode> modes = registrationPaymentModeRepository.findByRegistrationRequestId(requestId);
        if (modes.isEmpty() || modes.stream().noneMatch(m -> Boolean.TRUE.equals(m.getIsEnabled()))) {
            throw new BadRequestException("At least one enabled payment mode is required for ambulance service");
        }

        List<OrganizationRegistrationFleetCount> fleets = registrationFleetCountRepository.findByRegistrationRequestId(requestId);
        if (fleets.isEmpty() || fleets.stream().noneMatch(f -> f.getFleetCount() > 0)) {
            throw new BadRequestException("At least one ambulance type with fleet count > 0 is required");
        }

        registrationServiceAreaRepository.findByRegistrationRequestId(requestId)
                .orElseThrow(() -> new BadRequestException("Ambulance service area coverage configuration is required"));
    }

    private OrganizationRegistrationResponse populateRegistrationDetails(OrganizationRegistrationRequest reg) {
        OrganizationRegistrationResponse response = mapper.toRegistrationResponse(reg);
        String requestId = reg.getRegistrationRequestId();

        // Populate NGO details if applicable
        if (reg.getProviderSubtype() == ProviderSubtype.ngo) {
            ngoRegistrationRequestRepository.findById(requestId).ifPresent(ngoReg -> {
                response.setNgoLegalEntityType(ngoReg.getLegalEntityType());
                response.setNgoHas12a(ngoReg.isHas12a());
                response.setNgoSection12aNumber(ngoReg.getSection12aNumber());
                response.setNgoHas80g(ngoReg.isHas80g());
                response.setNgoSection80gNumber(ngoReg.getSection80gNumber());
                response.setNgoHasFcra(ngoReg.isHasFcra());
                response.setNgoFcraNumber(ngoReg.getFcraNumber());
            });
        }

        registrationAmbulanceServiceConfigRepository.findByRegistrationRequestId(requestId)
                .ifPresent(config -> response.setAmbulanceServiceConfig(mapper.toRegistrationAmbulanceConfigResponse(config)));

        List<OrganizationRegistrationPaymentMode> modes = registrationPaymentModeRepository.findByRegistrationRequestId(requestId);
        if (!modes.isEmpty()) {
            response.setPaymentModes(modes.stream()
                    .map(mapper::toRegistrationPaymentModeResponse)
                    .collect(Collectors.toList()));
        }

        List<OrganizationRegistrationFleetCount> fleets = registrationFleetCountRepository.findByRegistrationRequestId(requestId);
        if (!fleets.isEmpty()) {
            response.setFleetCounts(fleets.stream()
                    .map(mapper::toRegistrationFleetCountResponse)
                    .collect(Collectors.toList()));
        }

        registrationServiceAreaRepository.findByRegistrationRequestId(requestId)
                .ifPresent(area -> response.setServiceArea(mapper.toRegistrationServiceAreaResponse(area)));

        return response;
    }

    private String computeChecksum(MultipartFile file) {
        try {
            byte[] fileBytes = file.getBytes();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(fileBytes);
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException | IOException ex) {
            return null;
        }
    }

    private void requireAdmin() {
        if (!SecurityUtils.hasRole(ADMIN_ROLE)) {
            throw new AccessDeniedException("Only SYSTEM_ADMIN can perform this action");
        }
    }

    private void writeApprovalHistory(String organizationId, Long approvedBy, ApprovalAction action, String reason) {
        OrganizationApprovalHistory history = OrganizationApprovalHistory.builder()
                .organizationId(organizationId)
                .approvedBy(approvedBy)
                .action(action)
                .reason(reason)
                .build();
        approvalHistoryRepository.save(history);
    }

    private void writeAuditLog(String organizationId, Long performedBy, String action, String description) {
        OrganizationAuditLog auditLog = OrganizationAuditLog.builder()
                .organizationId(organizationId)
                .performedBy(performedBy)
                .action(action)
                .entityType("ORGANIZATION")
                .entityId(organizationId)
                .description(description)
                .build();
        auditLogRepository.save(auditLog);
    }

    private void saveNgoRegistrationRequest(String requestId, OrganizationRequest request) {
        if (request.getProviderSubtype() == ProviderSubtype.ngo) {
            com.lifeline.lifeline_service.organization.entity.NgoRegistrationRequest ngoReg =
                    ngoRegistrationRequestRepository.findById(requestId)
                            .orElse(com.lifeline.lifeline_service.organization.entity.NgoRegistrationRequest.builder()
                                    .registrationRequestId(requestId)
                                    .build());

            ngoReg.setLegalEntityType(request.getNgoLegalEntityType());
            ngoReg.setRegistrationNumber(request.getRegistrationNumber());
            ngoReg.setYearEstablished(request.getYearEstablished());
            ngoReg.setHas12a(Boolean.TRUE.equals(request.getNgoHas12a()));
            ngoReg.setSection12aNumber(request.getNgoSection12aNumber());
            ngoReg.setHas80g(Boolean.TRUE.equals(request.getNgoHas80g()));
            ngoReg.setSection80gNumber(request.getNgoSection80gNumber());
            ngoReg.setHasFcra(Boolean.TRUE.equals(request.getNgoHasFcra()));
            ngoReg.setFcraNumber(request.getNgoFcraNumber());
            ngoReg.setContactPersonName(request.getContactPersonName());
            ngoReg.setContactPersonDesignation(request.getContactPersonDesignation());
            ngoReg.setPrimaryPhone(request.getPrimaryPhone());
            ngoReg.setAlternatePhone(request.getAlternatePhone());
            ngoReg.setEmail(request.getEmail());
            ngoReg.setWebsite(request.getWebsite());

            ngoRegistrationRequestRepository.save(ngoReg);
        } else {
            ngoRegistrationRequestRepository.findById(requestId)
                    .ifPresent(ngoRegistrationRequestRepository::delete);
        }
    }

    private void promoteNgoRegistrationToDetails(String requestId, String organizationId) {
        ngoRegistrationRequestRepository.findById(requestId).ifPresent(ngoReg -> {
            com.lifeline.lifeline_service.organization.entity.NgoDetail ngoDetail =
                    com.lifeline.lifeline_service.organization.entity.NgoDetail.builder()
                            .organizationId(organizationId)
                            .legalEntityType(ngoReg.getLegalEntityType())
                            .registrationNumber(ngoReg.getRegistrationNumber())
                            .yearEstablished(ngoReg.getYearEstablished())
                            .has12a(ngoReg.isHas12a())
                            .section12aNumber(ngoReg.getSection12aNumber())
                            .has80g(ngoReg.isHas80g())
                            .section80gNumber(ngoReg.getSection80gNumber())
                            .hasFcra(ngoReg.isHasFcra())
                            .fcraNumber(ngoReg.getFcraNumber())
                            .contactPersonName(ngoReg.getContactPersonName())
                            .contactPersonDesignation(ngoReg.getContactPersonDesignation())
                            .primaryPhone(ngoReg.getPrimaryPhone())
                            .alternatePhone(ngoReg.getAlternatePhone())
                            .email(ngoReg.getEmail())
                            .website(ngoReg.getWebsite())
                            .build();

            ngoDetailRepository.save(ngoDetail);

            com.lifeline.lifeline_service.organization.entity.NgoServiceDetail serviceDetail =
                    com.lifeline.lifeline_service.organization.entity.NgoServiceDetail.builder()
                            .organizationId(organizationId)
                            .serviceArea("CITY_WIDE")
                            .build();

            ngoServiceDetailRepository.save(serviceDetail);
        });
    }
}