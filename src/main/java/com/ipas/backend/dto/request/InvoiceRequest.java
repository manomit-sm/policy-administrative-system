package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record InvoiceRequest(

        @NotBlank(message = "Group ID is required")
        @NotNull(message = "Group ID can't be null")
        @Schema(description = "Group ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("group_id") String groupId,

        @NotBlank(message = "Policy ID is required")
        @NotNull(message = "Policy ID can't be null")
        @Schema(description = "Policy ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("policy_id") String policyId,

        @Schema(description = "Invoice date", example = "10-09-2025")
        @NotNull(message = "Invoice date can't be null")
        @JsonProperty("invoice_date") LocalDate invoiceDate,

        @Schema(description = "Due date", example = "10-09-2025")
        @NotNull(message = "Due date can't be null")
        @JsonProperty("due_date") LocalDate dueDate,

        @Schema(description = "Period Start Date", example = "10-09-2025")
        @JsonProperty("period_start") LocalDate periodStart,

        @Schema(description = "Period End Date", example = "10-09-2025")
        @JsonProperty("period_end") LocalDate periodEnd,

        @Schema(description = "Total amount", example = "1000.00")
        @NotNull(message = "Total amount can't be null")
        @JsonProperty("total_amount") double totalAmount,

        @Schema(description = "Status", example = "Pending")
        String status,

        @Schema(description = "Notes", example = "Notes....")
        String notes,

        @Schema(description = "List of line items", example = "[\n" +
                "       {\"description\": \"Laptop\", \"qty\": 1, \"price\": 1200.50},\n" +
                "       {\"description\": \"Mouse\", \"qty\": 2, \"price\": 25.00}\n" +
                "     ]")
        @JsonProperty("line_items") List<LineItems> lineItems
) {
}
