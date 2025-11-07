package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record PolicyResponse(
        UUID id,
        @JsonProperty("group_name") String groupName,
        @JsonProperty("policy_number") String policyNumber,
        @JsonProperty("start_date") LocalDate startDate,
        @JsonProperty("end_date") LocalDate endDate,
        long members,
        String status,
        @JsonProperty("group_id") UUID groupId,
        @JsonProperty("benefit_package_id") UUID benefitPackageId,
        @JsonProperty("benefit_package_name") String benefitPackageName,
        String type,
        @JsonProperty("policy_documents") Set<PolicyDocumentResponse> policyDocuments

        ) {
}
