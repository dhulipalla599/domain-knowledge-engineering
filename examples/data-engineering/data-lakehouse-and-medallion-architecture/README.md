# Data Lakehouse and Medallion Architecture (runnable example)

Part of **Data Engineering** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/data-engineering/data-lakehouse-and-medallion-architecture.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/data-engineering/data-lakehouse-and-medallion-architecture.md)

## What this example shows
A small in-process medallion pipeline for a fictional garden-and-home retailer, Larkspur Home & Garden. A REST call (or a `@Scheduled` job, disabled by default) takes one point-of-sale (POS) export from the landing zone (`src/main/resources/sample-data/`) and moves it through three layers in H2:

- **Bronze** (`bronze_sales_record`): every source line stored exactly as received, append-only, with run id, line number and ingestion time.
- **Silver** (`silver_sale`): typed, validated and de-duplicated sale lines keyed by `order_line_id`. Bad lines stay in Bronze with a reject reason.
- **Gold** (`gold_daily_store_sales`): net revenue, units and order lines per store per business date, rebuilt from Silver.

Every run records its metrics in `pipeline_run`.

Rules enforced:
- **Idempotent batches:** a `batchId` can be ingested once (409). Resubmit a corrected file under a new batch id.
- **Safe input:** `batchId` and `sourceFile` must be plain names; `../` paths are refused (400). An unknown file is 404.
- **Row rules (row rejected, kept in Bronze):** `WRONG_COLUMN_COUNT`, `MISSING_KEY_FIELD`, `BAD_QUANTITY` (not an integer, or zero), `BAD_PRICE` (negative or more than 2 decimals), `UNSUPPORTED_CURRENCY` (USD only), `BAD_TIMESTAMP`, `FUTURE_TIMESTAMP`. Negative quantities are returns and are kept.
- **Quality gate:** if more than 10% of lines are rejected, or the file is empty, the run ends `FAILED` with HTTP 422. Bronze and the run metrics are kept for replay; Silver and Gold are not touched.
- **De-duplication:** within a file the last line for an `order_line_id` wins; across files Silver is an upsert, so a resent line replaces the old version.
- **Late-arriving data:** Gold is rebuilt for every business date the batch touched, not just the newest one, and each rebuild overwrites the whole date so re-runs never double count.

Run lifecycle: `STARTED -> BRONZE_LOADED -> SILVER_LOADED -> GOLD_PUBLISHED`, and any non-final state `-> FAILED`. Events `BronzeIngested`, `SilverRefined`, `GoldPublished` and `PipelineRunFailed` (stand-ins for Kafka topics `lakehouse.bronze.ingested`, `lakehouse.silver.refined`, `lakehouse.gold.published`, `lakehouse.run.failed`) are published with `ApplicationEventPublisher` and consumed with `@EventListener`.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/data-engineering/data-lakehouse-and-medallion-architecture
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
`data.sql` seeds yesterday's published batch (run 1) so Gold has data for 2026-12-06:

```bash
curl -s 'localhost:8080/api/gold/daily-store-sales?date=2026-12-06'
```
```json
[{"businessDate":"2026-12-06","storeId":"ST-101","netRevenue":102.50,"unitsSold":3,"orderLines":2,"refreshedByRunId":1},{"businessDate":"2026-12-06","storeId":"ST-102","netRevenue":61.50,"unitsSold":11,"orderLines":2,"refreshedByRunId":1}]
```

Happy path. `pos-2026-12-07.csv` has 12 lines: one bad quantity (rejected, 1 of 12 = 8.3%), one corrected resend of `OL-50007` (de-duplicated), one return, and one late line sold on 2026-12-06:

```bash
curl -s -X POST localhost:8080/api/pipeline/runs -H 'Content-Type: application/json' \
  -d '{"batchId":"pos-2026-12-07","sourceFile":"pos-2026-12-07.csv"}'
```
```json
{"id":2,"batchId":"pos-2026-12-07","sourceFile":"pos-2026-12-07.csv","status":"GOLD_PUBLISHED","bronzeRows":12,"silverRows":10,"rejectedRows":1,"goldRows":4,"failureReason":null,"startedAt":"...","finishedAt":"..."}
```

