package com.ipas.backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RefundReason {

    PolicyCancellation("Policy Cancellation"),
    Overpayment("Overpayment"),
    ProRataRefund("Pro-rata Refund"),
    DuplicatePayment("Duplicate Payment"),
    Other("Other");

    private final String value;

    RefundReason(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static RefundReason fromValue(String value) {
        for (RefundReason refundMethod : RefundReason.values()) {
            if (refundMethod.value.equalsIgnoreCase(value))
                return refundMethod;
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }
}
