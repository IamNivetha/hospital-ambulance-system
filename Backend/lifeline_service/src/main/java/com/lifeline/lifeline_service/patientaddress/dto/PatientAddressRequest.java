package com.lifeline.lifeline_service.patientaddress.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PatientAddressRequest {

    private String label;

    private String fullName;

    private String phone;

    private String door;

    @NotBlank
    private String street;

    private String area;

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    private String pinCode;

    private String landmark;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private Boolean isDefault;
}
