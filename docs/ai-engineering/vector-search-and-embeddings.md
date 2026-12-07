---
title: "Vector Search and Embeddings"
domain: "AI and LLM Engineering"
generated: '2026-12-07'
author: naveenks720
reviewer: dhulipalla599
example: examples/ai-engineering/vector-search-and-embeddings
---

# Vector Search and Embeddings

> **Domain:** AI and LLM Engineering · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 07, 2026

> **Runnable code:** [`examples/ai-engineering/vector-search-and-embeddings`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/ai-engineering/vector-search-and-embeddings)

## Explain It Like I'm Five

Imagine a giant toy room where every toy is put on the floor according to what it is like, not what it is called. All the soft cuddly things sit together in one corner, all the things with wheels sit together in another, and the dinosaurs are near the dragons because they look a bit alike. When you say "I want something fluffy to hug", the helper does not look for a toy with the word "fluffy" on its label. They walk to the soft corner and hand you whatever is closest. Even if you call your teddy a "snuggle bear", the helper still finds it, because it lives in the soft corner.

For a business, embeddings are the "where it sits on the floor" for every product, document or message, and vector search is the helper who walks to the right corner and picks the nearest items, so customers find what they mean even when they use different words.

## Business Overview

An **embedding** is a list of numbers (a vector) produced by a machine-learning model so that items with similar meaning end up close together. **Vector search** stores those vectors and, given a query vector, returns the nearest neighbours by a similarity measure such as cosine similarity. Together they power semantic search, recommendations, duplicate detection and the retrieval step of Retrieval-Augmented Generation (RAG).

Why the business cares:

- **Revenue:** on a retail site, a search that returns nothing ("zero results") is a lost sale. Matching on meaning ("couch" finds "sofa", "hoover" finds "vacuum") recovers searches that keyword engines miss.
- **Customer experience:** shoppers, support agents and employees describe things in their own words; semantic search tolerates that.
- **Cost of AI:** RAG answers are only as good as what retrieval feeds the language model. A weak vector index means wrong or ungrounded answers downstream.
- **Risk:** embeddings are derived from source text, so they can encode personal data and must follow the same retention, deletion and access rules as the text. Requirements differ by jurisdiction (for example GDPR in the EU, various state privacy laws in the US); treat this as a question for your privacy team, not a universal rule.

Where it sits in the AI and LLM Engineering value chain:

1. **Content sources** (catalog, knowledge base, tickets) →
2. **Chunking and embedding** (this page) →
3. **Vector index and search** (this page) →
4. **Consumers:** semantic search UI, recommendations, RAG prompts, agents' retrieval tools →
5. **Evaluation and feedback** (relevance judgements, click-through, zero-result analysis).

## Real-World Example

**Larkspur Home** is a fictional online home-goods retailer with a catalog of tens of thousands of SKUs. Its old keyword search returned nothing for many everyday phrasings, and the merchandising team wanted semantic search.

1. **Catalog change.** Merchandiser **Tomás Reyes** adds SKU-1001, "Compact two-seat sofa — space-saving sofa with a washable linen cover, ideal for studios and small apartments", in the product information system. The catalog publishes a change.
2. **Embedding.** The indexing service builds the text to embed (title, category, body), hashes it, and sends it to the embedding model. The model returns a vector. The service checks the vector has the dimension the index expects, then stores it together with the model id (`hashed-bow-v1` in the example; a real model id in production) and marks the document `INDEXED`. A `vector.document-indexed` event is published.
3. **Idempotent replay.** An hour later the catalog re-sends the same listing because of a retry. The content hash and model id match, so the service returns `UNCHANGED` and does not pay for another model call.
4. **Search.** Shopper **Priya Nair** types "small couch for my apartment". The search service embeds the query with the same model, scans only `INDEXED` documents embedded by that model, ranks them by cosine similarity, drops anything below the minimum score, and returns "Compact two-seat sofa" first, although the word "couch" appears nowhere in the catalog.
5. **Analytics.** A `vector.search-performed` event with a hash of the query (not the raw text) and the hit count goes to analytics. Zero-result queries are flagged for the relevance team.
6. **Retirement.** When the sofa is discontinued, Tomás retires SKU-1001. The document moves to `RETIRED`, disappears from results immediately, and a `vector.document-retired` event tells caches and replicas to drop it.
7. **Model upgrade (later).** When Larkspur's ML platform team adopts a better embedding model, every document must be re-embedded into a new index before search switches over; old and new vectors are never mixed.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Shopper | Relevant results for natural phrasing, fast | Empty or irrelevant results, discontinued items |
| Merchandiser | New and edited listings searchable within minutes | Stale results after a price or description change |
| Search relevance engineer | Measurable quality (recall, click-through), tunable thresholds | Silent quality regressions after a model or data change |
| ML platform team | Ability to swap or upgrade embedding models safely | A model change that corrupts the index or mixes vector spaces |
| Product owner (e-commerce) | Fewer zero-result searches, higher conversion | Cost of embedding calls growing faster than revenue |
| Privacy and compliance officer | Deletion and retention honoured for derived data | Personal data surviving in vectors, logs or analytics |
| SRE / platform engineer | Predictable latency and memory use of the index | Index rebuilds that take the site down |

## Use Case Diagram

