package com.lifeline.lifeline_service.emergencycontact.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.emergencycontact.dto.EmergencyContactRequest;
import com.lifeline.lifeline_service.emergencycontact.dto.EmergencyContactResponse;
import com.lifeline.lifeline_service.emergencycontact.service.EmergencyContactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients/me/emergency-contacts")
@RequiredArgsConstructor
public class EmergencyContactController {

    private final EmergencyContactService contactService;

    @GetMapping
    public ResponseEntity<List<EmergencyContactResponse>> list() {
        return ResponseEntity.ok(contactService.listForUser(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ResponseEntity<EmergencyContactResponse> add(@Valid @RequestBody EmergencyContactRequest request) {
        return ResponseEntity.ok(contactService.add(SecurityUtils.currentUserId(), request));
    }

    @PutMapping("/{contactId}")
    public ResponseEntity<EmergencyContactResponse> update(@PathVariable Long contactId,
                                                             @Valid @RequestBody EmergencyContactRequest request) {
        return ResponseEntity.ok(contactService.update(SecurityUtils.currentUserId(), contactId, request));
    }

    @DeleteMapping("/{contactId}")
    public ResponseEntity<Void> delete(@PathVariable Long contactId) {
        contactService.delete(SecurityUtils.currentUserId(), contactId);
        return ResponseEntity.noContent().build();
    }
}
