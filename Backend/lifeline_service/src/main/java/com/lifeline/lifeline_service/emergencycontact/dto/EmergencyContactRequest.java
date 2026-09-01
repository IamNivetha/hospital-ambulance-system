package com.lifeline.lifeline_service.emergencycontact.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class EmergencyContactRequest {

    @NotBlank
    private String name;

    private String relationship;

    private String otherRelationship;

    @NotBlank
    private String phone;

    @Positive
    private Integer priority;
}
