package com.example.snowbroker.model.snow;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SnowAssignmentGroup {
    @JsonProperty("sys_id")
    private String sysId;
    private String name;
}


