package com.reach.dto.request;

import com.reach.enums.Language;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PathwayBRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "National ID number is required")
    private String nationalIdNumber;

    @NotBlank(message = "Business name is required")
    private String businessName;

    @NotBlank(message = "Business description is required")
    @Size(max = 1500, message = "Business description must not exceed 1500 characters")
    private String businessDescription;

    @NotBlank(message = "Value proposition is required")
    @Size(max = 1000, message = "Value proposition must not exceed 1000 characters")
    private String valuePropositon;

    @NotNull(message = "Requested amount is required")
    @Min(value = 100000, message = "Minimum loan amount is 100,000 RWF")
    @Max(value = 50000000, message = "Maximum loan amount is 50,000,000 RWF")
    private BigDecimal requestedAmount;

    @NotBlank(message = "Loan purpose is required")
    @Size(max = 1000, message = "Loan purpose must not exceed 1000 characters")
    private String loanPurpose;

    @NotNull(message = "Preferred language is required")
    private Language preferredLanguage;
}