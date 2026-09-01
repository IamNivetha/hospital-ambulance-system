package com.lifeline.lifeline_service.preferences.dto;

import lombok.Data;

@Data
public class NotificationPreferenceRequest {
    private Boolean pushEnabled;
    private Boolean smsEnabled;
    private Boolean emailEnabled;
    private Boolean promotionalEnabled;
}
