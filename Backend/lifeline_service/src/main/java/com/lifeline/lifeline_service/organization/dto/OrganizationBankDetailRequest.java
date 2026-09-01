package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.BankAccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationBankDetailRequest {

    @NotBlank(message = "Account holder name is required")
    @Size(max = 150, message = "Account holder name must not exceed 150 characters")
    private String accountHolderName;

    @NotBlank(message = "Bank name is required")
    @Size(max = 150, message = "Bank name must not exceed 150 characters")
    private String bankName;

    @NotBlank(message = "Account number is required")
    @Size(min = 6, max = 50, message = "Account number must be between 6 and 50 characters")
    private String accountNumber;

    @NotBlank(message = "IFSC code is required")
    @Size(max = 20, message = "IFSC code must not exceed 20 characters")
    private String ifscCode;

    @NotNull(message = "Account type is required")
    private BankAccountType accountType;

    private String upiId;
}
