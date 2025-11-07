package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.UUID;


@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaymentResponse extends AbstractClaimResponse {

    @Schema(description = "Payment ID", example = "550e8400-e29b-41d4-a716-446655440000")
    @JsonProperty("id")
    private UUID id;

    @Schema(description = "Claim ID this payment is linked to", example = "550e8400-e29b-41d4-a716-446655440000")
    @JsonProperty("claim_id")
    private UUID claimId;

    @Schema(description = "Payment amount", example = "2500.00")
    @JsonProperty("amount")
    private double amount;

    @Schema(description = "Payment method", example = "BANK_TRANSFER")
    @JsonProperty("payment_method")
    private String paymentMethod;

    @Schema(description = "Reference number for tracking", example = "TXN123456789")
    @JsonProperty("reference_number")
    private String referenceNumber;

    @Schema(description = "Additional notes about this payment", example = "Advance settlement for hospitalization")
    @JsonProperty("notes")
    private String notes;
}
