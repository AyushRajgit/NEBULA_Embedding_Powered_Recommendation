package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.EmbeddingSuccessDTO;
import com.backend.Recommendation_System.dto.MovieVectorDTO;
import com.backend.Recommendation_System.embedding_modal.Embedding_Modal;
import com.backend.Recommendation_System.enums.Status;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieDatabase_To_VectorDB_Embedding {

    private final UpstashVectorService vectorDB;
    private final Embedding_Modal embedding_modal;

    public MovieDatabase_To_VectorDB_Embedding(UpstashVectorService vectorDB, Embedding_Modal embedding_modal) {
        this.vectorDB = vectorDB;
        this.embedding_modal = embedding_modal;
    }

    public EmbeddingSuccessDTO fetchRawDataFromMovieDB_And_performEmbedding() throws InterruptedException {
        List<MovieVectorDTO> vectors = embedding_modal.constructMoviesEmbeddingVectors();

        try {
            for (MovieVectorDTO movieVectorDTO : vectors) {
                vectorDB.upsertVector(movieVectorDTO.getId(), movieVectorDTO.getVector(), movieVectorDTO.getMetadata());
            }
        } catch (Exception e) {
            System.out.println("Unable to save vectors to DB");
            return new EmbeddingSuccessDTO(Status.FAILURE, e.getMessage());
        }

        System.out.println("Movie embedding completed!!");
        return new EmbeddingSuccessDTO(Status.SUCCESS, "Movie embedding and saving it to vectorDB done!!");
    }

}
