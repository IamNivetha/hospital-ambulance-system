package com.lifeline.lifeline_service.preferences.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPreferenceResponse {
    private Long userId;
    private String role;
    private Boolean pushEnabled;
    private Boolean smsEnabled;
    private Boolean emailEnabled;
    private Boolean promotionalEnabled;
    private LocalDateTime updatedAt;
}
