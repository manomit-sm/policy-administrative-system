package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ConfirmSignup(
        @Email(message = "Invalid email format")
        @NotBlank(message = "Email is required")
        @Schema(description = "Email of the user", example = "manomitmitra1@gmail.com")
        String email,

        @NotBlank(message = "Confirmation code is required")
        @Schema(description = "Confirmation of the user", example = "123456")
        @JsonProperty("confirmation_code") String confirmationCode
) {}
