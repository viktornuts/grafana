package com.metrics_project.dto.inno;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DefectInnoDto(
        String number,
        String name,
        String state,
        String rank,

        @JsonProperty("createDate") OffsetDateTime createDate,
        @JsonProperty("updateDate") OffsetDateTime updateDate,

        AreaRef area,
        DictRef priority,
        StatusRef status,

        @JsonProperty("createdBy") PersonRef createdBy,
        @JsonProperty("updatedBy") PersonRef updatedBy,
        @JsonProperty("assignee")  PersonRef assignee,
        @JsonProperty("owner")     PersonRef owner,
        @JsonProperty("solving4LPlanTime") OffsetDateTime solving4LPlanTime,

        @JsonProperty("detectionEnvironment") DictRef detectionEnvironment,

        // массив систем
        @JsonProperty("systems") List<DictRef> systems,

        // необязательные поля
        @JsonProperty("label") List<LabelRef> label,
        @JsonProperty("defectType") DictRef defectType
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AreaRef(
            String identifier,
            String name,
            String viewText
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DictRef(
            String identifier,
            String name,
            String viewText
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StatusRef(
            String identifier,
            String name,
            @JsonProperty("categoryCode") String categoryCode,
            @JsonProperty("categoryName") String categoryName
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PersonRef(
            String identifier,
            String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LabelRef(
            Long id,
            String name,
            String color
    ) {}
}
