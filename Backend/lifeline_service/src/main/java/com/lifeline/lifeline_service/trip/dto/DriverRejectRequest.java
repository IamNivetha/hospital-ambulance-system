package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.trip.enums.DispatchReasonChip;
import lombok.Data;

@Data
public class DriverRejectRequest {
    private DispatchReasonChip reasonChip;
    private String reasonDetail;
}
