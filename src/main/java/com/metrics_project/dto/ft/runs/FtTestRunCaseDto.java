package com.metrics_project.dto.ft.runs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FtTestRunCaseDto(
        @JsonProperty("id") Long id,
        @JsonProperty("name") String name,
        @JsonProperty("testCaseId") String testCaseId,
        @JsonProperty("lastStatuses") List<String> lastStatuses,
        @JsonProperty("section") Section section
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Section(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name
    ) {}
}
