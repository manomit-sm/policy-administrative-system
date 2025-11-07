package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public record CommissionResponse(
        UUID id,
        double amount,
        @JsonProperty("commission_date") LocalDate commissionDate,
        @JsonProperty("agent_details") CommissionAgent commissionAgent,
        @JsonProperty("policy_details") PolicyResponse commissionPolicy
) {

    public record CommissionAgent(UUID id,
                                  @JsonProperty("first_name") String firstName,
                                  @JsonProperty("last_name") String lastName,
                                  @JsonProperty("contact_number") String contactNumber,
                                  String email,
                                  @JsonProperty("commission_structure") Map<String, Object> commissionStructure,
                                  @JsonProperty("id_number") String idNumber,
                                  String photo) {

    }
}
