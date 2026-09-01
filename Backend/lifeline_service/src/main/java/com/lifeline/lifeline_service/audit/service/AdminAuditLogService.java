package com.lifeline.lifeline_service.audit.service;

import com.lifeline.lifeline_service.audit.dto.AdminAuditLogResponse;
import com.lifeline.lifeline_service.audit.entity.AdminAuditLog;
import com.lifeline.lifeline_service.audit.repository.AdminAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminAuditLogService {

    private final AdminAuditLogRepository auditLogRepository;

    @Transactional
    public void log(
            Long adminUserId,
            String action,
            String entityType,
            String entityId,
            String oldValue,
            String newValue,
            String description,
            String ipAddress
    ) {
        AdminAuditLog log = AdminAuditLog.builder()
                .adminUserId(adminUserId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .oldValue(oldValue)
                .newValue(newValue)
                .description(description)
                .ipAddress(ipAddress)
                .build();
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<AdminAuditLogResponse> getLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AdminAuditLogResponse> getLogsForEntity(
            String entityType, String entityId, Pageable pageable) {
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
                entityType, entityId, pageable).map(this::toResponse);
    }

    private AdminAuditLogResponse toResponse(AdminAuditLog log) {
        return AdminAuditLogResponse.builder()
                .auditLogId(log.getAuditLogId())
                .adminUserId(log.getAdminUserId())
                .action(log.getAction())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .oldValue(log.getOldValue())
                .newValue(log.getNewValue())
                .description(log.getDescription())
                .ipAddress(log.getIpAddress())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
