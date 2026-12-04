# Medical Claims and Billing (Revenue Cycle) (runnable example)

Part of **Healthcare** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/healthcare/medical-claims-and-billing-revenue-cycle.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/healthcare/medical-claims-and-billing-revenue-cycle.md)


## What this example shows
The provider side of the revenue cycle for one professional claim: build a claim from an encounter,
**scrub** it before it leaves the building, submit it to a (stubbed) clearinghouse, record the payer's
acceptance or rejection, then **post the 835 remittance** and work out what the patient owes.

Business rules enforced:

| Rule | Where | HTTP result |
|---|---|---|
| One claim per encounter (no duplicate billing) | `ClaimService.create` | 409 Conflict |
| Timely filing: service date + payer limit must not have passed | `ClaimScrubber.scrub` | 422 Unprocessable Entity |
| Every line's diagnosis pointer must reference a diagnosis on the claim; positive charge and units; no future service date | `ClaimScrubber.scrub` | 422 |
| Remittance must balance: billed = paid + all CAS adjustments | `ClaimService.postRemittance` | 422 |
| Re-delivered remittance (same trace number) is a no-op | `ClaimService.postRemittance` | 200, unchanged |
| Only legal lifecycle moves (e.g. no payment on a DRAFT claim) | `ClaimStatus` / `Claim.moveTo` | 409 |

Lifecycle: `DRAFT -> SUBMITTED -> ACCEPTED | REJECTED`, `REJECTED -> SUBMITTED` (resubmission), `ACCEPTED -> PAID | DENIED`.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/healthcare/medical-claims-and-billing-revenue-cycle
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seed data (`data.sql`): `clm-1001` clean draft, `clm-1002` draft past Bluepine's 90-day filing limit,
`clm-1003` accepted and awaiting payment, `clm-1004` draft with a member ID the payer does not know.

Submit a clean claim (happy path):

```bash
curl -s -X POST localhost:8080/api/claims/clm-1001/submit
```

```json
{"id":"clm-1001","encounterId":"enc-5001","patientName":"Maya Okafor","payerId":"bluepine","serviceDate":"<today-10>",
 "diagnosisCodes":["J02.9"],"status":"ACCEPTED","totalCharge":225.00,"paidAmount":null,"patientResponsibility":null,
 "payerClaimControlNumber":"PCN-CLM-1001","rejectionReason":null,"lines":[...]}
```

Post a balanced remittance (250.00 billed = 152.00 paid + 60.00 CO-45 + 38.00 PR-2):

```bash
curl -s -X POST localhost:8080/api/claims/clm-1003/remittances -H 'Content-Type: application/json' \
  -d '{"traceNumber":"EFT-778812","paidAmount":152.00,"adjustments":[{"groupCode":"CO","reasonCode":"45","amount":60.00},{"groupCode":"PR","reasonCode":"2","amount":38.00}]}'
```

```json
{"id":"clm-1003","status":"PAID","totalCharge":250.00,"paidAmount":152.00,"patientResponsibility":38.00, "...":"..."}
```

Business-rule failure (timely filing):

```bash
curl -s -X POST localhost:8080/api/claims/clm-1002/submit
```

```json
{"type":"about:blank","title":"Billing rule violated","status":422,
 "detail":"Claim clm-1002 failed scrubbing: timely filing limit of 90 days for Bluepine Health Plan passed on <date>",
 "instance":"/api/claims/clm-1002/submit"}
```

Clearinghouse rejection: `curl -s -X POST localhost:8080/api/claims/clm-1004/submit` returns `"status":"REJECTED"`
with `"rejectionReason":"277CA A7: subscriber/member not found"`. Other endpoints: `POST /api/claims`,
`GET /api/claims/{id}`, `GET /api/claims?status=ACCEPTED`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `Claim` | `domain` | Claim aggregate; owns lines, totals and every status change (`moveTo`) |
| `ClaimLine` | `domain` | One billed service: procedure code, units, charge, diagnosis pointer |
| `ClaimStatus` | `domain` | Lifecycle enum with the legal transitions |
| `Payer` | `domain` | Health plan with its timely-filing limit |
| `ClaimEvents` | `domain` | `ClaimSubmitted`, `ClaimAcknowledged`, `RemittancePosted` records |
| `ClaimRepository`, `PayerRepository` | `repository` | Spring Data JPA repositories |
| `ClaimScrubber` | `service` | Pre-submission edits (pure, unit-tested) |
| `ClaimService` | `service` | Create, submit, post remittance; publishes events |
| `ClaimRuleException`, `NotFoundException` | `service` | Rule violation (422) and missing resource (404) |
| `ClaimController` | `api` | REST endpoints under `/api/claims` |
| `ClaimDtos` | `api` | Request/response records with Bean Validation |
| `ApiExceptionHandler` | `api` | Maps exceptions to RFC 9457 `ProblemDetail` responses |
| `ClearinghouseGateway` / `StubClearinghouseGateway` | `integration` | Port to the clearinghouse and its deterministic stub |
| `ClaimEventListener` | `integration` | Stand-in for Kafka consumers (work queue, patient statements) |

## From example to production
| Here | In production |
|---|---|
| H2 in memory | PostgreSQL (Amazon RDS / Aurora), Flyway migrations, `numeric(12,2)` money columns; run with the `postgres` profile to try it locally |
| `ApplicationEventPublisher` + `@EventListener` | Apache Kafka topics `rcm.claim-submitted`, `rcm.claim-acknowledged`, `rcm.remittance-posted`, written through a transactional outbox and keyed by claim ID |
| `StubClearinghouseGateway` | Adapter that renders an X12 837P, sends it to a clearinghouse over SFTP or API, and consumes 999 / 277CA acknowledgements asynchronously |
| Remittance posted via REST | 835 ERA files parsed by a remittance service, matched to EFT deposits (reassociation trace number) |
| Scrubber with a few edits | Rules engine with payer-specific edits, NCCI and medical-necessity checks, code-set versions |
| Single process | Spring Boot services on Amazon EKS, secrets in AWS Secrets Manager, KMS encryption for PHI, OpenTelemetry traces and metrics to CloudWatch |
