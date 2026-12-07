package com.dke.ai_engineering.vector_search_and_embeddings.domain;

import java.time.Instant;

/** Domain events. Each record maps to one Apache Kafka topic in production. */
public final class VectorEvents {

    private VectorEvents() {}

    /** Topic {@code vector.document-indexed}: a document has a fresh vector for {@code model}. */
    public record DocumentIndexed(String externalId, String model, int dimensions, String contentHash, Instant at) {}

    /** Topic {@code vector.document-retired}: remove the document from every replica and cache. */
    public record DocumentRetired(String externalId, Instant at) {}

    /** Topic {@code vector.search-performed}: search analytics. Carries a query hash, never the raw text. */
    public record SearchPerformed(String queryHash, String model, int candidates, int hits, Instant at) {}
}
