package com.lifeline.lifeline_service.audit.repository;

import com.lifeline.lifeline_service.audit.entity.AdminAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminAuditLogRepository extends JpaRepository<AdminAuditLog, String> {

    Page<AdminAuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
            String entityType, String entityId, Pageable pageable);

    Page<AdminAuditLog> findByAdminUserIdOrderByCreatedAtDesc(
            Long adminUserId, Pageable pageable);
}
