# Loan Origination (runnable example)

Part of **Banking** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/banking/loan-origination.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/banking/loan-origination.md)

## What this example shows
A small, complete loan origination service for an unsecured personal loan:

- **Submit** an application with an `Idempotency-Key` header; the service checks credit-check consent, blocks a second open application for the same applicant, pulls a (stubbed) credit report and runs the credit policy.
- **Automated underwriting** (`UnderwritingPolicy`): minimum score, risk-based APR, amortized monthly payment and debt-to-income (DTI). The outcome is `APPROVED`, `REFERRED` (manual review) or `DECLINED` with reason codes for the adverse action notice.
- **Underwriter decision** on referred files, **offer acceptance** (offers expire after 30 days) and **funding** through an idempotent disbursement port.
- The lifecycle is the `LoanStatus` enum; `LoanApplication` refuses illegal transitions (for example funding before acceptance).
- Domain events named after the Kafka topics (`loan.application.submitted`, `loan.application.decided`, `loan.offer.accepted`, `loan.funded`) are published with `ApplicationEventPublisher` and consumed by `LoanEventListener`.

Seeded applicants (stub bureau scores): `APP-1001` Priya Raman (762), `APP-1002` Marcus Okafor (701), `APP-1003` Elena Duarte (645, referred), `APP-1004` Tomasz Nowak (552, declined).

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/banking/loan-origination
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Happy path: Marcus applies for 15,000 over 48 months and is auto-approved.

```bash
curl -s -X POST localhost:8080/api/applications \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: 3b8e-demo-001' \
  -d '{"applicantId":"APP-1002","amount":15000.00,"termMonths":48,"creditCheckConsent":true}'
```

```json
{"id":"4285b3f0-...","applicantId":"APP-1002","amount":15000.00,"termMonths":48,"status":"APPROVED",
 "apr":10.99,"monthlyPayment":387.61,"debtToIncome":0.3053,"reasons":[],
 "offerExpiresAt":"<now + 30 days>","disbursementReference":null}
```

Then accept and fund it (use the `id` returned above):

```bash
curl -s -X POST localhost:8080/api/applications/<id>/accept   # status ACCEPTED
curl -s -X POST localhost:8080/api/applications/<id>/fund     # status FUNDED, disbursementReference DSB-...
```

Rule violation: a second open application for the same applicant is rejected.

```bash
curl -s -X POST localhost:8080/api/applications \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: 3b8e-demo-002' \
  -d '{"applicantId":"APP-1002","amount":5000.00,"termMonths":24,"creditCheckConsent":true}'
```

```json
{"type":"about:blank","title":"Loan application rule violated","status":409,
 "detail":"Applicant APP-1002 already has an open loan application","instance":"/api/applications",
 "code":"DUPLICATE_APPLICATION"}
```

Sending `"creditCheckConsent":false` returns `422` with `"code":"CONSENT_REQUIRED"`. Replaying the same `Idempotency-Key` returns the original application instead of creating a new one. `GET /api/applications?applicantId=APP-1001` lists Priya's seeded, already funded loan.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `LoanApplication` | `domain` | Aggregate root; enforces legal status transitions and offer expiry |
| `LoanStatus` | `domain` | Lifecycle enum and the allowed transitions |
| `Applicant` | `domain` | Customer with verified monthly income |
| `LoanEvents` | `domain` | Event records named after the Kafka topics |
| `BusinessRuleException` | `domain` | Rule violation with a code the API maps to HTTP |
| `LoanApplicationRepository`, `ApplicantRepository` | `repository` | Spring Data JPA access |
| `UnderwritingPolicy` | `service` | Score bands, risk-based APR, payment and DTI decision |
| `LoanOriginationService` | `service` | Submit, referral decision, accept, fund; publishes events |
| `LoanApplicationController` | `api` | REST endpoints under `/api/applications` |
| `ApiExceptionHandler` | `api` | Maps rule violations to `ProblemDetail` (404/409/422/400) |
| `CreditBureauGateway`, `StubCreditBureauGateway` | `integration` | Credit report port and deterministic stub |
| `DisbursementGateway`, `StubDisbursementGateway` | `integration` | Idempotent funding port and in-memory stub |
| `LoanEventListener` | `integration` | Stand-in for Kafka consumers (notices, servicing, audit) |

## From example to production
| In this example | In production |
|---|---|
| H2 in memory | Amazon RDS / Aurora PostgreSQL (`postgres` profile here), Flyway migrations, unique index on `idempotency_key` |
| `ApplicationEventPublisher` + `@EventListener` | Transactional outbox table relayed to Apache Kafka (Amazon MSK) topics `loan.application.submitted`, `loan.application.decided`, `loan.offer.accepted`, `loan.funded` |
| `StubCreditBureauGateway` | Adapter to a credit bureau or aggregator API over mTLS, with the raw report stored encrypted for audit |
| `StubDisbursementGateway` | Call to the core banking ledger to book the loan and credit the deposit account, keyed by application id |
| Hard-coded thresholds in `UnderwritingPolicy` | Versioned credit policy / decision engine with the policy version stored on each decision |
| Log lines in `LoanEventListener` | Notification, document generation and servicing services consuming Kafka |
| Single pod | Amazon EKS deployment, secrets in AWS Secrets Manager, OpenTelemetry traces and metrics to CloudWatch |
