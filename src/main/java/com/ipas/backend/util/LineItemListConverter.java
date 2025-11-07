package com.ipas.backend.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipas.backend.dto.request.LineItems;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Converter
@RequiredArgsConstructor
public class LineItemListConverter implements AttributeConverter<List<LineItems>, String> {

    private final ObjectMapper mapper;

    @Override
    public String convertToDatabaseColumn(List<LineItems> items) {
        try {
            return mapper.writeValueAsString(items);
        } catch (Exception e) {
            throw new RuntimeException("Could not convert list to JSON", e);
        }
    }

    @Override
    public List<LineItems> convertToEntityAttribute(String json) {
        try {
            return mapper.readValue(json, new TypeReference<List<LineItems>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Could not convert JSON to list", e);
        }
    }
}
