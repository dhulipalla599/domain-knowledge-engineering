package com.dke.ai_engineering.vector_search_and_embeddings.service;

import com.dke.ai_engineering.vector_search_and_embeddings.domain.CatalogDocument;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.DocumentStatus;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.VectorEvents.DocumentIndexed;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.VectorEvents.DocumentRetired;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.VectorEvents.SearchPerformed;
import com.dke.ai_engineering.vector_search_and_embeddings.integration.EmbeddingClient;
import com.dke.ai_engineering.vector_search_and_embeddings.repository.CatalogDocumentRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Indexing and k-nearest-neighbour search over catalog embeddings. */
@Service
public class VectorIndexService {

    public enum Outcome { CREATED, REEMBEDDED, UNCHANGED }

    public record UpsertResult(CatalogDocument document, Outcome outcome) {}

    public record Hit(CatalogDocument document, double score) {}

    public record SearchResult(String model, int candidates, List<Hit> hits) {}

    private final CatalogDocumentRepository repository;
    private final EmbeddingClient embeddingClient;
    private final ApplicationEventPublisher events;

    public VectorIndexService(CatalogDocumentRepository repository, EmbeddingClient embeddingClient,
                              ApplicationEventPublisher events) {
        this.repository = repository;
        this.embeddingClient = embeddingClient;
        this.events = events;
    }

    /** Idempotent by content hash and model: re-sending an unchanged listing never calls the model again. */
    @Transactional
    public UpsertResult upsert(String externalId, String title, String body, String category) {
        var existing = repository.findByExternalId(externalId);
        if (existing.isEmpty()) {
            CatalogDocument doc = repository.save(new CatalogDocument(externalId, title, body, category));
            embed(doc);
            return new UpsertResult(doc, Outcome.CREATED);
        }
        CatalogDocument doc = existing.get();
        String newHash = contentHash(CatalogDocument.embeddingText(title, body, category));
        if (doc.getStatus() == DocumentStatus.INDEXED
                && newHash.equals(doc.getContentHash())
                && embeddingClient.modelId().equals(doc.getEmbeddingModel())) {
            return new UpsertResult(doc, Outcome.UNCHANGED);
        }
        doc.updateContent(title, body, category); // RETIRED -> IllegalStateException (409)
        embed(doc);
        return new UpsertResult(doc, Outcome.REEMBEDDED);
    }

    /** Embeds every PENDING document (startup backfill or a re-index after a model rollout). */
    @Transactional
    public int indexPending() {
        List<CatalogDocument> pending = repository.findByStatus(DocumentStatus.PENDING);
        pending.forEach(this::embed);
        return pending.size();
    }

    @Transactional
    public SearchResult search(String query, int topK, double minScore, String category) {
        double[] q = embeddingClient.embed(query);
        if (VectorMath.norm(q) == 0) {
            throw new UnsearchableQueryException("Query has no searchable terms after normalisation");
        }
        String model = embeddingClient.modelId();
        List<CatalogDocument> candidates = category == null || category.isBlank()
                ? repository.findByStatusAndEmbeddingModel(DocumentStatus.INDEXED, model)
                : repository.findByStatusAndEmbeddingModelAndCategory(DocumentStatus.INDEXED, model, category);
        List<Hit> hits = candidates.stream()
                .map(d -> new Hit(d, VectorMath.cosine(q, d.getEmbedding())))
                .filter(h -> h.score() >= minScore)
                .sorted(Comparator.comparingDouble(Hit::score).reversed()
                        .thenComparing(h -> h.document().getExternalId()))
                .limit(topK)
                .toList();
        events.publishEvent(new SearchPerformed(contentHash(query).substring(0, 16), model,
                candidates.size(), hits.size(), Instant.now()));
        return new SearchResult(model, candidates.size(), hits);
    }

    @Transactional
    public CatalogDocument retire(String externalId) {
        CatalogDocument doc = get(externalId);
        doc.retire(); // already RETIRED -> IllegalStateException (409)
        events.publishEvent(new DocumentRetired(externalId, Instant.now()));
        return doc;
    }

    @Transactional(readOnly = true)
    public CatalogDocument get(String externalId) {
        return repository.findByExternalId(externalId)
                .orElseThrow(() -> new NoSuchElementException("No document " + externalId));
    }

    private void embed(CatalogDocument doc) {
        String text = doc.embeddingText();
        double[] vector = embeddingClient.embed(text);
        if (vector.length != embeddingClient.dimensions()) {
            throw new EmbeddingDimensionMismatchException("Model " + embeddingClient.modelId() + " returned "
                    + vector.length + " dimensions, index expects " + embeddingClient.dimensions());
        }
        doc.attachEmbedding(embeddingClient.modelId(), vector, contentHash(text), Instant.now());
        events.publishEvent(new DocumentIndexed(doc.getExternalId(), embeddingClient.modelId(),
                vector.length, doc.getContentHash(), doc.getIndexedAt()));
    }

    static String contentHash(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static class UnsearchableQueryException extends RuntimeException {
        public UnsearchableQueryException(String message) { super(message); }
    }

    public static class EmbeddingDimensionMismatchException extends RuntimeException {
        public EmbeddingDimensionMismatchException(String message) { super(message); }
    }
}
