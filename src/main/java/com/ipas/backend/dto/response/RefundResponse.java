package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.RefundMethod;
import com.ipas.backend.enums.RefundReason;
import com.ipas.backend.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundResponse {

    private UUID id;

    @JsonProperty("policy_id")
    private String policyId;

    @JsonProperty("policy_number")
    private String policyNumber;

    @JsonProperty("member_id")
    private String memberId;

    @JsonProperty("first_name")
    private String firstName;

    @JsonProperty("last_name")
    private String lastName;

    @JsonProperty("receipt_id")
    private String receiptId;

    private double amount;

    @JsonProperty("refund_method")
    private RefundMethod refundMethod;

    @JsonProperty("refund_reason")
    private RefundReason refundReason;

    @JsonProperty("refund_date")
    private LocalDate refundDate;

    private String notes;

    private Status status;
}
