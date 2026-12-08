---
title: "Data Lakehouse and Medallion Architecture"
domain: "Data Engineering"
generated: '2026-12-08'
author: dhulipalla599
reviewer: naveenks720
example: examples/data-engineering/data-lakehouse-and-medallion-architecture
---

# Data Lakehouse and Medallion Architecture

> **Domain:** Data Engineering · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 08, 2026

> **Runnable code:** [`examples/data-engineering/data-lakehouse-and-medallion-architecture`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/data-engineering/data-lakehouse-and-medallion-architecture)

## Explain It Like I'm Five

Imagine your family picks apples from a big orchard. First, every apple goes into a big basket exactly as it was picked, leaves, bruises and all, so nothing is ever lost. Next, someone washes the apples, throws out the rotten ones and puts the good ones neatly on a shelf. Finally, the best apples are cut into slices and put on plates, ready to eat at dinner. If someone asks "where did this slice come from?", you can walk back to the shelf and then to the basket and find the very apple.

A data lakehouse with a medallion architecture does the same with business data: a raw basket (Bronze), a clean shelf (Silver) and ready-to-eat plates (Gold) that analysts, dashboards and machine learning models can trust.

## Business Overview

A **data lakehouse** combines the cheap, scalable file storage of a data lake (object storage such as Amazon S3) with the reliability features people used to get only from a data warehouse: ACID transactions, schemas, updates and deletes, and fast SQL. It does this with an **open table format** (Apache Iceberg, Delta Lake or Apache Hudi) layered over Parquet files, plus a catalog that tells every engine where each table lives.

The **medallion architecture** is a layering convention used on top of a lakehouse:

| Layer | Contains | Who uses it |
|---|---|---|
| **Bronze** | Source data exactly as received, append-only, with ingestion metadata | Data engineers, for replay and audit |
| **Silver** | Cleaned, typed, de-duplicated, conformed records | Data scientists, analytics engineers |
| **Gold** | Business-level aggregates and data products (for example daily revenue per store) | Finance, BI dashboards, executives, ML features |

Why the business cares:

- **Revenue:** pricing, replenishment and marketing decisions run on Gold tables. Wrong numbers cost money quietly.
- **Risk and audit:** because Bronze keeps the original data, any reported number can be traced back to the source lines and recomputed. Auditors and regulators in many countries expect financial figures to be reproducible; the exact obligations depend on the jurisdiction and industry (for example public-company reporting controls or retail tax rules).
- **Cost:** one copy of data on object storage serves BI, data science and ML, instead of copying it into several warehouses.
- **Speed of change:** when a rule changes ("returns should be netted on the original sale date"), Silver and Gold can be rebuilt from Bronze instead of asking source systems to resend years of data.

In the Data Engineering value chain the lakehouse sits after **ingestion** (batch extracts, change data capture, streaming) and before **consumption** (BI, reverse ETL, ML feature stores). Data quality checks, orchestration and governance wrap around every layer. The terms "Bronze/Silver/Gold" were popularised by Databricks; other companies use "raw/staging/curated" or "landing/conformed/presentation" for the same idea.

## Real-World Example

**Larkspur Home & Garden** is a fictional retailer with 60 stores. Every night each store's point-of-sale (POS) system exports the day's sale lines as a CSV file to an S3 landing bucket.

1. **00:40.** Store ST-101's export for 7 December lands as `pos-2026-12-07.csv`. It has 12 lines. One line has quantity `two` (a POS bug). One line, `OL-50007`, was sent twice because the cashier corrected the price from 19.99 to 17.99. One line is a return (quantity -1). One line, `OL-49990`, was sold at 21:55 on 6 December but was stuck on an offline till and only arrives now.
2. **02:30.** The nightly pipeline starts run 2 for batch `pos-2026-12-07`. It first checks the batch has not already been ingested.
3. **Bronze.** All 12 lines are stored exactly as received, with run id, line number and ingestion time. Nothing is parsed or dropped yet.
4. **Silver.** Each line is parsed and validated. The `two` line is rejected with reason `BAD_QUANTITY` and stays in Bronze. The two `OL-50007` lines collapse to one (the later, corrected line wins). The return is kept as a negative amount. 10 clean lines are upserted into Silver.
5. **Quality gate.** 1 of 12 lines was rejected (8.3%), under Larkspur's 10% threshold, so the batch may continue.
6. **Gold.** The batch touched two business dates, 6 and 7 December, so both days are rebuilt from Silver. ST-101 on 6 December changes from 102.50 to 120.48 because of the late line.
7. **Publish.** A `lakehouse.gold.published` event tells the BI tool to refresh the revenue dashboard. **Dana Whitfield**, a finance analyst, opens it at 08:00 and sees correct numbers for both days.
8. **Next night** a corrupted file arrives with 3 bad lines out of 8 (37.5%). The quality gate fails the run, Silver and Gold are untouched, and **Priya Raman**, the on-call data engineer, is alerted. Bronze still holds the file, so once the store fixes the export it is resubmitted under a new batch id.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Store operations (data producer) | A simple way to deliver daily POS files | Being blamed for "bad numbers" they cannot see |
| Data engineer (pipeline owner) | Replayable, observable, idempotent pipelines | Silent duplicates, 3 a.m. pages, unrecoverable data |
| Finance / BI analyst | Trusted Gold tables on time every morning | Revenue that changes without explanation |
| Data scientist | Clean Silver history for models | Leakage and undocumented filters |
| Data steward / governance | Lineage, access control, retention | Personal data copied into every layer |
| Auditor | Ability to trace a reported figure to source | Numbers that cannot be reproduced |
| Platform / FinOps | Predictable storage and compute cost | Small-file explosions and runaway clusters |

## Use Case Diagram

