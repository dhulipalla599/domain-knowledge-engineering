---
title: "Recommendation Engine"
domain: "AI and LLM Engineering"
generated: '2027-01-01'
author: dhulipalla599
reviewer: naveenks720
example: examples/ai-engineering/recommendation-engine
---

# Recommendation Engine

> **Domain:** AI and LLM Engineering · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** January 01, 2027

> **Runnable code:** [`examples/ai-engineering/recommendation-engine`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/ai-engineering/recommendation-engine)

## Explain It Like I'm Five

Imagine a librarian who remembers that you loved the dinosaur book. Next time you visit, they pull out a few more books about dinosaurs and volcanoes. They don't hand you the one you just finished, or one that is for grown-ups, or five that are almost the same. If you are new, they show you the books most children enjoy. And if you say "please don't keep track of what I read", they listen.

A recommendation engine does the librarian's job for a shop, a bank or a streaming service: it picks a short list for each person, follows the rules, and learns from what they choose.

## Business Overview

A recommendation engine chooses a few items from a large catalog for one person in one place, such as a home page, a basket or an email. This page follows **Juniper Home**, a fictional online shop for home goods.

Why the business cares:

- **Revenue.** Customers can only buy what they find. Good suggestions bring products in front of people who never searched for them.
- **Customer experience.** Relevant lists save time. Suggesting the grinder someone bought last week makes the shop look careless.
- **Risk.** A list can show products that are out of stock, age-restricted or unsuitable. In banking or insurance, a suggestion may count as advice or marketing and carry extra duties.
- **Privacy regulation.** Recommendations usually depend on behavioral data. In the EU and UK, the GDPR governs profiling and gives people rights such as objecting to direct marketing. The EU Digital Services Act also requires online platforms to explain the main parameters of their recommender systems. Other countries and US states have different rules, so get legal advice per market.

In the AI value chain, the engine sits on top of event pipelines, embeddings and vector search. It feeds the storefront, email and, increasingly, shopping assistants built on large language models (LLMs). Its output is a ranked list of real products. An LLM may explain that list, but it should not invent it.

## Real-World Example

Priya Raman shops at Juniper Home and has agreed to personalization.

1. **History.** Priya bought a Burr Coffee Grinder 10 days ago. Since then she has viewed the Gooseneck Kettle and the Espresso Machine.
2. **Request.** She opens the home page. The storefront asks for four products for the placement `HOME_PAGE`.
3. **Taste.** The engine combines the products she touched into one taste vector. The purchase counts more than a view, and older signals count less.
4. **Filtering.** The Espresso Machine is out of stock. The grinder was bought recently. The Whisky Tasting Box is age-restricted, and Priya's age isn't verified. All three are removed.
5. **Ranking.** The kettle scores highest, then the Brewing Scale. House Blend Beans are related too, but two coffee products are already on the list, so the category cap skips them. The Stoneware Mug Set and Cast Iron Skillet fill the last places.
6. **Serving.** The list is stored as a slate with its scores, reasons and model version. Its status is `SERVED`.
7. **Feedback.** Priya sees the list (`VIEWED`), clicks the kettle (`CLICKED`) and buys it within 24 hours (`CONVERTED`). The sale is credited to the slate.
8. **Learning.** The click and purchase join her history. The next slate no longer contains the kettle.

Mateo Silva opens the same page. He has not consented to personalization, so he sees popular products, and his browsing is not used.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Shopper | Useful suggestions and control over their data | Feeling watched, or seeing irrelevant items |
| Merchandiser | Control over what may appear, and a varied list | The model promoting the wrong products |
| Data scientist | Clean feedback and fair experiments | Training on biased or duplicated events |
| Storefront team | A fast, stable API | A slow engine delaying the whole page |
| Privacy officer | Proof that consent is respected | Profiling someone who said no |
| Finance analyst | Honest attribution of sales | Sales counted twice or credited wrongly |

## Use Case Diagram

