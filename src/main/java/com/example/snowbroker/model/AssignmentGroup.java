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
public class AssignmentGroup {
    @NotBlank
    @JsonProperty("sys_id")
    private String sysId;
    @NotBlank
    private String name;
}


