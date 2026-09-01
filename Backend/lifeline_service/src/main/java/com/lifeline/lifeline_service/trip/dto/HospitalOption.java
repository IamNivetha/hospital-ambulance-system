package com.lifeline.lifeline_service.trip.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalOption {
    private String organizationId;
    private String name;
    private String hospitalType;
    private String hospitalSpecialization;
    private String primaryPhone;
    private String addressLine1;
    private String city;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private double distanceKm;
    private int availableBeds;
}
