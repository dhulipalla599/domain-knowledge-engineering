package com.dke.ai_engineering.vector_search_and_embeddings.api;

import com.dke.ai_engineering.vector_search_and_embeddings.api.VectorDtos.DocumentResponse;
import com.dke.ai_engineering.vector_search_and_embeddings.api.VectorDtos.SearchHit;
import com.dke.ai_engineering.vector_search_and_embeddings.api.VectorDtos.SearchRequest;
import com.dke.ai_engineering.vector_search_and_embeddings.api.VectorDtos.SearchResponse;
import com.dke.ai_engineering.vector_search_and_embeddings.api.VectorDtos.UpsertDocumentRequest;
import com.dke.ai_engineering.vector_search_and_embeddings.service.VectorIndexService;
import com.dke.ai_engineering.vector_search_and_embeddings.service.VectorIndexService.Outcome;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class VectorSearchController {

    static final int DEFAULT_TOP_K = 5;
    static final double DEFAULT_MIN_SCORE = 0.2;

    private final VectorIndexService service;

    public VectorSearchController(VectorIndexService service) {
        this.service = service;
    }

    @PutMapping("/documents/{externalId}")
    public ResponseEntity<DocumentResponse> upsert(@PathVariable String externalId,
                                                   @Valid @RequestBody UpsertDocumentRequest req) {
        var result = service.upsert(externalId, req.title(), req.body(), req.category());
        HttpStatus status = result.outcome() == Outcome.CREATED ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(DocumentResponse.of(result.document(), result.outcome().name()));
    }

    @GetMapping("/documents/{externalId}")
    public DocumentResponse get(@PathVariable String externalId) {
        return DocumentResponse.of(service.get(externalId), null);
    }

    @DeleteMapping("/documents/{externalId}")
    public DocumentResponse retire(@PathVariable String externalId) {
        return DocumentResponse.of(service.retire(externalId), null);
    }

    @PostMapping("/search")
    public SearchResponse search(@Valid @RequestBody SearchRequest req) {
        int topK = req.topK() == null ? DEFAULT_TOP_K : req.topK();
        double minScore = req.minScore() == null ? DEFAULT_MIN_SCORE : req.minScore();
        var result = service.search(req.query(), topK, minScore, req.category());
        return new SearchResponse(result.model(), result.candidates(),
                result.hits().stream().map(SearchHit::of).toList());
    }
}
