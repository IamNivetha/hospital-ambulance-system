package com.lifeline.lifeline_service.ambulance.controller;

import com.lifeline.lifeline_service.ambulance.dto.AmbulanceDocumentResponse;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceDocumentType;
import com.lifeline.lifeline_service.ambulance.service.AmbulanceDocumentService;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/ambulances")
@RequiredArgsConstructor
public class AmbulanceDocumentController {

    private final AmbulanceDocumentService documentService;

    @PostMapping(
            value = "/{ambulanceId}/documents",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<AmbulanceDocumentResponse> uploadDocument(
            @PathVariable String ambulanceId,
            @RequestPart("file") MultipartFile file,
            @RequestParam("documentType") AmbulanceDocumentType documentType
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceDocumentResponse response = documentService.uploadDocument(
                userId,
                ambulanceId,
                documentType,
                file
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{ambulanceId}/documents")
    public ResponseEntity<List<AmbulanceDocumentResponse>> listDocuments(
            @PathVariable String ambulanceId
    ) {
        Long userId = SecurityUtils.currentUserId();
        List<AmbulanceDocumentResponse> response = documentService.listDocuments(userId, ambulanceId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{ambulanceId}/documents/{documentId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable String ambulanceId,
            @PathVariable String documentId
    ) {
        Long userId = SecurityUtils.currentUserId();
        documentService.deleteDocument(userId, ambulanceId, documentId);
        return ResponseEntity.noContent().build();
    }
}
