# Vector Search and Embeddings (runnable example)

Part of **AI and LLM Engineering** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/ai-engineering/vector-search-and-embeddings.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/ai-engineering/vector-search-and-embeddings.md)

## What this example shows
Semantic product search for the fictional home-goods retailer **Larkspur Home**. Each catalog listing (SKU) is turned into an embedding vector, stored next to the model that produced it, and searched with cosine-similarity k-nearest-neighbour ranking, so a shopper typing "small couch for my apartment" finds the "Compact two-seat sofa".

Business rules enforced (each with a clear HTTP error or outcome):

- **Idempotent indexing by content hash.** Re-sending an unchanged listing returns `UNCHANGED` and never calls the model again; changed text goes back to `PENDING` and is re-embedded (`REEMBEDDED`).
- **One model per vector space.** Every vector records `embeddingModel`; search only compares the query against documents embedded by the same model.
- **Dimension guard.** A vector whose length differs from what the index expects is rejected (`502`), never stored.
- **Unsearchable queries.** A query with no meaningful terms after normalisation (for example only stop words) is rejected with `422`.
- **Bounded search.** `topK` must be 1-50 and `minScore` 0-1 (`400`); hits below `minScore` are dropped rather than padded.
- **Lifecycle** `PENDING -> INDEXED | RETIRED`, `INDEXED -> PENDING | RETIRED`; `RETIRED` is terminal (`409`). Retired SKUs never appear in results.

Domain events (`vector.document-indexed`, `vector.document-retired`, `vector.search-performed`) are published with Spring's `ApplicationEventPublisher` and consumed by `@EventListener`, standing in for Apache Kafka topics. The search event carries a hash of the query, never the raw text.

The embedding model sits behind the `EmbeddingClient` interface. The shipped `HashedEmbeddingClient` is a deterministic hashed bag-of-words with a tiny synonym table (256 dimensions), so the example needs no API key and tests are repeatable.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/ai-engineering/vector-search-and-embeddings
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

On startup `PendingDocumentIndexer` embeds the 8 seeded SKUs from `data.sql`.

## Try it
Semantic search (the word "couch" never appears in the catalog):

```bash
curl -s -X POST localhost:8080/api/search -H 'Content-Type: application/json' \
  -d '{"query":"small couch for my apartment","topK":3}'
```
```json
{"model":"hashed-bow-v1","candidates":8,"hits":[{"externalId":"SKU-1001","title":"Compact two-seat sofa","category":"furniture","score":0.6299}]}
```

Search with a metadata filter (hybrid filtering before ranking):

```bash
curl -s -X POST localhost:8080/api/search -H 'Content-Type: application/json' \
  -d '{"query":"hoover for pet hair","category":"appliances"}'
```
```json
{"model":"hashed-bow-v1","candidates":3,"hits":[{"externalId":"SKU-1003","title":"Cordless stick vacuum","category":"appliances","score":0.5774},{"externalId":"SKU-1008","title":"Robot vacuum with room mapping","category":"appliances","score":0.2887}]}
```

Upsert a listing (send it twice: `201 CREATED`, then `200 UNCHANGED` with no second model call):

```bash
curl -s -X PUT localhost:8080/api/documents/SKU-1009 -H 'Content-Type: application/json' \
  -d '{"title":"Linen loveseat","body":"Two-seat loveseat in oatmeal linen for compact living rooms.","category":"furniture"}'
```
```json
{"externalId":"SKU-1009","title":"Linen loveseat","category":"furniture","status":"INDEXED","embeddingModel":"hashed-bow-v1","dimensions":256,"indexedAt":"2026-12-07T15:05:39.753806837Z","outcome":"CREATED"}
```

Rule violation (no searchable terms, HTTP 422):

```bash
curl -s -X POST localhost:8080/api/search -H 'Content-Type: application/json' -d '{"query":"the and of"}'
```
```json
{"type":"about:blank","title":"Unprocessable Entity","status":422,"detail":"Query has no searchable terms after normalisation","instance":"/api/search"}
```

Rule violation (retire twice, HTTP 409):

```bash
curl -s -X DELETE localhost:8080/api/documents/SKU-1008   # 200, status RETIRED
curl -s -X DELETE localhost:8080/api/documents/SKU-1008
```
```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Document SKU-1008 cannot move from RETIRED to RETIRED","instance":"/api/documents/SKU-1008"}
```

## Project structure

| Class | Package | Responsibility |
|---|---|---|
| `CatalogDocument` | `domain` | JPA entity: listing text, content hash, model id, vector, lifecycle transitions |
| `DocumentStatus` | `domain` | Lifecycle enum `PENDING`, `INDEXED`, `RETIRED` with allowed transitions |
| `VectorConverter` | `domain` | Stores `double[]` as text for H2 (pgvector `vector(n)` in production) |
| `VectorEvents` | `domain` | Event records `DocumentIndexed`, `DocumentRetired`, `SearchPerformed` |
| `CatalogDocumentRepository` | `repository` | Spring Data repository; candidate queries filtered by status, model and category |
| `VectorIndexService` | `service` | Upsert with idempotency and dimension guard, backfill, k-NN search, retire |
| `VectorMath` | `service` | Norm and cosine similarity |
| `VectorSearchController` | `api` | REST endpoints `/api/documents/{externalId}` and `/api/search` |
| `VectorDtos` | `api` | Request/response records with bean validation |
| `ApiExceptionHandler` | `api` | Maps rule violations to RFC 7807 `ProblemDetail` |
| `EmbeddingClient` | `integration` | Port to the embedding model |
| `HashedEmbeddingClient` | `integration` | Deterministic stub model (hashed bag-of-words, 256 dims) |
| `PendingDocumentIndexer` | `integration` | Startup backfill that embeds every `PENDING` document |
| `VectorEventListener` | `integration` | `@EventListener` stand-ins for Kafka consumers |

## From example to production

| Here | Production on the target stack |
|---|---|
| H2, vector stored as comma-separated text, brute-force cosine in Java | PostgreSQL (Amazon RDS / Aurora) with the `pgvector` extension: `vector(n)` column and an HNSW index queried with the `<=>` cosine-distance operator, or a dedicated engine such as Amazon OpenSearch k-NN |
| `HashedEmbeddingClient` | A real embedding model behind `EmbeddingClient` (for example Amazon Bedrock Titan or Cohere embeddings, or a self-hosted sentence-transformer on EKS), with batching, retries, rate limiting and a timeout |
| `ApplicationEventPublisher` + `@EventListener` | Apache Kafka (Amazon MSK) topics `vector.document-indexed`, `vector.document-retired`, `vector.search-performed`, written through a transactional outbox and keyed by `externalId` |
| `PendingDocumentIndexer` at startup | A Kafka consumer on catalog-change events plus a scheduled re-index job for model rollouts (dual-write to a new index, then switch the alias) |
| Logging listeners | Cache eviction, search analytics in a warehouse, zero-result dashboards; OpenTelemetry traces and CloudWatch metrics for embed latency and recall checks |
| No auth | OAuth2 resource server on the API, IAM roles for service accounts (IRSA) on EKS for Bedrock and MSK access |
