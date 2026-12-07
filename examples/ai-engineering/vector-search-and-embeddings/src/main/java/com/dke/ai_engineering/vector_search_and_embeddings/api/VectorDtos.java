package com.dke.ai_engineering.vector_search_and_embeddings.api;

import com.dke.ai_engineering.vector_search_and_embeddings.domain.CatalogDocument;
import com.dke.ai_engineering.vector_search_and_embeddings.service.VectorIndexService.Hit;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class VectorDtos {

    private VectorDtos() {}

    public record UpsertDocumentRequest(
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 2000) String body,
            @NotBlank @Size(max = 64) String category) {}

    public record DocumentResponse(String externalId, String title, String category, String status,
                                   String embeddingModel, Integer dimensions, Instant indexedAt, String outcome) {
        static DocumentResponse of(CatalogDocument d, String outcome) {
            return new DocumentResponse(d.getExternalId(), d.getTitle(), d.getCategory(), d.getStatus().name(),
                    d.getEmbeddingModel(), d.getEmbedding() == null ? null : d.getEmbedding().length,
                    d.getIndexedAt(), outcome);
        }
    }

    public record SearchRequest(
            @NotBlank @Size(max = 500) String query,
            @Min(1) @Max(50) Integer topK,
            @DecimalMin("0.0") @DecimalMax("1.0") Double minScore,
            String category) {}

    public record SearchHit(String externalId, String title, String category, double score) {
        static SearchHit of(Hit h) {
            return new SearchHit(h.document().getExternalId(), h.document().getTitle(),
                    h.document().getCategory(), Math.round(h.score() * 10_000) / 10_000.0);
        }
    }

    public record SearchResponse(String model, int candidates, List<SearchHit> hits) {}
}
