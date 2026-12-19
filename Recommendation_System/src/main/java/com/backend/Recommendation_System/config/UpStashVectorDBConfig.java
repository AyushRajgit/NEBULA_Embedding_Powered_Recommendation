package com.backend.Recommendation_System.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;

@Configuration
public class UpStashVectorDBConfig {

    @Bean
    public RestClient upstashVectorRestClient(
            RestClient.Builder builder,
            @Value("${upstash.vector.url}") String url,
            @Value("${upstash.vector.token}") String token) {

        return builder
                .baseUrl(url)
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .defaultHeader(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .build();
    }
}
