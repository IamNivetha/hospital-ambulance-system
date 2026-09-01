package com.lifeline.auth_service.consent.controller;

import com.lifeline.auth_service.consent.dto.ConsentRequest;
import com.lifeline.auth_service.consent.entity.UserConsent;
import com.lifeline.auth_service.consent.service.ConsentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consents")
@RequiredArgsConstructor
public class ConsentController {

    private final ConsentService consentService;

    @PostMapping
    public ResponseEntity<UserConsent> record(@Valid @RequestBody ConsentRequest request, HttpServletRequest httpRequest) {
        return ResponseEntity.ok(consentService.recordConsent(request, httpRequest));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserConsent>> history(@PathVariable Long userId) {
        return ResponseEntity.ok(consentService.getHistoryForUser(userId));
    }
}
