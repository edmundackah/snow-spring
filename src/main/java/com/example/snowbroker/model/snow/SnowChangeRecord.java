package com.example.snowbroker.model.snow;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SnowChangeRecord {
    private String number;
    @JsonProperty("start_date")
    private String startDate;
    @JsonProperty("end_date")
    private String endDate;
    @JsonProperty("assignment_group")
    private SnowRefValue assignmentGroup;
    private String state;
    private String description;
    @JsonProperty("short_description")
    private String shortDescription;
}


