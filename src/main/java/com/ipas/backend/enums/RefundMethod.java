package com.ipas.backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RefundMethod {

    BankTransfer("Bank Transfer"),
    EFT("EFT"),
    Cheque("Cheque"),
    CreditNote("Credit Note");

    private final String value;

    RefundMethod(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static RefundMethod fromValue(String value) {
        for (RefundMethod refundMethod : RefundMethod.values()) {
            if (refundMethod.value.equalsIgnoreCase(value))
                return refundMethod;
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }
}
