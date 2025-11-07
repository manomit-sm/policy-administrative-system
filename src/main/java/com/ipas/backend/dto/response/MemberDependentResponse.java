package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.Gender;
import com.ipas.backend.enums.Relationship;

import java.util.UUID;

public record MemberDependentResponse(
        UUID id,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        @JsonProperty("id_number") String idNumber,
        Relationship relationship,
        String dob,
        Gender gender
) {
}
