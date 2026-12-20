package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.CosineMovieData;
import com.backend.Recommendation_System.embedding_modal.Embedding_Modal;
import com.backend.Recommendation_System.entity.EmbeddedMovieData;
import com.backend.Recommendation_System.entity.EmbeddedMovieResult;
import com.backend.Recommendation_System.entity.Movie;
import com.backend.Recommendation_System.repository.TMDBMovieRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class CurrentMovieSimilarityService extends CommonSimilarityService{

    private final Embedding_Modal embedding_modal;
    private final TMDBMovieRepository tmdbMovieRepository;
    private final UpstashVectorService vectorDB;
    private final ObjectMapper objectMapper;

    @Autowired
    public CurrentMovieSimilarityService(Embedding_Modal embedding_modal, TMDBMovieRepository tmdbMovieRepository, UpstashVectorService vectorDB, ObjectMapper objectMapper) {
        this.embedding_modal = embedding_modal;
        this.tmdbMovieRepository = tmdbMovieRepository;
        this.vectorDB = vectorDB;
        this.objectMapper = objectMapper;
    }

    public List<CosineMovieData> getSimilarMovies(CosineMovieData currentMovieData) throws IOException {
        Movie currentMovie = tmdbMovieRepository.findMovieByMovieId(currentMovieData.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        float[] currentMovieVector = embedding_modal.getEmbeddingVector(currentMovie.getMovie_name(), currentMovie.getMovie_description(), currentMovie.getPopularity());

        JsonNode json = objectMapper.readValue(vectorDB.searchSimilar(currentMovieVector, K_RECOMMENDATION), JsonNode.class);
        EmbeddedMovieResult movieVector = objectMapper.readValue(json.traverse(), EmbeddedMovieResult.class);

        List<CosineMovieData> movieDataList = new ArrayList<>();
        for (EmbeddedMovieData movieData : movieVector.getResult()) {
            movieDataList.add(new CosineMovieData(
                    movieData.getId(),
                    (String) movieData.getMetadata().get("movieName"),
                    (String) movieData.getMetadata().get("description"),
                    movieData.getScore(),
                    (String) movieData.getMetadata().get("imageUrl")
            ));
        }

        return movieDataList;
    }

}
