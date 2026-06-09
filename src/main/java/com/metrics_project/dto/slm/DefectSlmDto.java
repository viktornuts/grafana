package com.metrics_project.dto.slm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DefectSlmDto(
        // базовые
        String number,
        String name,
        String state,
        String rank,
        String description,

        // пространство/область (для "space")
        @JsonProperty("area") AreaRef area,

        // даты
        @JsonProperty("createDate")  String createDate,
        @JsonProperty("updateDate")  String updateDate,
        @JsonProperty("dueDate")     String dueDate,
        @JsonProperty("plannedDelivery_sfera") String plannedDelivery,
        @JsonProperty("fixDeadlineSLA")        String deadline,

        // числовые оценки
        @JsonProperty("estimation") Integer estimation,
        @JsonProperty("spent")      Integer spent,

        // окружение/резолюция/автотест
        @JsonProperty("resolution") DictRef resolution,
        @JsonProperty("detectionEnvironment_sfera") DictRef detectionEnvironment,
        @JsonProperty("detectedByTest") Boolean autotest,

        // персоны
        @JsonProperty("createdBy") PersonRef createdBy,
        @JsonProperty("updatedBy") PersonRef updatedBy,
        @JsonProperty("assignee")  PersonRef assignee,
        @JsonProperty("owner")     PersonRef owner,
        @JsonProperty("defectCreator_sfera") PersonRef declarant,

        // справочники
        @JsonProperty("priority") DictRef priority,
        @JsonProperty("status")   StatusRef status,
        @JsonProperty("type")     DictRef type,
        @JsonProperty("typeOfDefect") DictRef defectType,

        // прочее
        @JsonProperty("reasonMissingDefect") DictRef omissionReason,
        @JsonProperty("customersGKI") List<DictRef> customersGKI,
        @JsonProperty("systems")    DictRef systems,
        @JsonProperty("label") List<LabelRef> label,

        String directLink,
        String techField

) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AreaRef(
            @JsonProperty("viewText") String viewText,
            String identifier,
            String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PersonRef(
            String identifier,
            String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DictRef(
            String identifier,
            String name,
            String code
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StatusRef(
            String identifier,
            String name,
            StatusType statusType
    ) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record StatusType(
                String name,
                String rank,
                String number,
                String statusTypeColor,
                String statusTypeCategory
        ) {}
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LabelRef(
            Long id,
            String name,
            String color
    ) {}

}