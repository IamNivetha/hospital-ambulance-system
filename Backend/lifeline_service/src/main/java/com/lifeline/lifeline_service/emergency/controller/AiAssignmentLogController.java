package com.lifeline.lifeline_service.emergency.controller;

import com.lifeline.lifeline_service.emergency.dto.AiAssignmentLogRequest;
import com.lifeline.lifeline_service.emergency.dto.AiAssignmentLogResponse;
import com.lifeline.lifeline_service.emergency.service.AiAssignmentLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class AiAssignmentLogController {

    private final AiAssignmentLogService logService;

    @PostMapping("/api/admin/ai-assignment-logs")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AiAssignmentLogResponse> createAiLog(
            @Valid @RequestBody AiAssignmentLogRequest request
    ) {
        AiAssignmentLogResponse response = logService.createAiLog(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/admin/emergency/{requestId}/ai-assignment-logs")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<AiAssignmentLogResponse>> getLogs(
            @PathVariable String requestId
    ) {
        List<AiAssignmentLogResponse> response = logService.getLogsForRequest(requestId);
        return ResponseEntity.ok(response);
    }
}
