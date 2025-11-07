package com.ipas.backend.dto.response;

import java.util.UUID;

public record PolicyDocumentResponse(
        UUID id,
        String fileName,
        long size,
        String fileUrl
) {
}
