package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PolicyDocumentDetails(
        @JsonProperty("policy_number") String policyNumber,
        @JsonProperty("group_name") String groupName,
        @JsonProperty("upload_date") LocalDateTime uploadDate,
        String status,
        @JsonProperty("document_url") String documentUrl,
        @JsonProperty("policy_id") String policyId,
        @JsonProperty("policy_document_id") String policyDocumentId
        ) {
}