```mermaid
flowchart LR
    shopper["👤 Shopper"]
    merch["👤 Merchandiser"]
    relevance["👤 Search relevance engineer"]
    mlteam["👤 ML platform team"]
    privacy["👤 Privacy officer"]
    subgraph system["Larkspur Semantic Search"]
        uc1(["Search catalog by meaning"])
        uc2(["Filter results by category"])
        uc3(["Embed query"])
        uc4(["Index product listing"])
        uc5(["Skip unchanged listing"])
        uc6(["Retire product listing"])
        uc7(["Review zero-result queries"])
        uc8(["Re-embed catalog with new model"])
    end
    shopper --> uc1
    merch --> uc4
    merch --> uc6
    relevance --> uc7
    mlteam --> uc8
    privacy --> uc6
    uc1 -.->|include| uc3
    uc2 -.->|extend| uc1
    uc5 -.->|extend| uc4
    uc8 -.->|include| uc4
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Search catalog by meaning | Shopper | Find products described in their own words | Ranked list of relevant, active products |
| Filter results by category | Shopper | Narrow results to one department | Only matching-category products are ranked |
| Embed query | Shopper (via search) | Turn the query into a vector in the same space as the catalog | Non-empty query vector from the active model |
| Index product listing | Merchandiser | Make a new or changed listing searchable | Document `INDEXED` with vector, hash and model id |
| Skip unchanged listing | Merchandiser (via catalog sync) | Avoid paying to re-embed identical content | `UNCHANGED` result, no model call |
| Retire product listing | Merchandiser, Privacy officer | Remove a listing from search | Document `RETIRED`, removed from results and caches |
| Review zero-result queries | Search relevance engineer | Find gaps in catalog or model coverage | List of query hashes with no hits |
| Re-embed catalog with new model | ML platform team | Upgrade model quality without mixing vector spaces | All documents embedded by the new model, then cut over |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Embedding | A fixed-length list of numbers representing the meaning of a piece of text (or image) |
| Dimension | The length of that list; fixed per model (for example 256, 768, 1536) |
| Vector space | All vectors produced by one model; only vectors from the same model are comparable |
| Cosine similarity | Score from -1 to 1 measuring how closely two vectors point in the same direction; higher is more similar |
| k-NN (k-nearest neighbours) | "Give me the k closest vectors to this one" |
| ANN (approximate nearest neighbour) | Index structures that trade a little recall for much faster search on large data |
| HNSW | Hierarchical Navigable Small World graph, a widely used ANN index type (supported by pgvector and OpenSearch) |
| Recall@k | Share of the truly relevant items that appear in the top k results |
| Chunking | Splitting long documents into smaller passages before embedding them |
| Hybrid search | Combining vector similarity with keyword scoring and/or metadata filters |
| Re-indexing / backfill | Re-computing embeddings for existing documents, for example after a model upgrade |
| Similarity threshold | Minimum score below which a match is treated as "not relevant" |

## Process Flow

The catalog publishes a listing. The indexing service checks whether the same content was already embedded by the active model; if so it stops. Otherwise it embeds the text, validates the vector, stores it with the model id and publishes `vector.document-indexed`. At query time the search service embeds the query, rejects it if nothing searchable remains, loads candidates (active documents from the same model, optionally filtered by category), ranks them by cosine similarity, drops weak matches, returns the top k and publishes `vector.search-performed`. Retiring a listing removes it from search and publishes `vector.document-retired`.

```mermaid
flowchart TD
    A["Listing created or changed"] --> B{"Same content hash and model?"}
    B -->|Yes| C["Return UNCHANGED, no model call"]
    B -->|No| D["Call embedding model"]
    D --> E{"Model call succeeded?"}
    E -->|No| F["Keep PENDING and retry later"]
    E -->|Yes| G{"Vector dimension matches index?"}
    G -->|No| H["Reject and alert ML platform team"]
    G -->|Yes| I["Store vector and model id, status INDEXED"]
    I --> J["Publish vector.document-indexed"]
    Q["Shopper submits query"] --> R["Embed query with active model"]
    R --> S{"Any searchable terms?"}
    S -->|No| T["Reject with 422"]
    S -->|Yes| U["Load INDEXED candidates for same model and filter"]
    U --> V["Rank by cosine similarity"]
    V --> W{"Score at or above threshold?"}
    W -->|No| X["Drop match"]
    W -->|Yes| Y["Return top k results"]
    Y --> Z["Publish vector.search-performed"]
    X --> Z
```

```mermaid
sequenceDiagram
    actor Merchandiser
    participant Catalog as Catalog System
    participant Indexer as Indexing Service
    participant Model as Embedding Model
    participant DB as PostgreSQL with pgvector
    participant Bus as Kafka
    actor Shopper
    participant Search as Search Service
    Merchandiser->>Catalog: Publish SKU-1001
    Catalog->>Indexer: Listing changed
    Indexer->>Model: Embed listing text
    Model-->>Indexer: Vector
    Indexer->>DB: Store vector, hash, model id
    Indexer->>Bus: vector.document-indexed
    Shopper->>Search: "small couch for my apartment"
    Search->>Model: Embed query
    Model-->>Search: Query vector
    Search->>DB: Nearest neighbours, same model, INDEXED only
    DB-->>Search: Ranked candidates
    Search->>Bus: vector.search-performed
    Search-->>Shopper: Compact two-seat sofa
