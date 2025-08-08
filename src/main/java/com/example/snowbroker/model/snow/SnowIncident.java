package com.example.snowbroker.model.snow;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SnowIncident {
    private String number;
    @JsonProperty("assignment_group")
    private SnowRefValue assignmentGroup;
    private String state;
    private String description;
    @JsonProperty("short_description")
    private String shortDescription;
}


