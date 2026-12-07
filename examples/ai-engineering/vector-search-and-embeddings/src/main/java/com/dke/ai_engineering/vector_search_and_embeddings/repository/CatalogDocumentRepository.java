package com.dke.ai_engineering.vector_search_and_embeddings.repository;

import com.dke.ai_engineering.vector_search_and_embeddings.domain.CatalogDocument;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.DocumentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CatalogDocumentRepository extends JpaRepository<CatalogDocument, Long> {

    Optional<CatalogDocument> findByExternalId(String externalId);

    List<CatalogDocument> findByStatus(DocumentStatus status);

    /** Candidate set for search: only searchable rows embedded by the same model as the query. */
    List<CatalogDocument> findByStatusAndEmbeddingModel(DocumentStatus status, String embeddingModel);

    List<CatalogDocument> findByStatusAndEmbeddingModelAndCategory(DocumentStatus status, String embeddingModel, String category);
}
