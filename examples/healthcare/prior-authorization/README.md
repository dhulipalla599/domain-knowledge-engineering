# Prior Authorization (runnable example)

Part of **Healthcare** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/healthcare/prior-authorization.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/healthcare/prior-authorization.md)

## What this example shows
A provider submits a **prior authorization (PA) request** to the fictional payer **Harborview Health Plan**
for a service (CPT/HCPCS code) with a diagnosis (ICD-10-CM), units, a service date and an urgency.
`PriorAuthService.submit(...)` enforces the intake rules and auto-adjudicates:

- **Idempotency** - the `Idempotency-Key` header is unique; a retry returns the original request with `200` instead of creating a duplicate case.
- `UNKNOWN_SERVICE_CODE` / `AUTH_NOT_REQUIRED` (422) - only services on the payer's PA list can be submitted.
- `MEMBER_NOT_ELIGIBLE` (422) - the member must have active coverage on the service date (`EligibilityGateway`).
- **Decision clock** - `decisionDueAt` is 7 days (`STANDARD`) or 72 hours (`EXPEDITED`) after submission. These mirror the US CMS-0057-F timeframes for impacted payers; other plans, states and countries differ.
- **Auto-approve, never auto-deny** - if the diagnosis and units meet the `CoveragePolicy` criteria the request is `APPROVED` with an authorization number; otherwise it is `PENDED` for a clinician.

A clinical reviewer then calls `POST /api/prior-auths/{id}/decision`. A denial needs a `reviewerId` and a specific
`reason` (`DENIAL_REASON_REQUIRED`, 422). The lifecycle `SUBMITTED -> APPROVED | PENDED`, `PENDED -> APPROVED | DENIED`
is enforced in `AuthStatus`/`PriorAuthRequest`; anything else is `ILLEGAL_TRANSITION` (409).

Domain events are named after their Kafka topics: `prior-auth.submitted` and `prior-auth.decided`. A listener
consumes `prior-auth.decided` and notifies the provider through `ProviderNotificationGateway`.

The coverage criteria in `data.sql` are simplified for teaching and are **not** real medical policy.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/healthcare/prior-authorization
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seed data: members `M-1001` and `M-1002` are covered through 2027; `M-2002`'s coverage ended 2026-06-30.
Policies: `70551` MRI brain, `97110` physical therapy, `J0135` adalimumab (all need PA), `99213` office visit (no PA).
Two requests are already `PENDED`: `2222...` (MRI for dizziness, standard) and `3333...` (adalimumab, expedited).

```bash
# 1. Happy path: MRI for migraine meets criteria -> auto-approved (201)
curl -s -X POST localhost:8080/api/prior-auths -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: ehr-7f3a-0001' \
  -d '{"memberId":"M-1001","providerNpi":"1234567893","serviceCode":"70551","diagnosisCode":"G43.909",
       "units":1,"serviceDate":"2027-01-10","urgency":"STANDARD"}'
```

```json
{"id":"c99c0ad7-b625-47d5-91cc-978d408630d5","memberId":"M-1001","providerNpi":"1234567893","serviceCode":"70551",
 "diagnosisCode":"G43.909","units":1,"serviceDate":"2027-01-10","urgency":"STANDARD","status":"APPROVED",
 "authorizationNumber":"AUTH-C99C0AD7","decisionDueAt":"2026-12-25T15:09:31.952Z","decidedAt":"2026-12-18T15:09:31.952Z",
 "decidedBy":"auto-adjudication","decisionReason":"Meets 70551 criteria"}
```
(`id`, `authorizationNumber` and timestamps differ on every run. Repeat the call with the same key and you get the same body with `200`.)

```bash
# 2. Rule violation: member's coverage has ended -> 422
curl -s -X POST localhost:8080/api/prior-auths -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: ehr-7f3a-0002' \
  -d '{"memberId":"M-2002","providerNpi":"1234567893","serviceCode":"70551","diagnosisCode":"G43.909",
       "units":1,"serviceDate":"2027-01-10","urgency":"STANDARD"}'
```

