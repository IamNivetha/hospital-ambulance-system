package com.lifeline.lifeline_service.emergencycontact.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyContactResponse {
    private Long contactId;
    private Long patientId;
    private String name;
    private String relationship;
    private String otherRelationship;
    private String phone;
    private Integer priority;
    private LocalDateTime createdAt;
}
