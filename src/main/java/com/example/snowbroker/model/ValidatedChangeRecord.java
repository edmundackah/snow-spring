package com.example.snowbroker.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ValidatedChangeRecord extends ChangeRecord {
    private boolean valid;
    @JsonProperty("invalid_reason")
    private String invalidReason;
}


