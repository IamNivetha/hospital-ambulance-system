package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.OfflineReason;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverOfflineRequest {

    @NotNull(message = "Offline reason is required")
    private OfflineReason reason;

    private String reasonDetail;
}
