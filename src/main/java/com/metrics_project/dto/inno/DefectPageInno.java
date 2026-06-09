package com.metrics_project.dto.inno;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DefectPageInno(
        @JsonProperty("content")      List<DefectInnoDto> content,
        @JsonProperty("number")       Integer page,          // номер страницы (0-based)
        @JsonProperty("totalElements") Long totalElements,
        @JsonProperty("totalPages")   Integer totalPages,
        @JsonProperty("size")         Integer size          // размер страницы
) {}
