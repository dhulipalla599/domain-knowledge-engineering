package com.dke.ai_engineering.vector_search_and_embeddings.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** A product listing plus its embedding. One row per SKU; the vector always belongs to exactly one model. */
@Entity
@Table(name = "catalog_document")
public class CatalogDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String externalId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String body;

    @Column(nullable = false)
    private String category;

    /** SHA-256 of the text that was embedded; lets an unchanged upsert skip the model call. */
    private String contentHash;

    /** Model id and version that produced {@link #embedding}. Vectors from different models are never compared. */
    private String embeddingModel;

    @Convert(converter = VectorConverter.class)
    @Column(length = 12000)
    private double[] embedding;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status = DocumentStatus.PENDING;

    private Instant indexedAt;

    @Version
    private long version;

    protected CatalogDocument() {}

    public CatalogDocument(String externalId, String title, String body, String category) {
        this.externalId = externalId;
        this.title = title;
        this.body = body;
        this.category = category;
    }

    /** New content invalidates the old vector: back to PENDING until it is re-embedded. */
    public void updateContent(String title, String body, String category) {
        if (status != DocumentStatus.PENDING) {
            moveTo(DocumentStatus.PENDING);
        }
        this.title = title;
        this.body = body;
        this.category = category;
        this.embedding = null;
    }

    public void attachEmbedding(String model, double[] vector, String contentHash, Instant at) {
        moveTo(DocumentStatus.INDEXED);
        this.embeddingModel = model;
        this.embedding = vector;
        this.contentHash = contentHash;
        this.indexedAt = at;
    }

    public void retire() {
        moveTo(DocumentStatus.RETIRED);
    }

    /** The text the model sees: title and category carry most of the meaning for short listings. */
    public String embeddingText() {
        return embeddingText(title, body, category);
    }

    public static String embeddingText(String title, String body, String category) {
        return title + ". " + category + ". " + body;
    }

    private void moveTo(DocumentStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Document " + externalId + " cannot move from " + status + " to " + next);
        }
        this.status = next;
    }

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getCategory() { return category; }
    public String getContentHash() { return contentHash; }
    public String getEmbeddingModel() { return embeddingModel; }
    public double[] getEmbedding() { return embedding; }
    public DocumentStatus getStatus() { return status; }
    public Instant getIndexedAt() { return indexedAt; }
}
