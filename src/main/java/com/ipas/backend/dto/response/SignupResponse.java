package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public record SignupResponse(
        @JsonProperty("user_confirmed")
        @Schema(description = "User registration or not", example = "true")
        boolean userConfirmed,
        @JsonProperty("user_sub")
        @Schema(description = "User subject", example = "abcde")
        String userSub
) {
}
