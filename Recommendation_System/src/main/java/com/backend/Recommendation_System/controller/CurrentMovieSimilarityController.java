package com.backend.Recommendation_System.controller;

import com.backend.Recommendation_System.dto.CosineMovieData;
import com.backend.Recommendation_System.service.CurrentMovieSimilarityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5174/")
@RestController
@RequestMapping("/api/currentMovie")
public class CurrentMovieSimilarityController {

    private final CurrentMovieSimilarityService currentMovieSimilarityService;

    @Autowired
    public CurrentMovieSimilarityController(CurrentMovieSimilarityService currentMovieSimilarityService) {
        this.currentMovieSimilarityService = currentMovieSimilarityService;
    }

    @PostMapping("/similarity")
    public ResponseEntity<List<CosineMovieData>> getSimilarMovies(@RequestBody CosineMovieData currentMovieData) throws IOException {
        List<CosineMovieData> similarMovie = currentMovieSimilarityService.getSimilarMovies(currentMovieData);
        return ResponseEntity.status(HttpStatus.OK).body(similarMovie);
    }


}
