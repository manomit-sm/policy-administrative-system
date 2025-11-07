package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record ClaimsPaymentResponse(

        @Schema(description = "Payment ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("id")
        UUID id,

        @Schema(description = "Claim ID this payment is linked to", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("claim_id")
        UUID claimId,

        @Schema(description = "Payment amount", example = "2500.00")
        @JsonProperty("amount")
        double amount,

        @Schema(description = "Payment method", example = "BANK_TRANSFER")
        @JsonProperty("payment_method")
        String paymentMethod,

        @Schema(description = "Reference number for tracking", example = "TXN123456789")
        @JsonProperty("reference_number")
        String referenceNumber,

        @Schema(description = "Additional notes about this payment", example = "Advance settlement for hospitalization")
        @JsonProperty("notes")
        String notes

) {}
