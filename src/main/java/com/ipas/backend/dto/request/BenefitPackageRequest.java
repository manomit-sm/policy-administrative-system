package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.BenefitTier;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BenefitPackageRequest(
        @NotBlank(message = "Benefit Package name can't be blank")
        @NotNull(message = "Benefit Package name can't be null")
        String name,

        @NotBlank(message = "Product Type can't be blank")
        @NotNull(message = "Product Type can't be null")
        @JsonProperty("product_type_id")
        String productTypeId,

        @NotBlank(message = "Benefit can't be blank")
        @NotNull(message = "Benefit can't be null")
        @JsonProperty("benefit_id")
        String benefitId,

        @Schema(description = "Cost", example = "350.00")
        @NotNull(message = "Cost can't be null")
        double cost,

        @Schema(description = "Cover Amount", example = "10000")
        @NotNull(message = "Cover Amount can't be null")
        @JsonProperty("cover_amount")
        long coverAmount,

        @Schema(description = "Cover Percentage", example = "20%")
        @NotNull(message = "Cover Percentage can't be null")
        @JsonProperty("cover_percentage")
        int coverPercentage,

        @Schema(description = "Benefit Tier", example = "Family")
        @NotNull(message = "Benefit Tier can't be null")
        @JsonProperty("benefit_tier")
        BenefitTier benefitTier
) {
}
