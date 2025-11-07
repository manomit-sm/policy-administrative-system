package com.ipas.backend.dto.request;

public record LineItems(
        String description,
        int qty,
        double price
) {
}
