package com.ipas.backend.dto.event;

public record PolicyDocumentDeletedEvent(
        String fileName, String currentUserId
) {
}
