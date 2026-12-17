# Fraud Detection (runnable example)

Part of **Banking** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/banking/fraud-detection.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/banking/fraud-detection.md)

## What this example shows
A bank's real-time fraud screening service plus the analyst case workflow behind it:

- `POST /api/screenings` scores one card payment and answers **`ALLOW`, `REVIEW` or `BLOCK`** with a 0-100
  risk score and reason codes. The score is a (stubbed) model score plus rule points: amount spike (more than
  5x the customer's average), foreign country, velocity (3+ payments in the previous 10 minutes) and new device.
  `REVIEW` starts at 40, `BLOCK` at 70 (illustrative values). A card that is already blocked is always `BLOCK`.
  A decline is a normal business answer (HTTP 200), not an error.
- **Idempotency on `transactionId`**: a retry returns the original decision and never opens a second alert;
  reusing the id for a different payment is HTTP 409.
- `REVIEW` and `BLOCK` open a `FraudAlert`. Its `AlertStatus` lifecycle (`OPEN -> UNDER_REVIEW ->
  CONFIRMED_FRAUD | FALSE_POSITIVE`) is enforced in the entity, so resolving an unassigned alert is HTTP 409.
- Only the **assigned analyst** may resolve an alert (HTTP 403 otherwise), and a resolution needs a note.
  `CONFIRMED_FRAUD` blocks the customer's card in the profile and, through the event listener, at the card processor.
- Events are published with `ApplicationEventPublisher` under the Kafka topic names used on the concept page:
  `fraud.transaction.scored`, `fraud.alert.raised`, `fraud.alert.resolved`.

Seed data (`data.sql`): `C-1001` Asha Verma (US, average 85.00, device `dev-asha-iphone`), `C-1002` Tomas Becker
(DE, average 120.00) with an `OPEN` alert `b3e9d4a1-0000-4000-8000-000000000001` on a 2,400.00 EUR crypto
purchase, and `C-1003` Lina Okafor whose card is already blocked.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/banking/fraud-detection
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Happy path: Asha buys groceries at home on her usual phone.

```bash
curl -s -X POST localhost:8080/api/screenings -H 'Content-Type: application/json' \
  -d '{"transactionId":"TXN-20261217-0002","customerId":"C-1001","amount":42.50,"currency":"USD","merchantName":"Greenleaf Market","mcc":"5411","country":"US","deviceId":"dev-asha-iphone","occurredAt":"2026-12-17T14:20:00Z"}'
```

```json
{"id":"b4a3cc0e-22e9-434f-be80-e650919ee2cc","transactionId":"TXN-20261217-0002","customerId":"C-1001","amount":42.50,"currency":"USD","riskScore":5,"decision":"ALLOW","reasons":[]}
```

Risky payment: 1,250.00 in Portugal on a new laptop is blocked and opens an alert.

```bash
curl -s -X POST localhost:8080/api/screenings -H 'Content-Type: application/json' \
  -d '{"transactionId":"TXN-20261217-0001","customerId":"C-1001","amount":1250.00,"currency":"USD","merchantName":"Northwind Electronics","mcc":"5732","country":"PT","deviceId":"dev-new-laptop","occurredAt":"2026-12-17T14:05:00Z"}'
```

```json
{"id":"4f710953-c2ba-4f07-b42b-3e7cf1bc8529","transactionId":"TXN-20261217-0001","customerId":"C-1001","amount":1250.00,"currency":"USD","riskScore":80,"decision":"BLOCK","reasons":["AMOUNT_SPIKE","FOREIGN_COUNTRY","NEW_DEVICE"]}
```

Rule violation: replaying `TXN-20261217-0002` with a different amount (HTTP 409).

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Transaction TXN-20261217-0002 was already screened with different details","instance":"/api/screenings"}
```

Analyst workflow on the seeded alert:

```bash
A=b3e9d4a1-0000-4000-8000-000000000001
curl -s localhost:8080/api/alerts                       # OPEN alerts, highest score first
curl -s -X POST localhost:8080/api/alerts/$A/assign -H 'Content-Type: application/json' -d '{"analyst":"r.mendes"}'
curl -s -X POST localhost:8080/api/alerts/$A/resolve -H 'Content-Type: application/json' \
  -d '{"outcome":"CONFIRMED_FRAUD","analyst":"r.mendes","note":"Customer denies the crypto purchase"}'
curl -s localhost:8080/api/customers/C-1002             # "cardBlocked":true
```

Resolving before assigning returns HTTP 409 (`cannot move from OPEN to FALSE_POSITIVE`); resolving as a
different analyst returns HTTP 403. The `id` and timestamp values differ per run.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `FraudDetectionApplication` | root | Spring Boot entry point |
| `CustomerProfile` | domain | Behavioural baseline: home country, average amount, known device, card blocked |
| `TransactionDetails` | domain | The payment being screened (value record) |
| `Screening` | domain | Stored decision: score, `Decision`, reason codes; idempotency check |
| `Decision` | domain | `ALLOW` / `REVIEW` / `BLOCK` |
| `FraudAlert` | domain | Analyst case; enforces lifecycle transitions |
| `AlertStatus` | domain | Lifecycle enum and allowed next states |
| `FraudEvent` | domain | Sealed event records named after Kafka topics |
| `CustomerProfileRepository`, `ScreeningRepository`, `FraudAlertRepository` | repository | Spring Data JPA access, velocity count |
| `RiskPolicy` | service | Rule points, thresholds and the final decision (pure, unit-tested) |
| `FraudDetectionService` | service | Screen, assign, resolve; idempotency and analyst rules |
| `FraudRuleException` | service | Rule violation with an HTTP status |
| `FraudController`, `ScreeningRequest`, `ScreeningResponse`, `AlertResponse`, `AlertRequests` | api | REST endpoints and DTO records |
| `ApiExceptionHandler` | api | Maps errors to `ProblemDetail` |
| `RiskModel`, `StubRiskModel` | integration | ML scoring port and deterministic stub |
| `CardControlGateway`, `InMemoryCardControlGateway` | integration | Card-block port and in-memory stub |
| `FraudEventListeners` | integration | `@EventListener` stand-ins for Kafka consumers |

## From example to production
| Here | Production on the configured stack |
|---|---|
| H2 in memory, `ddl-auto` | PostgreSQL (Amazon RDS / Aurora) with Flyway migrations; `screening` partitioned by month |
| `ApplicationEventPublisher` + `@EventListener`, in the same transaction | Apache Kafka (Amazon MSK) via a transactional outbox table, keyed by `customerId`; consumers deduplicate on event id |
| Velocity counted with a SQL query | Streaming features (Kafka Streams or Flink) in a low-latency feature store such as Redis (ElastiCache) |
| `StubRiskModel` | A trained model behind an inference endpoint (for example Amazon SageMaker or an in-process model) with a strict timeout and a rules-only fallback |
| `InMemoryCardControlGateway` | The card processor's card-control API, called by an idempotent Kafka consumer |
| Analyst name in the request body | Identity from the bank's SSO (OIDC JWT), with role checks and a full audit trail |
| Thresholds as constants | Versioned risk policy, changed through model-risk governance and A/B or shadow testing |
| Logs | OpenTelemetry traces and metrics exported to Amazon CloudWatch, running on Amazon EKS |
