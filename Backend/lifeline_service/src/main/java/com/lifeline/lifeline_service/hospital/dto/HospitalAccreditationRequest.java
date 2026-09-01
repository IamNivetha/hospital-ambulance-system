package com.lifeline.lifeline_service.hospital.dto;

import com.lifeline.lifeline_service.hospital.enums.AccreditationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class HospitalAccreditationRequest {

    @NotNull(message = "Accreditation type is required")
    private AccreditationType accreditationType;

    @Size(max = 150, message = "Other name must not exceed 150 characters")
    private String otherName;

    @Size(max = 100, message = "Certificate number must not exceed 100 characters")
    private String certificateNumber;

    private LocalDate validFrom;

    private LocalDate validUntil;
}
