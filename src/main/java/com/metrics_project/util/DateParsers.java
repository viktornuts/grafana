package com.metrics_project.util;

import java.time.*;
import java.time.format.DateTimeFormatter;

public final class DateParsers {
    private DateParsers() {}

    private static final DateTimeFormatter ISO_OFFSET = DateTimeFormatter.ISO_OFFSET_DATE_TIME; // 2025-11-06T12:34:56Z / +03:00
    private static final DateTimeFormatter ISO_LOCAL  = DateTimeFormatter.ISO_LOCAL_DATE_TIME;  // 2025-11-06T12:34:56
    private static final DateTimeFormatter SPACE_SEP  = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // 2025-11-06 12:34:56

    public static LocalDateTime toUtcLocalDateTime(String s) {
        if (s == null || s.isBlank()) return null;

        // 1) попробуем как OffsetDateTime (есть Z или +hh:mm)
        try {
            return OffsetDateTime.parse(s, ISO_OFFSET).toInstant()
                    .atOffset(ZoneOffset.UTC).toLocalDateTime();
        } catch (Exception ignored) {}

        // 2) ISO без зоны
        try {
            return LocalDateTime.parse(s, ISO_LOCAL);
        } catch (Exception ignored) {}

        // 3) Классический формат с пробелом
        try {
            return LocalDateTime.parse(s, SPACE_SEP);
        } catch (Exception ignored) {}

        // 4) «аварийный» — убрать миллисекунды и 'T'
        try {
            String trimmed = s.split("\\.")[0].replace('T', ' ');
            return LocalDateTime.parse(trimmed, SPACE_SEP);
        } catch (Exception ignored) {}

        // 5) Ничего не подошло
        return null;
    }
}
