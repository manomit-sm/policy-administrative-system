package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.CoverageType;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PolicyDetails(
        UUID id,
        @JsonProperty("start_date") LocalDate startDate,
        @JsonProperty("end_date") LocalDate endDate,
        @JsonProperty("policy_number") String policyNumber,
        @JsonProperty("group_name") String groupName,
        @JsonProperty("group_id") String groupId,
        @JsonProperty("benefit_package_id") String benefitPackageId,
        @JsonProperty("benefit_package_name") String benefitPackageName,
        List<PolicyDocumentResponse> policyDocuments
) {
}
