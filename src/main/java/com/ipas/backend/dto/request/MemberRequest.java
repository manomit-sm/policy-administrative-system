package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipas.backend.enums.EmploymentStatus;
import com.ipas.backend.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MemberRequest(

        @Schema(description = "Member Id only for update purpose", example = "e9408a40-e5b7-4986-b473-a965a9dd9461")
        String id,

        @NotBlank(message = "First Name is required")
        @NotNull(message = "First Name can't be null")
        @Schema(description = "First Name", example = "Peter")
        @JsonProperty("first_name") String firstName,

        @NotBlank(message = "Last Name is required")
        @NotNull(message = "Last Name can't be null")
        @Schema(description = "Last Name", example = "Griffin")
        @JsonProperty("last_name") String lastName,

        @NotBlank(message = "ID Number is required")
        @NotNull(message = "ID Number can't be null")
        @Schema(description = "ID Number", example = "ABCDE12345")
        @JsonProperty("id_number") String idNumber,

        @Schema(description = "Passport Number", example = "ABCDE12345")
        @JsonProperty("passport_number") String passportNumber,

        @NotBlank(message = "Date of Birth is required")
        @NotNull(message = "Date of Birth can't be null")
        @Schema(description = "Date of Birth", example = "01-01-1981")
        String dob,

        @NotNull(message = "Gender can't be null")
        @Schema(description = "Gender", example = "Male")
        Gender gender,

        @NotBlank(message = "Email is required")
        @NotNull(message = "Email can't be null")
        @Email(message = "Must be valid email")
        @Schema(description = "Email", example = "peter@griffin.com")
        String email,

        @NotBlank(message = "Phone number is required")
        @NotNull(message = "Phone number can't be null")
        @Schema(description = "Phone number", example = "+2712345678")
        @JsonProperty("phone_number") String phoneNumber,

        @NotBlank(message = "Address is required")
        @NotNull(message = "Address can't be null")
        @Schema(description = "Address", example = "Spooner Street")
        String address,

        @NotNull(message = "EmploymentStatus can't be null")
        @Schema(description = "EmploymentStatus", example = "Employed")
        @JsonProperty("employment_status") EmploymentStatus employmentStatus,

        @Schema(description = "Employer", example = "BSolz")
        String employer,

        @Schema(description = "Job Title", example = "Software Architect")
        @JsonProperty("job_title") String jobTitle,

        @NotBlank(message = "Policy ID is required")
        @NotNull(message = "Policy ID can't be null")
        @Schema(description = "Policy ID", example = "8e3d1c6c-9b27-4e8f-9e37-91a6c1f59f4a")
        @JsonProperty("policy_id") String policyId,

        @Schema(description = "Member status only for update purpose", example = "active")
        String status,

        List<MemberDependent> dependents
) { }