Gold for 2026-12-07 now shows ST-101 `61.49` and ST-102 `91.49`, and the late line moved ST-101 on 2026-12-06 from `102.50` to `120.48`.

Rule violation: send the same batch again.

```bash
curl -s -X POST localhost:8080/api/pipeline/runs -H 'Content-Type: application/json' \
  -d '{"batchId":"pos-2026-12-07","sourceFile":"pos-2026-12-07.csv"}'
```
```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Batch pos-2026-12-07 was already ingested by run 2","instance":"/api/pipeline/runs"}
```

Quality gate: `{"batchId":"pos-2026-12-08","sourceFile":"pos-2026-12-08-corrupt.csv"}` returns 422 with `"detail":"Quality gate: 3 of 8 rows rejected (37.5% > 10.0%); Silver and Gold unchanged (run 3)"`. See why with `GET /api/pipeline/runs/3/rejects`. List runs with `GET /api/pipeline/runs`.

To enable the nightly job: `mvn spring-boot:run -Dspring-boot.run.arguments=--lakehouse.schedule.enabled=true`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `RunStatus` | domain | Run lifecycle enum with legal transitions |
| `PipelineRun` | domain | Run entity and metrics; enforces transitions |
| `BronzeRecord` | domain | Raw source line, append-only, with reject reason |
| `SilverSale` | domain | Clean, typed sale line keyed by `order_line_id` |
| `GoldDailyStoreSales` | domain | Daily revenue per store (business-ready) |
| `LakehouseEvents` | domain | `BronzeIngested`, `SilverRefined`, `GoldPublished`, `PipelineRunFailed` |
| `PipelineRunRepository`, `BronzeRecordRepository`, `SilverSaleRepository`, `GoldDailyStoreSalesRepository` | repository | Spring Data JPA |
| `SilverRefiner` | service | Bronze-to-Silver row rules, pure logic |
| `MedallionPipelineService` | service | Idempotency, Bronze load, quality gate, Silver upsert, Gold rebuild |
| `LakehouseException` | service | Rule violation carrying an HTTP status |
| `PipelineController`, `PipelineDtos` | api | REST endpoints and DTO records |
| `ApiExceptionHandler` | api | Maps errors to `ProblemDetail` |
| `LandingZone`, `ClasspathLandingZone` | integration | Landing-zone port and classpath CSV adapter |
| `LakehouseEventListener` | integration | `@EventListener` consumers |
| `NightlyIngestScheduler` | integration | `@Scheduled` job, off by default |

## From example to production
| Here | Production on the target stack |
|---|---|
| Three H2 tables for Bronze, Silver, Gold | Open table format (Apache Iceberg or Delta Lake) on Amazon S3, with a catalog such as AWS Glue Data Catalog; ACID commits, schema evolution and time travel per table |
| Java loop in one JVM | Distributed engine (Apache Spark on EKS or EMR, or Flink for streaming) writing with `MERGE INTO` and partition overwrite |
| `ClasspathLandingZone` | `S3LandingZone` reading from a landing bucket, triggered by S3 event notifications |
| `pipeline_run` in H2 | PostgreSQL (Amazon RDS) as the control-plane database for run metrics and lineage (`application-postgres.yml`) |
| `ApplicationEventPublisher` + `@EventListener` | Apache Kafka (Amazon MSK) topics `lakehouse.*`, keyed by `batchId`, with an outbox table so events and run status cannot disagree |
| `@Scheduled` job | An orchestrator such as Apache Airflow (Amazon MWAA) or Kubernetes CronJobs on EKS |
| UTC business date | The store's local time zone, from a store reference table |
| Simple `split(",")` | A real CSV parser (quoted fields, encodings) plus a schema-contract check on the header |
| Logs | OpenTelemetry traces and metrics exported to CloudWatch; alarms on `lakehouse.run.failed` and on data freshness |
