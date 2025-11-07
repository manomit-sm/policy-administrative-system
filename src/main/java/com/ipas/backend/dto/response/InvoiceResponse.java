package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.dto.request.LineItems;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceResponse {

    private UUID id;

    @JsonProperty("invoice_date")
    private LocalDate invoiceDate;

    @JsonProperty("due_date")
    private LocalDate dueDate;

    @JsonProperty("period_start")
    private LocalDate periodStart;

    @JsonProperty("period_end")
    private LocalDate periodEnd;

    @JsonProperty("total_amount")
    private double totalAmount;

    private String status;

    private String notes;

    @JsonProperty("line_items")
    private List<LineItems> lineItems;

    @JsonProperty("invoice_number")
    private String invoiceNumber;

    @JsonProperty("group_id")
    private String groupId;

    @JsonProperty("group_name")
    private String groupName;

    @JsonProperty("policy_id")
    private String policyId;

    @JsonProperty("policy_number")
    private String policyNumber;

    @JsonProperty("receipts")
    private List<ReceiptSummary> receiptSummaries;
}
