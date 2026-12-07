package com.dke.ai_engineering.vector_search_and_embeddings.domain;

import java.util.EnumSet;
import java.util.Set;

/** Lifecycle of a catalog document in the vector index. */
public enum DocumentStatus {
    /** Content stored, embedding not yet computed (new or changed content). */
    PENDING,
    /** Embedded with the active model and searchable. */
    INDEXED,
    /** Removed from search (product discontinued). Terminal. */
    RETIRED;

    public boolean canMoveTo(DocumentStatus next) {
        return allowedNext().contains(next);
    }

    private Set<DocumentStatus> allowedNext() {
        return switch (this) {
            case PENDING -> EnumSet.of(INDEXED, RETIRED);
            case INDEXED -> EnumSet.of(PENDING, RETIRED);
            case RETIRED -> EnumSet.noneOf(DocumentStatus.class);
        };
    }
}
