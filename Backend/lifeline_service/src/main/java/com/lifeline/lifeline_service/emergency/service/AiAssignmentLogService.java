package com.lifeline.lifeline_service.emergency.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.emergency.dto.AiAssignmentLogRequest;
import com.lifeline.lifeline_service.emergency.dto.AiAssignmentLogResponse;
import com.lifeline.lifeline_service.emergency.entity.AiAssignmentLog;
import com.lifeline.lifeline_service.emergency.repository.AiAssignmentLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AiAssignmentLogService {

    private final AiAssignmentLogRepository logRepository;

    @Transactional
    public AiAssignmentLogResponse createAiLog(AiAssignmentLogRequest request) {
        AiAssignmentLog log = AiAssignmentLog.builder()
                .requestId(request.getRequestId())
                .assignmentType(request.getAssignmentType())
                .recommendedEntityId(request.getRecommendedEntityId())
                .selectedEntityId(request.getSelectedEntityId())
                .recommendationScore(request.getRecommendationScore())
                .reason(request.getReason())
                .modelName(request.getModelName())
                .modelVersion(request.getModelVersion())
                .inputSnapshot(request.getInputSnapshot())
                .outputSnapshot(request.getOutputSnapshot())
                .overriddenByAdmin(request.isOverriddenByAdmin())
                .build();

        return toResponse(logRepository.save(log));
    }

    @Transactional(readOnly = true)
    public List<AiAssignmentLogResponse> getLogsForRequest(String requestId) {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can view AI assignment logs");
        }

        return logRepository.findByRequestId(requestId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AiAssignmentLogResponse toResponse(AiAssignmentLog log) {
        return AiAssignmentLogResponse.builder()
                .aiLogId(log.getAiLogId())
                .requestId(log.getRequestId())
                .assignmentType(log.getAssignmentType())
                .recommendedEntityId(log.getRecommendedEntityId())
                .selectedEntityId(log.getSelectedEntityId())
                .recommendationScore(log.getRecommendationScore())
                .reason(log.getReason())
                .modelName(log.getModelName())
                .modelVersion(log.getModelVersion())
                .inputSnapshot(log.getInputSnapshot())
                .outputSnapshot(log.getOutputSnapshot())
                .overriddenByAdmin(log.isOverriddenByAdmin())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
