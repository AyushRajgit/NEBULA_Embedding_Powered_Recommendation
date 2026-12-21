package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.MovieInfo;
import com.backend.Recommendation_System.dto.TMDBMovieResponseDTO;
import com.backend.Recommendation_System.entity.Movie;
import com.backend.Recommendation_System.repository.TMDBMovieRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TMDBMovieService {

    private final RestClient restClient;
    private final TMDBMovieRepository tmdbMovieRepository;

    public TMDBMovieService(
            @Value("${tmdb.base-url}") String baseUrl,
            @Value("${tmdb.access-token}") String accessToken,
            TMDBMovieRepository tmdbMovieRepository) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
        this.tmdbMovieRepository = tmdbMovieRepository;
    }

    @Transactional
    public List<MovieInfo> fetchMovieFromTMDB(int page) {
        if (page < 1) throw new IllegalArgumentException("TMDB page must be at least 1.");
        List<MovieInfo> movieInfo = fetchPopularMovies(page);

        saveMovieToDB(movieInfo);
        return movieInfo;
    }

    public List<MovieInfo> fetchPopularMovies(int page) {
        TMDBMovieResponseDTO response = restClient.get()
                .uri("/movie/popular?page={page}", page)
                .retrieve()
                .body(TMDBMovieResponseDTO.class);

        return (response != null && response.getResults() != null)
                ? response.getResults()
                : Collections.emptyList();
    }

    @Transactional
    public void saveMovieToDB(List<MovieInfo> movieInfo) {
        List<Movie> movieList = new ArrayList<>();

        for (MovieInfo movies : movieInfo) {
            if (movies.getId() == null) continue;
            Movie movie = tmdbMovieRepository.findMovieByMovieId(movies.getId()).orElseGet(Movie::new);
            movie.setMovie_id(movies.getId());
            movie.setMovie_name(movies.getTitle());
            movie.setMovie_description(movies.getOverview());
            movie.setRelease_date(parseReleaseDate(movies.getRelease_date()));
            movie.setPopularity(movies.getPopularity());
            movie.setVoteAverage(movies.getVote_average());
            movie.setPoster_path(movies.getPoster_path());
            movieList.add(movie);
        }

        if (!movieList.isEmpty()) tmdbMovieRepository.saveAll(movieList);
    }

    private LocalDate parseReleaseDate(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }
}
