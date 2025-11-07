package com.ipas.backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EmploymentStatus {

    Employed("Employed"),
    SelfEmployed("Self-Employed"),
    Unemployed("Unemployed"),
    Retired("Retired"),
    Student("Student");

    private final String value;

    EmploymentStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static EmploymentStatus fromValue(String value) {
        for (EmploymentStatus employmentStatus : EmploymentStatus.values()) {
            if (employmentStatus.value.equalsIgnoreCase(value))
                return employmentStatus;
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }
}
