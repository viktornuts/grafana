package com.metrics_project.service.inno;

import com.metrics_project.domain.inno.VtbDefectEntity;
import com.metrics_project.dto.inno.DefectInnoDto;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class InnoDefectMapper {

    public VtbDefectEntity toEntity(DefectInnoDto d, VtbDefectEntity e) {
        if (e == null) {
            e = new VtbDefectEntity();
        }

        e.setNumber(d.number());
        e.setName(d.name());

        if (d.area() != null) {
            e.setSpace(d.area().viewText());
        }

        if (d.priority() != null) {
            e.setPriority(d.priority().name());
        }

        if (d.status() != null) {
            e.setStatus(d.status().name());
        }

        e.setCreateDate(toLocal(d.createDate()));
        e.setCloseDate(toLocal(d.updateDate()));
        e.setPlanDate(toLocal(d.solving4LPlanTime()));

        if (d.createdBy() != null) {
            e.setAuthor(d.createdBy().name());
        }

        if (d.detectionEnvironment() != null) {
            e.setEnvironment(d.detectionEnvironment().name());
        }

        e.setLabel(joinLabels(d.label()));

        // system = systems[0].name
        e.setSystem(extractSystemName(d.systems()));
        e.setDeadline(computeDeadline(e.getCreateDate(), d.priority()));

        return e;
    }

    private static LocalDateTime toLocal(OffsetDateTime odt) {
        return odt == null ? null : odt.toLocalDateTime();
    }

    private static String extractSystemName(List<DefectInnoDto.DictRef> systems) {
        if (systems == null || systems.isEmpty()) return null;
        var first = systems.get(0);
        if (first == null) return null;
        if (first.name() != null && !first.name().isBlank()) {
            return first.name().trim();
        }
        if (first.identifier() != null && !first.identifier().isBlank()) {
            return first.identifier().trim();
        }
        return null;
    }

    private static String joinLabels(List<DefectInnoDto.LabelRef> labels) {
        if (labels == null || labels.isEmpty()) return null;
        String joined = labels.stream()
                .map(DefectInnoDto.LabelRef::name)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .distinct()
                .collect(Collectors.joining(", "));
        return joined.isEmpty() ? null : joined;
    }

    private LocalDateTime computeDeadline(LocalDateTime createDate,
                                          DefectInnoDto.DictRef priority) {
        if (createDate == null || priority == null || priority.name() == null) {
            return null;
        }

        String p = priority.name().trim().toLowerCase();

        int daysToAdd;
        if (p.startsWith("низк")) {          // "Низкий"
            daysToAdd = 21;
        } else if (p.startsWith("сред")) {   // "Средний"
            daysToAdd = 10;
        } else if (p.startsWith("высо")) {   // "Высокий"
            daysToAdd = 5;
        } else if (p.startsWith("крит")) {   // "Критический"
            daysToAdd = 3;
        } else {
            // если вдруг другой приоритет — можно вернуть null
            return null;
        }

        return addWorkingDays(createDate, daysToAdd);
    }

    private LocalDateTime addWorkingDays(LocalDateTime start, int workingDays) {
        if (start == null || workingDays <= 0) return start;

        LocalDateTime current = start;
        int left = workingDays;

        while (left > 0) {
            current = current.plusDays(1);
            DayOfWeek dow = current.getDayOfWeek();
            if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
                // выходной — не считаем
                continue;
            }
            left--;
        }
        return current;
    }
}
