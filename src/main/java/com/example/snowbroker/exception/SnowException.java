package com.example.snowbroker.exception;

import lombok.Getter;

@Getter
public class SnowException extends RuntimeException {
    private final int status;
    private final String error;
    private final String description;

    public SnowException(int status, String error, String description) {
        super(description);
        this.status = status;
        this.error = error;
        this.description = description;
    }
}


