package com.example.snowbroker.client;

import com.example.snowbroker.config.FeignClientConfig;
import com.example.snowbroker.model.snow.TokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "snowAuthClient", url = "${snow.url}", configuration = FeignClientConfig.class)
public interface SnowAuthClient {

    @PostMapping(value = "${snow.endpoints.oauth-token:/oauth_token.do}", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    TokenResponse getToken(@RequestBody String formEncodedBody);
}


