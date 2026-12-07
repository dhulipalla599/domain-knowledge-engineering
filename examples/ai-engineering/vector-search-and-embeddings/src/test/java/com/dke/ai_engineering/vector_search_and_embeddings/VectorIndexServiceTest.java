package com.dke.ai_engineering.vector_search_and_embeddings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.dke.ai_engineering.vector_search_and_embeddings.domain.CatalogDocument;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.DocumentStatus;
import com.dke.ai_engineering.vector_search_and_embeddings.domain.VectorEvents.DocumentIndexed;
import com.dke.ai_engineering.vector_search_and_embeddings.integration.EmbeddingClient;
import com.dke.ai_engineering.vector_search_and_embeddings.integration.HashedEmbeddingClient;
import com.dke.ai_engineering.vector_search_and_embeddings.repository.CatalogDocumentRepository;
import com.dke.ai_engineering.vector_search_and_embeddings.service.VectorIndexService;
import com.dke.ai_engineering.vector_search_and_embeddings.service.VectorIndexService.EmbeddingDimensionMismatchException;
import com.dke.ai_engineering.vector_search_and_embeddings.service.VectorIndexService.Outcome;
import com.dke.ai_engineering.vector_search_and_embeddings.service.VectorIndexService.UnsearchableQueryException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

/** Plain unit tests of the indexing and search rules (no Spring context). */
class VectorIndexServiceTest {

    private final CatalogDocumentRepository repo = mock(CatalogDocumentRepository.class);
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    private final EmbeddingClient embeddings = spy(new HashedEmbeddingClient());
    private final VectorIndexService service = new VectorIndexService(repo, embeddings, events);

    @Test
    void unchangedUpsertIsIdempotentAndSkipsTheModel() {
        CatalogDocument[] saved = new CatalogDocument[1];
        when(repo.findByExternalId("SKU-1")).thenAnswer(inv -> Optional.ofNullable(saved[0]));
        when(repo.save(any())).thenAnswer(inv -> saved[0] = inv.getArgument(0));

        assertThat(service.upsert("SKU-1", "Oak table", "Seats six", "furniture").outcome()).isEqualTo(Outcome.CREATED);
        assertThat(service.upsert("SKU-1", "Oak table", "Seats six", "furniture").outcome()).isEqualTo(Outcome.UNCHANGED);

        verify(embeddings, times(1)).embed(any());
        verify(events, times(1)).publishEvent(any(DocumentIndexed.class));
    }

    @Test
    void changedContentIsReembedded() {
        CatalogDocument doc = new CatalogDocument("SKU-1", "Oak table", "Seats six", "furniture");
        doc.attachEmbedding("hashed-bow-v1", new double[256], "old-hash", java.time.Instant.now());
        when(repo.findByExternalId("SKU-1")).thenReturn(Optional.of(doc));

        assertThat(service.upsert("SKU-1", "Oak table", "Seats eight", "furniture").outcome()).isEqualTo(Outcome.REEMBEDDED);
        assertThat(doc.getStatus()).isEqualTo(DocumentStatus.INDEXED);
    }

    @Test
    void vectorWithWrongDimensionIsRejected() {
        EmbeddingClient broken = mock(EmbeddingClient.class);
        when(broken.modelId()).thenReturn("broken-v1");
        when(broken.dimensions()).thenReturn(256);
        when(broken.embed(any())).thenReturn(new double[128]);
        when(repo.findByExternalId("SKU-2")).thenReturn(Optional.empty());
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> new VectorIndexService(repo, broken, events).upsert("SKU-2", "Kettle", "Boils", "appliances"))
                .isInstanceOf(EmbeddingDimensionMismatchException.class);
        verifyNoInteractions(events);
    }

    @Test
    void stopwordOnlyQueryIsRejected() {
        assertThatThrownBy(() -> service.search("the and of", 5, 0.2, null))
                .isInstanceOf(UnsearchableQueryException.class);
    }

    @Test
    void searchRanksBySimilarityAndDropsWeakMatches() {
        CatalogDocument sofa = indexed("SKU-1", "Compact two-seat sofa", "For small apartments", "furniture");
        CatalogDocument kettle = indexed("SKU-2", "Electric kettle", "Fast boil", "appliances");
        when(repo.findByStatusAndEmbeddingModel(DocumentStatus.INDEXED, "hashed-bow-v1")).thenReturn(List.of(kettle, sofa));

        var result = service.search("small couch", 5, 0.2, null);

        assertThat(result.candidates()).isEqualTo(2);
        assertThat(result.hits()).extracting(h -> h.document().getExternalId()).containsExactly("SKU-1");
    }

    @Test
    void retiredDocumentCannotBeRetiredAgain() {
        CatalogDocument doc = new CatalogDocument("SKU-3", "Pillow", "Foam", "textiles");
        doc.retire();
        assertThatThrownBy(doc::retire).isInstanceOf(IllegalStateException.class);
    }

    private CatalogDocument indexed(String id, String title, String body, String category) {
        CatalogDocument d = new CatalogDocument(id, title, body, category);
        d.attachEmbedding("hashed-bow-v1", embeddings.embed(d.embeddingText()), "h", java.time.Instant.now());
        return d;
    }
}
