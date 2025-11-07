package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaimsResponse extends AbstractClaimResponse {

        @Schema(description = "Claim ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("id")
        private UUID id;


        @Schema(description = "Payments associated with this claim")
        @JsonProperty("payments")
        private Set<ClaimsPaymentResponse> payments;

        @Schema(description = "Priority", example = "High")
        private String priority;

        @Schema(description = "Claim Number", example = "CLM-20250917-000001")
        @JsonProperty("claim_number")
        private String claimNumber;

}

