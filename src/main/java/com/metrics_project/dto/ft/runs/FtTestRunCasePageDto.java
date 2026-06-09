package com.metrics_project.dto.ft.runs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FtTestRunCasePageDto(
        @JsonProperty("content") List<FtTestRunCaseDto> content,
        @JsonProperty("totalPages") Integer totalPages,
        @JsonProperty("itemsPerPage") Integer itemsPerPage,
        @JsonProperty("page") Integer page
) {}
