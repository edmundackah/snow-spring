package com.example.snowbroker.model.snow;

import lombok.Data;

import java.util.List;

@Data
public class SnowResult<T> {
    private List<T> result;
}


