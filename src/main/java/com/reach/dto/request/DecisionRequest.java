package com.reach.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DecisionRequest {

    @NotBlank(message = "Reason is required")
    private String reason;
}