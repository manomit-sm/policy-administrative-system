package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.CoverageType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdatePolicyRequest(

        @NotBlank(message = "Policy Id is required")
        @NotNull(message = "Policy Id can't be null")
        @Schema(description = "Policy Id", example = "8e3d1c6c-9b27-4e8f-9e37-91a6c1f59f4a")
        @JsonProperty("policy_id") String policyId,

        @NotBlank(message = "Group is required")
        @NotNull(message = "Group can't be null")
        @Schema(description = "Group id for the policy", example = "a81bc81b-dead-4e5d-abff-90865d1e13b1\n")
        @JsonProperty("group_id") String groupId,

        @NotBlank(message = "Benefit package is required")
        @NotNull(message = "Benefit package can't be null")
        @Schema(description = "Benefit package id for the policy", example = "a81bc81b-dead-4e5d-abff-90865d1e13b1\n")
        @JsonProperty("benefit_package_id") String benefitPackageId,

        @Schema(description = "Policy Description", example = "This is a group policy")
        String description,

        @NotBlank(message = "Start Date is required")
        @NotNull(message = "Start Date can't be null")
        @Schema(description = "Policy start date", example = "01-01-2005")
        @JsonProperty("start_date") String startDate,

        @NotBlank(message = "End Date is required")
        @NotNull(message = "End Date can't be null")
        @Schema(description = "Policy end date", example = "31-01-2005")
        @JsonProperty("end_date") String endDate,

        String type
) {
}
