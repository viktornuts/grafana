package com.metrics_project.dto.ft.plans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FtTestPlanDto(
        @JsonProperty("testPlanCode") String testPlanCode,
        @JsonProperty("name") String name,
        @JsonProperty("testedProduct") String testedProduct,
        @JsonProperty("testedVersion") String testedVersion,
        @JsonProperty("status") String status,
        @JsonProperty("testingEnvironmentCode") String environment,
        @JsonProperty("testCaseCount") Integer testCaseCount,
        @JsonProperty("statusCounters") Map<String,Integer> statusCounters,
        @JsonProperty("entityInfo") EntityInfo entityInfo
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntityInfo(
            @JsonProperty("createdAt") OffsetDateTime createdAt,
            @JsonProperty("modifiedAt") OffsetDateTime modifiedAt,
            @JsonProperty("createdBy") Person createdBy,
            @JsonProperty("modifiedBy") Person modifiedBy
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Person(
            @JsonProperty("id") String id,
            @JsonProperty("fio") String fio
    ) {}
}
