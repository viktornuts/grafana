package com.metrics_project.service.slm;

import com.metrics_project.domain.slm.SlmDefectEntity;
import com.metrics_project.dto.slm.DefectSlmDto;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class SlmDefectMapper {
    private static boolean notBlank(String s) { return s != null && !s.trim().isEmpty(); }

    // ---------- Публичный API ----------
    public SlmDefectEntity toEntity(DefectSlmDto d, SlmDefectEntity e) {
        if (d == null) return e;
        if (e == null) e = new SlmDefectEntity();


        // Базовые поля
        e.setNumber(d.number());
        e.setSpace(pickAreaText(d.area()));
        e.setName(emptyToNull(d.name()));
        e.setPriority(d.priority() != null ? emptyToNull(d.priority().name()) : null);



        // status.name
        var statusName = (d.status() != null)
                ? emptyToNull(d.status().name())
                : null;
        e.setStatus(statusName);

        // Даты (парсим строки из DTO → LocalDateTime)
        e.setCreateDate(parseLdt(d.createDate()));
        e.setCloseDate(parseLdt(d.updateDate()));
        e.setDueDate(parseLdt(d.dueDate()));
        e.setPlanDate(parseLdt(d.plannedDelivery()));
        e.setDeadline(parseLdt(d.deadline()));

        // Оценки
        e.setEstimationPlan(d.estimation());
        e.setEstimationFact(d.spent());

        // Прочие справочники
        e.setResolution(d.resolution() != null ? emptyToNull(d.resolution().name()) : null);
        e.setEnvironment(d.detectionEnvironment() != null ? emptyToNull(d.detectionEnvironment().name()) : null);
        e.setIsAutotest(Boolean.TRUE.equals(d.autotest()));

        // Персоны
        e.setAuthor(d.createdBy() != null ? emptyToNull(d.createdBy().name()) : null);
        e.setDeclarant(d.declarant() != null ? emptyToNull(d.declarant().name()) : null);

        // detection_phase / defect_type
        e.setDetectionPhase(d.type() != null ? emptyToNull(d.type().name()) : null);
        e.setDefectType(d.defectType() != null ? emptyToNull(d.defectType().name()) : null);

        // Причины пропуска
        e.setOmissionReason(d.omissionReason() != null ? emptyToNull(d.omissionReason().name()) : null);
        // omission_activity — источника нет → не затираем текущее значение

        // Метки (join имен)
        e.setLabel(joinLabels(d));

        // Клиенты (join имен)
        e.setClient(joinClients(d));

        // system
        e.setSystem(extractSystemName(d));


        return e;
    }

    // ---------- Helpers ----------

    private static String joinLabels(DefectSlmDto d) {
        if (d.label() == null || d.label().isEmpty()) return null;
        var joined = d.label().stream()
                .map(DefectSlmDto.LabelRef::name)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.joining(", "));
        return joined.isEmpty() ? null : joined;
    }

    private static String joinClients(DefectSlmDto d) {
        if (d.customersGKI() == null || d.customersGKI().isEmpty()) return null;
        var joined = d.customersGKI().stream()
                .map(DefectSlmDto.DictRef::name)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.joining(", "));
        return joined.isEmpty() ? null : joined;
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        var t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // Универсальный парсер дат: ISO c оффсетом / ISO без зоны / "yyyy-MM-dd HH:mm:ss" / аварийный
    private static LocalDateTime parseLdt(String s) {
        if (s == null || s.isBlank()) return null;// 1) ISO_OFFSET_DATE_TIME (например, 2025-11-06T12:34:56Z или +03:00)
        try {
            return OffsetDateTime.parse(s, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                    .toInstant()
                    .atOffset(ZoneOffset.UTC)
                    .toLocalDateTime();
        } catch (Exception ignored) { }

        // 2) ISO_LOCAL_DATE_TIME (например, 2025-11-06T12:34:56)
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception ignored) { }

        // 3) Классический формат с пробелом (например, 2025-11-06 12:34:56)
        final DateTimeFormatter SPACE_SEP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try {
            return LocalDateTime.parse(s, SPACE_SEP);
        } catch (Exception ignored) { }

        // 4) Аварийная попытка — отрезаем миллисекунды/заменяем 'T' на пробел
        try {
            String trimmed = s.split("\\.")[0].replace('T', ' ');
            return LocalDateTime.parse(trimmed, SPACE_SEP);
        } catch (Exception ignored) { }

        // 5) Совсем не распарсили — вернём null, чтобы не валить поток
        return null;
    }

    private static String pickAreaText(DefectSlmDto.AreaRef a) {
        if (a == null) return null;
        if (notBlank(a.viewText()))   return a.viewText().trim();
        if (notBlank(a.name()))       return a.name().trim();
        if (notBlank(a.identifier())) return a.identifier().trim();
        return null;
    }

    private String extractSystemName(DefectSlmDto d) {
        var sys = d.systems();
        if (sys == null) return null;
        if (sys.name() != null && !sys.name().isBlank()) {
            return sys.name().trim();
        }
        if (sys.identifier() != null && !sys.identifier().isBlank()) {
            return sys.identifier().trim();
        }
        return null;
    }
}
