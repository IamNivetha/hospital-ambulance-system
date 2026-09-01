package com.lifeline.lifeline_service.organization.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.organization.dto.*;
import com.lifeline.lifeline_service.organization.enums.OrgDocumentType;
import com.lifeline.lifeline_service.organization.enums.RegistrationStatus;
import com.lifeline.lifeline_service.organization.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    // ================================================================
    // 1. ORGANIZATION REGISTRATION FLOW (USER ENDPOINTS)
    // ================================================================

    @PostMapping("/api/organization-registrations")
    public ResponseEntity<OrganizationRegistrationResponse> createRegistrationRequest(
            @Valid @RequestBody OrganizationRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        OrganizationRegistrationResponse response = organizationService.createRegistrationRequest(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/organization-registrations/me")
    public ResponseEntity<OrganizationRegistrationResponse> getMyRegistrationRequest() {
        Long userId = SecurityUtils.currentUserId();
        OrganizationRegistrationResponse response = organizationService.getMyRegistrationRequest(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/organization-registrations/me")
    public ResponseEntity<OrganizationRegistrationResponse> updateMyRegistrationRequest(
            @Valid @RequestBody OrganizationRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        OrganizationRegistrationResponse response = organizationService.updateMyRegistrationRequest(userId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/organization-registrations/me/submit")
    public ResponseEntity<OrganizationRegistrationResponse> submitRegistrationRequest() {
        Long userId = SecurityUtils.currentUserId();
        OrganizationRegistrationResponse response = organizationService.submitRegistrationRequest(userId);
        return ResponseEntity.ok(response);
    }

    // ================================================================
    // 2. REGISTRATION REQUEST DOCUMENTS
    // ================================================================

    @PostMapping(value = "/api/organization-registrations/me/documents", consumes = "multipart/form-data")
    public ResponseEntity<RegistrationDocumentResponse> uploadRegistrationDocument(
            @RequestPart("file") MultipartFile file,
            @RequestParam("documentType") OrgDocumentType documentType
    ) {
        Long userId = SecurityUtils.currentUserId();
        RegistrationDocumentResponse response = organizationService.uploadRegistrationDocument(userId, documentType, file);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/organization-registrations/me/documents")
    public ResponseEntity<List<RegistrationDocumentResponse>> listMyRegistrationDocuments() {
        Long userId = SecurityUtils.currentUserId();
        List<RegistrationDocumentResponse> response = organizationService.listMyRegistrationDocuments(userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/api/organization-registrations/me/documents/{documentId}")
    public ResponseEntity<Void> deleteRegistrationDocument(
            @PathVariable String documentId
    ) {
        Long userId = SecurityUtils.currentUserId();
        organizationService.deleteRegistrationDocument(userId, documentId);
        return ResponseEntity.noContent().build();
    }

    // ================================================================
    // 3. ADMIN REVIEW FLOW
    // ================================================================

    @GetMapping("/api/admin/organization-registrations")
    public ResponseEntity<List<OrganizationRegistrationResponse>> getRegistrationRequests(
            @RequestParam(value = "status", required = false) RegistrationStatus status
    ) {
        return ResponseEntity.ok(organizationService.getRegistrationRequests(status));
    }

    @GetMapping("/api/admin/organization-registrations/{requestId}")
    public ResponseEntity<OrganizationRegistrationResponse> getRegistrationById(
            @PathVariable String requestId
    ) {
        return ResponseEntity.ok(organizationService.getRegistrationById(requestId));
    }

    @GetMapping("/api/admin/organization-registrations/{requestId}/documents")
    public ResponseEntity<List<RegistrationDocumentResponse>> getRegistrationDocuments(
            @PathVariable String requestId
    ) {
        return ResponseEntity.ok(organizationService.getRegistrationDocuments(requestId));
    }

    @PostMapping("/api/admin/organization-registrations/{requestId}/approve")
    public ResponseEntity<OrganizationResponse> approveRegistration(
            @PathVariable String requestId,
            @RequestBody(required = false) ApprovalActionRequest request
    ) {
        ApprovalActionRequest body = request != null ? request : new ApprovalActionRequest();
        OrganizationResponse response = organizationService.approveRegistration(requestId, body);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/admin/organization-registrations/{requestId}/reject")
    public ResponseEntity<OrganizationRegistrationResponse> rejectRegistration(
            @PathVariable String requestId,
            @Valid @RequestBody ApprovalActionRequest request
    ) {
        OrganizationRegistrationResponse response = organizationService.rejectRegistration(requestId, request);
        return ResponseEntity.ok(response);
    }

    // ================================================================
    // 4. APPROVED ORGANIZATION ENDPOINTS
    // ================================================================

    @GetMapping("/api/organizations/me")
    public ResponseEntity<OrganizationResponse> getMyOrganization() {
        Long userId = SecurityUtils.currentUserId();
        OrganizationResponse response = organizationService.getMyOrganization(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/organizations/me")
    public ResponseEntity<OrganizationResponse> updateMyOrganization(
            @Valid @RequestBody OrganizationRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        OrganizationResponse response = organizationService.updateMyOrganization(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/organizations/{organizationId}")
    public ResponseEntity<OrganizationResponse> getById(
            @PathVariable String organizationId
    ) {
        OrganizationResponse response = organizationService.getById(organizationId);
        return ResponseEntity.ok(response);
    }
}