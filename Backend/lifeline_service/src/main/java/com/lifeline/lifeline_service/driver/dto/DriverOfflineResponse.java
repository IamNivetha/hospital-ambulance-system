package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.OfflineReason;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverOfflineResponse {
    private String id;
    private String driverId;
    private OfflineReason reason;
    private String reasonDetail;
    private LocalDateTime wentOfflineAt;
    private LocalDateTime cameOnlineAt;
}
