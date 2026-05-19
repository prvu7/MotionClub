package com.motionclub.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
@RequiredArgsConstructor
public class StravaClientConfig {

    private final StravaProperties properties;

    @Bean
    public RestClient stravaOAuthRestClient() {
        return RestClient.builder()
                .requestFactory(buildRequestFactory())
                .build();
    }

    @Bean
    public RestClient stravaApiRestClient() {
        return RestClient.builder()
                .baseUrl(properties.getApiBaseUrl())
                .defaultHeader("Accept", "application/json")
                .requestFactory(buildRequestFactory())
                .build();
    }

    private JdkClientHttpRequestFactory buildRequestFactory() {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(15));
        return factory;
    }
}
