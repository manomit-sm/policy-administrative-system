package com.ipas.backend.dto.response;

public record PolicyDocumentUploadResponse(
        String bucket,
        String fileName,
        String contentType,
        long size
) {
}
