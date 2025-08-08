package com.example.snowbroker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI snowBrokerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Service Now Broker Service")
                        .version("0.1.0")
                        .description("This is a simple broker service to validate a change record for a given assignment group"));
    }
}


