package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.BenefitTier;
import lombok.Data;

import java.util.UUID;

@Data
public class BenefitPackageResponse {
    private UUID id;
    private double cost;
    @JsonProperty("cover_amount")
    private long coverAmount;
    @JsonProperty("cover_percentage")
    private int coverPercentage;
    @JsonProperty("product_type_id")
    private String productTypeId;
    @JsonProperty("product_type_name")
    private String productTypeName;
    @JsonProperty("benefit_id")
    private String benefitId;
    @JsonProperty("benefit_name")
    private String benefitName;
    @JsonProperty("benefit_package_name")
    private String name;
    @JsonProperty("benefit_tier")
    private BenefitTier benefitTier;
}
