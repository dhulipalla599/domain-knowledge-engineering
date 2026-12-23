# Slowly Changing Dimensions and Data Warehousing (runnable example)

Part of **Data Engineering** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/data-engineering/slowly-changing-dimensions-and-data-warehousing.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/data-engineering/slowly-changing-dimensions-and-data-warehousing.md)

## What this example shows
Nightly warehouse loads for Larkfield Home, a fictional retailer. Each load reads two CSV extracts, applies customer changes to `dim_customer`, then links every sale in `fact_sale` to the customer version that was valid on the sale date.

- **Type 1:** a changed name or email overwrites every version of the customer.
- **Type 2:** a changed region or segment closes the open version and starts a new one.
- **Late-arriving sale:** linked to the version valid on the sale date, not to today's.
- **Sale before its customer:** creates an `INFERRED` placeholder that a later load completes, keeping the same key.
- **Rejected loads:** a date that is already loaded or out of order (409), a customer listed twice in one extract, a sale dated after the business date, or a malformed row (422). A rejected load saves nothing.

`data.sql` seeds the state after the load of 2026-12-20. Extracts exist for 2026-12-21, 2026-12-22 and 2026-12-23 (the last one is deliberately bad).

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/data-engineering/slowly-changing-dimensions-and-data-warehousing
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Run these in order against a freshly started application.

Load 21 December (201):

```bash
curl -s -X POST localhost:8080/api/loads -H 'Content-Type: application/json' -d '{"businessDate":"2026-12-21"}'
```
```json
{"id":2,"businessDate":"2026-12-21","customersInserted":1,"customersVersioned":1,"customersCorrected":1,"customersCompleted":0,"customersInferred":1,"salesLoaded":4,"salesSkipped":1}
```

Compare revenue by the region at the time of sale with revenue by today's region:

```bash
curl -s 'localhost:8080/api/reports/revenue-by-region?view=AS_SOLD'
curl -s 'localhost:8080/api/reports/revenue-by-region?view=CURRENT'
```
```json
[{"region":"East","revenue":225.00},{"region":"North","revenue":320.00},{"region":"South","revenue":125.50},{"region":"Unknown","revenue":60.00},{"region":"West","revenue":90.00}]
[{"region":"East","revenue":315.00},{"region":"South","revenue":445.50},{"region":"Unknown","revenue":60.00}]
```

See the two versions of the customer who moved, or the one valid on a date:

```bash
curl -s localhost:8080/api/customers/C-1001/history
curl -s 'localhost:8080/api/customers/C-1001?asOf=2026-12-19'
```
The second call returns the `North` version, with `"status":"EXPIRED"` and `"validTo":"2026-12-21"`.

Rule violation, the same day again (409):

```bash
curl -s -X POST localhost:8080/api/loads -H 'Content-Type: application/json' -d '{"businessDate":"2026-12-21"}'
```
```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"2026-12-21 is already loaded","instance":"/api/loads"}
```

Then load `2026-12-22`, which completes the placeholder `C-1999`, and `2026-12-23`, which returns 422 because `C-1002` appears twice with different regions.

To enable the nightly job: `mvn spring-boot:run -Dspring-boot.run.arguments=--warehouse.schedule.enabled=true`. It loads yesterday's date, so it only succeeds when that is the next date due and its extract exists.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `CustomerVersion` | domain | One row of `dim_customer`: closes itself, completes placeholders, guards its lifecycle |
| `VersionStatus` | domain | Lifecycle enum with legal transitions |
| `SaleFact` | domain | One sale, linked to a customer version by surrogate key |
| `LoadRun` | domain | Metrics of one committed load; unique business date |
| `WarehouseEvents` | domain | `CustomerVersioned`, `CustomerInferred`, `LoadCompleted` |
| `CustomerVersionRepository`, `SaleFactRepository`, `LoadRunRepository` | repository | Spring Data JPA, the as-of lookup and both revenue queries |
| `DimensionService` | service | Type 1 and Type 2 rules, version lookup, placeholders |
| `WarehouseLoadService` | service | Load order, extract validation, dimension-then-facts transaction |
| `WarehouseException` | service | Rule violation carrying an HTTP status |
| `WarehouseController`, `ApiModels` | api | REST endpoints and DTO records |
| `ApiExceptionHandler` | api | Maps errors to `ProblemDetail` |
| `SourceExtract`, `CsvSourceExtract` | integration | Extract port and classpath CSV adapter |
| `WarehouseEventListeners` | integration | `@EventListener` consumers, log only |
| `LoadScheduler` | integration | `@Scheduled` nightly load, off by default |

## From example to production
| Here | Production |
|---|---|
| H2 in memory (the `postgres` profile starts with empty tables) | PostgreSQL on Amazon RDS or Aurora, with an exclusion constraint against overlapping versions; a columnar warehouse such as Amazon Redshift at larger volumes |
| Row-by-row loop with JPA | Set-based SQL: copy into staging tables, then update and insert in bulk (hand-written, or dbt snapshots) |
| Classpath CSV via `SourceExtract` | An adapter that reads the extract from Amazon S3, or a change data capture feed |
| `ApplicationEventPublisher` | Apache Kafka topics `dw.customer.versioned`, `dw.customer.inferred`, `dw.load.completed`, written through a transactional outbox |
| `@Scheduled` job | An orchestrator such as Airflow, starting a Kubernetes Job on Amazon EKS, with retries and alerts |
| Load runs in the request thread | The API returns 202 and the client polls the run |
| A rejected load leaves no row | Record the rejection in its own transaction and alert the data engineer |
| No sign-in | OAuth 2.0 / OIDC, with a separate role for running loads and for seeing customer details |
