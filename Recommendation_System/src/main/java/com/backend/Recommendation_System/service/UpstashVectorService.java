package com.backend.Recommendation_System.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class UpstashVectorService {

    private final RestClient upStashVectorRestClient;

    @Autowired
    public UpstashVectorService(@Qualifier("upstashVectorRestClient") RestClient upStashVectorRestClient) {
        this.upStashVectorRestClient = upStashVectorRestClient;
    }

    public void upsertVector(Long id, float[] vector, Map<String,Object> metadata) {
        if (!validVector(vector)) {
            throw new IllegalArgumentException("Expected 768 dimensions, received " + vector.length);
        }

        Map<String, Object> request = Map.of(
                "id", id,
                "vector", vector,
                "metadata", metadata
        );

        upStashVectorRestClient
                .post()
                .uri("/upsert")
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode searchSimilar(float[] queryVector, int topK) {

        if (!validVector(queryVector)) {
            throw new IllegalArgumentException(
                    "Expected 768 dimensions, received: " + queryVector.length
            );
        }

        Map<String, Object> request = Map.of(
                "vector", queryVector,
                "topK", topK,
                "includeMetadata", true
        );

        return upStashVectorRestClient
                .post()
                .uri("/query")
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }

    public Boolean validVector(float[] vector) {
        return  vector != null && vector.length == 768;
    }
}
