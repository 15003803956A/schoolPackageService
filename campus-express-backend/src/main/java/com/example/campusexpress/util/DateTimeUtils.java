package com.example.campusexpress.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class DateTimeUtils {

    public static final DateTimeFormatter API_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private DateTimeUtils() {
    }

    public static String format(LocalDateTime value) {
        return value == null ? null : value.format(API_FORMATTER);
    }
}
