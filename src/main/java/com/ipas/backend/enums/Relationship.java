package com.ipas.backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Relationship {

    Spouse("Spouse"),
    Child("Child"),
    Mother("Mother"),
    Father("Father");

    private final String value;

    Relationship(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static Relationship fromValue(String value) {
        for (Relationship relationship : Relationship.values()) {
            if (relationship.value.equalsIgnoreCase(value))
                return relationship;
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }
}
