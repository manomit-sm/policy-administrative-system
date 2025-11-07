package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public record ConfirmationResponse(
        @JsonProperty("is_successful")
        @Schema(description = "Confirmation successful or not", example = "true")
        boolean isSuccessful,
        @JsonProperty("status_text")
        @Schema(description = "Status text", example = "Okay")
        String statusText,
        @JsonProperty("status_code")
        @Schema(description = "Status Code", example = "200")
        int statusCode
) {
}
