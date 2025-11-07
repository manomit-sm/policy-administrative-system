package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.ClaimType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ClaimsRequest(

        @NotBlank(message = "Policy ID is required")
        @NotNull(message = "Policy ID can't be null")
        @Schema(description = "Policy ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("policy_id") String policyId,

        @NotBlank(message = "Member ID is required")
        @NotNull(message = "Member ID can't be null")
        @Schema(description = "Member ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("member_id") String memberId,

        @Schema(description = "Benefit types ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @JsonProperty("benefit_types") String benefitTypes,

        @NotNull(message = "Claim type can't be null")
        @Schema(description = "Claim type", example = "MedicalExpenses")
        @JsonProperty("claim_type") ClaimType claimType,

        @NotNull(message = "Claim amount can't be null")
        @Schema(description = "Claim amount", example = "5000.00")
        @JsonProperty("claim_amount") double claimAmount,

        @NotNull(message = "Claim date can't be null")
        @Schema(description = "Claim date", example = "14-09-2025")
        @JsonProperty("claim_date") LocalDate claimDate,

        @Schema(description = "Claim status", example = "PENDING")
        @JsonProperty("claim_status") String claimStatus,

        @NotBlank(message = "Treatment details are required")
        @NotNull(message = "Treatment details can't be null")
        @Schema(description = "Treatment details", example = "Appendix surgery performed at XYZ hospital")
        @JsonProperty("treatment_details") String treatmentDetails,

        @Schema(description = "Incident date", example = "10-09-2025")
        @JsonProperty("incident_date") LocalDate incidentDate,

        @Schema(description = "Notification date", example = "12-09-2025")
        @JsonProperty("notification_date") LocalDate notificationDate,

        @NotBlank(message = "Incident description is required")
        @NotNull(message = "Incident description can't be null")
        @Schema(description = "Incident description", example = "Patient suffered an accident leading to hospitalization")
        @JsonProperty("incident_description") String incidentDescription,

        @Schema(description = "Diagnosis conditions", example = "Acute Appendicitis")
        @JsonProperty("diagnosis_conditions") String diagnosisConditions,

        @Schema(description = "Facility name", example = "Apollo Hospitals")
        @JsonProperty("facility_name") String facilityName,

        @Schema(description = "Doctor name", example = "Dr. John Doe")
        @JsonProperty("doctor_name") String doctorName,

        @NotBlank(message = "Priority is required")
        @NotNull(message = "Priority can't be null")
        @Schema(description = "Priority", example = "High")
        String priority

) {}
