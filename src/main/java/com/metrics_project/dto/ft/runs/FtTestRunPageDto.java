package com.metrics_project.dto.ft.runs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.metrics_project.dto.ft.runs.FtTestRunDto;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FtTestRunPageDto(
        @JsonProperty("content") List<FtTestRunDto> content,
        @JsonProperty("totalPages") Integer totalPages,
        @JsonProperty("totalItems") Integer totalItems,
        @JsonProperty("itemsPerPage") Integer itemsPerPage,
        @JsonProperty("page") Integer page
) {}
