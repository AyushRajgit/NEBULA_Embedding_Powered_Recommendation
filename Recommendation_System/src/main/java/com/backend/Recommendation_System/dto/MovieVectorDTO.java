package com.backend.Recommendation_System.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovieVectorDTO {
    private Long id;
    private float[] vector;
    private Map<String, Object> metadata;
}
