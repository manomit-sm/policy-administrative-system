package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.RefundMethod;
import com.ipas.backend.enums.RefundReason;
import com.ipas.backend.enums.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record RefundRequest(
        @NotNull(message = "Policy ID is required")
        @Schema(description = "ID of the Group Policy linked to this refund", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("policy_id") String policyId,

        @NotNull(message = "Member ID is required")
        @Schema(description = "ID of the member linked to this refund", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("member_id") String memberId,

        @NotNull(message = "Receipt ID is required")
        @Schema(description = "ID of the Receipt linked to this refund", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("receipt_id") String receiptId,

        @Positive(message = "Amount must be greater than zero")
        @Schema(description = "Refund amount", example = "1500.50")
        double amount,

        @NotNull(message = "Refund method is required")
        @Schema(description = "Refund method used", example = "Cheque")
        @JsonProperty("refund_method") RefundMethod refundMethod,

        @NotNull(message = "Refund reason is required")
        @Schema(description = "Refund reason used", example = "Policy Cancellation")
        @JsonProperty("refund_reason") RefundReason refundReason,

        @PastOrPresent(message = "Refund date cannot be in the future")
        @Schema(description = "Date of the refund", example = "2025-09-27")
        @JsonProperty("refund_date") LocalDate refundDate,

        @Schema(description = "Additional notes about the receipt", example = "Payment received in full")
        String notes,

        @NotNull(message = "Status is required")
        @Schema(description = "Current status of the refund", example = "Processing")
        Status status

) {
}
