package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.Gender;
import com.ipas.backend.enums.Relationship;
import io.swagger.v3.oas.annotations.media.Schema;

public record MemberDependent(

        @Schema(description = "Dependent Id only for update purpose", example = "e9408a40-e5b7-4986-b473-a965a9dd9461")
        String id,

        @Schema(description = "First Name", example = "Chris")
        @JsonProperty("first_name") String firstName,

        @Schema(description = "First Name", example = "Griffin")
        @JsonProperty("last_name") String lastName,

        @Schema(description = "ID Number", example = "WWEEE12345")
        @JsonProperty("id_number") String idNumber,

        @Schema(description = "Relationship", example = "Child")
        Relationship relationship,

        @Schema(description = "Date of Birth", example = "01-01-2010")
        String dob,

        @Schema(description = "Gender", example = "Male")
        Gender gender,
        @Schema(description = "Dependent status only for update purpose", example = "active")
        String status
) {
}
