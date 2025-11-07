package com.ipas.backend.util;


import java.util.Objects;

public class UtilIPas {
    public static boolean isNotNullOrEmpty(String value) {
        return Objects.nonNull(value) && !value.isEmpty();
    }
}
