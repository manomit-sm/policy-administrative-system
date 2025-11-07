package com.ipas.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public record AuthResponse(
        @JsonProperty("access_token")
        @Schema(description = "JWT access token", example = "eyJraWQiOiJhb...")
        String accessToken,
        @JsonProperty("id_token")
        @Schema(description = "JWT ID token", example = "eyJ0eXAiOiJKV...")
        String idToken,
        @JsonProperty("refresh_token")
        @Schema(description = "JWT refresh token", example = "eyJjdHkiOiJKV...")
        String refreshToken,
        @JsonProperty("expires_in")
        @Schema(description = "Expiration time in seconds", example = "3600")
        int expiresIn
) {
}