```mermaid
flowchart LR
    shopper["👤 Shopper"]
    storefront["👤 Storefront team"]
    merch["👤 Merchandiser"]
    scientist["👤 Data scientist"]
    privacy["👤 Privacy officer"]
    finance["👤 Finance analyst"]
    subgraph engine["Recommendation Engine"]
        uc1(["Get recommendations"])
        uc2(["Check consent"])
        uc3(["Apply eligibility rules"])
        uc4(["Serve popular items"])
        uc5(["Record feedback"])
        uc6(["Maintain catalog rules"])
        uc7(["Evaluate a model"])
        uc8(["Inspect a served slate"])
    end
    shopper --> uc1
    shopper --> uc5
    storefront --> uc1
    merch --> uc6
    scientist --> uc7
    privacy --> uc8
    finance --> uc8
    uc1 -.->|include| uc2
    uc1 -.->|include| uc3
    uc4 -.->|extend| uc1
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Get recommendations | Shopper | See relevant products | An ordered slate is stored and returned |
| Check consent | Included step | Decide whether history may be used | Ranking uses history only with consent |
| Apply eligibility rules | Included step | Remove products that must not appear | Every item is in stock and allowed |
| Serve popular items | Extension | Fill the slate when there is no usable history | A useful, non-personalized slate |
| Record feedback | Shopper | React to a slate | The event is counted exactly once |
| Maintain catalog rules | Merchandiser | Set stock, age and repeat-purchase flags | The next slate follows the new flags |
| Evaluate a model | Data scientist | Compare a new model with the live one | A release decision based on metrics |
| Inspect a served slate | Privacy officer, Finance analyst | Explain what was shown and why | Items, reasons, strategy and model version are visible |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Slate | The ordered list of items shown to one person in one placement |
| Placement | Where the list appears, such as the home page or basket |
| Candidate generation | Quickly cutting a large catalog down to a few hundred plausible items |
| Ranking | Carefully ordering those candidates |
| Embedding | A list of numbers describing an item, so that similar items are close together |
| Taste vector | A customer's interests, expressed in the same space as item embeddings |
| Collaborative filtering | Recommending what similar people chose, using behavior and not item content |
| Cold start | A new customer or item with no behavior to learn from |
| Implicit feedback | Signals from behavior, such as clicks, and not from ratings |
| Attribution window | How long after serving a slate an action may be credited to it |
| Position bias | People click the top items more because they are on top, not only because they are better |
| NDCG | A ranking metric that rewards relevant items more when they are near the top |

## Process Flow

The storefront asks for a slate. The engine loads the customer and, only with consent, the recent history. If there is usable history it ranks by similarity blended with popularity. Otherwise it ranks by popularity. In both cases it applies the same stock and age filters and the category cap. It stores the slate before returning it, because feedback and audits need to refer to exactly what was shown.

```mermaid
flowchart TD
    A["Storefront requests a slate"] --> B{"Customer known?"}
    B -- "No" --> X1["Reject: 404"]
    B -- "Yes" --> C{"Consent and usable history?"}
    C -- "Yes" --> D["Build taste vector"]
    C -- "No" --> E["Use popularity"]
    D --> F["Filter stock, age and recent purchases"]
    E --> F
    F --> G["Score, sort and cap each category"]
    G --> H["Store and return slate: SERVED"]
    H --> I{"Feedback received?"}
    I -- "Not before the window closes" --> J["EXPIRED"]
    I -- "Yes" --> K{"Valid for this slate?"}
    K -- "Window closed" --> X2["Reject: 410"]
    K -- "Product not on slate" --> X3["Reject: 422"]
    K -- "Purchase without click" --> X4["Reject: 409"]
    K -- "Yes" --> L["Update slate and publish event"]
    L --> M["Add click or purchase to consented history"]
```

```mermaid
sequenceDiagram
    actor Shopper
    participant Web as Storefront
    participant Rec as Recommendation service
    participant Model as Embedding model
    participant Bus as Event bus
    Shopper->>Web: Open home page
    Web->>Rec: Request 4 products
    Rec->>Rec: Check consent, load history
    Rec->>Model: Embed products
    Model-->>Rec: Vectors
    Rec->>Rec: Filter, rank, diversify
    Rec->>Bus: Slate served
    Rec-->>Web: Slate with reasons
    Web-->>Shopper: Show products
    Shopper->>Web: Click the kettle
    Web->>Rec: Feedback CLICK
    Rec->>Bus: Feedback recorded
    Rec-->>Web: Slate is CLICKED
```

## Business Rules and Edge Cases

The numbers below are Juniper Home's choices, not industry standards.

- **Consent is checked on every request.** Without it, history is not read, used or extended. Checking only when data is collected isn't enough, because people withdraw consent later.
- **Eligibility is a hard rule.** Stock and age filters apply to every strategy, including the popular fallback. Never rely on a model score to keep a restricted product away.
- **Recent purchases are hidden for 90 days**, unless the product is replenishable. Coffee beans may be suggested again at once. A grinder may not.
- **Each category gets at most two items.** Without a cap, one purchase fills the slate with near-duplicates.
- **Short slates are allowed.** If only three products qualify, return three. Don't relax a safety rule to fill a gap. The storefront hides the section when the list is empty.
- **Feedback must match the slate.** A product that was not shown cannot be clicked there (HTTP 422).
- **A purchase needs an earlier click on the same product** (HTTP 409). This is click-through attribution. Some companies also credit views, which gives larger numbers, so agree on the definition with finance.
- **The attribution window is 24 hours.** Later feedback is refused (HTTP 410). The check compares times and does not depend on the clean-up job having run.
- **Retries are normal.** Browsers resend events. The client creates an `eventId`, and the same id is counted once.
- **Events arrive out of order.** A click can arrive before its impression, so a slate may go from `SERVED` straight to `CLICKED`. A late impression is accepted but never moves the slate backwards.
- **A failed model must not break the page.** In production, time out and fall back to popular items.

## From Business to System

| Business concept or step | System component | Data entity | Event |
|---|---|---|---|
| Customer and consent | `RecommendationService` | `Customer` | none |
| Behavior history | `InteractionRepository` | `Interaction` | consumes `recommendation.feedback-recorded` |
| Taste, filtering and ranking | `CandidateRanker`, `EmbeddingClient` | `Product` | none |
| Slate shown to the shopper | `RecommendationService` | `RecommendationSlate`, `SlateItem` | `recommendation.slate-served` |
| Click or purchase | `RecommendationSlate.record` | `Feedback` | `recommendation.feedback-recorded` |
| End of attribution window | `SlateExpiryJob` | `RecommendationSlate` | none |
| Model evaluation | `OfflineEvaluator` | held-out interactions | none |

## Architecture

```mermaid
flowchart LR
    web["Storefront (React)"] --> gw["API gateway"]
    gw --> rec["Recommendation service"]
    rec --> pg[("PostgreSQL + pgvector")]
    rec --> model["Embedding model"]
    rec --> outbox["Outbox relay"]
    outbox --> kafka{{"Apache Kafka"}}
    catalog["Catalog service"] --> kafka
    consent["Consent service"] --> kafka
    kafka --> sync["Profile and catalog consumers"]
    sync --> pg
    kafka --> lake["Data lake (S3)"]
    lake --> train["Training and evaluation"]
    train --> model
