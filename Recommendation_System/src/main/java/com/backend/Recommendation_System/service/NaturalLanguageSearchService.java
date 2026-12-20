package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.CosineMovieData;
import com.backend.Recommendation_System.dto.NaturalLanguageRequest;
import com.backend.Recommendation_System.embedding_modal.Embedding_Modal;
import com.backend.Recommendation_System.entity.EmbeddedMovieData;
import com.backend.Recommendation_System.entity.EmbeddedMovieResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class NaturalLanguageSearchService extends CommonSimilarityService{

    private final Embedding_Modal embedding_modal;
    private final UpstashVectorService vectorDB;
    private final ObjectMapper objectMapper;

    @Autowired
    public NaturalLanguageSearchService(Embedding_Modal embedding_modal, UpstashVectorService vectorDB, ObjectMapper objectMapper) {
        this.embedding_modal = embedding_modal;
        this.vectorDB = vectorDB;
        this.objectMapper = objectMapper;
    }

    public List<CosineMovieData> getSimilarMovies(NaturalLanguageRequest naturalLanguageRequest) throws IOException {
        float[] userVector = embedding_modal.getEmbeddingVector(naturalLanguageRequest.getNaturalLanguage());
        JsonNode json = objectMapper.readValue(vectorDB.searchSimilar(userVector, this.K_RECOMMENDATION), JsonNode.class);
        EmbeddedMovieResult result = objectMapper.readValue(json.traverse(), EmbeddedMovieResult.class);

/*  Use when we implement it manually :
        List<CosineMovieData> movieDataList = new ArrayList<>();
        for (EmbeddedMovieData movieData : movieVector) {
            Double cosineSimilarity = this.getCosinSimilarity(movieData.getVector(), userVector);
            movieDataList.add(new CosineMovieData(
                    movieData.getMovieId(),
                    movieData.getMovieName(),
                    movieData.getDescription(),
                    cosineSimilarity,
                    movieData.getImageUrl()
            ));
        }

        movieDataList.sort((vector1, vector2) -> Double.compare(vector2.getCosineSimilarity(), vector1.getCosineSimilarity()));

        return this.getTopKMovies(movieDataList);
 */

        // Now, we use vectorDB it gives us TopK similar movies w.r.t userVector
        List<CosineMovieData> movieDataList = new ArrayList<>();
        for (EmbeddedMovieData embeddedMovieData : result.getResult()) {
            movieDataList.add(new CosineMovieData(
                    embeddedMovieData.getId(),
                    (String) embeddedMovieData.getMetadata().get("movieName"),
                    (String) embeddedMovieData.getMetadata().get("description"),
                    embeddedMovieData.getScore(),
                    (String) embeddedMovieData.getMetadata().get("imageUrl")
            ));
        }

        return movieDataList;
    }
}
