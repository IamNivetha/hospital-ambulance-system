package com.lifeline.lifeline_service.emergency.repository;

import com.lifeline.lifeline_service.emergency.entity.AiAssignmentLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiAssignmentLogRepository extends JpaRepository<AiAssignmentLog, String> {
    List<AiAssignmentLog> findByRequestId(String requestId);
}
