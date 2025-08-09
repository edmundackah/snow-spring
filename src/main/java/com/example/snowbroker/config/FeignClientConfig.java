package com.example.snowbroker.config;

import feign.Client;
import feign.okhttp.OkHttpClient;
import okhttp3.Authenticator;
import okhttp3.Credentials;
import okhttp3.Route;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Configuration
public class FeignClientConfig {

    @Bean
    public okhttp3.OkHttpClient snowOkHttpClient(AppProperties appProperties) {
        long timeoutMs = appProperties.getTimeoutMs() == null ? 10000L : appProperties.getTimeoutMs();

        okhttp3.OkHttpClient.Builder builder = new okhttp3.OkHttpClient.Builder()
                .connectTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .writeTimeout(timeoutMs, TimeUnit.MILLISECONDS);

        if (appProperties.getProxyUrl() != null && !appProperties.getProxyUrl().isBlank()) {
            URI uri = URI.create(appProperties.getProxyUrl());
            String proxyHost = uri.getHost();
            int proxyPort = (uri.getPort() == -1)
                    ? ("https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80)
                    : uri.getPort();
            String proxyUser = null;
            String proxyPass = null;
            if (uri.getUserInfo() != null && !uri.getUserInfo().isBlank()) {
                String[] up = uri.getUserInfo().split(":", 2);
                proxyUser = up.length > 0 ? up[0] : null;
                proxyPass = up.length > 1 ? up[1] : null;
            }

            Objects.requireNonNull(proxyHost, "snow.proxy.url is invalid: missing host");

            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyHost, proxyPort));
            builder.proxy(proxy);

            if (proxyUser != null && !proxyUser.isBlank()) {
                Authenticator proxyAuthenticator = getProxyAuthenticator(proxyUser, proxyPass);
                builder.proxyAuthenticator(proxyAuthenticator);
            }
        }

        return builder.build();
    }

    @NotNull
    private static Authenticator getProxyAuthenticator(String proxyUser, String proxyPass) {
        String finalProxyUser = proxyUser;
        String finalProxyPass = proxyPass == null ? "" : proxyPass;
        Authenticator proxyAuthenticator = (Route route, okhttp3.Response response) -> {
            if (response.request().header("Proxy-Authorization") != null) {
                return null;
            }
            String credential = Credentials.basic(finalProxyUser, finalProxyPass);
            return response.request().newBuilder().header("Proxy-Authorization", credential).build();
        };
        return proxyAuthenticator;
    }

    @Bean
    public Client feignClient(okhttp3.OkHttpClient okHttpClient) {
        return new OkHttpClient(okHttpClient);
    }
}


