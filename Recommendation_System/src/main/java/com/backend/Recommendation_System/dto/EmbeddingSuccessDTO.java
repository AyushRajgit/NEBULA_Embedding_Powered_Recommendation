package com.backend.Recommendation_System.dto;

import com.backend.Recommendation_System.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmbeddingSuccessDTO {
    private Status status;
    private String message;
}