```

## Business Rules and Edge Cases

- **Never compare vectors from different models.** Two models (or two versions of one model) produce incompatible spaces even when the dimension matches. Store the model id with every vector and filter on it. A model upgrade means a full re-embed, typically into a parallel index with an alias switch, not an in-place mix.
- **Validate the dimension.** A misconfigured client or a silently changed model can return vectors of a different length. Reject them before they reach the index; a wrong-length vector either fails at query time or, worse, is padded and ranks nonsense.
- **Idempotency by content hash.** Catalog feeds and Kafka consumers re-deliver. Hash the exact text you embed and skip the model call when hash and model are unchanged. This saves cost and avoids pointless re-index events.
- **Changed content invalidates the vector.** A price change that does not affect the embedded text should not trigger re-embedding; a description change must. Decide explicitly which fields go into the embedded text.
- **Deletion must propagate.** Retired or deleted items must disappear from results immediately and from every replica, cache and derived store. Under privacy laws that grant erasure rights, embeddings derived from personal data are usually treated as personal data too; confirm with your privacy team for your jurisdiction.
- **Empty and degenerate queries.** Queries that normalise to nothing (stop words, emoji only) produce a meaningless vector. Reject them or fall back to keyword search rather than returning random "nearest" items.
- **Thresholds, not just top k.** Nearest neighbour search always returns something. Without a minimum score, a nonsense query returns k unrelated products. Tune the threshold per model with labelled data; scores are not comparable across models.
- **Partial failure during indexing.** The model call can fail or time out after the row is saved. Keep the document `PENDING` and retry from a backfill job; do not publish `document-indexed` until the vector is committed.
- **Event ordering.** A retire event and a late re-index event for the same SKU can race. Key Kafka messages by SKU so they stay ordered per partition, and make consumers check the current status before acting.
- **Analytics privacy.** Search queries can contain names, addresses or health information. Publish a hash or a redacted form to analytics, not the raw text, unless there is a lawful basis and a retention policy.
- **Long documents.** Embedding models have input limits. Long descriptions or manuals must be chunked, and each chunk tracked back to its parent document so retirement removes all chunks.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Product listing | Catalog sync consumer, `VectorIndexService.upsert` | `catalog_document` | — |
| Embed listing text | `EmbeddingClient` adapter | `catalog_document.embedding`, `embedding_model` | `vector.document-indexed` |
| Skip unchanged listing | `VectorIndexService.upsert` (hash check) | `catalog_document.content_hash` | none (by design) |
| Backfill / model upgrade | Re-index worker (`PendingDocumentIndexer` in the example) | `embedding_model`, `index_build` | `vector.document-indexed` |
| Shopper search | `VectorSearchController.search`, `VectorIndexService.search` | `catalog_document` (read), `search_log` | `vector.search-performed` |
| Retire listing | `VectorIndexService.retire` | `catalog_document.status` | `vector.document-retired` |
| Zero-result review | Analytics consumer | `search_log` | consumes `vector.search-performed` |

## Architecture

```mermaid
flowchart LR
    pim["Product Information System"]
    web["React storefront"]
    subgraph eks["Amazon EKS"]
        ingest["Indexing Service"]
        search["Search Service"]
        reindex["Re-index Worker"]
        analytics["Search Analytics Consumer"]
    end
    model["Embedding model endpoint"]
    pg[("PostgreSQL with pgvector")]
    kafka[["Apache Kafka on Amazon MSK"]]
    cache[("Result cache")]
    pim -->|"catalog.product-changed"| kafka
    kafka --> ingest
    ingest --> model
    ingest --> pg
    ingest -->|"vector.document-indexed"| kafka
    reindex --> model
    reindex --> pg
    web -->|"POST /api/search"| search
    search --> model
    search --> pg
    search --> cache
    search -->|"vector.search-performed"| kafka
    kafka --> analytics
    kafka -->|"vector.document-retired"| search
```

**Service boundaries.** The **Indexing Service** owns writes to the vector table and the call budget for document embeddings; it scales with catalog churn. The **Search Service** is read-mostly, latency-sensitive and scales with shopper traffic, so it is separate from indexing to keep a catalog bulk load from slowing search. The **Re-index Worker** runs long backfills (model upgrades) as batch jobs with their own rate limits against the model endpoint. **Analytics** is an asynchronous consumer so search latency never depends on it. The embedding model is behind an adapter interface so it can be a managed service (for example Amazon Bedrock) or a self-hosted model on EKS. PostgreSQL with pgvector keeps vectors next to their metadata and transactions; at larger scale or with heavy hybrid keyword needs, teams often move the index to a dedicated engine such as Amazon OpenSearch, keeping PostgreSQL as the system of record.

## Data Model

```sql
CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE embedding_model (
    model_id     VARCHAR(100) PRIMARY KEY,       -- e.g. 'provider-embed-v2'
    dimensions   INT          NOT NULL,
    status       VARCHAR(20)  NOT NULL,          -- CANDIDATE, ACTIVE, RETIRED
    activated_at TIMESTAMPTZ
);

