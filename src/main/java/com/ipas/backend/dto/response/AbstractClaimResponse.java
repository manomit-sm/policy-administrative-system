package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public abstract class AbstractClaimResponse {
    @Schema(description = "Policy Details")
    @JsonProperty("policy")
    protected PolicyResponse policyResponse;

    @Schema(description = "Member Details")
    @JsonProperty("member")
    protected MemberDetailResponse memberDetailResponse;

    @Schema(description = "Benefit Details")
    @JsonProperty("benefit")
    protected BenefitResponse benefitResponse;

    @Schema(description = "Claim type", example = "HOSPITALIZATION")
    @JsonProperty("claim_type")
    protected String claimType;

    @Schema(description = "Claim amount", example = "5000.00")
    @JsonProperty("claim_amount")
    protected double claimAmount;

    @Schema(description = "Claim date", example = "14-09-2025")
    @JsonProperty("claim_date")
    protected LocalDate claimDate;

    @Schema(description = "Claim status", example = "PENDING")
    @JsonProperty("claim_status")
    protected String claimStatus;

    @Schema(description = "Treatment details", example = "Appendix surgery performed at XYZ hospital")
    @JsonProperty("treatment_details")
    protected String treatmentDetails;

    @Schema(description = "Supporting documents", example = "[\"prescription.pdf\", \"invoice.jpg\"]")
    @JsonProperty("supporting_documents")
    protected List<String> supportingDocuments;

    @Schema(description = "Incident date", example = "10-09-2025")
    @JsonProperty("incident_date")
    protected LocalDate incidentDate;

    @Schema(description = "Notification date", example = "12-09-2025")
    @JsonProperty("notification_date")
    protected LocalDate notificationDate;

    @Schema(description = "Incident description", example = "Patient suffered an accident leading to hospitalization")
    @JsonProperty("incident_description")
    protected String incidentDescription;

    @Schema(description = "Diagnosis conditions", example = "Acute Appendicitis")
    @JsonProperty("diagnosis_conditions")
    protected String diagnosisConditions;

    @Schema(description = "Facility name", example = "Apollo Hospitals")
    @JsonProperty("facility_name")
    protected String facilityName;

    @Schema(description = "Doctor name", example = "Dr. John Doe")
    @JsonProperty("doctor_name")
    protected String doctorName;
}