```mermaid
flowchart LR
    store["👤 Store POS system"]
    engineer["👤 Data engineer"]
    analyst["👤 Finance analyst"]
    scientist["👤 Data scientist"]
    auditor["👤 Auditor"]
    scheduler["👤 Scheduler"]
    subgraph Lakehouse["Larkspur Lakehouse"]
        uc1(["Land source file"])
        uc2(["Run medallion batch"])
        uc3(["Ingest to Bronze"])
        uc4(["Refine to Silver"])
        uc5(["Enforce quality gate"])
        uc6(["Publish Gold aggregates"])
        uc7(["Inspect rejected rows"])
        uc8(["Query Gold revenue"])
        uc9(["Trace figure to source"])
    end
    store --> uc1
    scheduler --> uc2
    engineer --> uc2
    engineer --> uc7
    analyst --> uc8
    scientist --> uc4
    auditor --> uc9
    uc2 -.->|include| uc3
    uc2 -.->|include| uc4
    uc2 -.->|include| uc5
    uc2 -.->|include| uc6
    uc7 -.->|extend| uc5
    uc9 -.->|include| uc3
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Land source file | Store POS system | Deliver the day's sale lines | File is in the landing zone |
| Run medallion batch | Scheduler or data engineer | Move one batch through all layers | Run ends `GOLD_PUBLISHED` |
| Ingest to Bronze | Pipeline | Keep the raw data forever | Every line stored as received |
| Refine to Silver | Pipeline (used by data scientist) | Clean, typed, de-duplicated records | Valid lines upserted by business key |
| Enforce quality gate | Pipeline | Stop bad batches before they reach consumers | Batch passes, or fails with a clear reason |
| Publish Gold aggregates | Pipeline | Business-ready daily revenue | Affected business dates rebuilt |
| Inspect rejected rows | Data engineer | Understand why lines or batches failed | List of lines with reject reasons |
| Query Gold revenue | Finance analyst | See revenue per store per day | Trusted numbers on the dashboard |
| Trace figure to source | Auditor | Prove a reported number | Gold row → Silver lines → Bronze lines → file |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Data lake | Cheap object storage holding files of any shape, with little structure enforced |
| Data warehouse | Structured, SQL-first analytical database with strong schemas |
| Lakehouse | Lake storage plus warehouse-style tables (ACID, schema, SQL) via an open table format |
| Open table format | Metadata layer (Iceberg, Delta Lake, Hudi) that turns Parquet files into transactional tables |
| Bronze / Silver / Gold | Raw / cleaned / business-ready layers of the medallion architecture |
| Landing zone | Where source files arrive before Bronze ingestion |
| Batch id | Identifier of one delivery; the unit of idempotency |
| Business date | The day a sale belongs to for reporting, not the day it was processed |
| Late-arriving data | Records that arrive after their business date was already published |
| Upsert / MERGE | Insert new rows and update existing rows by key in one operation |
| Partition overwrite | Replace all rows of one partition (for example one date) atomically |
| Time travel | Querying a table as it was at an earlier snapshot |

## Process Flow

Files land in the landing zone. The orchestrator starts a run for a batch id. If the batch was already ingested the request is refused. Otherwise every line is appended to Bronze. Each Bronze line is then parsed and validated; bad lines are tagged with a reject reason and stay in Bronze. If too many lines are rejected the run fails and nothing downstream changes. Otherwise the valid lines are upserted into Silver, and every business date the batch touched is rebuilt in Gold. Finally an event tells consumers new Gold data is ready.

```mermaid
flowchart TD
    A["File lands in landing zone"] --> B{"Batch id already ingested?"}
    B -- yes --> B1["Reject: 409 duplicate batch"]
    B -- no --> C{"File exists?"}
    C -- no --> C1["Reject: 404 file not found"]
    C -- yes --> D["Append all lines to Bronze"]
    D --> E["Parse and validate each line"]
    E --> F["Tag bad lines with reject reason"]
    F --> G{"Reject rate over 10% or file empty?"}
    G -- yes --> G1["Run FAILED, Silver and Gold unchanged"]
    G1 --> G2["Alert data engineer"]
    G -- no --> H["De-duplicate and upsert Silver"]
    H --> I["Find business dates touched"]
    I --> J["Rebuild Gold for each date"]
    J --> K["Publish gold.published event"]
    K --> L["BI dashboard refreshes"]
```

```mermaid
sequenceDiagram
    participant POS as Store POS
    participant S3 as Landing zone
    participant Orch as Orchestrator
    participant Pipe as Pipeline service
    participant Lake as Lakehouse tables
    participant Bus as Kafka
    participant BI as BI dashboard
    POS->>S3: Upload pos-2026-12-07.csv
    Orch->>Pipe: Run batch pos-2026-12-07
    Pipe->>Lake: Append 12 lines to Bronze
    Pipe->>Bus: lakehouse.bronze.ingested
    Pipe->>Lake: Upsert 10 lines into Silver
    Pipe->>Bus: lakehouse.silver.refined
    Pipe->>Lake: Rebuild Gold for 2026-12-06 and 2026-12-07
    Pipe->>Bus: lakehouse.gold.published
    Bus->>BI: Refresh revenue dashboard
```

## Business Rules and Edge Cases

- **Idempotency by batch.** Orchestrators retry. A batch id must be ingested once; a retry of a successful batch must be refused or be a no-op, never a second copy. Enforce it with a unique constraint, not only an "exists" check, because two retries can race.
- **Bronze is append-only and untouched.** Never "fix" Bronze. Corrections arrive as new data and flow through Silver. Otherwise you lose the ability to replay and audit.
- **Validate after Bronze, not before.** If you validate before storing, rejected data disappears and you cannot prove what the source sent.
- **Quality gate before publishing.** A batch with too many bad lines (Larkspur uses more than 10%) or with no lines at all must not reach Silver or Gold. The threshold is a business decision and differs per feed.
- **De-duplicate by business key.** Sources resend lines after corrections. Decide the winner explicitly (latest in file, latest by source timestamp, or highest source sequence number) and document it.
- **Late-arriving data.** A sale from yesterday can arrive today. Gold must rebuild every business date the batch touched, not only "today", or yesterday's revenue stays wrong forever.
- **Partition overwrite, not append, in Gold.** Rebuilding a date must replace that date's rows atomically; appending double counts on every re-run.
- **Business date and time zone.** A sale at 23:30 local time may be the next day in UTC. Production systems derive the business date from the store's local time zone (and sometimes a retail calendar such as 4-4-5 weeks). The runnable example uses UTC for simplicity.
- **Money.** Use exact decimals, never floating point. Returns are negative amounts on the date of the return unless finance says otherwise; agree this rule with finance before building Gold.
- **Currency.** Mixing currencies in one revenue sum is wrong. Either reject unsupported currencies (as the example does) or convert with an agreed, dated FX rate stored alongside the result.
- **Partial failure.** If Silver commits and Gold fails, consumers see inconsistent layers. Make each layer write atomic and record run status so a re-run can resume or redo safely.
- **Personal data and deletion requests.** Where privacy laws give people a right to erasure (for example GDPR in the EU/UK), personal data in Bronze must still be deletable. Keep personal data out of POS sale lines where possible, or plan for row-level deletes and snapshot expiry in the table format.
- **Schema drift.** A renamed or new column must not silently shift values. Check the header against a contract before parsing.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Store delivers file | `LandingZone` (S3 in production) | Source CSV | (S3 notification) |
| Start nightly batch | `NightlyIngestScheduler`, `PipelineController` | `pipeline_run` | — |
| Refuse duplicate batch | `MedallionPipelineService.runBatch` | `pipeline_run.batch_id` (unique) | — |
| Keep raw data | `MedallionPipelineService` Bronze step | `bronze_sales_record` | `lakehouse.bronze.ingested` |
| Clean and validate lines | `SilverRefiner` | `bronze_sales_record.reject_reason` | — |
| Stop bad batches | `MedallionPipelineService.qualityGate` | `pipeline_run.status = FAILED` | `lakehouse.run.failed` |
| Trusted sale lines | Silver upsert | `silver_sale` | `lakehouse.silver.refined` |
| Daily revenue per store | `rebuildGold` | `gold_daily_store_sales` | `lakehouse.gold.published` |
| Investigate rejects | `GET /api/pipeline/runs/{id}/rejects` | `bronze_sales_record` | — |
| Refresh dashboards / alert on-call | `LakehouseEventListener` | — | consumes all `lakehouse.*` |

## Architecture

```mermaid
flowchart LR
    POS["Store POS systems"] --> S3L["S3 landing bucket"]
    S3L -->|"object created"| ORCH["Orchestrator (Airflow or CronJob)"]
    ORCH --> PIPE["Pipeline service (Spring Boot on EKS)"]
    UI["Pipeline console (React)"] --> API["Pipeline API"]
    API --> PIPE
    PIPE --> SPARK["Spark jobs on EKS"]
    SPARK --> BRZ["Bronze tables (Iceberg on S3)"]
    SPARK --> SLV["Silver tables (Iceberg on S3)"]
    SPARK --> GLD["Gold tables (Iceberg on S3)"]
    BRZ --- CAT["Glue Data Catalog"]
    SLV --- CAT
    GLD --- CAT
    PIPE --> PG[("PostgreSQL run metadata")]
    PIPE --> KAFKA["Kafka (MSK) lakehouse topics"]
    KAFKA --> BIREF["BI refresh consumer"]
    KAFKA --> ALERT["Alerting consumer"]
    ATH["Athena or Trino"] --> CAT
    BI["BI dashboards"] --> ATH
