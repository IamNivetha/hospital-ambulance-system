package com.lifeline.auth_service.user.dto;

import com.lifeline.auth_service.user.entity.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateAccountStatusRequest {
    @NotNull
    private AccountStatus accountStatus;
}
