package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CommissionRequest(
        @NotBlank(message = "Agent ID is required")
        @NotNull(message = "Agent ID can't be null")
        @Schema(description = "Agent ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("agent_id") String agentId,

        @NotBlank(message = "Policy ID is required")
        @NotNull(message = "Policy ID can't be null")
        @Schema(description = "Policy ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("policy_id") String policyId,

        @NotNull(message = "Commission amount can't be null")
        @Schema(description = "Commission amount", example = "100.00")
        double amount,

        @NotNull(message = "Commission date can't be null")
        @Schema(description = "Commission date", example = "12-09-2025")
        @JsonProperty("commission_date") LocalDate commissionDate
) {
}