```

Service boundaries:

- **Pipeline service** is the control plane: it owns run state, idempotency, quality gates and events. It is small, stateless and transactional, so it lives with the rest of the Spring Boot estate and uses PostgreSQL.
- **Spark jobs** are the data plane: they move large volumes between Bronze, Silver and Gold. They scale independently and are restarted by the control plane, so they never own business state.
- **Lakehouse tables** are shared storage registered in one catalog, so any engine (Spark, Athena, Trino) reads the same tables without copies.
- **Consumers** react to Kafka events instead of polling tables, which keeps BI refresh and alerting decoupled from pipeline code.

In the runnable example the data plane is collapsed into the Spring Boot service and H2, so it runs with no infrastructure.

## Data Model

```sql
CREATE TABLE pipeline_run (
    id              BIGSERIAL PRIMARY KEY,
    batch_id        VARCHAR(64)  NOT NULL UNIQUE,
    source_file     VARCHAR(255) NOT NULL,
    status          VARCHAR(20)  NOT NULL
                    CHECK (status IN ('STARTED','BRONZE_LOADED','SILVER_LOADED','GOLD_PUBLISHED','FAILED')),
    bronze_rows     INT NOT NULL DEFAULT 0,
    silver_rows     INT NOT NULL DEFAULT 0,
    rejected_rows   INT NOT NULL DEFAULT 0,
    gold_rows       INT NOT NULL DEFAULT 0,
    failure_reason  VARCHAR(500),
    started_at      TIMESTAMPTZ NOT NULL,
    finished_at     TIMESTAMPTZ
);

CREATE TABLE bronze_sales_record (
    id             BIGSERIAL PRIMARY KEY,
    run_id         BIGINT NOT NULL REFERENCES pipeline_run(id),
    line_no        INT NOT NULL,
    raw_line       VARCHAR(1000) NOT NULL,
    ingested_at    TIMESTAMPTZ NOT NULL,
    reject_reason  VARCHAR(40),
    UNIQUE (run_id, line_no)
);

CREATE TABLE silver_sale (
    order_line_id  VARCHAR(40) PRIMARY KEY,
    store_id       VARCHAR(20) NOT NULL,
    sku            VARCHAR(40) NOT NULL,
    quantity       INT NOT NULL CHECK (quantity <> 0),
    unit_price     NUMERIC(12,2) NOT NULL CHECK (unit_price >= 0),
    amount         NUMERIC(14,2) NOT NULL,
    sold_at        TIMESTAMPTZ NOT NULL,
    business_date  DATE NOT NULL,
    source_run_id  BIGINT NOT NULL REFERENCES pipeline_run(id)
);
CREATE INDEX ix_silver_sale_business_date ON silver_sale (business_date);

