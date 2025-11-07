package com.ipas.backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum BenefitTier {

    Individual("Individual"),
    Family("Family"),
    Other("Other");

    private final String value;

    BenefitTier(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static BenefitTier fromValue(String value) {
        for (BenefitTier benefitTier : BenefitTier.values()) {
            if (benefitTier.value.equalsIgnoreCase(value))
                return benefitTier;
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }
}
