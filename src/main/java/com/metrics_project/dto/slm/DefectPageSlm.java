package com.metrics_project.dto.slm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DefectPageSlm(
        @JsonProperty("content")        List<DefectSlmDto> content,
        @JsonProperty("number")         Integer pageNumber,
        @JsonProperty("totalElements")  Long totalElements,
        @JsonProperty("totalPages")     Integer totalPages,
        @JsonProperty("size")           Integer size
) {}
