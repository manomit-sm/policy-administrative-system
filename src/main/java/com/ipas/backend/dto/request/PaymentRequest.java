package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
        @NotBlank(message = "Claim ID is required")
        @NotNull(message = "Claim ID can't be null")
        @Schema(description = "Claim ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("claim_id") String claimId,

        @NotNull(message = "Payment amount can't be null")
        @Schema(description = "Payment Amount", example = "1000.00")
        @JsonProperty("amount") double amount,

        @NotNull(message = "Payment method can't be null")
        @Schema(description = "Payment method", example = "Cheque")
        @JsonProperty("payment_method") PaymentMethod paymentMethod,

        @NotNull(message = "Reference number can't be null")
        @NotBlank(message = "Reference number can't be blank")
        @Schema(description = "Reference number", example = "REF-123")
        @JsonProperty("reference_number") String referenceNumber,

        @Schema(description = "Notes", example = "Payment description")
        @JsonProperty("notes") String notes,

        @Schema(description = "Status - Only for update", example = "Payment Processing")
        @JsonProperty("status") String status
        ) {
}
