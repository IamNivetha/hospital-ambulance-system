package com.lifeline.lifeline_service.hospital.dto;

import com.lifeline.lifeline_service.hospital.enums.WardType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HospitalBedRequest {

    @NotNull
    private WardType wardType;

    private String wardName;

    @Min(0)
    private Integer generalBeds = 0;

    @Min(0)
    private Integer privateBeds = 0;

    @Min(0)
    private Integer deluxeBeds = 0;

    @Min(0)
    private Integer semiPrivateBeds = 0;

    @Min(0)
    private Integer vipBeds = 0;
}
