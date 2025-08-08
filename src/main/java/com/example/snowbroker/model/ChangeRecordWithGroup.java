package com.example.snowbroker.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ChangeRecordWithGroup extends ChangeRecord {
    @NotBlank
    private String group;
}


