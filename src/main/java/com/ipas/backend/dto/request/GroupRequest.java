package com.ipas.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GroupRequest(
        @NotBlank(message = "group name can't be blank")
        @NotNull(message = "Group name can't be null")
        @JsonProperty("group_name")
        String groupName,

        @NotNull(message = "Contact name can't be null")
        @NotBlank(message = "Contact name can't be blank")
        @JsonProperty("contact_person")
        String contactPerson,

        @NotNull(message = "Contact email can't be null")
        @NotBlank(message = "Contact email can't be blank")
        @Email(message = "Must be valid email")
        @JsonProperty("contact_email")
        String contactEmail,

        @NotNull(message = "Contact number can't be null")
        @NotBlank(message = "Contact number can't be blank")
        @JsonProperty("contact_number")
        String contactNumber,

        String groupType,

        String address

) {
}
