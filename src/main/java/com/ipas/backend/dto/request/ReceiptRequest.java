package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.PaymentMethod;
import com.ipas.backend.enums.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

@Schema(description = "Request payload for creating or updating a Receipt")
public record ReceiptRequest(

        @NotNull(message = "Policy ID is required")
        @Schema(description = "ID of the Group Policy linked to this receipt", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("policy_id") String policyId,

        @NotNull(message = "Invoice ID is required")
        @Schema(description = "ID of the Invoice linked to this receipt", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("invoice_id") String invoiceId,

        @NotBlank(message = "Receipt number is required")
        @Schema(description = "Unique receipt number", example = "RCPT-2025-0001")
        @JsonProperty("receipt_number") String receiptNumber,

        @PastOrPresent(message = "Receipt date cannot be in the future")
        @Schema(description = "Date of the receipt", example = "2025-09-27")
        @JsonProperty("receipt_date") LocalDate receiptDate,

        @Positive(message = "Amount must be greater than zero")
        @Schema(description = "Payment amount", example = "1500.50")
        double amount,

        @NotNull(message = "Payment method is required")
        @Schema(description = "Payment method used", example = "Credit Card")
        @JsonProperty("payment_method") PaymentMethod paymentMethod,

        @NotBlank(message = "Reference number is required")
        @Schema(description = "Reference number for the payment", example = "TXN-789456123")
        @JsonProperty("reference_number") String referenceNumber,

        @Schema(description = "Additional notes about the receipt", example = "Payment received in full")
        String notes,

        @NotNull(message = "Status is required")
        @Schema(description = "Current status of the receipt", example = "Allocated")
        Status status
) {
}
