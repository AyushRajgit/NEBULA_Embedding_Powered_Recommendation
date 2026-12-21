package com.backend.Recommendation_System.controller;

import com.backend.Recommendation_System.dto.MovieInfo;
import com.backend.Recommendation_System.dto.TMDBMovieResponseDTO;
import com.backend.Recommendation_System.service.TMDBMovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/database")
public class TMDBMovieController {

    private TMDBMovieService tmdbMovieService;

    public TMDBMovieController(TMDBMovieService tmdbMovieService) {
        this.tmdbMovieService = tmdbMovieService;
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/addMovie/{page}")
    public ResponseEntity<List<MovieInfo>> addMovie(@PathVariable int page) {
        List<MovieInfo> moviesInfo = tmdbMovieService.fetchMovieFromTMDB(page);

        return ResponseEntity.status(HttpStatus.OK).body(moviesInfo);
    }
}