CREATE TABLE catalog_document (
    id              BIGSERIAL PRIMARY KEY,
    external_id     VARCHAR(64)  NOT NULL UNIQUE,  -- SKU
    title           VARCHAR(255) NOT NULL,
    body            TEXT         NOT NULL,
    category        VARCHAR(64)  NOT NULL,
    content_hash    CHAR(64),
    embedding_model VARCHAR(100) REFERENCES embedding_model(model_id),
    embedding       vector(1536),                  -- dimension fixed by the active model
    status          VARCHAR(20)  NOT NULL,         -- PENDING, INDEXED, RETIRED
    indexed_at      TIMESTAMPTZ,
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX catalog_document_embedding_hnsw
    ON catalog_document USING hnsw (embedding vector_cosine_ops)
    WHERE status = 'INDEXED';
CREATE INDEX catalog_document_category ON catalog_document (category, status);

CREATE TABLE index_build (
    id           BIGSERIAL PRIMARY KEY,
    model_id     VARCHAR(100) NOT NULL REFERENCES embedding_model(model_id),
    started_at   TIMESTAMPTZ  NOT NULL,
    finished_at  TIMESTAMPTZ,
    documents    INT          NOT NULL DEFAULT 0,
    status       VARCHAR(20)  NOT NULL            -- RUNNING, COMPLETE, FAILED
);

CREATE TABLE search_log (
    id          BIGSERIAL PRIMARY KEY,
    query_hash  CHAR(16)     NOT NULL,            -- never the raw query
    model_id    VARCHAR(100) NOT NULL,
    candidates  INT          NOT NULL,
    hits        INT          NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
```

The runnable example only has `catalog_document` (stored in H2 with the vector as text). The HNSW index here is a partial index; check the pgvector documentation for your version on how partial indexes and filters interact with approximate search before relying on it.

```mermaid
erDiagram
    EMBEDDING_MODEL ||--o{ CATALOG_DOCUMENT : "embeds"
    EMBEDDING_MODEL ||--o{ INDEX_BUILD : "built by"
    EMBEDDING_MODEL ||--o{ SEARCH_LOG : "served"
    EMBEDDING_MODEL {
        varchar model_id PK
        int dimensions
        varchar status
        timestamptz activated_at
    }
    CATALOG_DOCUMENT {
        bigint id PK
        varchar external_id UK
        varchar title
        text body
        varchar category
        char content_hash
        varchar embedding_model FK
        vector embedding
        varchar status
        timestamptz indexed_at
    }
    INDEX_BUILD {
        bigint id PK
        varchar model_id FK
        timestamptz started_at
        timestamptz finished_at
        int documents
        varchar status
    }
    SEARCH_LOG {
        bigint id PK
        char query_hash
        varchar model_id
        int candidates
        int hits
        timestamptz created_at
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| PUT | `/api/documents/{externalId}` | Create or update a listing and embed it (idempotent by content hash) |
| GET | `/api/documents/{externalId}` | Read a listing's index status, model and dimension |
| DELETE | `/api/documents/{externalId}` | Retire a listing (removes it from search) |
| POST | `/api/search` | Semantic k-NN search with optional category filter, `topK` and `minScore` |

Example: `POST /api/search`

```json
{
  "query": "small couch for my apartment",
  "topK": 3,
  "minScore": 0.2,
  "category": null
}
```

Response `200 OK`:

```json
{
  "model": "hashed-bow-v1",
  "candidates": 8,
  "hits": [
    { "externalId": "SKU-1001", "title": "Compact two-seat sofa", "category": "furniture", "score": 0.6299 }
  ]
}
```

Errors use RFC 7807 problem details: `400` for out-of-range `topK`/`minScore` or a blank query, `422` for a query with no searchable terms, `409` for an illegal lifecycle transition, `404` for an unknown SKU, `502` when the model returns a vector of the wrong dimension.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `vector.document-indexed` | Indexing Service, Re-index Worker | Result cache invalidation, index-build progress tracker | `externalId`, `model`, `dimensions`, `contentHash`, `at` |
| `vector.document-retired` | Indexing Service | Search Service caches, replicas, downstream RAG indexes | `externalId`, `at` |
| `vector.search-performed` | Search Service | Search analytics, zero-result dashboard | `queryHash`, `model`, `candidates`, `hits`, `at` |

**Ordering:** key all document events by `externalId` so events for one SKU land on one partition in order. A consumer must still compare against current state (for example ignore `document-indexed` for a SKU already `RETIRED`). **Idempotency:** consumers dedupe on `(externalId, contentHash, model)` for indexed events; cache eviction is naturally idempotent. **Delivery:** publish through a transactional outbox so an event is never emitted for a vector that was rolled back. `search-performed` is high volume and loss-tolerant; it can use a separate topic with shorter retention.

## Backend Implementation

> The Java tab is the runnable example's code; the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses Express with TypeScript.

The core rule method: search only `INDEXED` documents embedded by the active model, reject unsearchable queries, drop matches below `minScore`, rank deterministically and publish the analytics event. Full source: [`VectorIndexService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/ai-engineering/vector-search-and-embeddings/src/main/java/com/dke/ai_engineering/vector_search_and_embeddings/service/VectorIndexService.java).

=== "Java"

    ```java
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
    ```

=== "Python"

    ```python
    def search(self, query: str, top_k: int, min_score: float, category: str | None) -> SearchResult:
        q = self.embedding_client.embed(query)
        if vector_math.norm(q) == 0:
            raise UnsearchableQueryError("Query has no searchable terms after normalisation")
        model = self.embedding_client.model_id()
        stmt = select(CatalogDocument).where(
            CatalogDocument.status == DocumentStatus.INDEXED,
            CatalogDocument.embedding_model == model,
        )
        if category:
            stmt = stmt.where(CatalogDocument.category == category)
        candidates = self.session.scalars(stmt).all()
        hits = [Hit(d, vector_math.cosine(q, d.embedding)) for d in candidates]
        hits = [h for h in hits if h.score >= min_score]
        hits.sort(key=lambda h: (-h.score, h.document.external_id))
        hits = hits[:top_k]
        self.events.publish(SearchPerformed(content_hash(query)[:16], model,
                                            len(candidates), len(hits), datetime.now(timezone.utc)))
        return SearchResult(model, len(candidates), hits)
    ```

=== "Node.js"

    ```typescript
    async search(query: string, topK: number, minScore: number, category?: string): Promise<SearchResult> {
      const q = await this.embeddingClient.embed(query);
      if (norm(q) === 0) {
        throw new UnsearchableQueryError("Query has no searchable terms after normalisation");
      }
      const model = this.embeddingClient.modelId();
      const candidates = await this.repository.findByStatusAndEmbeddingModel("INDEXED", model, category || undefined);
      const hits = candidates
        .map((d) => ({ document: d, score: cosine(q, d.embedding) }))
        .filter((h) => h.score >= minScore)
        .sort((a, b) => b.score - a.score || a.document.externalId.localeCompare(b.document.externalId))
        .slice(0, topK);
      await this.events.publish("vector.search-performed", {
        queryHash: contentHash(query).substring(0, 16), model,
        candidates: candidates.length, hits: hits.length, at: new Date().toISOString(),
      });
      return { model, candidates: candidates.length, hits };
    }
    ```

The controller endpoint that calls it. Full source: [`VectorSearchController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/ai-engineering/vector-search-and-embeddings/src/main/java/com/dke/ai_engineering/vector_search_and_embeddings/api/VectorSearchController.java).

=== "Java"

    ```java
    @PostMapping("/search")
    public SearchResponse search(@Valid @RequestBody SearchRequest req) {
        int topK = req.topK() == null ? DEFAULT_TOP_K : req.topK();
        double minScore = req.minScore() == null ? DEFAULT_MIN_SCORE : req.minScore();
        var result = service.search(req.query(), topK, minScore, req.category());
        return new SearchResponse(result.model(), result.candidates(),
                result.hits().stream().map(SearchHit::of).toList());
    }
    ```

=== "Python"

    ```python
    class SearchRequest(BaseModel):
        query: str = Field(min_length=1, max_length=500)
        topK: int | None = Field(default=None, ge=1, le=50)
        minScore: float | None = Field(default=None, ge=0.0, le=1.0)
        category: str | None = None

    @router.post("/api/search", response_model=SearchResponse)
    def search(req: SearchRequest, service: VectorIndexService = Depends(get_service)):
        top_k = DEFAULT_TOP_K if req.topK is None else req.topK
        min_score = DEFAULT_MIN_SCORE if req.minScore is None else req.minScore
        result = service.search(req.query, top_k, min_score, req.category)
        return SearchResponse(model=result.model, candidates=result.candidates,
                              hits=[SearchHit.of(h) for h in result.hits])
    ```

=== "Node.js"

    ```typescript
    router.post("/api/search", validate(searchRequestSchema), async (req, res, next) => {
      try {
        const { query, topK, minScore, category } = req.body as SearchRequest;
        const result = await service.search(query, topK ?? DEFAULT_TOP_K, minScore ?? DEFAULT_MIN_SCORE, category);
        res.json({ model: result.model, candidates: result.candidates, hits: result.hits.map(toSearchHit) });
      } catch (err) {
        next(err); // error middleware maps UnsearchableQueryError to a 422 problem+json
      }
    });
    ```

## Frontend Screen

The shopper-facing search box with results, empty-state and error handling.

```tsx
import { useState, FormEvent } from "react";

type SearchHit = { externalId: string; title: string; category: string; score: number };
type SearchResponse = { model: string; candidates: number; hits: SearchHit[] };

const CATEGORIES = ["", "furniture", "appliances", "textiles"];

export function ProductSearch() {
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("");
  const [result, setResult] = useState<SearchResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (!query.trim()) return;
    setLoading(true);
    setError(null);
    try {
      const res = await fetch("/api/search", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ query, topK: 10, category: category || null }),
      });
      const body = await res.json();
      if (!res.ok) {
        setResult(null);
        setError(body.detail ?? "Search failed");
      } else {
        setResult(body as SearchResponse);
      }
    } catch {
      setError("Search is unavailable, please try again");
    } finally {
      setLoading(false);
    }
  }

  return (
    <section aria-label="Product search">
      <form onSubmit={onSubmit} role="search">
        <input
          aria-label="Describe what you are looking for"
          placeholder="e.g. small couch for my apartment"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          maxLength={500}
        />
        <select aria-label="Category" value={category} onChange={(e) => setCategory(e.target.value)}>
          {CATEGORIES.map((c) => (
            <option key={c} value={c}>{c || "All categories"}</option>
          ))}
        </select>
        <button type="submit" disabled={loading}>{loading ? "Searching…" : "Search"}</button>
      </form>

      {error && <p role="alert">{error}</p>}

      {result && result.hits.length === 0 && (
        <p>No close matches. Try different words or remove the category filter.</p>
      )}

      {result && result.hits.length > 0 && (
        <ol>
          {result.hits.map((h) => (
            <li key={h.externalId}>
              <a href={`/products/${h.externalId}`}>{h.title}</a> <small>{h.category}</small>
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}
```

Scores are deliberately not shown to shoppers; they are meaningful only for relevance tuning and change with the model.

## Cloud Deployment

**Main AWS services**

- **Amazon EKS** runs the Indexing Service, Search Service, Re-index Worker and analytics consumer as separate Deployments (the re-index worker can be a Kubernetes Job).
- **Amazon RDS for PostgreSQL** or **Aurora PostgreSQL** with the `pgvector` extension holds documents and vectors. Check that your engine version supports the pgvector version and HNSW indexes you need.
- **Amazon MSK** hosts the Kafka topics.
- **Embedding model:** a managed endpoint such as **Amazon Bedrock**, or a self-hosted model on GPU or CPU node groups in EKS. Bedrock access goes through VPC endpoints where available.
- **Amazon ElastiCache** for hot query results (optional).
- **Amazon OpenSearch Service** with k-NN is an alternative index when hybrid keyword + vector search at large scale is required.

**Terraform: the vector database (most important resource)**

```hcl
resource "aws_db_instance" "vector" {
  identifier                  = "larkspur-vector"
  engine                      = "postgres"
  engine_version              = "16"
  instance_class              = "db.r6g.xlarge"
  allocated_storage           = 200
  storage_encrypted           = true
  kms_key_id                  = aws_kms_key.data.arn
  db_subnet_group_name        = aws_db_subnet_group.private.name
  vpc_security_group_ids      = [aws_security_group.vector_db.id]
  username                    = "vector_admin"
  manage_master_user_password = true
  multi_az                    = true
  backup_retention_period     = 7
  deletion_protection         = true
  performance_insights_enabled = true
}
```

The `vector` extension itself is created by a database migration (`CREATE EXTENSION vector;`), not by Terraform's RDS resource.

**Security**

- Database in private subnets, reachable only from the EKS node or pod security groups; encryption at rest with KMS and TLS in transit.
- IAM roles for service accounts (IRSA) so only the indexing and search pods can call the model endpoint and read the database secret from AWS Secrets Manager.
- Treat vectors with the same data classification as the source text; restrict who can export them.

**Scaling**

- HNSW indexes perform best when they fit in memory; size the instance by vector count × dimension × 4 bytes plus graph overhead, and watch memory.
- Scale Search Service pods on CPU and p95 latency; add read replicas for search reads.
- Throttle the Re-index Worker against the model's rate limits and run large backfills off-peak.

**Observability (OpenTelemetry + CloudWatch)**

- Trace each search through query embedding, candidate query and ranking; export spans via the OpenTelemetry Collector to AWS X-Ray / CloudWatch.
- Metrics: embedding latency and error rate, search p50/p95/p99, zero-result rate, `PENDING` backlog size, vectors per model, index build progress.
- CloudWatch alarms on zero-result rate spikes (often the first sign of a model or data problem) and on `PENDING` backlog growth.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | Search stays up during catalog bulk loads and model upgrades | Separate indexing and search services; re-index into a parallel index and switch over; Multi-AZ database |
| Latency | Interactive search budget typically a few hundred milliseconds end to end (set your own SLO) | ANN index (HNSW) instead of brute force at scale; one query embedding per request; result cache for popular queries |
| Consistency | New or changed listings searchable within minutes; retirements effective immediately | Event-driven indexing; status filter in every query; retire is a synchronous status change plus cache eviction event |
| Correctness | No mixed vector spaces, no wrong-length vectors | Model id stored per vector and filtered at query time; dimension guard before write |
| Cost | Pay for embedding only when content changes | Content-hash idempotency; batch embedding in backfills |
| Audit | Know which model produced each vector and when | `embedding_model`, `content_hash`, `indexed_at` per row; `index_build` history |
| Privacy and compliance | Deletion and retention honoured for derived data | Retirement removes vectors from search and replicas; analytics stores query hashes, not raw text; local legal requirements confirmed with the privacy team |

## Runnable Example

The example implements semantic product search for the fictional retailer Larkspur Home: listings are upserted, embedded through an `EmbeddingClient` port (a deterministic hashed bag-of-words stub with a small synonym table, so "couch" matches "sofa"), stored with their model id and content hash, and searched by cosine similarity with category filtering, a minimum score and top-k. It enforces idempotent upserts by content hash, a vector dimension guard, rejection of unsearchable queries (`422`), bounded search parameters (`400`) and the `PENDING`/`INDEXED`/`RETIRED` lifecycle (`409` on illegal transitions), and publishes Spring events named after the Kafka topics above. Eight seeded SKUs are embedded at startup by a backfill runner.

Source: [`examples/ai-engineering/vector-search-and-embeddings`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/ai-engineering/vector-search-and-embeddings)

```bash
cd examples/ai-engineering/vector-search-and-embeddings
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit + API tests
```

Semantic search:

```bash
curl -s -X POST localhost:8080/api/search -H 'Content-Type: application/json' \
  -d '{"query":"small couch for my apartment","topK":3}'
```

```json
{"model":"hashed-bow-v1","candidates":8,"hits":[{"externalId":"SKU-1001","title":"Compact two-seat sofa","category":"furniture","score":0.6299}]}
```

Rule violation (query with no searchable terms):

```bash
curl -s -X POST localhost:8080/api/search -H 'Content-Type: application/json' -d '{"query":"the and of"}'
```

```json
{"type":"about:blank","title":"Unprocessable Entity","status":422,"detail":"Query has no searchable terms after normalisation","instance":"/api/search"}
```

| Class | Package | Responsibility |
|---|---|---|
| `CatalogDocument` | `domain` | JPA entity with text, content hash, model id, vector and lifecycle transitions |
| `DocumentStatus` | `domain` | Lifecycle enum and allowed transitions |
| `VectorConverter` | `domain` | Persists `double[]` as text in H2 |
| `VectorEvents` | `domain` | `DocumentIndexed`, `DocumentRetired`, `SearchPerformed` records |
| `CatalogDocumentRepository` | `repository` | Candidate queries by status, model and category |
| `VectorIndexService` | `service` | Upsert, backfill, search and retire rules |
| `VectorMath` | `service` | Norm and cosine similarity |
| `VectorSearchController` | `api` | REST endpoints |
| `VectorDtos` | `api` | Validated request/response records |
| `ApiExceptionHandler` | `api` | Rule violations to `ProblemDetail` |
| `EmbeddingClient` | `integration` | Embedding model port |
| `HashedEmbeddingClient` | `integration` | Deterministic stub model |
| `PendingDocumentIndexer` | `integration` | Startup backfill of `PENDING` documents |
| `VectorEventListener` | `integration` | Event consumers standing in for Kafka |

## UML Diagrams

### Class Diagram

The controller delegates to `VectorIndexService`, which owns the rules and talks to the repository, the `EmbeddingClient` port and Spring's event publisher; `CatalogDocument` enforces its own lifecycle through `DocumentStatus`.

```mermaid
classDiagram
    class VectorSearchController {
        -VectorIndexService service
        +upsert(String externalId, UpsertDocumentRequest req) ResponseEntity
        +get(String externalId) DocumentResponse
        +retire(String externalId) DocumentResponse
        +search(SearchRequest req) SearchResponse
    }
    class VectorIndexService {
        -CatalogDocumentRepository repository
        -EmbeddingClient embeddingClient
        -ApplicationEventPublisher events
        +upsert(String externalId, String title, String body, String category) UpsertResult
        +indexPending() int
        +search(String query, int topK, double minScore, String category) SearchResult
        +retire(String externalId) CatalogDocument
        +get(String externalId) CatalogDocument
        -embed(CatalogDocument doc) void
    }
    class VectorMath {
        +norm(double[] v)$ double
        +cosine(double[] a, double[] b)$ double
    }
    class CatalogDocumentRepository {
        <<interface>>
        +findByExternalId(String externalId) Optional
        +findByStatus(DocumentStatus status) List
        +findByStatusAndEmbeddingModel(DocumentStatus status, String model) List
        +findByStatusAndEmbeddingModelAndCategory(DocumentStatus status, String model, String category) List
    }
    class CatalogDocument {
        -String externalId
        -String contentHash
        -String embeddingModel
        -double[] embedding
        -DocumentStatus status
        +updateContent(String title, String body, String category) void
        +attachEmbedding(String model, double[] vector, String contentHash, Instant at) void
        +retire() void
        +embeddingText() String
    }
    class DocumentStatus {
        <<enumeration>>
        PENDING
        INDEXED
        RETIRED
        +canMoveTo(DocumentStatus next) boolean
    }
    class EmbeddingClient {
        <<interface>>
        +modelId() String
        +dimensions() int
        +embed(String text) double[]
    }
    class HashedEmbeddingClient
    class DocumentIndexed {
        <<record>>
    }
    class DocumentRetired {
        <<record>>
    }
    class SearchPerformed {
        <<record>>
    }
    class VectorEventListener {
        +onIndexed(DocumentIndexed e) void
        +onRetired(DocumentRetired e) void
        +onSearch(SearchPerformed e) void
    }
    class PendingDocumentIndexer {
        +run(ApplicationArguments args) void
    }
    VectorSearchController --> VectorIndexService
    PendingDocumentIndexer --> VectorIndexService
    VectorIndexService --> CatalogDocumentRepository
    VectorIndexService --> EmbeddingClient
    VectorIndexService ..> VectorMath
    VectorIndexService ..> DocumentIndexed : publishes
    VectorIndexService ..> DocumentRetired : publishes
    VectorIndexService ..> SearchPerformed : publishes
    HashedEmbeddingClient ..|> EmbeddingClient
    CatalogDocumentRepository --> CatalogDocument
    CatalogDocument --> DocumentStatus
    VectorEventListener ..> DocumentIndexed : consumes
    VectorEventListener ..> DocumentRetired : consumes
    VectorEventListener ..> SearchPerformed : consumes
```

### Sequence Diagram (control flow)

One `POST /api/search` request through the code, with the `422` branch when the query has no searchable terms.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as VectorSearchController
    participant Service as VectorIndexService
    participant Embed as HashedEmbeddingClient
    participant Repo as CatalogDocumentRepository
    participant Publisher as ApplicationEventPublisher
    participant Listener as VectorEventListener
    participant Advice as ApiExceptionHandler
    Client->>Controller: POST /api/search
    Controller->>Service: search(query, topK, minScore, category)
    Service->>Embed: embed(query)
    Embed-->>Service: double[] q
    alt norm(q) == 0
        Service-->>Advice: UnsearchableQueryException
        Advice-->>Client: 422 ProblemDetail
    else searchable query
        Service->>Repo: findByStatusAndEmbeddingModel(INDEXED, model)
        Repo-->>Service: candidates
        Service->>Service: cosine, filter minScore, sort, limit topK
        Service->>Publisher: publishEvent(SearchPerformed)
        Publisher->>Listener: onSearch(SearchPerformed)
        Service-->>Controller: SearchResult
        Controller-->>Client: 200 SearchResponse
    end
```

### State Diagram

`CatalogDocument` lifecycle exactly as `DocumentStatus.canMoveTo` allows; `RETIRED` is terminal, so a second retire returns `409`.

```mermaid
stateDiagram-v2
    [*] --> PENDING : new CatalogDocument
    PENDING --> INDEXED : attachEmbedding
    PENDING --> RETIRED : retire
    INDEXED --> PENDING : updateContent
    INDEXED --> RETIRED : retire
    RETIRED --> [*]
```

### Activity Diagram

Decision logic inside `VectorIndexService.search`.

```mermaid
flowchart TD
    A["search(query, topK, minScore, category)"] --> B["q = embeddingClient.embed(query)"]
    B --> C{"VectorMath.norm(q) == 0?"}
    C -->|Yes| D["throw UnsearchableQueryException"]
    C -->|No| E{"category null or blank?"}
    E -->|Yes| F["findByStatusAndEmbeddingModel(INDEXED, model)"]
    E -->|No| G["findByStatusAndEmbeddingModelAndCategory(INDEXED, model, category)"]
    F --> H["score each candidate with VectorMath.cosine"]
    G --> H
    H --> I{"score >= minScore?"}
    I -->|No| J["discard"]
    I -->|Yes| K["keep"]
    K --> L["sort by score desc, then externalId"]
    J --> L
    L --> M["limit topK"]
    M --> N["publishEvent(SearchPerformed)"]
    N --> O["return SearchResult"]
```

## AI Opportunities

1. **Query understanding with an LLM.** Rewrite vague queries ("something for a cold bedroom") into structured filters plus a cleaner search string. *Data:* query logs, category taxonomy. *Risk/control:* the rewrite can drop the shopper's intent or add constraints they never asked for; log original and rewritten queries and evaluate on a labelled set before rollout.
2. **Learned re-ranking.** A cross-encoder or learning-to-rank model re-scores the top 50 vector hits using clicks and purchases. *Data:* click-through and conversion events joined to result lists. *Risk/control:* position bias and popularity feedback loops that bury new or niche products; use counterfactual evaluation and exploration.
3. **Fine-tuned or domain-adapted embeddings.** Train embeddings on Larkspur's own query-product pairs. *Data:* query-click pairs, product text. *Risk/control:* overfitting and a costly full re-index; require offline recall@k gains on a held-out set and a shadow-index comparison before switching.
4. **Automated relevance evaluation.** Use an LLM as a judge to label query-result relevance at scale for regression tests. *Data:* sampled queries and results. *Risk/control:* judge bias and drift; calibrate against human labels regularly and keep humans on a sample.
5. **Duplicate and near-duplicate detection.** Use vector similarity to find duplicate listings from different suppliers. *Data:* catalog embeddings, supplier metadata. *Risk/control:* false merges of genuinely different products; route merges through merchandiser review.

## Common Pitfalls

- **Mixing models.** Upgrading the embedding model and only re-embedding new documents leaves two incompatible spaces in one index; search quality collapses silently. Store the model id and re-embed everything into a new index.
- **No similarity threshold.** k-NN always returns k items. Without a threshold or a fallback, nonsense queries get confident-looking results.
- **Embedding the wrong text.** Including volatile fields (price, stock) causes needless re-embedding; leaving out the title or category loses most of the meaning in short listings.
- **Ignoring chunking.** Embedding a 40-page manual as one vector dilutes its meaning and may exceed the model's input limit; chunk and link chunks to the parent.
- **Assuming ANN is exact.** HNSW and similar indexes are approximate, and adding metadata filters can reduce recall further. Measure recall@k against brute force on a sample, and tune index parameters (for example `ef_search` in pgvector).
- **Forgetting deletion.** Retired or erased items linger in replicas, caches or a separate vector store. Make deletion an event that every copy consumes.
- **Logging raw queries and vectors everywhere.** Both can contain personal data; apply the same classification and retention as the source.
- **Comparing scores across models.** A 0.6 from one model is not a 0.6 from another; recalibrate thresholds after every model change.
- **No offline evaluation set.** Without labelled query-result pairs, nobody can tell whether a change helped. Build a small golden set early.

## Interview Questions

### Junior

1. **What is an embedding?**
   A fixed-length numeric vector produced by a model so that inputs with similar meaning have vectors that are close together, for example by cosine similarity.
2. **Why use cosine similarity rather than comparing words?**
   Cosine similarity compares meaning captured in vectors, so "couch" and "sofa" can match even with no shared words. It also ignores vector length, focusing on direction.
3. **What happens if you search with a query embedded by a different model than the documents?**
   The vectors live in different spaces, so similarities are meaningless, even if the dimension matches. Results look random. Always embed queries and documents with the same model and version.

### Mid-Level

1. **How would you avoid re-embedding unchanged documents?**
   Hash the exact text that gets embedded and store the hash and model id with the vector. On upsert, skip the model call if both match. Exclude volatile fields like price from the embedded text.
2. **What is the difference between exact k-NN and ANN, and when do you need ANN?**
   Exact k-NN compares the query to every vector (accurate, linear cost). ANN indexes such as HNSW or IVF trade a small amount of recall for sub-linear search. ANN becomes necessary when brute force no longer meets the latency budget, which depends on vector count, dimension and hardware.
3. **How do you combine metadata filters with vector search?**
   Either pre-filter (restrict candidates, then rank) or post-filter (rank, then filter). Pre-filtering is accurate but can hurt ANN performance; post-filtering can return fewer than k results when filters are selective. Many engines support filtered ANN; measure recall with your real filters.

### Senior / Architect

1. **Design a zero-downtime embedding model upgrade for a 50-million-document index.**
   Key points: register the new model; build a parallel index (new table/column or new OpenSearch index) via a throttled backfill job; dual-write new and changed documents to both; compare offline metrics and run a shadow or A/B test; switch the read alias; keep the old index for rollback; then delete it. Budget for model rate limits, storage for two indexes, and threshold recalibration.
2. **pgvector in PostgreSQL vs a dedicated vector database or OpenSearch: how do you choose?**
   Key points: data size and growth, latency and QPS targets, need for hybrid keyword search, filtering complexity, transactional consistency with metadata, operational skills, memory cost of the index, managed-service availability, and multi-tenancy. pgvector keeps one system of record and transactions; dedicated engines often scale ANN and hybrid search further at the cost of another system to sync.
3. **How do you guarantee that a deleted customer record is no longer retrievable through vector search across the platform?**
   Key points: a single deletion event keyed by entity id; every index, replica, cache and RAG store consumes it idempotently; chunk-to-parent mapping so all chunks are removed; check that ANN indexes physically drop or tombstone the vectors; backups and their retention policy; an audit trail proving deletion; and verification jobs that search for deleted ids. Legal requirements vary by jurisdiction, so involve the privacy team.

## Further Learning

- Approximate nearest neighbour algorithms: HNSW, IVF and product quantization
- The pgvector extension for PostgreSQL (index types, distance operators, tuning)
- Sentence embedding models and the MTEB (Massive Text Embedding Benchmark)
- Information retrieval evaluation metrics: recall@k, MRR, nDCG
- Hybrid search: BM25 combined with dense vectors, and reciprocal rank fusion
- Chunking strategies for Retrieval-Augmented Generation
- GDPR right to erasure and its implications for derived data
- Amazon OpenSearch Service k-NN and Amazon Bedrock embedding models

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
