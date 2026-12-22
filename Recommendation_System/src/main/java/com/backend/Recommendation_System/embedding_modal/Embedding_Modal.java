package com.backend.Recommendation_System.embedding_modal;

import com.backend.Recommendation_System.dto.JinaEmbeddingRequest;
import com.backend.Recommendation_System.dto.JinaEmbeddingResponse;
import com.backend.Recommendation_System.dto.MovieVectorDTO;
import com.backend.Recommendation_System.entity.Movie;
import com.backend.Recommendation_System.repository.FetchMovieRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@Getter
@Setter
public class Embedding_Modal {

    @Value("${jina.api.model}")
    private String model;

    @Value("${jina.api.dimensions}")
    private Integer dimensions;

    private final RestClient jinaRestClient;
    private final FetchMovieRepository movieRepo;

    @Autowired
    public Embedding_Modal(@Qualifier("jinaRestClient") RestClient jinaRestClient, FetchMovieRepository movieRepo) {
        this.jinaRestClient = jinaRestClient;
        this.movieRepo = movieRepo;
    }

    public float[] generateEmbedding(
            Document listText,
            String task) {

        JinaEmbeddingRequest request =
                JinaEmbeddingRequest.builder()
                        .model(model)
                        .task(task)
                        .dimensions(dimensions)
                        .normalized(true)
                        .input(List.of(listText.getText()))
                        .build();

        JinaEmbeddingResponse response =
                jinaRestClient.post()
                        .uri("/v1/embeddings")
                        .body(request)
                        .retrieve()
                        .body(JinaEmbeddingResponse.class);

        if (response == null ||
                response.getData() == null ||
                response.getData().isEmpty() ||
                response.getData().get(0) == null ||
                response.getData().get(0).getEmbedding() == null) {
            throw new IllegalStateException(
                    "Jina returned no embeddings"
            );
        }

        return mapToFloat(response.getData()
                .get(0)
                .getEmbedding());
    }

    public float[] mapToFloat(List<Double> vector) {
        float[] result = new float[vector.size()];
        for (int i = 0; i < vector.size(); i++) {
            result[i] = vector.get(i).floatValue();
        }
        return result;
    }

    public float[] getEmbeddingVector(String title, String description, Double popularity) {
        float[] embeddingVector = generateEmbedding(
                new Document("Title : " + title +
                                   " Description : " + description +
                                   " Popularity : " + popularity),
                "retrieval.passage"
                );

        return embeddingVector;
    }

    public float[] getEmbeddingVector(String naturalLanguage) {
        float[] embeddingVector = generateEmbedding(new Document(naturalLanguage), "retrieval.query");

        return embeddingVector;
    }

    // For Admin use only.
    public List<MovieVectorDTO> constructMoviesEmbeddingVectors() {
        List<Movie> movies = movieRepo.findAllMovies();

        long startTime = System.currentTimeMillis();
        long requestAllowed = 0;

        List<MovieVectorDTO> movieVectors = new ArrayList<>();
        for (Movie movie : movies) {
            long duration = (System.currentTimeMillis() - startTime) / 1000;

            if (requestAllowed >= 80) {
                if (duration < 60) {
                    try {
                        Thread.sleep((60 - duration) * 1000);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException("Movie vector generation was interrupted.", interrupted);
                    }
                }

                startTime = System.currentTimeMillis();
                requestAllowed = 0;
            }

            String movieText = "Title : " + Objects.toString(movie.getMovie_name(), "")
                    + " Description : " + Objects.toString(movie.getMovie_description(), "")
                    + " Popularity : " + Objects.toString(movie.getPopularity(), "");
            float[] vector = generateEmbedding(new Document(movieText), "retrieval.passage");
            movieVectors.add(new MovieVectorDTO(
                    movie.getMovie_id(),
                    vector,
                    createMovieMetadata(movie)
            ));

            requestAllowed++;
        }

        System.out.println("Embedding Completed!!");

        return movieVectors;
    }

    private Map<String, Object> createMovieMetadata(Movie movie) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        if (movie.getMovie_name() != null) metadata.put("movieName", movie.getMovie_name());
        if (movie.getMovie_description() != null) metadata.put("description", movie.getMovie_description());
        if (movie.getPoster_path() != null) metadata.put("imageUrl", movie.getPoster_path());
        return metadata;
    }

}
