package com.ipas.backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CoverageType {

    LifeInsurance("Life Insurance"),
    HealthInsurance("Health Insurance"),
    DisabilityInsurance("Disability Insurance"),
    Comprehensive("Comprehensive");

    private final String value;

    CoverageType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static CoverageType fromValue(String value) {
        for (CoverageType coverageType : CoverageType.values()) {
            if (coverageType.value.equalsIgnoreCase(value))
                return coverageType;
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }
}