```json
{"type":"about:blank","title":"Prior authorization rule violated","status":422,
 "detail":"Member M-2002 has no active coverage on 2027-01-10","instance":"/api/prior-auths","code":"MEMBER_NOT_ELIGIBLE"}
```

```bash
# 3. Clinical review queue (earliest deadline first), then a reviewer's decision
curl -s 'localhost:8080/api/prior-auths?status=PENDED'
curl -s -X POST localhost:8080/api/prior-auths/22222222-2222-4222-8222-222222222222/decision \
  -H 'Content-Type: application/json' \
  -d '{"outcome":"DENIED","reviewerId":"dr-okafor","reason":"Imaging not indicated: no red-flag symptoms documented"}'
```
The decision returns the request with `"status":"DENIED"`. Sending `DENIED` without a `reason` returns 422
`DENIAL_REASON_REQUIRED`; deciding it a second time returns 409 `ILLEGAL_TRANSITION`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `PriorAuthRequest` | `domain` | Entity; lifecycle transitions, decision deadline, auth number, denial rule |
| `AuthStatus` | `domain` | Lifecycle enum and its legal transitions |
| `Urgency` | `domain` | `STANDARD` / `EXPEDITED` and their decision windows |
| `CoveragePolicy` | `domain` | Per-service PA requirement and auto-approval criteria |
| `PriorAuthEvents` | `domain` | `PriorAuthSubmitted`, `PriorAuthDecided` events and topic names |
| `RuleViolationException` | `domain` | Business rule failure with code and HTTP status |
| `PriorAuthRequestRepository`, `CoveragePolicyRepository` | `repository` | Spring Data JPA repositories |
| `PriorAuthService` | `service` | Intake rules, idempotency, auto-adjudication, reviewer decisions |
| `PriorAuthController` | `api` | REST endpoints under `/api/prior-auths` |
| `SubmitPriorAuthRequest`, `DecisionRequest`, `PriorAuthResponse` | `api` | Request/response records with validation |
| `ApiExceptionHandler` | `api` | Maps failures to RFC 9457 `ProblemDetail` with a `code` |
| `EligibilityGateway` / `InMemoryEligibilityGateway` | `integration` | Coverage check port and deterministic stub |
| `ProviderNotificationGateway` / `InMemoryProviderNotificationGateway` | `integration` | Decision notification port and recording stub |
| `PriorAuthEventListener` | `integration` | Stand-in Kafka consumer for both topics |
| `ClockConfig` | `integration` | Injectable `Clock` so deadlines are testable |

## From example to production
| Here | In production (PostgreSQL, Apache Kafka, AWS) |
|---|---|
| H2 in memory, `ddl-auto` | Amazon RDS / Aurora PostgreSQL with Flyway migrations; run `-Dspring-boot.run.profiles=postgres` against `docker-compose.yml` to try PostgreSQL locally |
| `ApplicationEventPublisher` + `@EventListener` | Transactional outbox table relayed to Apache Kafka (Amazon MSK) topics `prior-auth.submitted` / `prior-auth.decided`, keyed by request id, with idempotent consumers |
| `InMemoryEligibilityGateway` | Payer membership service or X12 270/271 eligibility through a clearinghouse |
| `InMemoryProviderNotificationGateway` | FHIR `ClaimResponse` back to the EHR (Da Vinci PAS), X12 278 response, portal inbox, fax for legacy providers |
| `CoveragePolicy` prefix match | Versioned medical-policy rules engine (often licensed criteria) plus document upload for clinical notes |
| `Idempotency-Key` unique column | Same, plus a unique-violation catch that re-reads the winner under concurrent retries |
| Logs | OpenTelemetry traces/metrics exported to Amazon CloudWatch; alarms on requests near `decisionDueAt` |
| No auth | OAuth2 (SMART on FHIR backend services) for providers, staff SSO for reviewers, PHI encrypted with KMS, audit log of every read |