```

- **The recommendation service owns slates and feedback.** What was shown and what happened next belong in one transaction boundary.
- **Catalog and consent have other owners.** The engine keeps read-only copies fed by events, so a page load doesn't wait for two more services. The copies can be slightly stale, so the basket checks stock and age again.
- **The model sits behind an interface.** Business rules stay in tested code, and the model can be replaced without touching them.
- **Training is separate from serving.** Heavy batch work can't slow down the storefront.

This is the production design. The runnable example is one process, with in-memory stand-ins for Kafka and the model.

## Data Model

```sql
CREATE TABLE customer (
    id                      TEXT PRIMARY KEY,
    display_name            TEXT NOT NULL,
    personalisation_consent BOOLEAN NOT NULL DEFAULT FALSE,
    adult_verified          BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE product (
    sku            TEXT PRIMARY KEY,
    name           TEXT NOT NULL,
    category       TEXT NOT NULL,
    description    TEXT NOT NULL,
    stock          INT NOT NULL CHECK (stock >= 0),
    age_restricted BOOLEAN NOT NULL DEFAULT FALSE,
    replenishable  BOOLEAN NOT NULL DEFAULT FALSE,
    popularity     DOUBLE PRECISION NOT NULL CHECK (popularity BETWEEN 0 AND 1)
);

CREATE TABLE interaction (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id TEXT NOT NULL REFERENCES customer (id),
    sku         TEXT NOT NULL REFERENCES product (sku),
    type        TEXT NOT NULL CHECK (type IN ('VIEW', 'CLICK', 'PURCHASE')),
    occurred_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_interaction_customer_time ON interaction (customer_id, occurred_at);

CREATE TABLE recommendation_slate (
    id            UUID PRIMARY KEY,
    customer_id   TEXT NOT NULL REFERENCES customer (id),
    placement     TEXT NOT NULL,
    strategy      TEXT NOT NULL CHECK (strategy IN ('PERSONALISED', 'POPULAR')),
    model_version TEXT NOT NULL,
    status        TEXT NOT NULL
        CHECK (status IN ('SERVED', 'VIEWED', 'CLICKED', 'CONVERTED', 'EXPIRED')),
    served_at     TIMESTAMPTZ NOT NULL,
    expires_at    TIMESTAMPTZ NOT NULL,
    version       BIGINT NOT NULL
);
CREATE INDEX idx_slate_open ON recommendation_slate (expires_at)
    WHERE status IN ('SERVED', 'VIEWED', 'CLICKED');

CREATE TABLE recommendation_slate_items (
    recommendation_slate_id UUID NOT NULL REFERENCES recommendation_slate (id),
    position   INT NOT NULL,
    sku        TEXT NOT NULL,
    name       TEXT NOT NULL,
    score      DOUBLE PRECISION NOT NULL,
    reason     TEXT NOT NULL,
    clicked_at TIMESTAMPTZ,
    PRIMARY KEY (recommendation_slate_id, position)
);

CREATE TABLE feedback (
    event_id    UUID PRIMARY KEY,
    slate_id    UUID NOT NULL REFERENCES recommendation_slate (id),
    sku         TEXT NOT NULL,
    type        TEXT NOT NULL CHECK (type IN ('IMPRESSION', 'CLICK', 'PURCHASE')),
    recorded_at TIMESTAMPTZ NOT NULL
);
```

Slate items copy the product name, score and reason, so the record still shows what the customer saw after the catalog changes. In production, add an embedding column with a vector index to `product`, and partition `interaction` by month.

```mermaid
erDiagram
    CUSTOMER ||--o{ INTERACTION : performs
    PRODUCT ||--o{ INTERACTION : receives
    CUSTOMER ||--o{ RECOMMENDATION_SLATE : sees
    RECOMMENDATION_SLATE ||--o{ RECOMMENDATION_SLATE_ITEMS : contains
    RECOMMENDATION_SLATE ||--o{ FEEDBACK : collects
    CUSTOMER {
        text id PK
        boolean personalisation_consent
        boolean adult_verified
    }
    PRODUCT {
        text sku PK
        text category
        int stock
        boolean age_restricted
        boolean replenishable
    }
    INTERACTION {
        bigint id PK
        text customer_id FK
        text sku FK
        text type
        timestamptz occurred_at
    }
    RECOMMENDATION_SLATE {
        uuid id PK
        text customer_id FK
        text strategy
        text model_version
        text status
        timestamptz expires_at
    }
    RECOMMENDATION_SLATE_ITEMS {
        uuid recommendation_slate_id FK
        int position
        text sku
        double score
        timestamptz clicked_at
    }
    FEEDBACK {
        uuid event_id PK
        uuid slate_id FK
        text sku
        text type
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/v1/recommendations` | Create and return a slate |
| `GET` | `/api/v1/recommendations/{slateId}` | Show what was served, with reasons and status |
| `POST` | `/api/v1/recommendations/{slateId}/feedback` | Record an impression, click or purchase |

Creating a slate is a `POST` because every call stores a new record.

Request to `POST /api/v1/recommendations`:

```json
{
  "customerId": "CUST-1001",
  "placement": "HOME_PAGE",
  "limit": 4
}
```

Response, `201 Created` (two of the four items shown):

```json
{
  "slateId": "7ae30ebc-64bb-48e1-b202-cdb9d2c4b501",
  "customerId": "CUST-1001",
  "placement": "HOME_PAGE",
  "strategy": "PERSONALISED",
  "modelVersion": "hashed-bow-v1",
  "status": "SERVED",
  "expiresAt": "2027-01-02T16:10:06.854257311Z",
  "items": [
    {
      "sku": "COF-KTL-02",
      "name": "Gooseneck Kettle",
      "score": 0.716,
      "reason": "Based on items you viewed or bought"
    },
    {
      "sku": "COF-SCL-04",
      "name": "Brewing Scale",
      "score": 0.592,
      "reason": "Based on items you viewed or bought"
    }
  ]
}
```

In production, take the customer id from the access token. A client-supplied id would let one person read suggestions based on another person's behavior.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `recommendation.slate-served` | Recommendation service | Data lake, experiment analysis | `slateId`, `customerId`, `placement`, `strategy`, `modelVersion`, `skus`, `occurredAt` |
| `recommendation.feedback-recorded` | Recommendation service | Profile consumer, data lake, finance reporting | `eventId`, `slateId`, `customerId`, `sku`, `type`, `strategy`, `occurredAt` |

- **Ordering.** Use `customerId` as the message key on both topics. Kafka keeps order only within a partition, and one customer's events must update the profile in order. Order between two topics is never guaranteed.
- **Idempotency.** Kafka consumers should expect repeats. They deduplicate on `eventId` for feedback and `slateId` for served slates.
- **Atomicity.** Write the event to an outbox table in the same transaction as the slate. Otherwise a crash can save one and lose the other.
- **Privacy.** Events contain customer ids. Set retention limits and include the topics and data lake in the erasure process.

## Backend Implementation

> The Java tab is the runnable example's code. The Python tab shows the same logic with FastAPI and SQLAlchemy, and the Node.js tab uses Express with TypeScript.

`RecommendationSlate.record` decides whether feedback may count towards a slate:

=== "Java"

    ```java
    /** Applies feedback, or rejects it if it must not count towards this slate. */
    public void record(FeedbackType type, String sku, Instant now) {
        if (status == SlateStatus.EXPIRED || !now.isBefore(expiresAt)) {
            throw RuleViolationException.slateExpired(id);
        }
        SlateItem item = items.stream().filter(i -> i.getSku().equals(sku)).findFirst()
                .orElseThrow(() -> RuleViolationException.skuNotOnSlate(sku, id));
        if (type == FeedbackType.PURCHASE && !item.wasClicked()) {
            throw RuleViolationException.purchaseWithoutClick(sku);
        }
        if (type == FeedbackType.CLICK) {
            item.markClicked(now);
        }
        // Repeats and late impressions are valid, but never move the slate backwards.
        if (type.target().ordinal() > status.ordinal()) {
            moveTo(type.target());
        }
    }
    ```

=== "Python"

    ```python
    def record(self, type: FeedbackType, sku: str, now: datetime) -> None:
        """Apply feedback, or reject it if it must not count towards this slate."""
        if self.status is SlateStatus.EXPIRED or now >= self.expires_at:
            raise RuleViolation.slate_expired(self.id)
        item = next((i for i in self.items if i.sku == sku), None)
        if item is None:
            raise RuleViolation.sku_not_on_slate(sku, self.id)
        if type is FeedbackType.PURCHASE and item.clicked_at is None:
            raise RuleViolation.purchase_without_click(sku)
        if type is FeedbackType.CLICK and item.clicked_at is None:
            item.clicked_at = now
        # Repeats and late impressions are valid, but never move the slate backwards.
        if type.target.rank > self.status.rank:
            self._move_to(type.target)
    ```

=== "Node.js"

    ```typescript
    record(type: FeedbackType, sku: string, now: Date): void {
      if (this.status === "EXPIRED" || now >= this.expiresAt) {
        throw RuleViolation.slateExpired(this.id);
      }
      const item = this.items.find((i) => i.sku === sku);
      if (!item) throw RuleViolation.skuNotOnSlate(sku, this.id);
      if (type === "PURCHASE" && !item.clickedAt) {
        throw RuleViolation.purchaseWithoutClick(sku);
      }
      if (type === "CLICK") item.clickedAt ??= now;
      // Repeats and late impressions are valid, but never move the slate backwards.
      const target = TARGET_STATUS[type];
      if (STATUS_RANK[target] > STATUS_RANK[this.status]) this.moveTo(target);
    }
    ```

`RecommendationService.recordFeedback` adds the duplicate check, the transaction and the event:

=== "Java"

    ```java
    @Transactional
    public FeedbackResult recordFeedback(UUID slateId, UUID eventId, String sku, FeedbackType type) {
        RecommendationSlate slate = find(slateId);
        if (feedback.existsById(eventId)) {
            return new FeedbackResult(slate, true); // a retry must not count twice
        }
        Instant now = clock.instant();
        slate.record(type, sku, now);
        feedback.save(new Feedback(eventId, slateId, sku, type, now));
        events.publishEvent(new FeedbackRecorded(eventId, slateId, slate.getCustomerId(), sku, type,
                slate.getStrategy(), now));
        return new FeedbackResult(slate, false);
    }
    ```

=== "Python"

    ```python
    def record_feedback(self, slate_id: UUID, event_id: UUID, sku: str,
                        type: FeedbackType) -> FeedbackResult:
        with self.session.begin():
            slate = self.find(slate_id)
            if self.session.get(Feedback, event_id):
                return FeedbackResult(slate, duplicate=True)  # a retry must not count twice
            now = self.clock()
            slate.record(type, sku, now)
            self.session.add(Feedback(event_id=event_id, slate_id=slate_id, sku=sku,
                                      type=type, recorded_at=now))
            self.events.publish(FeedbackRecorded(event_id, slate_id, slate.customer_id,
                                                 sku, type, slate.strategy, now))
            return FeedbackResult(slate, duplicate=False)
    ```

=== "Node.js"

    ```typescript
    async recordFeedback(slateId: string, eventId: string, sku: string, type: FeedbackType) {
      return this.db.transaction(async (tx) => {
        const slate = await this.find(slateId, tx);
        if (await tx.feedback.exists(eventId)) {
          return { slate, duplicate: true }; // a retry must not count twice
        }
        const now = this.clock.now();
        slate.record(type, sku, now);
        await tx.slates.save(slate);
        await tx.feedback.insert({ eventId, slateId, sku, type, recordedAt: now });
        await this.events.publish("recommendation.feedback-recorded", {
          eventId, slateId, customerId: slate.customerId, sku, type,
          strategy: slate.strategy, occurredAt: now,
        }, tx);
        return { slate, duplicate: false };
      });
    }
    ```

The controller endpoint only translates between HTTP and the service:

=== "Java"

    ```java
    @PostMapping("/{slateId}/feedback")
    public FeedbackResponse recordFeedback(@PathVariable UUID slateId, @Valid @RequestBody FeedbackRequest request) {
        var result = service.recordFeedback(slateId, request.eventId(), request.sku(), request.type());
        return new FeedbackResponse(slateId, result.slate().getStatus(), result.duplicate());
    }
    ```

=== "Python"

    ```python
    @router.post("/{slate_id}/feedback")
    def record_feedback(slate_id: UUID, request: FeedbackRequest,
                        service: RecommendationService = Depends(get_service)) -> FeedbackResponse:
        result = service.record_feedback(slate_id, request.event_id, request.sku, request.type)
        return FeedbackResponse(slate_id=slate_id, status=result.slate.status,
                                duplicate=result.duplicate)
    ```

=== "Node.js"

    ```typescript
    router.post("/:slateId/feedback", async (req, res, next) => {
      try {
        const { eventId, sku, type } = feedbackSchema.parse(req.body);
        const { slateId } = req.params;
        const result = await service.recordFeedback(slateId, eventId, sku, type);
        res.json({ slateId, status: result.slate.status, duplicate: result.duplicate });
      } catch (err) {
        next(err); // the error middleware maps RuleViolation to problem+json
      }
    });
    ```

Two identical requests can still pass the duplicate check at the same moment. The `event_id` primary key and the slate's version column stop the second one. The Java example answers it with HTTP 409, and the client retries with the same `eventId`.

Full source: [`examples/ai-engineering/recommendation-engine`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/ai-engineering/recommendation-engine).

## Frontend Screen

The home page section shows the slate, says why the items are there, and reports clicks.

```tsx
import { useEffect, useState } from "react";

type Item = { sku: string; name: string; reason: string };
type Slate = { slateId: string; strategy: "PERSONALISED" | "POPULAR"; items: Item[] };

const API = "/api/v1/recommendations";

function sendFeedback(slateId: string, sku: string, type: "IMPRESSION" | "CLICK") {
  // keepalive lets the request finish after the browser leaves the page
  void fetch(`${API}/${slateId}/feedback`, {
    method: "POST",
    keepalive: true,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ eventId: crypto.randomUUID(), sku, type }),
  }).catch(() => undefined); // tracking must never break shopping
}

export function RecommendedForYou({ customerId }: { customerId: string }) {
  const [slate, setSlate] = useState<Slate | null>(null);

  useEffect(() => {
    const abort = new AbortController();
    fetch(API, {
      method: "POST",
      signal: abort.signal,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ customerId, placement: "HOME_PAGE", limit: 4 }),
    })
      .then((r) => (r.ok ? (r.json() as Promise<Slate>) : null))
      .then((s) => {
        if (abort.signal.aborted) return;
        setSlate(s);
        s?.items.forEach((i) => sendFeedback(s.slateId, i.sku, "IMPRESSION"));
      })
      .catch(() => undefined); // no slate: the section stays hidden
    return () => abort.abort();
  }, [customerId]);

  if (!slate || slate.items.length === 0) return null;

  return (
    <section aria-labelledby="rec-title">
      <h2 id="rec-title">{slate.strategy === "PERSONALISED" ? "Picked for you" : "Popular now"}</h2>
      <p>{slate.items[0].reason}</p>
      <ul>
        {slate.items.map((item) => (
          <li key={item.sku}>
            <a href={`/products/${item.sku}`} onClick={() => sendFeedback(slate.slateId, item.sku, "CLICK")}>
              {item.name}
            </a>
          </li>
        ))}
      </ul>
    </section>
  );
}
```

For simplicity, this reports an impression when the slate loads. A production version uses `IntersectionObserver`, so an item counts as seen only when it is on screen. It also queues failed events and resends them with the same `eventId`.

## Cloud Deployment

| Need | AWS service |
|---|---|
| Run the API and consumers | Amazon EKS, in at least two Availability Zones |
| Slates, history and vectors | Amazon RDS for PostgreSQL with pgvector, Multi-AZ |
| Events | Amazon MSK |
| Training data and model files | Amazon S3 |
| Embedding model | Amazon Bedrock, Amazon SageMaker AI, or a container on EKS |
| Secrets | AWS Secrets Manager |

The database is the most important resource, because it holds personal data and the audit trail:

```hcl
resource "aws_db_instance" "recommendations" {
  identifier                  = "recommendations"
  engine                      = "postgres"
  engine_version              = "16"
  instance_class              = "db.r6g.large"
  allocated_storage           = 100
  max_allocated_storage       = 500
  db_name                     = "recommendations"
  username                    = "rec_admin"
  manage_master_user_password = true
  multi_az                    = true
  storage_encrypted           = true
  kms_key_id                  = aws_kms_key.recommendations.arn
  backup_retention_period     = 14
  deletion_protection         = true
  db_subnet_group_name        = aws_db_subnet_group.private.name
  vpc_security_group_ids      = [aws_security_group.recommendations_db.id]
}
```

- **Security.** Give pods their own IAM role through EKS Pod Identity or IAM roles for service accounts. Keep the database in private subnets. Send the model provider product text, not customer names or ids.
- **Scaling.** Scale the API on CPU or request rate, and consumers on Kafka lag. Precompute product embeddings when the catalog changes, so a page request never waits for the model to embed products.
- **Observability.** Trace each request with OpenTelemetry and export to CloudWatch. Besides latency and errors, chart the fallback rate, empty-slate rate, click-through rate per strategy and model version, and how old the newest profile event is. A broken model often returns HTTP 200 with poor results.

## Non-Functional Requirements

The targets are examples for Juniper Home. Set your own from page budgets and business impact.

| Requirement | Example target | How the design meets it |
|---|---|---|
| Availability | 99.9% per month, and the page works without the engine | Multiple zones, popular fallback, hidden section on error |
| Latency | 95% of slates within 150 ms | Precomputed vectors, local catalog copy, strict model timeout |
| Consistency | Slate and feedback strongly consistent; profile may lag by seconds | One transaction per slate change, profile updated from events |
| Correct counting | Each feedback event counted once | `eventId` primary key and version column |
| Audit | Explain any slate until its retention period ends | Strategy, model version, scores and reasons stored at serving time |
| Privacy | Consent checked on every request; erasure covers all copies | Consent check in `RecommendationService` and `CandidateRanker`, documented retention per store |
| Fairness | No group is systematically shown worse offers | Regular review of results by segment, where the law allows it |

## Runnable Example

The example implements Juniper Home's core flow in Spring Boot: create a slate with consent, eligibility, ranking and diversity rules, then record feedback and learn from it. It uses H2 and a deterministic stub model, so it needs no external service. The stub turns shared words into similar vectors. It doesn't understand meaning, so "mug" and "cup" are unrelated to it.

Source: [`examples/ai-engineering/recommendation-engine`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/ai-engineering/recommendation-engine)

```bash
cd examples/ai-engineering/recommendation-engine
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

Create a slate for Priya:

```bash
curl -s localhost:8080/api/v1/recommendations -H 'Content-Type: application/json' \
  -d '{"customerId":"CUST-1001","placement":"HOME_PAGE","limit":4}'
```

It returns `201` with the `PERSONALISED` slate shown in [APIs](#apis). The products are `COF-KTL-02`, `COF-SCL-04`, `KIT-MUG-06` and `KIT-PAN-07`, in that order.

Now try to credit a purchase that had no click, using your own `slateId`:

```bash
curl -s localhost:8080/api/v1/recommendations/$SLATE/feedback -H 'Content-Type: application/json' \
  -d '{"eventId":"5f0c2a52-6a0e-4c0e-9a44-0b8f6f1f0a01","sku":"COF-KTL-02","type":"PURCHASE"}'
```

It returns `409`:

```json
{
  "type": "about:blank",
  "title": "PURCHASE_WITHOUT_CLICK",
  "status": 409,
  "detail": "Purchase of COF-KTL-02 cannot be attributed: it was never clicked on this slate",
  "instance": "/api/v1/recommendations/7ae30ebc-64bb-48e1-b202-cdb9d2c4b501/feedback"
}
```

| Class | Package | Responsibility |
|---|---|---|
| `RecommendationController` | `api` | REST endpoints |
| `ApiExceptionHandler` | `api` | Maps rule violations to `ProblemDetail` |
| `RecommendationService` | `service` | Transactions, persistence and events |
| `CandidateRanker` | `service` | Filters, scores and diversifies products |
| `OfflineEvaluator` | `service` | Recall@k and NDCG@k for a release gate |
| `EmbeddingClient` | `service` | Interface to the embedding model |
| `RecommendationSlate` | `domain` | Lifecycle and attribution rules |
| `HashedEmbeddingClient` | `integration` | Deterministic model stub |
| `RecommendationEventListener` | `integration` | Stand-in for the Kafka consumers |
| `SlateExpiryJob` | `integration` | Closes overdue slates |

## UML Diagrams

### Class Diagram

The controller calls one service. The service delegates ranking to `CandidateRanker` and feedback rules to `RecommendationSlate`, so both can be tested without a database.

```mermaid
classDiagram
    class RecommendationController {
        +recommend(request) SlateResponse
        +get(slateId) SlateResponse
        +recordFeedback(slateId, request) FeedbackResponse
    }
    class RecommendationService {
        +recommend(customerId, placement, limit) RecommendationSlate
        +recordFeedback(slateId, eventId, sku, type) FeedbackResult
        +find(slateId) RecommendationSlate
        +expireOverdue() int
    }
    class CandidateRanker {
        +rank(customer, catalog, history, limit, now) Ranking
    }
    class EmbeddingClient {
        <<interface>>
        +embed(text) double[]
        +modelVersion() String
    }
    class HashedEmbeddingClient
    class RecommendationSlateRepository {
        <<interface>>
        +findByStatusInAndExpiresAtLessThanEqual(statuses, now) List
    }
    class InteractionRepository {
        <<interface>>
        +findByCustomerIdAndOccurredAtAfter(customerId, since) List
    }
    class FeedbackRepository {
        <<interface>>
    }
    class CustomerRepository {
        <<interface>>
    }
    class ProductRepository {
        <<interface>>
    }
    class RecommendationSlate {
        -UUID id
        -Strategy strategy
        -SlateStatus status
        -Instant expiresAt
        +record(type, sku, now) void
        +expire() void
    }
    class SlateItem {
        -String sku
        -double score
        -String reason
        -Instant clickedAt
    }
    class Customer {
        -String id
        -boolean personalisationConsent
        -boolean adultVerified
    }
    class Product {
        -String sku
        -String category
        -int stock
        +embeddingText() String
    }
    class Interaction {
        -String customerId
        -String sku
        -InteractionType type
        -Instant occurredAt
    }
    class Feedback {
        -UUID eventId
        -UUID slateId
        -FeedbackType type
    }
    class SlateStatus {
        <<enumeration>>
        SERVED
        VIEWED
        CLICKED
        CONVERTED
        EXPIRED
        +canMoveTo(next) boolean
    }
    class FeedbackType {
        <<enumeration>>
        IMPRESSION
        CLICK
        PURCHASE
        +target() SlateStatus
    }
    class SlateServed {
        <<event>>
    }
    class FeedbackRecorded {
        <<event>>
    }
    class RecommendationEventListener {
        +onSlateServed(event) void
        +onFeedbackRecorded(event) void
    }
    class SlateExpiryJob {
        ~run() void
    }
    RecommendationController --> RecommendationService
    SlateExpiryJob --> RecommendationService
    RecommendationService --> CandidateRanker
    RecommendationService --> EmbeddingClient
    RecommendationService --> RecommendationSlateRepository
    RecommendationService --> InteractionRepository
    RecommendationService --> FeedbackRepository
    RecommendationService --> CustomerRepository
    RecommendationService --> ProductRepository
    RecommendationService ..> SlateServed : publishes
    RecommendationService ..> FeedbackRecorded : publishes
    CandidateRanker --> EmbeddingClient
    HashedEmbeddingClient ..|> EmbeddingClient
    RecommendationSlateRepository ..> RecommendationSlate
    InteractionRepository ..> Interaction
    FeedbackRepository ..> Feedback
    CustomerRepository ..> Customer
    ProductRepository ..> Product
    RecommendationSlate *-- SlateItem
    RecommendationSlate --> SlateStatus
    Feedback --> FeedbackType
    FeedbackType --> SlateStatus
    RecommendationEventListener ..> SlateServed : consumes
    RecommendationEventListener ..> FeedbackRecorded : consumes
    RecommendationEventListener --> CustomerRepository
    RecommendationEventListener --> InteractionRepository
```

### Sequence Diagram (control flow)

This follows one feedback request that isn't a repeat. Spring calls the listener synchronously, inside the same transaction. With Kafka, that step would happen later in another process.

```mermaid
sequenceDiagram
    participant Client
    participant C as RecommendationController
    participant S as RecommendationService
    participant R as RecommendationSlateRepository
    participant F as FeedbackRepository
    participant D as RecommendationSlate
    participant P as ApplicationEventPublisher
    participant L as RecommendationEventListener
    participant I as InteractionRepository
    Client->>C: POST feedback
    C->>S: recordFeedback(slateId, eventId, sku, type)
    S->>R: findById(slateId)
    R-->>S: slate
    S->>F: existsById(eventId)
    F-->>S: false
    S->>D: record(type, sku, now)
    alt purchase without click
        D-->>S: RuleViolationException
        S-->>C: exception, transaction rolls back
        C-->>Client: 409 ProblemDetail from ApiExceptionHandler
    else feedback is valid
        D-->>S: status updated
        S->>F: save(feedback)
        S->>P: publishEvent(FeedbackRecorded)
        P->>L: onFeedbackRecorded(event)
        opt consented click or purchase
            L->>I: save(interaction)
        end
        S-->>C: FeedbackResult
        C-->>Client: 200 FeedbackResponse
    end
```

### State Diagram

These are the transitions allowed by `SlateStatus.canMoveTo`. `CONVERTED` and `EXPIRED` are final.

```mermaid
stateDiagram-v2
    [*] --> SERVED
    SERVED --> VIEWED : IMPRESSION
    SERVED --> CLICKED : CLICK before impression
    SERVED --> EXPIRED : window closed
    VIEWED --> CLICKED : CLICK
    VIEWED --> EXPIRED : window closed
    CLICKED --> CONVERTED : PURCHASE
    CLICKED --> EXPIRED : window closed
    CONVERTED --> [*]
    EXPIRED --> [*]
```

### Activity Diagram

This is the decision logic inside `RecommendationSlate.record`. The three rejections are checked before anything changes.

```mermaid
flowchart TD
    A["record(type, sku, now)"] --> B{"EXPIRED or window closed?"}
    B -- "Yes" --> X1["Throw SLATE_EXPIRED"]
    B -- "No" --> C{"Is the SKU on the slate?"}
    C -- "No" --> X2["Throw SKU_NOT_ON_SLATE"]
    C -- "Yes" --> D{"PURCHASE of an unclicked item?"}
    D -- "Yes" --> X3["Throw PURCHASE_WITHOUT_CLICK"]
    D -- "No" --> E{"Type is CLICK?"}
    E -- "Yes" --> F["Mark item as clicked"]
    E -- "No" --> G{"Target status is further along?"}
    F --> G
    G -- "Yes" --> H["Move to target status"]
    G -- "No" --> I["Keep current status"]
```

## AI Opportunities

| Use case | Data it needs | Main risk or control |
|---|---|---|
| **Two-stage learned ranking.** Train a retrieval model and a ranking model on past slates | Served slates with positions, feedback, product features | Position bias: keep some controlled randomization and correct for position in training |
| **Better item embeddings.** Use text and image models so new products work from day one | Product text, images, attributes | Weak catalog text gives weak vectors: evaluate per category before release |
| **Conversational shopping assistant.** An LLM turns "a gift for a coffee lover" into filters and explains the result | The request, the eligible slate, product facts | Invented products or claims: the LLM may only refer to SKUs the engine returned, and the code checks this |
| **Exploration.** Use bandit methods to give new products a fair chance | Real-time feedback, known probability of showing each item | Poor experiences during learning: limit the share of traffic and exclude sensitive placements |
| **Catalog enrichment.** An LLM suggests tags and replenishable flags | Product descriptions, existing taxonomy | Wrong flags affect many customers: a merchandiser approves, and age flags are never set by a model alone |

## Common Pitfalls

- **Treating it as only a model problem.** Most visible failures are rules: out-of-stock items, repeats, restricted products. Put them in tested code outside the model.
- **Optimizing clicks alone.** Clicks reward eye-catching items. Also watch purchases, returns, variety and opt-outs.
- **Not storing what was served.** Without the slate, positions and model version, you can't train properly, explain a result or debug a complaint.
- **Random train and test splits.** Mixing future behavior into training makes offline results look better than they are. Split by time.
- **Different features in training and serving.** If the two paths calculate a feature differently, quality drops quietly. Share the definition.
- **Trusting offline metrics completely.** They only measure reactions to what the old system showed. Use them as a gate, then run an A/B test.
- **Ignoring the feedback loop.** Popular items get shown, clicked and made more popular. Cap categories and explore.
- **Forgetting bots and staff.** Automated traffic can distort popularity. Filter it before training.

## Interview Questions

### Junior

**1. What is the cold start problem, and how would you handle it?**
A new customer or product has no behavior to learn from. For customers, show popular items or ask for preferences. For products, use content such as text and category. The example falls back to popular items.

**2. What is the difference between content-based and collaborative filtering?**
Content-based filtering recommends items similar to those a person liked, using item attributes. Collaborative filtering uses behavior across many people. The first handles new items better. The second can find links that descriptions don't show.

**3. Why does the client send an `eventId` with feedback?**
Networks fail and clients retry. The server stores the id as a primary key and recognizes a repeat, so one click isn't counted twice.

### Mid-Level

**1. Why split the system into candidate generation and ranking?**
A detailed model is too slow to score millions of items per request. A cheap step, such as approximate nearest-neighbor search, finds a few hundred candidates. The expensive ranker then orders only those. The cost is that the ranker can never recover an item the first step missed, so measure the recall of the first step.

**2. Hard filters can empty the result of a vector search. What do you do?**
If you search first and filter later, the nearest items may all be removed. Options are filtering inside the search, fetching more candidates, or keeping separate indexes for large groups. Monitor how often slates are short, and never relax safety filters to fill them.

**3. Offline NDCG went up but online conversion went down. Why might that be?**
Offline data reflects what the old system showed. Other causes are leakage from a random split, different features at serving time, slower responses, or a metric that doesn't match the goal. Check the data and latency first, then analyze the experiment by segment.

### Senior / Architect

**1. Design recommendations for a home page with 50 million products and a 150 ms budget.**
A strong answer covers:

- Precomputed item vectors, approximate nearest-neighbor retrieval and a compact ranker
- A latency budget per step, with timeouts and a cached popular fallback
- Fresh features from a stream, and a clear choice of what is computed in advance
- Eligibility checks at serving time, and again at the basket
- Logging slates asynchronously without losing them, for training and audit

**2. How would you prove that the engine creates value?**
A strong answer covers:

- A/B tests with stable assignment per customer, and a small long-term holdout without personalization
- The difference between attributed sales and extra sales: some customers would have bought anyway
- Guardrail metrics such as returns, latency and opt-outs
- One attribution definition agreed with finance before the test starts

**3. A customer withdraws consent and asks for erasure. What happens in your architecture?**
A strong answer covers:

- Consent checked at request time, so the effect doesn't wait for a batch job
- A consent event that reaches every copy: profiles, caches, topics, data lake and backups
- What may be kept, such as order records, and on which legal basis, which differs by country
- How trained models are handled, for example through scheduled retraining on data that excludes the person
- Evidence that the process finished

## Further Learning

- Matrix factorization and implicit-feedback models
- Two-tower retrieval models and approximate nearest-neighbor indexes such as HNSW
- Learning to rank, including NDCG and counterfactual evaluation
- Multi-armed and contextual bandits
- A/B testing and interleaving for ranking systems
- GDPR rules on profiling and the right to object
- EU Digital Services Act duties on recommender system transparency
- NIST AI Risk Management Framework

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
