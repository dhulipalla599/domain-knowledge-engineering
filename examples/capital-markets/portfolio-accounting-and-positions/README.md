# Portfolio Accounting and Positions (runnable example)

Part of **Capital Markets and Brokerage** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/capital-markets/portfolio-accounting-and-positions.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/capital-markets/portfolio-accounting-and-positions.md)

## What this example shows
A small portfolio accounting engine for the fictional wealth manager **Harborview Wealth**. Trades arrive from the order management system and are booked into **tax lots**; positions are derived from the open lots and valued with closing prices.

- `POST /api/transactions` books a BUY (opens a lot) or a SELL (relieves the oldest lots first, **FIFO**) and returns realized P&L.
- **Idempotency:** replaying the same `externalId` returns the original booking with `200`; the same id with different details is rejected (`IDEMPOTENCY_CONFLICT`).
- **Rule: no oversell** - a SELL larger than the open quantity is rejected with `422 INSUFFICIENT_POSITION` and nothing is changed.
- **Rule: closed periods** - a trade dated on or before the portfolio's `lockedThrough` date is rejected with `422 PERIOD_CLOSED`.
- **Lifecycle:** `PENDING -> BOOKED -> REVERSED`. Reversing a BUY whose lot was already partly sold is rejected (`LOT_ALREADY_RELIEVED`); reversing twice is `409`.
- Domain events `portfolio.transaction-booked`, `portfolio.transaction-reversed` and `portfolio.position-changed` are published in-process; a listener posts realized P&L journals to a stub general ledger.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/capital-markets/portfolio-accounting-and-positions
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seed data: portfolio `HV-1001` (Priya Raman - Growth) holds ACME lots of 70 @ 40.00 and 50 @ 46.00 and 200 GLOBX @ 12.50. Books are closed through 2026-11-30.

Current positions:

```bash
curl -s localhost:8080/api/portfolios/HV-1001/positions
```
```json
[{"symbol":"ACME","quantity":120,"costBasis":5100.00,"averageCost":42.5000,"marketPrice":48.00,"marketValue":5760.00,"unrealizedPnl":660.00},
 {"symbol":"GLOBX","quantity":200,"costBasis":2500.00,"averageCost":12.5000,"marketPrice":11.75,"marketValue":2350.00,"unrealizedPnl":-150.00}]
```

Happy path - sell 90 ACME at 50.00 (relieves 70 @ 40.00 then 20 @ 46.00):

```bash
curl -s -X POST localhost:8080/api/transactions -H 'Content-Type: application/json' \
  -d '{"externalId":"OMS-9001","portfolioCode":"HV-1001","symbol":"ACME","side":"SELL","quantity":90,"price":50.00,"tradeDate":"2026-12-09"}'
```
```json
HTTP 201
{"id":5,"externalId":"OMS-9001","portfolioCode":"HV-1001","symbol":"ACME","side":"SELL","quantity":90,"price":50,"tradeDate":"2026-12-09","status":"BOOKED","realizedPnl":780.00}
```

Rule violation - sell more than is held (on fresh seed data):

```bash
curl -s -X POST localhost:8080/api/transactions -H 'Content-Type: application/json' \
  -d '{"externalId":"OMS-9002","portfolioCode":"HV-1001","symbol":"ACME","side":"SELL","quantity":500,"price":50.00,"tradeDate":"2026-12-09"}'
```
```json
HTTP 422
{"type":"about:blank","title":"Accounting rule violated","status":422,"detail":"cannot sell 500 ACME; only 120 held","instance":"/api/transactions","rule":"INSUFFICIENT_POSITION"}
```

Rule violation - trade date inside a closed period:

```bash
curl -s -X POST localhost:8080/api/transactions -H 'Content-Type: application/json' \
  -d '{"externalId":"OMS-9003","portfolioCode":"HV-1001","symbol":"ACME","side":"BUY","quantity":10,"price":45.00,"tradeDate":"2026-11-28"}'
```
```json
HTTP 422
{"type":"about:blank","title":"Accounting rule violated","status":422,"detail":"books for HV-1001 are closed through 2026-11-30; trade date 2026-11-28","instance":"/api/transactions","rule":"PERIOD_CLOSED"}
```

Other endpoints: `GET /api/portfolios/HV-1001/lots`, `GET /api/portfolios/HV-1001/transactions`, `POST /api/transactions/{id}/reverse`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `Portfolio` | `domain` | Accounting portfolio with base currency and `lockedThrough` (closed-period) date |
| `PortfolioTransaction` | `domain` | Booked trade; enforces `PENDING -> BOOKED -> REVERSED` transitions |
| `TransactionStatus`, `Side` | `domain` | Lifecycle and direction enums |
| `TaxLot` | `domain` | Quantity bought at one date and unit cost; `relieve()` returns cost relieved |
| `PositionEvents` | `domain` | Event records and their Kafka topic names |
| `PortfolioRepository`, `TransactionRepository`, `TaxLotRepository` | `repository` | Spring Data JPA; open lots are read FIFO with a pessimistic lock |
| `AccountingService` | `service` | Booking, FIFO relief, period lock, idempotency, reversal, position valuation |
| `RuleViolationException`, `NotFoundException` | `service` | Business errors mapped to 422 / 404 |
| `PositionController` | `api` | REST endpoints |
| `ApiModels` | `api` | Request/response records |
| `ApiExceptionHandler` | `api` | `ProblemDetail` responses (400, 404, 409, 422) |
| `MarketPriceSource`, `StubMarketPriceSource` | `integration` | Closing prices for valuation (fixed stub values) |
| `GeneralLedgerGateway`, `InMemoryGeneralLedgerGateway` | `integration` | Realized P&L journal posting (in-memory stub) |
| `PositionEventListeners` | `integration` | `@EventListener` stand-ins for Kafka consumers |

## From example to production
| In this example | In production (PostgreSQL, Apache Kafka, AWS) |
|---|---|
| H2 in memory, `ddl-auto` | Amazon RDS / Aurora PostgreSQL with Flyway migrations; `unique (external_id)` and row locks on `tax_lot` |
| `ApplicationEventPublisher` + `@EventListener` | Transactional outbox table relayed to Apache Kafka (Amazon MSK) topics `portfolio.transaction-booked`, `portfolio.transaction-reversed`, `portfolio.position-changed`, keyed by `portfolioCode:symbol` |
| `StubMarketPriceSource` | Pricing service fed by a market-data vendor, with price-source hierarchy and stale-price checks |
| `InMemoryGeneralLedgerGateway` | GL/ERP integration consuming journal events, with daily reconciliation of sub-ledger to GL |
| FIFO only, single currency, trades only | Configurable lot relief (FIFO, specific ID, average cost per jurisdiction), multi-currency, corporate actions, income, fees and accruals |
| SELL reversal not supported | Reversal records each lot relief so a SELL can reinstate exactly the lots it consumed |
| Runs locally | Container on Amazon EKS, OpenTelemetry traces and metrics exported to CloudWatch |
