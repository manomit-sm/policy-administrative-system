package com.ipas.backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentMethod {

    BankTransfer("Bank Transfer"),
    Cheque("Cheque"),
    Cash("Cash"),
    CreditCard("Credit Card"),
    DebitCard("Debit card");

    private final String value;

    PaymentMethod(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static PaymentMethod fromValue(String value) {
        for (PaymentMethod paymentMethod : PaymentMethod.values()) {
            if (paymentMethod.value.equalsIgnoreCase(value))
                return paymentMethod;
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }
}
