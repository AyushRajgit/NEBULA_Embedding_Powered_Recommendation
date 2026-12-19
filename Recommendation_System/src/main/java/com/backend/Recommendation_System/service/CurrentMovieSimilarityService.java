package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.CosineMovieData;
import com.backend.Recommendation_System.embedding_modal.Embedding_Modal;
import com.backend.Recommendation_System.entity.EmbeddedMovieData;
import com.backend.Recommendation_System.entity.Movie;
import com.backend.Recommendation_System.repository.EmbeddingVectorDBRepository;
import com.backend.Recommendation_System.repository.TMDBMovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CurrentMovieSimilarityService extends CommonSimilarityService{

    private final Embedding_Modal embedding_modal;
    private final TMDBMovieRepository tmdbMovieRepository;
    private final EmbeddingVectorDBRepository vectorDBRepository;

    @Autowired
    public CurrentMovieSimilarityService(Embedding_Modal embedding_modal, TMDBMovieRepository tmdbMovieRepository, EmbeddingVectorDBRepository vectorDBRepository) {
        this.embedding_modal = embedding_modal;
        this.tmdbMovieRepository = tmdbMovieRepository;
        this.vectorDBRepository = vectorDBRepository;
    }

    public List<CosineMovieData> getSimilarMovies(CosineMovieData currentMovieData) {
        Movie currentMovie = tmdbMovieRepository.findMovieByMovieId(currentMovieData.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        float[] currentMovieVector = embedding_modal.getEmbeddingVector(currentMovie.getMovie_name(), currentMovie.getMovie_description(), currentMovie.getPopularity());

        List<EmbeddedMovieData> movieVector = vectorDBRepository.getNearestNeighbourVector(currentMovieVector);

        List<CosineMovieData> movieDataList = new ArrayList<>();
        for (EmbeddedMovieData movieData : movieVector) {
            Double cosineSimilarity = this.getCosinSimilarity(movieData.getVector(), currentMovieVector);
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
    }

}
