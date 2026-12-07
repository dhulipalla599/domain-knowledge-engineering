package com.dke.ai_engineering.vector_search_and_embeddings.integration;

import com.dke.ai_engineering.vector_search_and_embeddings.domain.VectorEvents.DocumentIndexed;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.VectorEvents.DocumentRetired;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.VectorEvents.SearchPerformed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for the Kafka consumers: cache invalidation, replica sync and search analytics. */
@Component
public class VectorEventListener {

    private static final Logger log = LoggerFactory.getLogger(VectorEventListener.class);

    @EventListener
    public void onIndexed(DocumentIndexed e) {
        log.info("[vector.document-indexed] {} model={} dims={}", e.externalId(), e.model(), e.dimensions());
    }

    @EventListener
    public void onRetired(DocumentRetired e) {
        log.info("[vector.document-retired] {} - evict from caches and replicas", e.externalId());
    }

    @EventListener
    public void onSearch(SearchPerformed e) {
        if (e.hits() == 0) {
            log.warn("[vector.search-performed] zero-result query {} - candidate for relevance review", e.queryHash());
        } else {
            log.info("[vector.search-performed] query {} hits={}/{}", e.queryHash(), e.hits(), e.candidates());
        }
    }
}
