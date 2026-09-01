package com.lifeline.lifeline_service.patientaddress.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientAddressResponse {
    private Long addressId;
    private Long patientId;
    private String label;
    private String fullName;
    private String phone;
    private String door;
    private String street;
    private String area;
    private String city;
    private String state;
    private String pinCode;
    private String landmark;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean isDefault;
}
