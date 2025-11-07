package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

public record AgentCommissionResponse(
        double amount,
        @JsonProperty("commission_date") LocalDate commissionDate
) {
}