CREATE TABLE gold_daily_store_sales (
    id                   BIGSERIAL PRIMARY KEY,
    business_date        DATE NOT NULL,
    store_id             VARCHAR(20) NOT NULL,
    net_revenue          NUMERIC(16,2) NOT NULL,
    units_sold           BIGINT NOT NULL,
    order_lines          BIGINT NOT NULL,
    refreshed_by_run_id  BIGINT NOT NULL REFERENCES pipeline_run(id),
    UNIQUE (business_date, store_id)
);
```

In production the three data layers are Iceberg or Delta tables on S3 (Silver partitioned by `business_date`), and only `pipeline_run` stays in PostgreSQL. The DDL above is the same logical model.

```mermaid
erDiagram
    PIPELINE_RUN ||--o{ BRONZE_SALES_RECORD : "lands"
    PIPELINE_RUN ||--o{ SILVER_SALE : "last wrote"
    PIPELINE_RUN ||--o{ GOLD_DAILY_STORE_SALES : "refreshed"
    PIPELINE_RUN {
        bigint id PK
        string batch_id UK
        string status
        int bronze_rows
        int rejected_rows
    }
    BRONZE_SALES_RECORD {
        bigint id PK
        bigint run_id FK
        int line_no
        string raw_line
        string reject_reason
    }
    SILVER_SALE {
        string order_line_id PK
        string store_id
        decimal amount
        date business_date
        bigint source_run_id FK
    }
    GOLD_DAILY_STORE_SALES {
        bigint id PK
        date business_date
        string store_id
        decimal net_revenue
        bigint refreshed_by_run_id FK
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/pipeline/runs` | Run one batch through Bronze, Silver and Gold |
| GET | `/api/pipeline/runs` | List runs, newest first, with metrics |
| GET | `/api/pipeline/runs/{id}` | One run's status and metrics |
| GET | `/api/pipeline/runs/{id}/rejects` | Rejected Bronze lines with reasons |
| GET | `/api/gold/daily-store-sales?date=YYYY-MM-DD` | Gold revenue per store for one business date |

Request:

```json
POST /api/pipeline/runs
{
  "batchId": "pos-2026-12-07",
  "sourceFile": "pos-2026-12-07.csv"
}
```

Response `201 Created`:

```json
{
  "id": 2,
  "batchId": "pos-2026-12-07",
  "sourceFile": "pos-2026-12-07.csv",
  "status": "GOLD_PUBLISHED",
  "bronzeRows": 12,
  "silverRows": 10,
  "rejectedRows": 1,
  "goldRows": 4,
  "failureReason": null,
  "startedAt": "2026-12-08T02:30:00.112Z",
  "finishedAt": "2026-12-08T02:30:00.164Z"
}
```

Errors are RFC 9457 `ProblemDetail` bodies: 400 invalid request, 404 unknown file or run, 409 duplicate batch, 422 quality gate failed.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `lakehouse.bronze.ingested` | Pipeline service | Lineage / catalog service | `runId`, `batchId`, `rows` |
| `lakehouse.silver.refined` | Pipeline service | Data science feature jobs, data quality dashboard | `runId`, `batchId`, `validRows`, `rejectedRows` |
| `lakehouse.gold.published` | Pipeline service | BI refresh, reverse ETL, downstream data products | `runId`, `batchId`, `businessDates`, `goldRows` |
| `lakehouse.run.failed` | Pipeline service | Alerting (on-call), data producer notifications | `runId`, `batchId`, `reason` |

Ordering and idempotency:

- Key every message by `batchId` so all events of one run go to the same partition and arrive in order.
- Consumers must be idempotent: Kafka delivers at least once, so a `gold.published` for the same `runId` can arrive twice. Refreshing a dashboard twice is harmless; incrementing a counter twice is not.
- Publish after the table commit succeeds. In production use a transactional outbox in PostgreSQL (written in the same transaction as `pipeline_run`) and relay it to Kafka, so an event never announces data that was rolled back.
- `businessDates` tells consumers exactly which partitions changed, including late-arriving days.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3); the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS + TypeORM to show the same logic.

The key business rules (idempotent batch, Bronze first, quality gate, Silver upsert, Gold rebuild of every touched date) live in `MedallionPipelineService.runBatch` and `qualityGate`. Full source: [`MedallionPipelineService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/data-engineering/data-lakehouse-and-medallion-architecture/src/main/java/com/dke/data_engineering/data_lakehouse_and_medallion_architecture/service/MedallionPipelineService.java).

=== "Java"

    ```java
        /** Failed runs are committed (noRollbackFor) so Bronze and the metrics survive for replay. */
        @Transactional(noRollbackFor = LakehouseException.class)
        public PipelineRun runBatch(String batchId, String sourceFile) {
            runs.findByBatchId(batchId).ifPresent(existing -> {
                throw new LakehouseException(HttpStatus.CONFLICT,
                        "Batch " + batchId + " was already ingested by run " + existing.getId());
            });
            List<String> lines = landingZone.readLines(sourceFile);
            Instant now = clock.instant();
            PipelineRun run = runs.save(PipelineRun.start(batchId, sourceFile, now));

            // Bronze: land every line exactly as received, before any parsing.
            List<BronzeRecord> bronze = new ArrayList<>();
            for (int i = 0; i < lines.size(); i++) {
                bronze.add(new BronzeRecord(run.getId(), i + 1, lines.get(i), now));
            }
            bronzeRepo.saveAll(bronze);
            run.bronzeLoaded(bronze.size());
            events.publishEvent(new BronzeIngested(run.getId(), batchId, bronze.size()));

            // Silver: type, validate and de-duplicate by order_line_id (the last line in the file wins).
            Map<String, SilverSale> valid = new LinkedHashMap<>();
            int rejected = 0;
            for (BronzeRecord record : bronze) {
                SilverRefiner.Refined refined = refiner.refine(record.getRawLine(), now);
                if (refined.rejected()) {
                    record.reject(refined.rejectReason());
                    rejected++;
                } else {
                    valid.put(refined.sale().getOrderLineId(), refined.sale().fromRun(run.getId()));
                }
            }

            Optional<String> gateFailure = qualityGate(bronze.size(), rejected, maxRejectRate);
            if (gateFailure.isPresent()) {
                run.fail(gateFailure.get(), rejected, clock.instant());
                events.publishEvent(new PipelineRunFailed(run.getId(), batchId, gateFailure.get()));
                throw new LakehouseException(HttpStatus.UNPROCESSABLE_ENTITY,
                        gateFailure.get() + "; Silver and Gold unchanged (run " + run.getId() + ")");
            }
            silverRepo.saveAll(valid.values()); // upsert: a resent order line replaces the old version
            run.silverLoaded(valid.size(), rejected);
            events.publishEvent(new SilverRefined(run.getId(), batchId, valid.size(), rejected));

            // Gold: rebuild every business date this batch touched, including late-arriving days.
            List<LocalDate> dates = new ArrayList<>(new TreeSet<>(
                    valid.values().stream().map(SilverSale::getBusinessDate).toList()));
            int goldRows = 0;
            for (LocalDate date : dates) {
                goldRows += rebuildGold(date, run.getId());
            }
            run.goldPublished(goldRows, clock.instant());
            events.publishEvent(new GoldPublished(run.getId(), batchId, dates, goldRows));
            return run;
        }

        /** Empty batches and batches with too many rejected rows must not reach Silver or Gold. */
        static Optional<String> qualityGate(int totalRows, int rejectedRows, double maxRejectRate) {
            if (totalRows == 0) {
                return Optional.of("Quality gate: source file has no data rows");
            }
            double rate = (double) rejectedRows / totalRows;
            if (rate > maxRejectRate) {
                return Optional.of("Quality gate: %d of %d rows rejected (%.1f%% > %.1f%%)"
                        .formatted(rejectedRows, totalRows, rate * 100, maxRejectRate * 100));
            }
            return Optional.empty();
        }
    ```

=== "Python"

    ```python
    def run_batch(self, batch_id: str, source_file: str) -> PipelineRun:
        existing = self.runs.find_by_batch_id(batch_id)
        if existing:
            raise LakehouseError(409, f"Batch {batch_id} was already ingested by run {existing.id}")
        lines = self.landing_zone.read_lines(source_file)
        now = self.clock.now()
        run = self.runs.save(PipelineRun.start(batch_id, source_file, now))

        # Bronze: land every line exactly as received, before any parsing.
        bronze = [BronzeRecord(run.id, i + 1, line, now) for i, line in enumerate(lines)]
        self.bronze_repo.save_all(bronze)
        run.bronze_loaded(len(bronze))
        self.events.publish(BronzeIngested(run.id, batch_id, len(bronze)))

        # Silver: type, validate and de-duplicate by order_line_id (the last line in the file wins).
        valid: dict[str, SilverSale] = {}
        rejected = 0
        for record in bronze:
            refined = self.refiner.refine(record.raw_line, now)
            if refined.rejected:
                record.reject(refined.reject_reason)
                rejected += 1
            else:
                valid[refined.sale.order_line_id] = refined.sale.from_run(run.id)

        gate_failure = quality_gate(len(bronze), rejected, self.max_reject_rate)
        if gate_failure:
            run.fail(gate_failure, rejected, self.clock.now())
            self.session.commit()  # failed runs are committed so Bronze and the metrics survive for replay
            self.events.publish(PipelineRunFailed(run.id, batch_id, gate_failure))
            raise LakehouseError(422, f"{gate_failure}; Silver and Gold unchanged (run {run.id})")
        self.silver_repo.save_all(valid.values())  # upsert: a resent order line replaces the old version
        run.silver_loaded(len(valid), rejected)
        self.events.publish(SilverRefined(run.id, batch_id, len(valid), rejected))

        # Gold: rebuild every business date this batch touched, including late-arriving days.
        dates = sorted({s.business_date for s in valid.values()})
        gold_rows = sum(self._rebuild_gold(d, run.id) for d in dates)
        run.gold_published(gold_rows, self.clock.now())
        self.session.commit()
        self.events.publish(GoldPublished(run.id, batch_id, dates, gold_rows))
        return run


    def quality_gate(total_rows: int, rejected_rows: int, max_reject_rate: float) -> str | None:
        """Empty batches and batches with too many rejected rows must not reach Silver or Gold."""
        if total_rows == 0:
            return "Quality gate: source file has no data rows"
        rate = rejected_rows / total_rows
        if rate > max_reject_rate:
            return (f"Quality gate: {rejected_rows} of {total_rows} rows rejected "
                    f"({rate * 100:.1f}% > {max_reject_rate * 100:.1f}%)")
        return None
    ```

=== "Node.js"

    ```typescript
    // Failed runs are committed so Bronze and the metrics survive for replay.
    async runBatch(batchId: string, sourceFile: string): Promise<PipelineRun> {
      return this.dataSource.transaction(async (tx) => {
        const existing = await tx.findOneBy(PipelineRun, { batchId });
        if (existing) {
          throw new LakehouseException(409, `Batch ${batchId} was already ingested by run ${existing.id}`);
        }
        const lines = await this.landingZone.readLines(sourceFile);
        const now = this.clock.now();
        const run = await tx.save(PipelineRun.start(batchId, sourceFile, now));

        // Bronze: land every line exactly as received, before any parsing.
        const bronze = lines.map((line, i) => new BronzeRecord(run.id, i + 1, line, now));
        await tx.save(bronze);
        run.bronzeLoaded(bronze.length);
        this.events.emit('lakehouse.bronze.ingested', { runId: run.id, batchId, rows: bronze.length });

        // Silver: type, validate and de-duplicate by order_line_id (the last line in the file wins).
        const valid = new Map<string, SilverSale>();
        let rejected = 0;
        for (const record of bronze) {
          const refined = this.refiner.refine(record.rawLine, now);
          if (refined.rejectReason) {
            record.reject(refined.rejectReason);
            rejected++;
          } else {
            valid.set(refined.sale.orderLineId, refined.sale.fromRun(run.id));
          }
        }

        const gateFailure = qualityGate(bronze.length, rejected, this.maxRejectRate);
        if (gateFailure) {
          run.fail(gateFailure, rejected, this.clock.now());
          await tx.save([run, ...bronze]); // commit the failed run, then report it
          this.events.emit('lakehouse.run.failed', { runId: run.id, batchId, reason: gateFailure });
          return Promise.reject(new LakehouseException(422,
            `${gateFailure}; Silver and Gold unchanged (run ${run.id})`));
        }
        await tx.save([...valid.values()]); // upsert: a resent order line replaces the old version
        run.silverLoaded(valid.size, rejected);
        this.events.emit('lakehouse.silver.refined', { runId: run.id, batchId, validRows: valid.size, rejectedRows: rejected });

        // Gold: rebuild every business date this batch touched, including late-arriving days.
        const dates = [...new Set([...valid.values()].map((s) => s.businessDate))].sort();
        let goldRows = 0;
        for (const date of dates) goldRows += await this.rebuildGold(tx, date, run.id);
        run.goldPublished(goldRows, this.clock.now());
        await tx.save([run, ...bronze]);
        this.events.emit('lakehouse.gold.published', { runId: run.id, batchId, businessDates: dates, goldRows });
        return run;
      });
    }

    export function qualityGate(totalRows: number, rejectedRows: number, maxRejectRate: number): string | null {
      if (totalRows === 0) return 'Quality gate: source file has no data rows';
      const rate = rejectedRows / totalRows;
      if (rate > maxRejectRate) {
        return `Quality gate: ${rejectedRows} of ${totalRows} rows rejected ` +
          `(${(rate * 100).toFixed(1)}% > ${(maxRejectRate * 100).toFixed(1)}%)`;
      }
      return null;
    }
    ```

The controller endpoint that calls it ([`PipelineController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/data-engineering/data-lakehouse-and-medallion-architecture/src/main/java/com/dke/data_engineering/data_lakehouse_and_medallion_architecture/api/PipelineController.java)):

=== "Java"

    ```java
        @PostMapping("/pipeline/runs")
        @ResponseStatus(HttpStatus.CREATED)
        public RunResponse runBatch(@Valid @RequestBody RunRequest request) {
            return RunResponse.from(pipeline.runBatch(request.batchId(), request.sourceFile()));
        }
    ```

=== "Python"

    ```python
    class RunRequest(BaseModel):
        batch_id: str = Field(alias="batchId", pattern=r"^[A-Za-z0-9._-]{3,64}$")
        source_file: str = Field(alias="sourceFile", pattern=r"^[A-Za-z0-9._-]+\.csv$")


    @router.post("/api/pipeline/runs", status_code=201, response_model=RunResponse)
    def run_batch(request: RunRequest, pipeline: MedallionPipelineService = Depends(get_pipeline)):
        return RunResponse.from_run(pipeline.run_batch(request.batch_id, request.source_file))
    ```

=== "Node.js"

    ```typescript
    export class RunRequest {
      @Matches(/^[A-Za-z0-9._-]{3,64}$/) batchId!: string;
      @Matches(/^[A-Za-z0-9._-]+\.csv$/) sourceFile!: string;
    }

    @Controller('api')
    export class PipelineController {
      constructor(private readonly pipeline: MedallionPipelineService) {}

      @Post('pipeline/runs')
      @HttpCode(201)
      async runBatch(@Body() request: RunRequest): Promise<RunResponse> {
        return RunResponse.from(await this.pipeline.runBatch(request.batchId, request.sourceFile));
      }
    }
    ```

## Frontend Screen

The most important screen is the pipeline console a data engineer opens when paged: recent runs, their layer counts, and the rejected lines of a failed run.

```tsx
import { useEffect, useState } from 'react';

type RunStatus = 'STARTED' | 'BRONZE_LOADED' | 'SILVER_LOADED' | 'GOLD_PUBLISHED' | 'FAILED';

interface PipelineRun {
  id: number;
  batchId: string;
  status: RunStatus;
  bronzeRows: number;
  silverRows: number;
  rejectedRows: number;
  goldRows: number;
  failureReason: string | null;
  startedAt: string;
}

interface RejectedRow {
  lineNo: number;
  rawLine: string;
  reason: string;
}

const badge: Record<RunStatus, string> = {
  STARTED: '#64748b', BRONZE_LOADED: '#b45309', SILVER_LOADED: '#475569',
  GOLD_PUBLISHED: '#15803d', FAILED: '#b91c1c',
};

export function PipelineRunsScreen() {
  const [runs, setRuns] = useState<PipelineRun[]>([]);
  const [selected, setSelected] = useState<PipelineRun | null>(null);
  const [rejects, setRejects] = useState<RejectedRow[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetch('/api/pipeline/runs')
      .then((r) => (r.ok ? r.json() : Promise.reject(new Error(`HTTP ${r.status}`))))
      .then(setRuns)
      .catch((e: Error) => setError(e.message));
  }, []);

  async function open(run: PipelineRun) {
    setSelected(run);
    const r = await fetch(`/api/pipeline/runs/${run.id}/rejects`);
    setRejects(r.ok ? await r.json() : []);
  }

  if (error) return <p role="alert">Could not load runs: {error}</p>;

  return (
    <main>
      <h1>Medallion pipeline runs</h1>
      <table>
        <thead>
          <tr><th>Batch</th><th>Status</th><th>Bronze</th><th>Silver</th><th>Rejected</th><th>Gold</th><th>Started</th></tr>
        </thead>
        <tbody>
          {runs.map((run) => (
            <tr key={run.id} onClick={() => open(run)} style={{ cursor: 'pointer' }}>
              <td>{run.batchId}</td>
              <td><span style={{ color: badge[run.status] }}>{run.status}</span></td>
              <td>{run.bronzeRows}</td>
              <td>{run.silverRows}</td>
              <td>{run.rejectedRows}</td>
              <td>{run.goldRows}</td>
              <td>{new Date(run.startedAt).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>

      {selected && (
        <section aria-label="Run details">
          <h2>Run {selected.id}: {selected.batchId}</h2>
          {selected.failureReason && <p role="alert">{selected.failureReason}</p>}
          {rejects.length === 0 ? <p>No rejected lines.</p> : (
            <ul>
              {rejects.map((r) => (
                <li key={r.lineNo}><strong>Line {r.lineNo}</strong> {r.reason}: <code>{r.rawLine}</code></li>
              ))}
            </ul>
          )}
        </section>
      )}
    </main>
  );
}
```

## Cloud Deployment

Main AWS services:

| Concern | Service |
|---|---|
| Lakehouse storage | Amazon S3 (landing, Bronze, Silver, Gold prefixes or buckets), Iceberg or Delta tables |
| Catalog and permissions | AWS Glue Data Catalog, AWS Lake Formation for table/column-level access |
| Compute | Amazon EKS: Spring Boot control plane plus Spark jobs (Spark Operator), or Amazon EMR on EKS |
| Run metadata | Amazon RDS for PostgreSQL |
| Events | Amazon MSK (Kafka) |
| Orchestration | Amazon MWAA (Airflow) or Kubernetes CronJobs |
| SQL access | Amazon Athena or Trino on EKS |
| Observability | OpenTelemetry Collector on EKS exporting to Amazon CloudWatch |

The most important resource is the lakehouse bucket: versioned, encrypted with a customer-managed KMS key, no public access, and cheaper storage classes for old Bronze data.

```hcl
resource "aws_s3_bucket" "lakehouse" {
  bucket = "larkspur-lakehouse-prod"
}

resource "aws_s3_bucket_versioning" "lakehouse" {
  bucket = aws_s3_bucket.lakehouse.id
  versioning_configuration { status = "Enabled" }
}

resource "aws_s3_bucket_server_side_encryption_configuration" "lakehouse" {
  bucket = aws_s3_bucket.lakehouse.id
  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm     = "aws:kms"
      kms_master_key_id = aws_kms_key.lakehouse.arn
    }
    bucket_key_enabled = true
  }
}

resource "aws_s3_bucket_public_access_block" "lakehouse" {
  bucket                  = aws_s3_bucket.lakehouse.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_lifecycle_configuration" "lakehouse" {
  bucket = aws_s3_bucket.lakehouse.id
  rule {
    id     = "bronze-to-infrequent-access"
    status = "Enabled"
    filter { prefix = "bronze/" }
    transition {
      days          = 90
      storage_class = "STANDARD_IA"
    }
  }
}

resource "aws_glue_catalog_database" "sales" {
  name = "larkspur_sales"
}
```

Security:
- Pods use IAM Roles for Service Accounts (IRSA). The pipeline role can write Bronze/Silver/Gold; BI roles can only read Gold through Lake Formation grants.
- Separate prefixes or buckets per layer make least-privilege policies simple. Personal data columns are tagged and masked for most readers.
- MSK and RDS use TLS and IAM or secret-manager credentials; nothing is in environment variables in plain text.

Scaling:
- The control plane is small (2-3 replicas, Horizontal Pod Autoscaler on CPU). Spark executors scale with Cluster Autoscaler or Karpenter, ideally on Spot capacity with on-demand drivers.
- Schedule table maintenance (compaction of small files, snapshot expiry, orphan file removal) or small files will slow every query.

Observability (OpenTelemetry + CloudWatch):
- Trace each run with `batchId` and `runId` as span attributes across API, service and Spark job.
- Emit metrics per run: `bronze_rows`, `rejected_rows`, `reject_rate`, `gold_rows`, duration, and **data freshness** (now minus latest Gold business date). Alarm on `lakehouse.run.failed`, on reject rate trends and on freshness breaching the morning SLA.
- Logs go to CloudWatch Logs with the same `runId` for correlation.

## Non-Functional Requirements

| Requirement | Expectation at Larkspur | How the design meets it |
|---|---|---|
| Freshness | Gold for yesterday ready by 07:00 local time | Nightly run at 02:30, alarms on freshness, retry-safe runs |
| Availability | Gold readable during pipeline runs | Table formats give snapshot isolation; readers see the old snapshot until the commit |
| Latency | Gold queries for a dashboard in seconds | Pre-aggregated Gold, partitioned by `business_date`, compacted files |
| Consistency | No double counting, no partial layers | Idempotent batch id, Silver upsert by key, Gold partition overwrite, atomic commits |
| Audit / lineage | Any Gold number traceable to source lines | `refreshed_by_run_id`, `source_run_id`, Bronze kept with line numbers, table time travel |
| Retention | Bronze kept as long as policy requires | S3 lifecycle rules; retention period set by legal/finance and differs by country |
| Privacy | Personal data deletable on request where law requires | Avoid personal data in sales feeds; row-level deletes and snapshot expiry |
| Cost | Storage and compute proportional to value | Object storage, Spot executors, lifecycle tiering, compaction |

## Runnable Example

The example implements Larkspur's nightly POS pipeline in one Spring Boot service with H2: a REST call or a disabled-by-default `@Scheduled` job reads a CSV from the classpath landing zone, appends every line to a Bronze table, refines and de-duplicates the lines into Silver, applies the 10% quality gate, rebuilds Gold daily revenue for every business date the batch touched, records run metrics in `pipeline_run`, and publishes `ApplicationEventPublisher` events named after the Kafka topics.

Source: [`examples/data-engineering/data-lakehouse-and-medallion-architecture`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/data-engineering/data-lakehouse-and-medallion-architecture)

```bash
cd examples/data-engineering/data-lakehouse-and-medallion-architecture
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs unit and API tests
```

Happy path:

```bash
curl -s -X POST localhost:8080/api/pipeline/runs -H 'Content-Type: application/json' \
  -d '{"batchId":"pos-2026-12-07","sourceFile":"pos-2026-12-07.csv"}'
```

```json
{"id":2,"batchId":"pos-2026-12-07","sourceFile":"pos-2026-12-07.csv","status":"GOLD_PUBLISHED","bronzeRows":12,"silverRows":10,"rejectedRows":1,"goldRows":4,"failureReason":null,"startedAt":"...","finishedAt":"..."}
```

Quality gate violation:

```bash
curl -s -X POST localhost:8080/api/pipeline/runs -H 'Content-Type: application/json' \
  -d '{"batchId":"pos-2026-12-08","sourceFile":"pos-2026-12-08-corrupt.csv"}'
```

```json
{"type":"about:blank","title":"Unprocessable Entity","status":422,"detail":"Quality gate: 3 of 8 rows rejected (37.5% > 10.0%); Silver and Gold unchanged (run 3)","instance":"/api/pipeline/runs"}
```

| Class | Package | Responsibility |
|---|---|---|
| `RunStatus` | domain | Run lifecycle enum with legal transitions |
| `PipelineRun` | domain | Run entity and metrics; enforces transitions |
| `BronzeRecord` | domain | Raw source line, append-only, with reject reason |
| `SilverSale` | domain | Clean, typed sale line keyed by `order_line_id` |
| `GoldDailyStoreSales` | domain | Daily revenue per store |
| `LakehouseEvents` | domain | `BronzeIngested`, `SilverRefined`, `GoldPublished`, `PipelineRunFailed` |
| `PipelineRunRepository`, `BronzeRecordRepository`, `SilverSaleRepository`, `GoldDailyStoreSalesRepository` | repository | Spring Data JPA |
| `SilverRefiner` | service | Bronze-to-Silver row rules |
| `MedallionPipelineService` | service | Idempotency, Bronze, quality gate, Silver upsert, Gold rebuild |
| `LakehouseException` | service | Rule violation with HTTP status |
| `PipelineController`, `PipelineDtos` | api | REST endpoints and DTO records |
| `ApiExceptionHandler` | api | `ProblemDetail` error mapping |
| `LandingZone`, `ClasspathLandingZone` | integration | Landing-zone port and classpath adapter |
| `LakehouseEventListener` | integration | `@EventListener` consumers of the `lakehouse.*` events |
| `NightlyIngestScheduler` | integration | `@Scheduled` nightly trigger, off by default |

## UML Diagrams

### Class Diagram

The controller delegates to `MedallionPipelineService`, which uses the `LandingZone` port, the pure `SilverRefiner` and one repository per layer; `PipelineRun` guards its own lifecycle through `RunStatus`.

```mermaid
classDiagram
    class PipelineController {
        +runBatch(RunRequest) RunResponse
        +listRuns() List
        +getRun(Long) RunResponse
        +rejects(Long) List
        +gold(LocalDate) List
    }
    class MedallionPipelineService {
        -double maxRejectRate
        +runBatch(String, String) PipelineRun
        ~qualityGate(int, int, double)$ Optional
        -rebuildGold(LocalDate, Long) int
        +getRun(Long) PipelineRun
        +rejectedRows(Long) List
        +goldFor(LocalDate) List
    }
    class SilverRefiner {
        +refine(String, Instant) Refined
    }
    class LandingZone {
        <<interface>>
        +readLines(String) List
    }
    class ClasspathLandingZone
    class PipelineRun {
        -String batchId
        -RunStatus status
        -int bronzeRows
        -int silverRows
        -int rejectedRows
        -int goldRows
        +start(String, String, Instant)$ PipelineRun
        +bronzeLoaded(int)
        +silverLoaded(int, int)
        +goldPublished(int, Instant)
        +fail(String, int, Instant)
    }
    class RunStatus {
        <<enumeration>>
        STARTED
        BRONZE_LOADED
        SILVER_LOADED
        GOLD_PUBLISHED
        FAILED
        +canTransitionTo(RunStatus) boolean
    }
    class BronzeRecord {
        -Long runId
        -int lineNo
        -String rawLine
        -String rejectReason
        +reject(String)
    }
    class SilverSale {
        -String orderLineId
        -String storeId
        -BigDecimal amount
        -LocalDate businessDate
        +fromRun(Long) SilverSale
    }
    class GoldDailyStoreSales {
        -LocalDate businessDate
        -String storeId
        -BigDecimal netRevenue
    }
    class PipelineRunRepository {
        <<interface>>
    }
    class BronzeRecordRepository {
        <<interface>>
    }
    class SilverSaleRepository {
        <<interface>>
    }
    class GoldDailyStoreSalesRepository {
        <<interface>>
        +deleteBusinessDate(LocalDate)
    }
    class LakehouseEventListener {
        +onBronze(BronzeIngested)
        +onSilver(SilverRefined)
        +onGold(GoldPublished)
        +onFailed(PipelineRunFailed)
    }
    class NightlyIngestScheduler {
        +ingestNightly()
    }
    PipelineController --> MedallionPipelineService
    NightlyIngestScheduler --> MedallionPipelineService
    MedallionPipelineService --> LandingZone
    MedallionPipelineService --> SilverRefiner
    MedallionPipelineService --> PipelineRunRepository
    MedallionPipelineService --> BronzeRecordRepository
    MedallionPipelineService --> SilverSaleRepository
    MedallionPipelineService --> GoldDailyStoreSalesRepository
    ClasspathLandingZone ..|> LandingZone
    PipelineRun --> RunStatus
    PipelineRunRepository ..> PipelineRun
    BronzeRecordRepository ..> BronzeRecord
    SilverSaleRepository ..> SilverSale
    GoldDailyStoreSalesRepository ..> GoldDailyStoreSales
    SilverRefiner ..> SilverSale : creates
    MedallionPipelineService ..> LakehouseEventListener : events
```

### Sequence Diagram (control flow)

One `POST /api/pipeline/runs` call through the code; the `alt` block is the quality-gate branch that ends the run as `FAILED` with HTTP 422.

```mermaid
sequenceDiagram
    actor Client
    participant C as PipelineController
    participant S as MedallionPipelineService
    participant L as ClasspathLandingZone
    participant RF as SilverRefiner
    participant R as Repositories
    participant P as ApplicationEventPublisher
    participant EL as LakehouseEventListener
    Client->>C: POST /api/pipeline/runs
    C->>S: runBatch(batchId, sourceFile)
    S->>R: findByBatchId(batchId)
    R-->>S: empty
    S->>L: readLines(sourceFile)
    L-->>S: 12 lines
    S->>R: save(PipelineRun.start)
    S->>R: bronzeRepo.saveAll(bronze)
    S->>P: publishEvent(BronzeIngested)
    P->>EL: onBronze
    loop each BronzeRecord
        S->>RF: refine(rawLine, now)
        RF-->>S: Refined
    end
    S->>S: qualityGate(total, rejected, maxRejectRate)
    alt reject rate above threshold
        S->>S: run.fail(reason)
        S->>P: publishEvent(PipelineRunFailed)
        P->>EL: onFailed
        S-->>C: LakehouseException 422
        C-->>Client: 422 ProblemDetail
    else gate passed
        S->>R: silverRepo.saveAll(valid)
        S->>P: publishEvent(SilverRefined)
        P->>EL: onSilver
        S->>R: deleteBusinessDate and save Gold per date
        S->>P: publishEvent(GoldPublished)
        P->>EL: onGold
        S-->>C: PipelineRun GOLD_PUBLISHED
        C-->>Client: 201 RunResponse
    end
```

### State Diagram

The `RunStatus` lifecycle as enforced by `canTransitionTo`: layers must complete in order, and both `GOLD_PUBLISHED` and `FAILED` are final.

```mermaid
stateDiagram-v2
    [*] --> STARTED : PipelineRun.start
    STARTED --> BRONZE_LOADED : bronzeLoaded
    STARTED --> FAILED : fail
    BRONZE_LOADED --> SILVER_LOADED : silverLoaded
    BRONZE_LOADED --> FAILED : fail (quality gate)
    SILVER_LOADED --> GOLD_PUBLISHED : goldPublished
    SILVER_LOADED --> FAILED : fail
    GOLD_PUBLISHED --> [*]
    FAILED --> [*]
```

### Activity Diagram

The decision logic inside `runBatch`, including the checks in `ClasspathLandingZone.readLines` and `qualityGate`.

```mermaid
flowchart TD
    A(["runBatch(batchId, sourceFile)"]) --> B{"findByBatchId present?"}
    B -- yes --> B1["throw 409 CONFLICT"]
    B -- no --> C{"source file exists?"}
    C -- no --> C1["throw 404 NOT_FOUND"]
    C -- yes --> D["save PipelineRun STARTED"]
    D --> E["save BronzeRecords, bronzeLoaded"]
    E --> F["refine each line"]
    F --> G{"refined.rejected()?"}
    G -- yes --> G1["record.reject(reason), rejected++"]
    G -- no --> G2["valid.put(orderLineId, sale)"]
    G1 --> H{"more lines?"}
    G2 --> H
    H -- yes --> F
    H -- no --> I{"totalRows == 0?"}
    I -- yes --> J["gate failure: no data rows"]
    I -- no --> K{"rejected / total > maxRejectRate?"}
    K -- yes --> J2["gate failure: rate message"]
    J --> L["run.fail, publish PipelineRunFailed"]
    J2 --> L
    L --> L1["throw 422 UNPROCESSABLE_ENTITY"]
    K -- no --> M["silverRepo.saveAll, silverLoaded"]
    M --> N["rebuildGold for each touched date"]
    N --> O["goldPublished, publish GoldPublished"]
    O --> P(["return run"])
```

## AI Opportunities

1. **Anomaly detection on Gold.** Flag stores whose daily revenue deviates sharply from their seasonal pattern before the dashboard refreshes. *Data:* Gold history, calendar and promotion data. *Risk/control:* false positives fatigue analysts; start as advisory alerts, tune thresholds per store, keep a human decision on holding back publication.
2. **LLM-assisted reject triage.** Summarise a failed run's rejected lines ("31 lines have quantity as words, all from till 4 at ST-102") and draft the message to the store. *Data:* rejected Bronze lines and reasons, store metadata. *Risk/control:* never send raw lines containing personal data to an external model; redact, keep the engineer as approver, log prompts and outputs.
3. **Schema-drift mapping suggestions.** When a source adds or renames a column, propose the Silver mapping. *Data:* old and new headers, sample values, existing contracts. *Risk/control:* a wrong mapping silently corrupts Silver; require review and a test run against Bronze before merging.
4. **Natural-language queries over Gold.** Let finance ask "net revenue for ST-101 last week vs the same week last year" and generate SQL over Gold only. *Data:* Gold tables, semantic layer definitions. *Risk/control:* restrict to governed Gold views, show the generated SQL, and respect Lake Formation permissions so the model cannot read beyond the user's access.
5. **Adaptive quality thresholds.** Learn per-feed normal reject rates instead of a fixed 10%. *Data:* `pipeline_run` history. *Risk/control:* thresholds must be explainable to auditors; version them and keep a hard maximum.

## Common Pitfalls

- **Treating the lake as a dumping ground.** Without table formats, catalog and ownership, the lake becomes a swamp. Register every table and give each one an owner.
- **Cleaning before landing.** Filtering data before Bronze destroys your ability to replay and audit. Land first, then refine.
- **Appending into Gold.** Re-runs double count. Overwrite the affected partitions or MERGE by key.
- **Only rebuilding "today".** Late-arriving data then never reaches yesterday's Gold row.
- **No idempotency key.** Orchestrator retries create duplicate batches. Use a batch id with a unique constraint.
- **Floating-point money and UTC business dates.** Use decimals and the store's local calendar.
- **Too many layers.** "Platinum", "Gold-plus" and per-team copies multiply cost and confusion. Three layers, plus data products built on Gold, are usually enough.
- **Ignoring table maintenance.** Streaming or frequent small batches create thousands of small files; schedule compaction and snapshot expiry.
- **Personal data everywhere.** Copying customer identifiers into every layer makes deletion requests and access control very hard. Minimise and tag sensitive columns at Silver.
- **Events before commit.** Announcing `gold.published` before the commit succeeds sends consumers to data that does not exist. Use an outbox.

## Interview Questions

### Junior

1. **What is the difference between Bronze, Silver and Gold?**
   Bronze stores raw source data as received, append-only. Silver holds cleaned, typed, de-duplicated records. Gold holds business-ready aggregates or data products consumed by BI and ML.
2. **Why keep raw data in Bronze if it contains errors?**
   So you can replay the pipeline after fixing a bug or changing a rule, and so auditors can trace any reported number back to what the source actually sent.
3. **What does idempotent mean for a batch pipeline?**
   Running the same batch twice gives the same result as running it once: no duplicate rows, no double-counted revenue. It is achieved with batch ids, upserts by key and partition overwrites.

### Mid-Level

1. **How do you handle late-arriving data in Gold?**
   Track which business dates each batch touches and rebuild (overwrite) those Gold partitions from Silver, not only the newest date. Publish the affected dates in the event so consumers refresh the right data.
2. **Where should data quality checks run, and what happens when they fail?**
   Row-level checks run Bronze→Silver; bad rows are kept with reasons for inspection. Batch-level gates (reject rate, row counts, freshness) run before Silver/Gold publish. A failed gate stops downstream writes, alerts on-call, and leaves Bronze for replay.
3. **What does an open table format give you over plain Parquet files?**
   ACID commits, schema evolution, snapshot isolation for readers during writes, time travel, row-level updates/deletes (MERGE), and partition evolution, all recorded in table metadata that multiple engines can read through a catalog.

### Senior / Architect

1. **Design the lakehouse for a 600-store retailer that needs hourly Gold and nightly finance-certified Gold.**
   Key points: streaming or micro-batch Bronze ingestion (Kafka to Iceberg) with exactly-once or idempotent sinks; Silver MERGE by business key with a clear winner rule; two Gold products with different SLAs (provisional hourly versus certified nightly) and labelled clearly; quality gates per layer; orchestration and backfill strategy; compaction; cost controls; lineage from Gold to Bronze.
2. **Lakehouse vs a cloud data warehouse: when would you choose each?**
   Key points: open formats and multi-engine access versus a single managed engine; ML and unstructured data needs; team skills; governance tooling; cost model (storage plus compute you run versus managed credits); concurrency and BI latency; lock-in; many companies run a hybrid where Gold is also served from a warehouse.
3. **How do you guarantee that Silver, Gold and the published events never disagree after a partial failure?**
   Key points: a control-plane run record with explicit states; atomic commits per table; idempotent re-runs that redo or resume from the last committed layer; transactional outbox for events; consumers keyed by run id and idempotent; reconciliation jobs comparing Gold totals with Silver; and time travel to roll back a bad publish.

## Further Learning

- Apache Iceberg table specification
- Delta Lake protocol
- Apache Hudi
- Apache Parquet file format
- Apache Spark Structured Streaming and MERGE semantics
- Kimball dimensional modelling (facts, dimensions, slowly changing dimensions)
- Data contracts and data mesh principles
- OpenLineage for pipeline lineage

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
