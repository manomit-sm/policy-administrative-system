package com.ipas.backend.util;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class SequenceNumberGenerator {

    private final JdbcTemplate jdbcTemplate;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    public String generate(String sequenceName, String type) {
        Long seq = jdbcTemplate.queryForObject(String.format("SELECT nextval('%s')", sequenceName), Long.class);
        if (seq == null) {
            throw new IllegalStateException("Could not fetch next claim sequence value");
        }
        String date = LocalDate.now().format(DATE_FORMAT);
        return String.format(type + "-%s-%06d", date, seq);
    }
}

