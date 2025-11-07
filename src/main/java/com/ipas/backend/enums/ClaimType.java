package com.ipas.backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ClaimType {

    DeathBenefit("Death Benefit"),
    Disability("Disability"),
    MedicalExpenses("Medical Expenses"),
    Maternity("Maternity"),
    Other("Other");

    private final String value;

    ClaimType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ClaimType fromValue(String value) {
        for (ClaimType claimType : ClaimType.values()) {
            if (claimType.value.equalsIgnoreCase(value))
                return claimType;
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }
}
