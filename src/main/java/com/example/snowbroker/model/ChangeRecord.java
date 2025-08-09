package com.example.snowbroker.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChangeRecord {
    @NotBlank
    private String number;
    @NotBlank
    @JsonProperty("start_date")
    private String startDate;
    @NotBlank
    @JsonProperty("end_date")
    private String endDate;
    @JsonProperty("assignment_group")
    private RefValue assignmentGroup;
    @NotBlank
    private String state;
    private String description;
    @JsonProperty("short_description")
    private String shortDescription;
}


