package com.backend.Recommendation_System.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class EmbeddedMovieData {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private Long movieId;
    private String movieName;
    private String description;
    private String imageUrl;
    private float[] vector;

    public EmbeddedMovieData(Long movieId, String movieName, String description, String imageUrl, float[] vector) {
        this.movieId = movieId;
        this.movieName = movieName;
        this.description = description;
        this.imageUrl = imageUrl;
        this.vector = vector;
    }
}
