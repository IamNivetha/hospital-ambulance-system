package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.AmbulanceDocumentResponse;
import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceDocument;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceDocumentType;
import com.lifeline.lifeline_service.ambulance.enums.DocVerificationStatus;
import com.lifeline.lifeline_service.ambulance.mapper.AmbulanceMapper;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceDocumentRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.storage.CloudinaryStorageService;
import com.lifeline.lifeline_service.storage.dto.CloudinaryUploadResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AmbulanceDocumentService {

    private final AmbulanceDocumentRepository documentRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final CloudinaryStorageService cloudinaryStorageService;
    private final AmbulanceMapper mapper;

    private static final String STORAGE_CATEGORY = "ambulances";

    @Transactional
    public AmbulanceDocumentResponse uploadDocument(
            Long userId,
            String ambulanceId,
            AmbulanceDocumentType documentType,
            MultipartFile file
    ) {
        // 1. Validate inputs
        if (documentType == null) {
            throw new BadRequestException("Document type is required");
        }
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required and must not be empty");
        }

        // 2. Resolve uploader driver identity and organization
        String driverId = documentRepository.findDriverIdByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Only registered drivers can upload ambulance documents"));

        String orgId = documentRepository.findDriverOrgId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver does not belong to any organization"));

        // 3. Resolve and authorize access to target ambulance
        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        if (!ambulance.getOrganizationId().equals(orgId)) {
            throw new AccessDeniedException("You do not have permission to upload documents for this ambulance");
        }

        // 4. Upload file to Cloudinary
        CloudinaryUploadResult uploadResult = cloudinaryStorageService.uploadFile(
                STORAGE_CATEGORY,
                ambulanceId,
                documentType.name(),
                file
        );

        // 5. Build entity
        AmbulanceDocument document = AmbulanceDocument.builder()
                .ambulanceId(ambulanceId)
                .documentType(documentType)
                .fileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSizeBytes(file.getSize())
                .checksum(computeChecksum(file))
                .uploadedByDriverId(driverId)
                .verificationStatus(DocVerificationStatus.PENDING)
                .cloudinaryPublicId(uploadResult.getPublicId())
                .cloudinaryUrl(uploadResult.getSecureUrl())
                .isDeleted(false)
                .build();

        // 6. Save metadata
        try {
            AmbulanceDocument saved = documentRepository.save(document);
            return mapper.toResponse(saved);
        } catch (RuntimeException ex) {
            // Rollback uploaded Cloudinary file if DB write fails
            log.error("Database save failed for ambulance document, rolling back Cloudinary upload: {}", uploadResult.getPublicId(), ex);
            try {
                cloudinaryStorageService.deleteFile(uploadResult.getPublicId());
            } catch (Exception cloudEx) {
                log.error("Failed to delete orphaned Cloudinary file: {}", uploadResult.getPublicId(), cloudEx);
            }
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<AmbulanceDocumentResponse> listDocuments(Long userId, String ambulanceId) {
        // Resolve driver and verify organization access
        String driverId = documentRepository.findDriverIdByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Only registered drivers can view ambulance documents"));

        String orgId = documentRepository.findDriverOrgId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver does not belong to any organization"));

        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        if (!ambulance.getOrganizationId().equals(orgId)) {
            throw new AccessDeniedException("You do not have permission to view documents for this ambulance");
        }

        List<AmbulanceDocument> docs = documentRepository.findByAmbulanceIdAndIsDeletedFalse(ambulanceId);
        return docs.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public void deleteDocument(Long userId, String ambulanceId, String documentId) {
        // Resolve driver and verify organization access
        String driverId = documentRepository.findDriverIdByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Only registered drivers can delete ambulance documents"));

        String orgId = documentRepository.findDriverOrgId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver does not belong to any organization"));

        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        if (!ambulance.getOrganizationId().equals(orgId)) {
            throw new AccessDeniedException("You do not have permission to delete documents for this ambulance");
        }

        AmbulanceDocument doc = documentRepository.findByDocumentIdAndIsDeletedFalse(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));

        if (!doc.getAmbulanceId().equals(ambulanceId)) {
            throw new BadRequestException("Document does not belong to the specified ambulance");
        }

        // Soft delete DB record
        doc.setIsDeleted(true);
        doc.setDeletedAt(LocalDateTime.now());
        documentRepository.save(doc);

        // Delete from Cloudinary
        try {
            cloudinaryStorageService.deleteFile(doc.getCloudinaryPublicId());
        } catch (Exception ex) {
            log.error("Failed to delete file from Cloudinary during soft-delete: {}", doc.getCloudinaryPublicId(), ex);
        }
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
        } catch (Exception ex) {
            throw new RuntimeException("Failed to calculate SHA-256 checksum", ex);
        }
    }
}
