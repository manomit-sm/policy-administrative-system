package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record AgentResponse(
        UUID id,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        @JsonProperty("contact_number") String contactNumber,
        String email,
        @JsonProperty("commission_structure") Map<String, Object> commissionStructure,
        @JsonProperty("id_number") String idNumber,
        String photo,
        @JsonProperty("policies") List<PolicyResponse> policyResponses,
        @JsonProperty("commissions") List<AgentCommissionResponse> commissionResponses
        ) {
}
