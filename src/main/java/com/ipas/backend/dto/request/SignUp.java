package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SignUp(
        @NotNull(message = "Name can't be null")
        @NotEmpty(message = "Name can't be empty")
        @Schema(description = "Name of the user", example = "Manomit Mitra")
        String name,
        @NotNull(message = "Password can't be null")
        @NotEmpty(message = "Password can't be empty")
        @Schema(description = "Password of the user", example = "StrongPass123!")
        String password,
        @NotNull(message = "Email can't be null")
        @NotEmpty(message = "Email can't be empty")
        @Email(message = "Must be valid email")
        @Schema(description = "Email of the user", example = "manomitmitra1@gmail.com")
        String email,
        @JsonProperty("phone_number") String phoneNumber
) {
}
