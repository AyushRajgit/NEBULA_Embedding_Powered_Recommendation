package com.backend.Recommendation_System.controller;

import com.backend.Recommendation_System.dto.CosineMovieData;
import com.backend.Recommendation_System.dto.NaturalLanguageRequest;
import com.backend.Recommendation_System.service.NaturalLanguageSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5174/")
@RestController
@RequestMapping("/api/naturalLanguage")
public class NaturalLanguageSearchController {

    private final NaturalLanguageSearchService naturalLanguageSearchService;

    @Autowired
    public NaturalLanguageSearchController(NaturalLanguageSearchService naturalLanguageSearchService) {
        this.naturalLanguageSearchService = naturalLanguageSearchService;
    }

    @PostMapping("/similarMovie")
    public ResponseEntity<List<CosineMovieData>> getSimilarMovie(@RequestBody NaturalLanguageRequest naturalLanguageRequest) throws IOException {
        List<CosineMovieData> similarMovies = naturalLanguageSearchService.getSimilarMovies(naturalLanguageRequest);
        return ResponseEntity.status(HttpStatus.OK).body(similarMovies);
    }
}
