package com.dke.ai_engineering.vector_search_and_embeddings.integration;

import com.dke.ai_engineering.vector_search_and_embeddings.service.VectorIndexService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Backfill job: embeds every PENDING row at startup (the seeded catalog). In production a scheduled worker. */
@Component
public class PendingDocumentIndexer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PendingDocumentIndexer.class);
    private final VectorIndexService service;

    public PendingDocumentIndexer(VectorIndexService service) {
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("Backfill embedded {} pending documents", service.indexPending());
    }
}
