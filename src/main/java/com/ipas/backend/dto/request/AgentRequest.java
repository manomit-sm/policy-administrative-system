package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record AgentRequest(
        @NotBlank(message = "First Name is required")
        @NotNull(message = "First Name can't be null")
        @Schema(description = "First Name of the agent", example = "Homer")
        @JsonProperty("first_name") String firstName,

        @NotBlank(message = "Last Name is required")
        @NotNull(message = "Last Name can't be null")
        @Schema(description = "Last Name of the agent", example = "Simpson")
        @JsonProperty("last_name") String lastName,

        @NotBlank(message = "Contact Number is required")
        @NotNull(message = "Contact Number can't be null")
        @Schema(description = "Contact Number of the agent", example = "+919944223344")
        @JsonProperty("contact_number") String contactNumber,

        @NotBlank(message = "Email is required")
        @NotNull(message = "Email can't be null")
        @Email(message = "Must be valid email")
        @Schema(description = "Email of the agent", example = "homer.simpson@gmail.com")
        String email,

        @NotBlank(message = "ID Number is required")
        @NotNull(message = "ID Number can't be null")
        @Schema(description = "ID Number of the agent", example = "Y123456")
        @JsonProperty("id_number") String idNumber,

        @Schema(description = "Commission structure of the agent", example = "{\n" +
                "  \"type\": \"percentage\",\n" +
                "  \"rate\": 0.10,\n" +
                "  \"currency\": \"INR\"\n" +
                "}")
        @JsonProperty("commission_structure") Map<String, Object> commissionStructure

) {
}
