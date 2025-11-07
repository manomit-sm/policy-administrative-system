package com.ipas.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BenefitRequest(
        @NotBlank(message = "Benefit name can't be blank")
        @NotNull(message = "Benefit name can't be null")
        @Schema(description = "Benefit name", example = "Casket")
        String name,

        @NotBlank(message = "Benefit description can't be blank")
        @NotNull(message = "Benefit description can't be null")
        @Schema(description = "Benefit description", example = "Enhanced coverage with additional benefits")
        String description
) {
}
