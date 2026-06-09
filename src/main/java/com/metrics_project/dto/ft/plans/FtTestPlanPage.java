package com.metrics_project.dto.ft.plans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.metrics_project.dto.ft.plans.FtTestPlanDto;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FtTestPlanPage(
        @JsonProperty("content") List<FtTestPlanDto> content,
        @JsonProperty("totalPages") int totalPages,
        @JsonProperty("totalItems") int totalItems,
        @JsonProperty("itemsPerPage") int itemsPerPage,
        @JsonProperty("page") int page
) {}
