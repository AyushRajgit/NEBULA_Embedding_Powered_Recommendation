package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.CosineMovieData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public abstract class CommonSimilarityService {

    @Value("${top.K.Movie.Recommendation}")
    public int K_RECOMMENDATION;

    public Double getCosinSimilarity(float[] vector1, float[] vector2) {
        /*
             cosine similarity = A . B
                                --------
                                |A| |B|
         */

        Double magnitude1 = 0.0, magnitude2 = 0.0;
        Double dotProduct = 0.0;

        for (int i = 0; i < vector1.length; i++) {
            dotProduct += vector1[i] * vector2[i];
            magnitude1 += vector1[i] * vector1[i];
            magnitude2 += vector2[i] * vector2[i];
        }

        magnitude1 = Math.sqrt(magnitude1);
        magnitude2 = Math.sqrt(magnitude2);

        if (magnitude1 == 0 || magnitude2 == 0) {
            return 0.0;
        }

        return (dotProduct / (magnitude1 * magnitude2));
    }

    public List<CosineMovieData> getTopKMovies(List<CosineMovieData> movieDataList) {
        List<CosineMovieData> topKMovies = new ArrayList<>();
        for (int i = 0; i < K_RECOMMENDATION; i++) {
            topKMovies.add(movieDataList.get(i));
        }

        return topKMovies;
    }
}
