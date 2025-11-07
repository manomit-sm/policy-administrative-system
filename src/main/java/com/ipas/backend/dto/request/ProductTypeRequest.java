package com.ipas.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public record ProductTypeRequest(
        @NotBlank(message = "Product type name can't be blank")
        @NotNull(message = "Product type name can't be null")
        @Schema(description = "Product type name", example = "Gold Plan")
        String name,

        @NotBlank(message = "Product type description can't be blank")
        @NotNull(message = "Product type description can't be null")
        @Schema(description = "Product type description", example = "Enhanced coverage with additional benefits")
        String description
) {
}
