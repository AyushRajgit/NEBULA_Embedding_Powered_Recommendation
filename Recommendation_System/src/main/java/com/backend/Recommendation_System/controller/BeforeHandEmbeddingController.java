package com.backend.Recommendation_System.controller;

import com.backend.Recommendation_System.dto.EmbeddingSuccessDTO;
import com.backend.Recommendation_System.entity.Movie;
import com.backend.Recommendation_System.service.MovieDatabase_To_VectorDB_Embedding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movies/embedding")
public class BeforeHandEmbeddingController {

    private MovieDatabase_To_VectorDB_Embedding movieDatabase_To_VectorDB_Embedding;

    @Autowired
    public BeforeHandEmbeddingController(MovieDatabase_To_VectorDB_Embedding movieDatabase_To_VectorDB_Embedding) {
        this.movieDatabase_To_VectorDB_Embedding = movieDatabase_To_VectorDB_Embedding;
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/createVector")
    public EmbeddingSuccessDTO fetchRawDataFromMovieDB_And_performEmbedding() {
        return movieDatabase_To_VectorDB_Embedding.fetchRawDataFromMovieDB_And_performEmbedding();
    }
}
