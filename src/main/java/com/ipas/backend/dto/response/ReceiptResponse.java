package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.PaymentMethod;
import com.ipas.backend.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReceiptResponse {

    private UUID id;

    @JsonProperty("policy_id")
    private String policyId;

    @JsonProperty("policy_number")
    private String policyNumber;

    @JsonProperty("group_id")
    private String groupId;

    @JsonProperty("group_name")
    private String groupName;

    @JsonProperty("invoice_number")
    private String invoiceNumber;

    @JsonProperty("receipt_number")
    private String receiptNumber;

    @JsonProperty("receipt_date")
    private LocalDate receiptDate;

    private double amount;

    @JsonProperty("payment_method")
    private PaymentMethod paymentMethod;

    @JsonProperty("reference_number")
    private String referenceNumber;

    private String notes;

    private Status status;

}
