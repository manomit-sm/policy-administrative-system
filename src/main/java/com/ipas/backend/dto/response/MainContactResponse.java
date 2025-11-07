package com.ipas.backend.dto.response;

public record MainContactResponse(
        String fullName,
        String email,
        String telPhoneNumber,
        String mobileNumber,
        String position,
        String vatNumber,
        String notes
) {
}
