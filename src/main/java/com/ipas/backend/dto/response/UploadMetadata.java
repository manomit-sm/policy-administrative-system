package com.ipas.backend.dto.response;

public record UploadMetadata(
        String bucketName,
        String fileName,
        String contentType,
        long size
) {
}
