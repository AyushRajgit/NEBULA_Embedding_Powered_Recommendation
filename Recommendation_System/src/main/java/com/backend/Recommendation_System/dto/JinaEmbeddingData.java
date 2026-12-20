package com.backend.Recommendation_System.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JinaEmbeddingData {
    private String object;
    private int index;
    private List<Double> embedding;
}
