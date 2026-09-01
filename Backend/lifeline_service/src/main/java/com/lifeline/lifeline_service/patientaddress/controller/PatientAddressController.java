package com.lifeline.lifeline_service.patientaddress.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.patientaddress.dto.PatientAddressRequest;
import com.lifeline.lifeline_service.patientaddress.dto.PatientAddressResponse;
import com.lifeline.lifeline_service.patientaddress.service.PatientAddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients/me/addresses")
@RequiredArgsConstructor
public class PatientAddressController {

    private final PatientAddressService addressService;

    @GetMapping
    public ResponseEntity<List<PatientAddressResponse>> list() {
        return ResponseEntity.ok(addressService.listForUser(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ResponseEntity<PatientAddressResponse> add(@Valid @RequestBody PatientAddressRequest request) {
        return ResponseEntity.ok(addressService.add(SecurityUtils.currentUserId(), request));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<PatientAddressResponse> update(@PathVariable Long addressId,
                                                           @Valid @RequestBody PatientAddressRequest request) {
        return ResponseEntity.ok(addressService.update(SecurityUtils.currentUserId(), addressId, request));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> delete(@PathVariable Long addressId) {
        addressService.delete(SecurityUtils.currentUserId(), addressId);
        return ResponseEntity.noContent().build();
    }
}
