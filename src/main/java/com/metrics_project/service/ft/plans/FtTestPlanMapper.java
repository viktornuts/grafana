package com.metrics_project.service.ft.plans;

import com.metrics_project.domain.ft.plans.FtTestPlanEntity;
import com.metrics_project.dto.ft.plans.FtTestPlanDto;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;

@Component
public class FtTestPlanMapper {

    public FtTestPlanEntity toEntity(FtTestPlanDto d, FtTestPlanEntity e) {
        if (e == null) e = new FtTestPlanEntity();

        e.setTestPlanCode(d.testPlanCode());
        e.setTestPlanName(d.name());
        e.setTestedProduct(nullToEmpty(d.testedProduct()));
        e.setTestedVersion(nullToEmpty(d.testedVersion()));
        e.setPriority(null); // пока пусто

        e.setTestingEnvironmentCode(d.environment());
        e.setStatus(d.status());

        // даты
        var createdAt  = d.entityInfo() != null ? d.entityInfo().createdAt()  : null;
        var modifiedAt = d.entityInfo() != null ? d.entityInfo().modifiedAt() : null;
        e.setStartDate(toLdt(createdAt));              // NOT NULL — ниже подстрахуемся в сервисе
        e.setFinishDate(toLdt(modifiedAt));

        // counters
        Map<String,Integer> c = d.statusCounters();
        e.setSuccess(toText(c, "SUCCESS"));
        e.setSkipped(toText(c, "SKIPPED"));
        e.setFailed(toText(c, "FAILED"));
        e.setBlocked(toText(c, "BLOCKED"));
        e.setNoResult(toText(c, "NO_RESULT"));

        e.setTestCaseCount(d.testCaseCount());


        return e;
    }

    private static LocalDateTime toLdt(OffsetDateTime odt) {
        return odt == null ? null : odt.toLocalDateTime();
    }

    private static String toText(Map<String,Integer> m, String key) {
        if (m == null) return null;
        Integer v = m.get(key);
        return v == null ? null : String.valueOf(v);
    }

    private static String nullToEmpty(String s) { return s == null ? "" : s; }
}
