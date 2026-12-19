package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.CosineMovieData;
import com.backend.Recommendation_System.dto.NaturalLanguageRequest;
import com.backend.Recommendation_System.embedding_modal.Embedding_Modal;
import com.backend.Recommendation_System.entity.EmbeddedMovieData;
import com.backend.Recommendation_System.repository.EmbeddingVectorDBRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NaturalLanguageSearchService extends CommonSimilarityService{

    private final Embedding_Modal embedding_modal;
    private UpstashVectorService vectorDB;

    @Autowired
    public NaturalLanguageSearchService(Embedding_Modal embedding_modal, UpstashVectorService vectorDB) {
        this.embedding_modal = embedding_modal;
        this.vectorDB = vectorDB;
    }

    public List<CosineMovieData> getSimilarMovies(NaturalLanguageRequest naturalLanguageRequest) {
        float[] userVector = embedding_modal.getEmbeddingVector(naturalLanguageRequest.getNaturalLanguage());
        List<EmbeddedMovieData> movieVector = vectorDB.searchSimilar(userVector, this.K_RECOMMENDATION);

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

    }
}
