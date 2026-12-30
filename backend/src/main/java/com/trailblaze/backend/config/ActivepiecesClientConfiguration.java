package com.trailblaze.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class ActivepiecesClientConfiguration {

    @Bean
    public RestClient activepiecesResumeParserRestClient(
            ActivepiecesResumeParserProperties properties) {
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(
                Duration.ofSeconds(properties.connectTimeoutSeconds()));
        requestFactory.setReadTimeout(
                Duration.ofSeconds(properties.readTimeoutSeconds()));

        return RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }
}
