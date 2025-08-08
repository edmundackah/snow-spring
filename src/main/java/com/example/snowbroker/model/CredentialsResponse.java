package com.example.snowbroker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CredentialsResponse {
    private boolean valid;
    private Credentials credentials;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Credentials {
        private String id;
        private String key;
    }
}


