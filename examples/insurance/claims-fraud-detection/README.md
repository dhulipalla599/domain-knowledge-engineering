# Claims Fraud Detection (runnable example)

Part of **Insurance** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/insurance/claims-fraud-detection.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/insurance/claims-fraud-detection.md)

## What this example shows
The fictional insurer **Harbourline Mutual** screens every claim for fraud before paying it.
`FraudScreeningService.screen(...)` turns claim facts into named indicators and a 0-100 score, then clears the claim
or refers it to the Special Investigations Unit (SIU) and holds the payment. The rules it enforces:

- **A score never denies.** It can only clear or refer. `FRAUD_CONFIRMED` is reachable only through `UNDER_INVESTIGATION`.
- **Two people and evidence.** Confirming fraud without evidence is `EVIDENCE_REQUIRED` (422); without a different approver it is `SECOND_APPROVER_REQUIRED` (422). Only the assigned investigator can close the case (`NOT_ASSIGNED_INVESTIGATOR`, 403).
- **Screenings are versioned.** The same claim version returns the same answer with `200` and publishes nothing; an older one is `STALE_CLAIM_VERSION` (409).
- **A lower score never closes an open case**, and a case cleared by an investigator is referred again only if a new indicator appears.
- `LOSS_AFTER_REPORT` (422) - the loss cannot be dated after it was reported.

Events are named after their Kafka topics: `fraud.claim-screened`, `fraud.claim-referred`, `fraud.case-closed`.

The indicators, points and threshold are made up for teaching. Real ones are calibrated and kept confidential.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/insurance/claims-fraud-detection
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seed data: `CLM-1001` (cleared) and `CLM-1002` (referred, score 65) share payout account `acct-tok-7781`; `CLM-1003` is cleared.

```bash
# 1. Early loss + shared payout account + unusual amount -> referred (201)
curl -s -X POST localhost:8080/api/fraud-screenings -H 'Content-Type: application/json' \
  -d '{"claimNumber":"CLM-2041","claimVersion":1,"claimantId":"C-501","payoutAccountToken":"acct-tok-7781",
       "policyInception":"2026-11-20","lossDate":"2026-12-02","reportedOn":"2026-12-04",
       "claimedAmount":9200,"insuredValue":10000,"claimsLast12Months":0}'
```

```json
{"id":4,"claimNumber":"CLM-2041","claimVersion":1,"status":"REFERRED","score":85,
 "indicators":[
   {"code":"EARLY_LOSS","points":25,"description":"Loss within 30 days of policy inception"},
   {"code":"SHARED_PAYOUT_ACCOUNT","points":40,"description":"Payout account already used by a different claimant"},
   {"code":"MODEL_ANOMALY","points":20,"description":"Anomaly model rates the claim as unusual"}],
 "investigatorId":null,"approverId":null,"evidence":null}
```

```bash
# 2. Assign it, then try to confirm fraud without a second person -> 422
curl -s -X POST localhost:8080/api/fraud-screenings/4/investigation \
  -H 'Content-Type: application/json' -d '{"investigatorId":"siu-04"}'
curl -s -X POST localhost:8080/api/fraud-screenings/4/outcome -H 'Content-Type: application/json' \
  -d '{"outcome":"FRAUD_CONFIRMED","investigatorId":"siu-04","approverId":"siu-04","evidence":"Report 88"}'
```

```json
{"type":"about:blank","title":"Fraud screening rule violated","status":422,
 "detail":"Confirming fraud requires approval by someone other than the investigator",
 "instance":"/api/fraud-screenings/4/outcome","code":"SECOND_APPROVER_REQUIRED"}
```

Sending `"approverId":"siu-09"` instead returns `200` with `"status":"FRAUD_CONFIRMED"`. See the SIU queue with
`curl -s 'localhost:8080/api/fraud-screenings?status=REFERRED'`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `FraudScreening` | `domain` | Entity; latest score and indicators, lifecycle, evidence and second-approver rules |
| `ScreeningStatus` | `domain` | Lifecycle enum and its legal transitions |
| `Indicator` | `domain` | Red flags with points and descriptions |
| `FraudEvent` | `domain` | Sealed interface of event records, one per Kafka topic |
| `RuleViolationException` | `domain` | Business-rule failure with a code and HTTP status |
| `FraudScreeningRepository` | `repository` | Lookup by claim, shared-account link, work queue |
| `ClaimFacts` | `service` | Immutable input: the claim as it stood at one version |
| `FraudScorer` | `service` | Turns facts into indicators and a 0-100 score |
| `FraudScreeningService` | `service` | Versioned screening, referral, assignment, outcome |
| `FraudScreeningController` | `api` | REST endpoints under `/api/fraud-screenings` |
| `ApiModels` | `api` | Validated request and response records |
| `ApiExceptionHandler` | `api` | Maps failures to `ProblemDetail` with a `code` |
| `AnomalyModelClient`, `StubAnomalyModelClient` | `integration` | Model port and deterministic stub |
| `PaymentHoldGateway`, `InMemoryPaymentHoldGateway` | `integration` | Payment hold port and in-memory stub |
| `FraudEventListener` | `integration` | Stand-in Kafka consumer; places and releases holds |

## From example to production
| Here | In production (PostgreSQL, Apache Kafka, AWS) |
|---|---|
| H2 in memory, `ddl-auto` | Amazon RDS / Aurora PostgreSQL with Flyway migrations; run `-Dspring-boot.run.profiles=postgres` against `docker-compose.yml` to try PostgreSQL locally |
| Latest assessment overwritten on `FraudScreening` | Append-only `fraud_assessment` and `case_action` tables, so any past decision can be reconstructed |
| `POST /api/fraud-screenings` | The same service method called by a Kafka consumer of claim events, plus the API for synchronous callers |
| `ApplicationEventPublisher` + `@EventListener` | Transactional outbox relayed to Amazon MSK, keyed by `claimNumber`, with idempotent consumers |
| `StubAnomalyModelClient` | A model endpoint (for example Amazon SageMaker) with a timeout, a rules-only fallback and a logged model version |
| `InMemoryPaymentHoldGateway` | The claims payment system, which must also check the fraud status itself before paying |
| Shared-account lookup | Entity resolution and link analysis over accounts, phones, addresses, vehicles and suppliers, plus industry databases where law allows |
| Ids in the request body | Staff identity taken from the SSO token, never from the payload |
| Logs | OpenTelemetry traces and metrics exported to Amazon CloudWatch |
