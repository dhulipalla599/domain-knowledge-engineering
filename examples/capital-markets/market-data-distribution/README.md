# Market Data Distribution (runnable example)

Part of **Capital Markets and Brokerage** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/capital-markets/market-data-distribution.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/capital-markets/market-data-distribution.md)

## What this example shows
The feed handler and quote service of the fictional **Lakeshore Brokerage**, which takes quotes from the fictional exchange **NORTHX** and serves them to clients.

- `POST /api/ticks` accepts a tick. Only the next sequence number is applied and distributed; an older one is a `DUPLICATE`; a later one is `BUFFERED` and the line becomes `GAPPED`.
- **Rule: no crossed quotes** - a bid above the ask is rejected with `422 CROSSED_QUOTE` and is not stored, so its sequence number still counts as missing.
- **Rule: entitlements** - real-time quotes need an active entitlement, otherwise `403 NOT_ENTITLED`. Delayed quotes are open to every client.
- **Lifecycle:** `PRE_OPEN -> LIVE <-> GAPPED`, and `LIVE -> CLOSED`. A gapped line cannot close until it is recovered (`409`).
- **Conflation:** after a recovery only the newest quote is distributed, not every missed one.
- Events `marketdata.quote-updated`, `marketdata.gap-detected`, `marketdata.line-recovered` and `marketdata.quote-accessed` are published in-process. Listeners broadcast quotes and record billable usage once per client, exchange and month.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/capital-markets/market-data-distribution
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seed data: `ACME` is `LIVE` at sequence 3. `CUST-100` has real-time access to NORTHX; the entitlement of `CUST-200` lapsed on 31 October 2026. Run these in order on a fresh start.

A client without an active real-time entitlement is refused, and told what to do instead:

```bash
curl -s "localhost:8080/api/quotes/ACME?clientId=CUST-200"
```
```json
HTTP 403
{"type":"about:blank","title":"Market data rule violated","status":403,"detail":"client CUST-200 has no active real-time entitlement for NORTHX; request mode=DELAYED instead","instance":"/api/quotes/ACME","rule":"NOT_ENTITLED"}
```

The next tick in sequence is applied and distributed:

```bash
curl -s -X POST localhost:8080/api/ticks -H 'Content-Type: application/json' \
  -d '{"symbol":"ACME","seqNo":4,"bid":48.20,"ask":48.22,"bidSize":300,"askSize":200,"exchangeTime":"2026-12-24T15:30:00Z"}'
```
```json
HTTP 200
{"outcome":"APPLIED","symbol":"ACME","lineStatus":"LIVE","lastSeqNo":4}
```

Rule violation - a crossed quote:

```bash
curl -s -X POST localhost:8080/api/ticks -H 'Content-Type: application/json' \
  -d '{"symbol":"ACME","seqNo":5,"bid":48.30,"ask":48.20,"bidSize":300,"askSize":200,"exchangeTime":"2026-12-24T15:30:00Z"}'
```
```json
HTTP 422
{"type":"about:blank","title":"Market data rule violated","status":422,"detail":"bid 48.30 is above ask 48.20 for ACME sequence 5","instance":"/api/ticks","rule":"CROSSED_QUOTE"}
```

Gap and recovery - sequence 7 arrives while 5 and 6 are missing:

```bash
curl -s -X POST localhost:8080/api/ticks -H 'Content-Type: application/json' \
  -d '{"symbol":"ACME","seqNo":7,"bid":48.25,"ask":48.27,"bidSize":300,"askSize":200,"exchangeTime":"2026-12-24T15:30:00Z"}'
curl -s -X POST localhost:8080/api/feed-lines/ACME/recover
```
```json
{"outcome":"BUFFERED","symbol":"ACME","lineStatus":"GAPPED","lastSeqNo":4}
{"symbol":"ACME","exchange":"NORTHX","status":"LIVE","lastSeqNo":7}
```

Other calls: `GET /api/quotes/ACME?clientId=CUST-100`, `GET /api/quotes/ACME?clientId=CUST-200&mode=DELAYED`, `GET /api/feed-lines`, `POST /api/feed-lines/ACME/close`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `FeedLine` | `domain` | Sequence position and status of one symbol's feed; `classify()` is the core sequencing rule |
| `LineStatus` | `domain` | Lifecycle enum with the allowed transitions |
| `MarketTick` | `domain` | One immutable top-of-book quote; detects a crossed quote |
| `Entitlement`, `SubscriberType` | `domain` | A client's real-time right for one exchange and period |
| `IngestOutcome` | `domain` | `APPLIED`, `BUFFERED` or `DUPLICATE` |
| `MarketDataEvents` | `domain` | Event records and their Kafka topic names |
| `FeedLineRepository`, `MarketTickRepository`, `EntitlementRepository` | `repository` | Spring Data JPA; the feed line is read with a row lock before writing |
| `FeedIngestService` | `service` | Ordering, de-duplication, gap handling, recovery, conflation, close |
| `QuoteService` | `service` | Entitlement check, real-time or delayed quote selection |
| `RuleViolationException` | `service` | Business error with a rule code and HTTP status |
| `MarketDataController` | `api` | REST endpoints |
| `ApiModels`, `ApiExceptionHandler` | `api` | Request/response records; `ProblemDetail` errors |
| `RetransmissionClient`, `StubRetransmissionClient` | `integration` | Exchange gap-fill service (deterministic stub) |
| `QuoteBroadcaster`, `UsageReporter` | `integration` | Ports for client fan-out and exchange usage reporting, each with a nested `InMemory` stub |
| `MarketDataListeners` | `integration` | `@EventListener` stand-ins for Kafka consumers |
| `ClockConfig` | `integration` | UTC clock bean |

## From example to production
| In this example | In production (PostgreSQL, Apache Kafka, AWS) |
|---|---|
| Ticks arrive over REST | A feed handler reads the exchange's multicast or TCP protocol, or a vendor's consolidated feed |
| One sequence per symbol | Exchanges usually number messages per channel, with many symbols on each channel, so gaps are tracked per channel |
| Every tick goes through H2 | Current state is held in memory; PostgreSQL holds entitlements, line status and usage; tick history goes to S3 or a time-series store |
| `ApplicationEventPublisher` + `@EventListener`, which run inside the transaction | Apache Kafka (Amazon MSK) topics keyed by symbol; events are sent only after the state change is durable |
| `StubRetransmissionClient` makes up prices and timestamps | The exchange's retransmission or snapshot service, which returns the original messages |
| `QuoteBroadcaster.InMemory` | A WebSocket gateway on Amazon EKS that conflates per client |
| `UsageReporter.InMemory` | A durable usage ledger, reported in the format each exchange agreement requires |
| `clientId` query parameter | Identity taken from a verified access token |
| Sequences never reset | Sequence state is kept per trading date and reset each session |
