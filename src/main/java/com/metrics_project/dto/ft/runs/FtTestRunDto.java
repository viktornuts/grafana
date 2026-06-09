package com.metrics_project.dto.ft.runs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FtTestRunDto(
        @JsonProperty("testRunCode") String testRunCode,
        @JsonProperty("name") String name,
        @JsonProperty("status") String status,
        @JsonProperty("testingEnvironment") String testingEnvironment,
        @JsonProperty("testCaseCount") Integer testCaseCount,
        @JsonProperty("statusCounters") StatusCounters statusCounters,
        @JsonProperty("parentTestPlan") ParentTestPlan parentTestPlan
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StatusCounters(
            @JsonProperty("FAILED") Integer failed,
            @JsonProperty("NO_RESULT") Integer noResult,
            @JsonProperty("SUCCESS") Integer success
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ParentTestPlan(
            @JsonProperty("code") String code,
            @JsonProperty("name") String name
    ) {}
}
