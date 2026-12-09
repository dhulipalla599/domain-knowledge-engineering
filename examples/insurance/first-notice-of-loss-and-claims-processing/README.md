# First Notice of Loss and Claims Processing (runnable example)

Part of **Insurance** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/insurance/first-notice-of-loss-and-claims-processing.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/insurance/first-notice-of-loss-and-claims-processing.md)

## What this example shows
A small claims service that takes a **First Notice of Loss (FNOL)**, records it, checks coverage, triages it for fraud and pays it after an adjuster settles it:

- `POST /api/claims` records every notice (idempotent via the `Idempotency-Key` header), sets an initial reserve, and checks that the policy was in force on the **loss date** and covers the **peril**. Uncovered losses are still recorded, then moved to `DENIED` with a reason.
- Covered claims are scored by a fraud client; a high score or **late notice** (more than 30 days after the loss) routes the claim to the Special Investigations Unit (`REFERRED_TO_SIU`).
- A second notice for the same policy, loss date and peril while a claim is still open is rejected with `409`.
- `POST /api/claims/{id}/settlement` applies the **deductible then the limit**; a loss at or below the deductible is rejected with `422`. Settling publishes `claims.settled`, the payment listener pays and the claim becomes `PAID`.
- The claim lifecycle is the `ClaimStatus` enum; `Claim.moveTo` rejects illegal transitions (for example settling twice) with `409`.
- Domain events go through Spring's `ApplicationEventPublisher` under the Kafka topic names used on the concept page.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/insurance/first-notice-of-loss-and-claims-processing
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seeded policies are dated relative to today: `HO-1001` (home, Amara Collins), `MO-2002` (motor, Daniel Ortiz), `HO-1003` (new home policy, Grace Liu) and `HO-0999` (lapsed). Use a loss date from the last few days (`date -d '-3 days' +%F` on Linux, `date -v-3d +%F` on macOS).

Report a loss (happy path):

```bash
curl -s -X POST localhost:8080/api/claims \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: fnol-7f3a' \
  -d '{"policyNumber":"HO-1001","lossDate":"2026-12-06","peril":"WATER_ESCAPE","description":"Burst pipe under kitchen sink","estimatedLoss":12000}'
```

```json
{"id":3,"claimNumber":"CLM-000003","policyNumber":"HO-1001","status":"COVERAGE_CONFIRMED","statusReason":"Policy in force and peril covered","peril":"WATER_ESCAPE","lossDate":"2026-12-06","reportedOn":"2026-12-09","reserveAmount":12000,"fraudScore":10,"paidAmount":null,"paymentReference":null}
```

Settle it (assessed loss 11,000 minus the 1,000 deductible):

```bash
curl -s -X POST localhost:8080/api/claims/3/settlement \
  -H 'Content-Type: application/json' -d '{"adjusterId":"adj-07","assessedLoss":11000}'
```

```json
{"id":3,"claimNumber":"CLM-000003","status":"PAID","statusReason":"Payment issued","reserveAmount":0,"paidAmount":10000.00,"paymentReference":"PAY-CLM-000003", "...": "..."}
```

Business-rule failure: the same loss reported again under a new key while the first claim is open:

```bash
curl -s -X POST localhost:8080/api/claims \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: fnol-7f3b' \
  -d '{"policyNumber":"HO-1001","lossDate":"2026-12-06","peril":"WATER_ESCAPE","estimatedLoss":12000}'
```

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"An open claim already exists for policy HO-1001, WATER_ESCAPE on 2026-12-06","instance":"/api/claims"}
```

The SIU queue: `curl -s 'localhost:8080/api/claims?status=REFERRED_TO_SIU'`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `Claim` | `domain` | Claim entity; `moveTo` enforces legal lifecycle transitions, `recordPayment` closes the reserve |
| `ClaimStatus` | `domain` | Lifecycle enum and allowed transitions |
| `Policy` | `domain` | Read-only policy snapshot: `isInForceOn`, `coversPeril`, `payableFor` (deductible then limit) |
| `ClaimEvent` | `domain` | Sealed interface of domain events, one record per Kafka topic |
| `ClaimRepository`, `PolicyRepository` | `repository` | Spring Data JPA repositories, including the open-duplicate query |
| `ClaimService` | `service` | FNOL intake, coverage check, fraud triage, settlement, payment recording |
| `RuleViolationException` | `service` | Business-rule failure carrying an HTTP status |
| `ClaimController` | `api` | REST endpoints |
| `FnolRequest`, `SettlementRequest`, `ClaimResponse` | `api` | Request/response records with Bean Validation |
| `ApiExceptionHandler` | `api` | Maps failures to RFC 9457 `ProblemDetail` responses |
| `FraudScoringClient`, `StubFraudScoringClient` | `integration` | Fraud score port and deterministic rule-based stub |
| `PaymentGateway`, `StubPaymentGateway` | `integration` | Payment port and deterministic stub |
| `ClaimEventListener` | `integration` | Logs every event under its topic; consumes `claims.settled` to issue payment |

## From example to production
| Here | Production |
|---|---|
| H2 in memory, `ddl-auto` | PostgreSQL (Amazon RDS / Aurora) with Flyway migrations; run locally with the `postgres` profile and `docker compose up -d` |
| `ApplicationEventPublisher` + `@EventListener` | Apache Kafka (Amazon MSK) topics `claims.fnol-received`, `claims.coverage-denied`, `claims.referred-to-siu`, `claims.settled`, `claims.payment-issued`, written through a transactional outbox and keyed by claim id |
| Payment runs synchronously inside the settlement request | A separate payments service consumes `claims.settled`, pays through the bank or disbursement system and publishes `claims.payment-issued` |
| `StubFraudScoringClient` (two red-flag rules) | A fraud model or vendor scoring service, with SIU review of every referral |
| `StubPaymentGateway` | The insurer's disbursement system or a bank payment API, idempotent on the claim number |
| Policy rows seeded locally | Read from the policy administration system (API or replicated event stream), versioned by endorsement date |
| No authentication | OIDC (for example Amazon Cognito or the corporate IdP) with adjuster roles and settlement authority limits |
| Runs with `mvn spring-boot:run` | Container on Amazon EKS, provisioned with Terraform, traced with OpenTelemetry and exported to CloudWatch |
