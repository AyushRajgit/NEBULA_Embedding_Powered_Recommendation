package com.backend.Recommendation_System.embedding_modal;

import com.backend.Recommendation_System.entity.EmbeddedMovieData;
import com.backend.Recommendation_System.entity.Movie;
import com.backend.Recommendation_System.repository.EmbeddingVectorDBRepository;
import com.backend.Recommendation_System.repository.FetchMovieRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Getter
@Setter
public class Embedding_Modal {

    private final EmbeddingModel embeddingModal;
    private final FetchMovieRepository movieRepo;
    private final EmbeddingVectorDBRepository vectorDBRepo;

    @Autowired
    public Embedding_Modal(EmbeddingModel embeddingModal, FetchMovieRepository movieRepo, EmbeddingVectorDBRepository vectorDBRepo) {
        this.embeddingModal = embeddingModal;
        this.movieRepo = movieRepo;
        this.vectorDBRepo = vectorDBRepo;
    }

    public float[] getEmbeddingVector(String title, String description, Double popularity) {
        float[] embeddingVector = embeddingModal
                .embed(new Document("Title : " + title +
                                   " Description : " + description +
                                   " Popularity : " + popularity)
                );

        return embeddingVector;
    }

    public float[] getEmbeddingVector(String naturalLanguage) {
        float[] embeddingVector = embeddingModal
                .embed(naturalLanguage);

        return embeddingVector;
    }

    // For Admin use only.
    public List<EmbeddedMovieData> constructMoviesEmbeddingVectors() {
        List<Movie> movies = movieRepo.findAllMovies();

        List<EmbeddedMovieData> movieVectors = new ArrayList<>();
        for (Movie movie : movies) {
            float[] vector = getEmbeddingVector(movie.getMovie_name(), movie.getMovie_description(), movie.getPopularity());
            movieVectors.add(new EmbeddedMovieData(
                    movie.getMovie_id(),
                    movie.getMovie_name(),
                    movie.getMovie_description(),
                    movie.getPoster_path(),
                    vector
            ));
        }

        return movieVectors;
    }

}
