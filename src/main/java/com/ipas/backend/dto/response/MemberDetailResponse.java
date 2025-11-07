package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

public record MemberDetailResponse(
        UUID id,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        @JsonProperty("id_number") String idNumber,
        @JsonProperty("policy_number") String policyNumber,
        @JsonProperty("policy_id") String policyId,
        @JsonProperty("group_name") String groupName,
        @JsonProperty("group_id") String groupId,
        @JsonProperty("benefit_package_name") String benefitPackageName,
        @JsonProperty("benefit_package_id") String benefitPackageId,
        String status,
        List<MemberDependentResponse> dependents
) {
}
