package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record GroupResponse(
        UUID id,
        @JsonProperty("group_name") String groupName,
        @JsonProperty("contact_person") String contactPerson,
        @JsonProperty("contact_email") String contactEmail,
        @JsonProperty("contact_number") String contactNumber,
        @JsonProperty("group_type") String groupType,
        String address,
        List<GroupPolicyResponse> policies
) {

    public record GroupPolicyResponse(
            UUID id,
            @JsonProperty("policy_number") String policyNumber,
            @JsonProperty("start_date") LocalDate startDate,
            @JsonProperty("end_date") LocalDate endDate,
            String status,
            String type
    ) {
    }
}
