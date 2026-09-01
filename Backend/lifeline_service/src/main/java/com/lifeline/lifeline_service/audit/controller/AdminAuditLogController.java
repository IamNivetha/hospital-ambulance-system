package com.lifeline.lifeline_service.audit.controller;

import com.lifeline.lifeline_service.audit.dto.AdminAuditLogResponse;
import com.lifeline.lifeline_service.audit.service.AdminAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
public class AdminAuditLogController {

    private final AdminAuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<Page<AdminAuditLogResponse>> getLogs(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<AdminAuditLogResponse> response = auditLogService.getLogs(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{entityType}/{entityId}")
    public ResponseEntity<Page<AdminAuditLogResponse>> getLogsForEntity(
            @PathVariable String entityType,
            @PathVariable String entityId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<AdminAuditLogResponse> response = auditLogService.getLogsForEntity(entityType, entityId, pageable);
        return ResponseEntity.ok(response);
    }
}
