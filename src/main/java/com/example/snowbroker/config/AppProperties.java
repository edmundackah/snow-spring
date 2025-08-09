package com.example.snowbroker.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "snow")
public class AppProperties {
    private String url;
    private String clientId;
    private String clientSecret;
    private String username;
    private String password;
    /** Request timeout in milliseconds for HTTP client. */
    private Integer timeoutMs;
    /** Optional single URL for proxy, e.g. http://user:pass@proxy.example.com:8080. If empty, no proxy. */
    private String proxyUrl;
}


