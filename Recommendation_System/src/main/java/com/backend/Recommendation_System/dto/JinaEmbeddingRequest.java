package com.backend.Recommendation_System.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JinaEmbeddingRequest {

    private String model;
    private String task;
    private Integer dimensions;
    private Boolean normalized;
    private List<String> input;
}
