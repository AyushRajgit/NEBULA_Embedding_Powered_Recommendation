package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.EmbeddingSuccessDTO;
import com.backend.Recommendation_System.embedding_modal.Embedding_Modal;
import com.backend.Recommendation_System.entity.EmbeddedMovieData;
import com.backend.Recommendation_System.enums.Status;
import com.backend.Recommendation_System.repository.EmbeddingVectorDBRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieDatabase_To_VectorDB_Embedding {

    private final EmbeddingVectorDBRepository vectorDBRepository;
    private final Embedding_Modal embedding_modal;

    public MovieDatabase_To_VectorDB_Embedding(EmbeddingVectorDBRepository vectorDBRepository, Embedding_Modal embedding_modal) {
        this.vectorDBRepository = vectorDBRepository;
        this.embedding_modal = embedding_modal;
    }

    public EmbeddingSuccessDTO fetchRawDataFromMovieDB_And_performEmbedding() {
        List<EmbeddedMovieData> vectors = embedding_modal.constructMoviesEmbeddingVectors();

        try {
            vectorDBRepository.saveAll();
        } catch (Exception e) {
            System.out.println("Unable to save vectors to DB");
            return new EmbeddingSuccessDTO(Status.FAILURE, e.getMessage());
        }

        System.out.println("Movie embedding completed!!");
        return new EmbeddingSuccessDTO(Status.SUCCESS, "Movie embedding and saving it to vectorDB done!!");
    }

}
