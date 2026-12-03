---
title: "Loan Origination"
domain: "Banking"
generated: '2026-12-03'
author: naveenks720
reviewer: dhulipalla599
example: examples/banking/loan-origination
---

# Loan Origination

> **Domain:** Banking · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 03, 2026

> **Runnable code:** [`examples/banking/loan-origination`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/loan-origination)

## Explain It Like I'm Five

Imagine your friend wants to borrow your bike for a week. Before saying yes, you think: does my friend usually give things back? Do they already have too many borrowed toys to look after? If the answer looks good, you agree on the rules, like "back by Sunday, and you fix it if it breaks", and you both shake hands. Only after the handshake do you actually hand over the bike. If you are not sure, you might ask a parent to help you decide.

Loan origination is the bank doing exactly this with money: checking whether a customer can and will repay, agreeing the terms, getting a signature, and only then handing over the money.

## Business Overview

**Loan origination** is everything that happens between a customer asking to borrow and the money landing in their account: application, data gathering, verification, credit decision, pricing, offer, acceptance and signature, and funding (also called disbursement or booking). After funding, the loan moves to **servicing** (payments, statements, collections), which is a separate capability.

Why the business cares:

- **Revenue:** lending is a core profit engine for most banks. Interest income depends on approving enough good loans, and slow or clumsy applications lose customers to competitors that decide in minutes.
- **Risk:** every approval is a bet that the borrower will repay. A credit policy that is too loose causes losses later; one that is too tight leaves money on the table. The decision made at origination is very hard to undo after funding.
- **Regulation:** lending is heavily regulated, and the rules differ by country and product. Common themes are fair lending (no discrimination on protected characteristics), responsible lending or affordability checks, consent and permissible purpose for pulling credit reports, disclosure of the cost of credit (for example APR), and telling declined applicants why (adverse action notices in the US). Engineers should expect the exact rules to come from compliance, per jurisdiction and per product.
- **Customer experience:** a loan is often tied to a life event (a car, a wedding, a home repair). Clear status, a fast decision and no repeated document requests drive conversion and trust.

Where it sits in the value chain: **onboarding and KYC** establishes who the customer is; **loan origination** decides whether and on what terms to lend; **core banking** books the loan and moves the money; **servicing and collections** manage the loan until it is repaid or written off. Mortgages, auto loans, credit cards, small business loans and personal loans all share this shape, with mortgages adding much heavier collateral, valuation and closing steps.

## Real-World Example

**Harbor Lane Bank**, a fictional regional bank, offers an unsecured personal loan of 1,000 to 50,000 over 12 to 84 months.

1. **Application.** Marcus Okafor, an existing customer, opens the mobile app on a Tuesday evening and asks for 15,000 over 48 months to consolidate two store cards. Because he passed KYC when he opened his current account, the app pre-fills his identity and verified monthly income of 5,200. He ticks the box consenting to a credit check and submits.
2. **Duplicate and consent checks.** The origination service confirms there is no other open application for Marcus and that consent was captured. His phone retried the request after a network blip; the bank recognises the same idempotency key and does not create a second application or pull credit twice.
3. **Credit report.** The service pulls Marcus's report from a credit bureau: score 701 and 1,200 of existing monthly debt payments.
4. **Automated underwriting.** The credit policy prices a score of 701 at 10.99% APR. The monthly payment on 15,000 over 48 months at that rate is 387.61. Debt-to-income is (1,200 + 387.61) / 5,200 = 30.5%, under the 43% auto-approve limit. Decision: **approved**, in under two seconds.
5. **Offer.** The app shows the amount, APR, monthly payment, total cost and the date the offer expires (30 days). The required disclosures are generated from the same numbers.
6. **Acceptance.** Marcus reviews the loan agreement and signs electronically. The application moves to **accepted**.
7. **Funding.** The service asks core banking to book the loan and credit Marcus's current account. Core banking returns a booking reference, the application moves to **funded**, and servicing opens the loan account with a first payment date.

Meanwhile Elena Duarte (score 645) applies for 8,000. Her score is in the review band, so the system **refers** her file to Sanjay, an underwriter, who checks her bank statements and approves with a note. Tomasz Nowak (score 552) is automatically **declined**; the system queues an adverse action notice listing the principal reason, "credit score below minimum".

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Applicant (borrower) | A fast, clear decision and an offer they understand | Being declined without a reason, hidden fees, being asked for the same documents twice |
| Loan officer / branch or call-centre staff | To help customers apply and see application status | Systems that disagree with each other, not knowing why a case is stuck |
| Underwriter | Complete, verified data and clear policy for referred files | Approving a loan that defaults, unclear overrides, audit findings |
| Credit risk / policy team | To change scorecards, cut-offs and pricing safely | Untested policy changes going live, models drifting |
| Compliance and fair lending | Consent, disclosures, adverse action reasons and a full audit trail | Discrimination findings, missing notices, regulatory fines |
| Operations / funding team | Clean handoff to core banking and no double payouts | Funding the wrong account or funding twice |
| Credit bureau (external) | Permissible purpose and correct use of its data | Data misuse, contract breaches |
| Core banking (internal system) | A single, idempotent booking instruction per loan | Duplicate bookings, mismatched amounts |

## Use Case Diagram

```mermaid
flowchart LR
    applicant["👤 Applicant"]
    officer["👤 Loan officer"]
    underwriter["👤 Underwriter"]
    risk["👤 Credit risk team"]
    bureau["👤 Credit bureau"]
    core["👤 Core banking"]
    subgraph LOS["Loan Origination System"]
        uc1(["Submit loan application"])
        uc2(["Pull credit report"])
        uc3(["Run automated underwriting"])
        uc4(["Review referred application"])
        uc5(["Accept loan offer"])
        uc6(["Fund loan"])
        uc7(["Track application status"])
        uc8(["Maintain credit policy"])
        uc9(["Send adverse action notice"])
    end
    applicant --> uc1
    applicant --> uc5
    applicant --> uc7
    officer --> uc1
    officer --> uc7
    underwriter --> uc4
    risk --> uc8
    uc2 --> bureau
    uc6 --> core
    uc1 -.->|include| uc2
    uc1 -.->|include| uc3
    uc4 -.->|extend| uc3
    uc9 -.->|extend| uc3
    uc5 -.->|include| uc6
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Submit loan application | Applicant (or loan officer on their behalf) | Ask to borrow a specific amount over a term | Application recorded once and decisioned |
| Pull credit report | Credit bureau (secondary) | Obtain score and existing obligations with consent | Report stored and linked to the application |
| Run automated underwriting | System | Apply credit policy and pricing | Approved, referred or declined with reasons |
| Review referred application | Underwriter | Decide files the policy cannot auto-decide | Approved or declined with a recorded rationale |
| Accept loan offer | Applicant | Agree the terms before the offer expires | Application accepted, agreement signed |
| Fund loan | Core banking (secondary) | Book the loan and pay out exactly once | Funds credited, booking reference stored |
| Track application status | Applicant, loan officer | See where the application is | Current status and next step shown |
| Maintain credit policy | Credit risk team | Change cut-offs and pricing under governance | New policy version active, old decisions traceable |
| Send adverse action notice | System | Tell a declined applicant the principal reasons | Notice issued within the required time |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Origination | The whole journey from application to funded loan |
| Underwriting | Deciding whether to lend and on what terms, using a credit policy |
| Credit score | A number from a bureau model summarising how likely someone is to repay |
| Debt-to-income (DTI) | Monthly debt payments (including the new loan) divided by gross monthly income |
| APR | Annual percentage rate: the yearly cost of credit, used in disclosures |
| Risk-based pricing | Charging a higher rate to borrowers with a higher expected default risk |
| Referral (refer) | Auto-decision cannot decide, so a human underwriter reviews the file |
| Adverse action notice | A notice telling a declined applicant the main reasons (a US requirement; other countries have their own rules) |
| Offer expiry | The date after which approved terms are no longer valid and the customer must re-apply |
| Disbursement / funding | Paying out the loan money and booking the loan on the ledger |
| Amortization | A repayment schedule where each equal payment covers interest and some principal |
| Hard vs soft pull | A hard credit inquiry is recorded on the file and can affect the score; a soft one is not |

## Process Flow

The applicant submits an application with consent. The system rejects duplicates and replays, pulls a credit report, and runs the credit policy. Low scores and unaffordable DTI are declined with reasons; strong applications are approved and priced automatically; borderline ones are referred to an underwriter. An approved offer has an expiry date. When the applicant accepts in time, the system instructs core banking to fund the loan exactly once, and servicing takes over.

```mermaid
flowchart TD
    A["Applicant submits application"] --> B{"Same idempotency key seen before?"}
    B -->|Yes| B1["Return original application"]
    B -->|No| C{"Credit check consent given?"}
    C -->|No| C1["Reject: consent required"]
    C -->|Yes| D{"Another open application?"}
    D -->|Yes| D1["Reject: duplicate application"]
    D -->|No| E["Pull credit report"]
    E --> F{"Score below minimum?"}
    F -->|Yes| X["Declined"]
    F -->|No| G["Price APR and compute payment and DTI"]
    G --> H{"DTI above hard limit?"}
    H -->|Yes| X
    H -->|No| I{"Score and DTI in auto-approve range?"}
    I -->|No| R["Referred to underwriter"]
    R --> R1{"Underwriter approves?"}
    R1 -->|No| X
    R1 -->|Yes| J["Approved: offer with expiry"]
    I -->|Yes| J
    X --> X1["Send adverse action notice"]
    J --> K{"Accepted before expiry?"}
    K -->|No| K1["Offer expired: re-apply"]
    K -->|Yes| L["Accepted"]
    L --> M["Core banking books and disburses"]
    M --> N["Funded: hand over to servicing"]
```

```mermaid
sequenceDiagram
    actor Applicant
    participant App as Mobile app
    participant LOS as Origination service
    participant Bureau as Credit bureau
    participant Core as Core banking
    participant Kafka as Event bus
    Applicant->>App: Enter amount, term, consent
    App->>LOS: POST application with Idempotency-Key
    LOS->>Kafka: loan.application.submitted
    LOS->>Bureau: Pull credit report
    Bureau-->>LOS: Score and monthly debt
    LOS->>LOS: Apply credit policy
    LOS->>Kafka: loan.application.decided
    LOS-->>App: APPROVED with APR, payment, expiry
    Applicant->>App: Review and sign agreement
    App->>LOS: Accept offer
    LOS->>Kafka: loan.offer.accepted
    App->>LOS: Fund
    LOS->>Core: Book loan and credit account
    Core-->>LOS: Booking reference
    LOS->>Kafka: loan.funded
    LOS-->>App: FUNDED
```

## Business Rules and Edge Cases

- **Idempotent submission.** Mobile networks retry. Without an idempotency key, one tap can create two applications and two hard credit pulls, which can hurt the customer's score. Store the key with a unique constraint and return the original result on replay.
- **One open application per applicant per product.** Two parallel applications can each pass affordability on their own but be unaffordable together. Block or merge duplicates; enforce it in the database or with a lock, not only with a read-then-insert check.
- **Consent before the credit pull.** In many jurisdictions you need permissible purpose or explicit consent before a hard inquiry. Record when and how consent was given, and refuse the pull without it.
- **Money is decimal, not floating point.** Use `BigDecimal`/`NUMERIC`, round only at defined points (usually to cents on the payment), and state the rounding mode. A cent of difference between the disclosure and the agreement is a compliance problem.
- **DTI uses the new payment.** A common bug is computing DTI from existing debt only. The new loan's payment at the offered rate must be included, which means pricing must happen before the affordability check.
- **Decline reasons are data.** Declines must carry machine-readable principal reasons so the adverse action notice can be generated. Keep them on the decision record, not only in logs.
- **Policy version on every decision.** Cut-offs and pricing change. Store which policy version decided each application so auditors and model validators can reproduce it.
- **Offer expiry and rate locks.** An approval is valid only for a period. Accepting after expiry must fail; the customer re-applies with fresh data. Credit data also ages, so some lenders re-pull before funding.
- **Strict state machine.** Funding before acceptance, accepting a declined loan, or approving a funded one must be impossible. Enforce transitions in the domain model and use optimistic locking so an underwriter and the customer cannot race.
- **Exactly-once funding.** The disbursement call to core banking can time out after the money moved. Retry with the same idempotency reference (the application id) and reconcile; never generate a new reference on retry.
- **Partial failure between decision and event.** If the database commits but the event is lost, downstream notices and servicing never happen. Use a transactional outbox so state and events commit together.
- **Fair lending.** Do not use protected characteristics, or obvious proxies for them, in the decision. What is protected differs by country, so this is a compliance-owned list.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Customer applies | `LoanApplicationController`, `LoanOriginationService.submit` | `loan_application` | `loan.application.submitted` |
| Retry of the same request | Idempotency lookup in `LoanApplicationRepository` | `loan_application.idempotency_key` | none (original returned) |
| Credit check with consent | `CreditBureauGateway` | `credit_report` | none |
| Automated underwriting and pricing | `UnderwritingPolicy.evaluate` | `loan_application` (apr, payment, DTI, reasons) | `loan.application.decided` |
| Manual review of referred files | `LoanOriginationService.resolveReferral` | `loan_application`, `underwriting_decision` | `loan.application.decided` |
| Offer accepted and signed | `LoanOriginationService.acceptOffer` | `loan_application` | `loan.offer.accepted` |
| Funding / booking | `DisbursementGateway` to core banking | `loan_application.disbursement_reference` | `loan.funded` |
| Adverse action notice, offer letter | Notification service (Kafka consumer) | notice records | consumes `loan.application.decided` |
| Loan account opened | Servicing (Kafka consumer) | servicing loan account | consumes `loan.funded` |

## Architecture

```mermaid
flowchart LR
    web["Web and mobile apps"] --> gw["API gateway"]
    staff["Underwriter workbench"] --> gw
    gw --> los["Loan origination service"]
    los --> db[("PostgreSQL: applications, decisions, outbox")]
    los --> bureau["Credit bureau API"]
    los --> core["Core banking ledger"]
    los --> policy["Credit policy / decision engine"]
    db --> relay["Outbox relay"]
    relay --> kafka{{"Apache Kafka"}}
    kafka --> notify["Notification and documents service"]
    kafka --> servicing["Loan servicing"]
    kafka --> audit["Audit and reporting"]
    kafka --> analytics["Credit risk analytics"]
```

**Service boundaries.** The *loan origination service* owns the application aggregate and its state machine; it is the only writer of `loan_application`. The *credit policy* is kept as a separate, versioned component (a library or decision engine) because the risk team changes it on a different cadence than engineers change workflow code, and every change needs governance. *Credit bureau* and *core banking* sit behind ports because they are external or owned by other teams, slow, and must be called idempotently. *Notifications*, *servicing*, *audit* and *analytics* react to Kafka events rather than being called synchronously, so a slow letter-generation system cannot block a credit decision, and new consumers can be added without changing origination.

## Data Model

```sql
CREATE TABLE applicant (
    id              VARCHAR(32) PRIMARY KEY,
    full_name       TEXT          NOT NULL,
    monthly_income  NUMERIC(12,2) NOT NULL CHECK (monthly_income > 0)
);

CREATE TABLE loan_application (
    id                      UUID PRIMARY KEY,
    idempotency_key         VARCHAR(100) NOT NULL UNIQUE,
    applicant_id            VARCHAR(32)  NOT NULL REFERENCES applicant(id),
    amount                  NUMERIC(12,2) NOT NULL CHECK (amount BETWEEN 1000 AND 50000),
    term_months             INT          NOT NULL CHECK (term_months BETWEEN 12 AND 84),
    status                  VARCHAR(16)  NOT NULL,
    apr                     NUMERIC(5,2),
    monthly_payment         NUMERIC(12,2),
    debt_to_income          NUMERIC(6,4),
    decision_reasons        TEXT,
    policy_version          VARCHAR(20),
    submitted_at            TIMESTAMPTZ  NOT NULL,
    decided_at              TIMESTAMPTZ,
    offer_expires_at        TIMESTAMPTZ,
    disbursement_reference  VARCHAR(40) UNIQUE,
    version                 BIGINT       NOT NULL DEFAULT 0
);
-- At most one open application per applicant.
CREATE UNIQUE INDEX one_open_application
    ON loan_application (applicant_id)
    WHERE status IN ('SUBMITTED', 'REFERRED', 'APPROVED', 'ACCEPTED');

CREATE TABLE credit_report (
    id               UUID PRIMARY KEY,
    application_id   UUID        NOT NULL REFERENCES loan_application(id),
    bureau           VARCHAR(20) NOT NULL,
    score            INT         NOT NULL,
    monthly_debt     NUMERIC(12,2) NOT NULL,
    consent_at       TIMESTAMPTZ NOT NULL,
    pulled_at        TIMESTAMPTZ NOT NULL,
    raw_report_ref   TEXT        -- pointer to the encrypted original
);

CREATE TABLE underwriting_decision (
    id               UUID PRIMARY KEY,
    application_id   UUID        NOT NULL REFERENCES loan_application(id),
    decided_by       VARCHAR(64) NOT NULL,   -- 'SYSTEM' or an underwriter id
    outcome          VARCHAR(16) NOT NULL,
    reasons          TEXT        NOT NULL,
    policy_version   VARCHAR(20) NOT NULL,
    decided_at       TIMESTAMPTZ NOT NULL
);

CREATE TABLE outbox_event (
    id             UUID PRIMARY KEY,
    topic          VARCHAR(64) NOT NULL,
    aggregate_id   UUID        NOT NULL,
    payload        JSONB       NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    published_at   TIMESTAMPTZ
);
```

The runnable example keeps only `applicant` and `loan_application` (with reasons inlined) to stay small; the other three tables show what production adds.

```mermaid
erDiagram
    APPLICANT ||--o{ LOAN_APPLICATION : submits
    LOAN_APPLICATION ||--o{ CREDIT_REPORT : "is based on"
    LOAN_APPLICATION ||--o{ UNDERWRITING_DECISION : "is decided by"
    LOAN_APPLICATION ||--o{ OUTBOX_EVENT : emits
    APPLICANT {
        varchar id PK
        text full_name
        numeric monthly_income
    }
    LOAN_APPLICATION {
        uuid id PK
        varchar idempotency_key UK
        varchar applicant_id FK
        numeric amount
        int term_months
        varchar status
        numeric apr
        numeric monthly_payment
        numeric debt_to_income
        timestamptz offer_expires_at
        varchar disbursement_reference
    }
    CREDIT_REPORT {
        uuid id PK
        uuid application_id FK
        int score
        numeric monthly_debt
        timestamptz consent_at
    }
    UNDERWRITING_DECISION {
        uuid id PK
        uuid application_id FK
        varchar decided_by
        varchar outcome
        varchar policy_version
    }
    OUTBOX_EVENT {
        uuid id PK
        varchar topic
        uuid aggregate_id
        jsonb payload
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/applications` | Submit an application (requires `Idempotency-Key` header); returns the automated decision |
| GET | `/api/applications/{id}` | Get one application with its status and offer |
| GET | `/api/applications?applicantId=` | List an applicant's applications, newest first |
| POST | `/api/applications/{id}/referral-decision` | Underwriter approves or declines a referred application |
| POST | `/api/applications/{id}/accept` | Applicant accepts the offer before it expires |
| POST | `/api/applications/{id}/fund` | Book and disburse an accepted loan (idempotent) |

Example: submit an application.

```http
POST /api/applications
Idempotency-Key: 3b8e-demo-001
Content-Type: application/json
```

```json
{
  "applicantId": "APP-1002",
  "amount": 15000.00,
  "termMonths": 48,
  "creditCheckConsent": true
}
```

Response `201 Created`:

```json
{
  "id": "4285b3f0-6495-4f0c-8f6a-af766e4a7e7d",
  "applicantId": "APP-1002",
  "amount": 15000.00,
  "termMonths": 48,
  "status": "APPROVED",
  "apr": 10.99,
  "monthlyPayment": 387.61,
  "debtToIncome": 0.3053,
  "reasons": [],
  "offerExpiresAt": "2027-01-02T15:05:33.680Z",
  "disbursementReference": null
}
```

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `loan.application.submitted` | Loan origination service | Audit, analytics (funnel) | applicationId, applicantId, amount, termMonths, occurredAt |
| `loan.application.decided` | Loan origination service | Notifications (offer or adverse action notice), audit, credit risk analytics | applicationId, applicantId, decision, reasons, occurredAt |
| `loan.offer.accepted` | Loan origination service | Document service (agreement), audit | applicationId, applicantId, amount, apr, occurredAt |
| `loan.funded` | Loan origination service | Loan servicing (open loan account), finance, notifications | applicationId, applicantId, amount, disbursementReference, occurredAt |

**Ordering.** Key every topic by `applicationId` so all events for one application land on the same partition and are consumed in order (submitted, decided, accepted, funded). Consumers should still check the status they hold before acting, because a referral can produce two `decided` events (REFERRED, then APPROVED or DECLINED).

**Idempotency.** Delivery is at least once. Consumers de-duplicate on an event id or on (`applicationId`, event type, status); servicing must never open two loan accounts for one `loan.funded`. Publish through a transactional outbox so an event is never emitted for a state change that rolled back, and never lost for one that committed.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3). The Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS with TypeScript, showing the same logic, names and rules.

### The credit policy: `UnderwritingPolicy.evaluate`

This is the key business rule: minimum score, risk-based APR, payment and DTI including the new loan, then approve, refer or decline with reason codes.

=== "Java"

    ```java
    public Result evaluate(int creditScore, BigDecimal monthlyDebt, BigDecimal monthlyIncome,
                           BigDecimal amount, int termMonths) {
        if (creditScore < MIN_SCORE) {
            return new Result(LoanStatus.DECLINED, null, null, null, List.of("CREDIT_SCORE_BELOW_MINIMUM"));
        }
        BigDecimal apr = aprFor(creditScore);
        BigDecimal payment = monthlyPayment(amount, apr, termMonths);
        BigDecimal dti = monthlyDebt.add(payment).divide(monthlyIncome, 4, RoundingMode.HALF_UP);

        if (dti.compareTo(HARD_MAX_DTI) > 0) {
            return new Result(LoanStatus.DECLINED, apr, payment, dti, List.of("DEBT_TO_INCOME_TOO_HIGH"));
        }
        List<String> reviewReasons = new ArrayList<>();
        if (creditScore < AUTO_APPROVE_SCORE) {
            reviewReasons.add("SCORE_IN_REVIEW_BAND");
        }
        if (dti.compareTo(AUTO_APPROVE_MAX_DTI) > 0) {
            reviewReasons.add("DTI_IN_REVIEW_BAND");
        }
        LoanStatus outcome = reviewReasons.isEmpty() ? LoanStatus.APPROVED : LoanStatus.REFERRED;
        return new Result(outcome, apr, payment, dti, List.copyOf(reviewReasons));
    }
    ```

=== "Python"

    ```python
    from decimal import Decimal, ROUND_HALF_UP

    MIN_SCORE = 580
    AUTO_APPROVE_SCORE = 680
    AUTO_APPROVE_MAX_DTI = Decimal("0.43")
    HARD_MAX_DTI = Decimal("0.50")


    def evaluate(credit_score: int, monthly_debt: Decimal, monthly_income: Decimal,
                 amount: Decimal, term_months: int) -> Result:
        if credit_score < MIN_SCORE:
            return Result(LoanStatus.DECLINED, None, None, None, ["CREDIT_SCORE_BELOW_MINIMUM"])
        apr = apr_for(credit_score)
        payment = monthly_payment(amount, apr, term_months)
        dti = ((monthly_debt + payment) / monthly_income).quantize(Decimal("0.0001"), ROUND_HALF_UP)

        if dti > HARD_MAX_DTI:
            return Result(LoanStatus.DECLINED, apr, payment, dti, ["DEBT_TO_INCOME_TOO_HIGH"])
        review_reasons: list[str] = []
        if credit_score < AUTO_APPROVE_SCORE:
            review_reasons.append("SCORE_IN_REVIEW_BAND")
        if dti > AUTO_APPROVE_MAX_DTI:
            review_reasons.append("DTI_IN_REVIEW_BAND")
        outcome = LoanStatus.APPROVED if not review_reasons else LoanStatus.REFERRED
        return Result(outcome, apr, payment, dti, review_reasons)
    ```

=== "Node.js"

    ```typescript
    import Decimal from 'decimal.js';

    const MIN_SCORE = 580;
    const AUTO_APPROVE_SCORE = 680;
    const AUTO_APPROVE_MAX_DTI = new Decimal('0.43');
    const HARD_MAX_DTI = new Decimal('0.50');

    @Injectable()
    export class UnderwritingPolicy {
      evaluate(creditScore: number, monthlyDebt: Decimal, monthlyIncome: Decimal,
               amount: Decimal, termMonths: number): Result {
        if (creditScore < MIN_SCORE) {
          return { outcome: LoanStatus.DECLINED, apr: null, monthlyPayment: null, debtToIncome: null,
                   reasons: ['CREDIT_SCORE_BELOW_MINIMUM'] };
        }
        const apr = aprFor(creditScore);
        const payment = monthlyPayment(amount, apr, termMonths);
        const dti = monthlyDebt.plus(payment).div(monthlyIncome).toDecimalPlaces(4, Decimal.ROUND_HALF_UP);

        if (dti.gt(HARD_MAX_DTI)) {
          return { outcome: LoanStatus.DECLINED, apr, monthlyPayment: payment, debtToIncome: dti,
                   reasons: ['DEBT_TO_INCOME_TOO_HIGH'] };
        }
        const reviewReasons: string[] = [];
        if (creditScore < AUTO_APPROVE_SCORE) reviewReasons.push('SCORE_IN_REVIEW_BAND');
        if (dti.gt(AUTO_APPROVE_MAX_DTI)) reviewReasons.push('DTI_IN_REVIEW_BAND');
        const outcome = reviewReasons.length === 0 ? LoanStatus.APPROVED : LoanStatus.REFERRED;
        return { outcome, apr, monthlyPayment: payment, debtToIncome: dti, reasons: reviewReasons };
      }
    }
    ```

### Submission rules: `LoanOriginationService.submit`

Idempotent replay, consent, one open application per applicant, then credit pull, policy and events.

=== "Java"

    ```java
    /** Submit and auto-decision an application. Replaying the same Idempotency-Key returns the original. */
    @Transactional
    public LoanApplication submit(String idempotencyKey, String applicantId, BigDecimal amount, int termMonths,
                                  boolean creditCheckConsent) {
        Optional<LoanApplication> replay = applications.findByIdempotencyKey(idempotencyKey);
        if (replay.isPresent()) {
            return replay.get();
        }
        if (!creditCheckConsent) {
            throw new BusinessRuleException(Code.CONSENT_REQUIRED,
                    "Applicant consent is required before a credit report can be pulled");
        }
        Applicant applicant = applicants.findById(applicantId)
                .orElseThrow(() -> new BusinessRuleException(Code.NOT_FOUND, "Unknown applicant " + applicantId));
        if (applications.existsByApplicantIdAndStatusIn(applicantId, LoanStatus.OPEN)) {
            throw new BusinessRuleException(Code.DUPLICATE_APPLICATION,
                    "Applicant " + applicantId + " already has an open loan application");
        }

        Instant now = clock.instant();
        LoanApplication application = applications.save(
                new LoanApplication(idempotencyKey, applicantId, amount, termMonths, now));
        events.publishEvent(new LoanEvents.ApplicationSubmitted(
                application.getId(), applicantId, amount, termMonths, now));

        CreditReport report = creditBureau.pull(applicantId);
        UnderwritingPolicy.Result result = policy.evaluate(
                report.score(), report.monthlyDebt(), applicant.getMonthlyIncome(), amount, termMonths);
        application.recordDecision(result.outcome(), result.apr(), result.monthlyPayment(), result.debtToIncome(),
                result.reasons(), now, now.plus(OFFER_VALIDITY));
        events.publishEvent(new LoanEvents.ApplicationDecided(
                application.getId(), applicantId, result.outcome(), result.reasons(), now));
        return application;
    }
    ```

=== "Python"

    ```python
    OFFER_VALIDITY = timedelta(days=30)


    def submit(self, idempotency_key: str, applicant_id: str, amount: Decimal, term_months: int,
               credit_check_consent: bool) -> LoanApplication:
        with self.session.begin():
            replay = self.session.scalar(
                select(LoanApplication).where(LoanApplication.idempotency_key == idempotency_key))
            if replay is not None:
                return replay
            if not credit_check_consent:
                raise BusinessRuleError(Code.CONSENT_REQUIRED,
                                        "Applicant consent is required before a credit report can be pulled")
            applicant = self.session.get(Applicant, applicant_id)
            if applicant is None:
                raise BusinessRuleError(Code.NOT_FOUND, f"Unknown applicant {applicant_id}")
            open_exists = self.session.scalar(select(exists().where(
                LoanApplication.applicant_id == applicant_id,
                LoanApplication.status.in_(LoanStatus.OPEN))))
            if open_exists:
                raise BusinessRuleError(Code.DUPLICATE_APPLICATION,
                                        f"Applicant {applicant_id} already has an open loan application")

            now = self.clock.now()
            application = LoanApplication.new(idempotency_key, applicant_id, amount, term_months, now)
            self.session.add(application)
            self.session.flush()
            self.events.publish(ApplicationSubmitted(application.id, applicant_id, amount, term_months, now))

            report = self.credit_bureau.pull(applicant_id)
            result = self.policy.evaluate(report.score, report.monthly_debt, applicant.monthly_income,
                                          amount, term_months)
            application.record_decision(result.outcome, result.apr, result.monthly_payment,
                                        result.debt_to_income, result.reasons, now, now + OFFER_VALIDITY)
            self.events.publish(ApplicationDecided(application.id, applicant_id, result.outcome,
                                                   result.reasons, now))
            return application
    ```

=== "Node.js"

    ```typescript
    const OFFER_VALIDITY_MS = 30 * 24 * 60 * 60 * 1000;

    async submit(idempotencyKey: string, applicantId: string, amount: Decimal, termMonths: number,
                 creditCheckConsent: boolean): Promise<LoanApplication> {
      return this.dataSource.transaction(async (tx) => {
        const replay = await tx.findOneBy(LoanApplication, { idempotencyKey });
        if (replay) return replay;
        if (!creditCheckConsent) {
          throw new BusinessRuleError(Code.CONSENT_REQUIRED,
            'Applicant consent is required before a credit report can be pulled');
        }
        const applicant = await tx.findOneBy(Applicant, { id: applicantId });
        if (!applicant) throw new BusinessRuleError(Code.NOT_FOUND, `Unknown applicant ${applicantId}`);
        if (await tx.existsBy(LoanApplication, { applicantId, status: In(OPEN_STATUSES) })) {
          throw new BusinessRuleError(Code.DUPLICATE_APPLICATION,
            `Applicant ${applicantId} already has an open loan application`);
        }

        const now = this.clock.now();
        const application = await tx.save(LoanApplication.create(idempotencyKey, applicantId, amount, termMonths, now));
        this.events.emit('loan.application.submitted', { applicationId: application.id, applicantId, amount, termMonths, occurredAt: now });

        const report = await this.creditBureau.pull(applicantId);
        const result = this.policy.evaluate(report.score, report.monthlyDebt, applicant.monthlyIncome, amount, termMonths);
        application.recordDecision(result.outcome, result.apr, result.monthlyPayment, result.debtToIncome,
          result.reasons, now, new Date(now.getTime() + OFFER_VALIDITY_MS));
        await tx.save(application);
        this.events.emit('loan.application.decided', { applicationId: application.id, applicantId,
          decision: result.outcome, reasons: result.reasons, occurredAt: now });
        return application;
      });
    }
    ```

### The endpoint: `LoanApplicationController.submit`

=== "Java"

    ```java
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanApplicationResponse submit(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                          @Valid @RequestBody SubmitApplicationRequest request) {
        return LoanApplicationResponse.from(service.submit(idempotencyKey, request.applicantId(),
                request.amount(), request.termMonths(), request.creditCheckConsent()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/applications", status_code=201, response_model=LoanApplicationResponse)
    def submit(request: SubmitApplicationRequest,
               idempotency_key: str = Header(alias="Idempotency-Key"),
               service: LoanOriginationService = Depends(get_service)) -> LoanApplicationResponse:
        return LoanApplicationResponse.from_entity(service.submit(
            idempotency_key, request.applicant_id, request.amount, request.term_months,
            request.credit_check_consent))
    ```

=== "Node.js"

    ```typescript
    @Post()
    @HttpCode(201)
    async submit(@Headers('idempotency-key') idempotencyKey: string,
                 @Body() request: SubmitApplicationRequest): Promise<LoanApplicationResponse> {
      if (!idempotencyKey) throw new BadRequestException('Idempotency-Key header is required');
      return LoanApplicationResponse.from(await this.service.submit(idempotencyKey, request.applicantId,
        new Decimal(request.amount), request.termMonths, request.creditCheckConsent));
    }
    ```

Full source: [`UnderwritingPolicy.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/loan-origination/src/main/java/com/dke/banking/loan_origination/service/UnderwritingPolicy.java), [`LoanOriginationService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/loan-origination/src/main/java/com/dke/banking/loan_origination/service/LoanOriginationService.java), [`LoanApplicationController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/loan-origination/src/main/java/com/dke/banking/loan_origination/api/LoanApplicationController.java).

## Frontend Screen

The most important screen is the decision and offer screen the applicant sees right after submitting.

```tsx
import { useState } from 'react';

type LoanStatus = 'SUBMITTED' | 'REFERRED' | 'APPROVED' | 'DECLINED' | 'ACCEPTED' | 'FUNDED' | 'WITHDRAWN';

interface LoanApplication {
  id: string;
  amount: number;
  termMonths: number;
  status: LoanStatus;
  apr: number | null;
  monthlyPayment: number | null;
  reasons: string[];
  offerExpiresAt: string | null;
}

const money = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });

export function LoanOfferScreen({ application, onChange }: {
  application: LoanApplication;
  onChange: (updated: LoanApplication) => void;
}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function accept() {
    setBusy(true);
    setError(null);
    try {
      const res = await fetch(`/api/applications/${application.id}/accept`, { method: 'POST' });
      const body = await res.json();
      if (!res.ok) throw new Error(body.detail ?? 'Could not accept the offer');
      onChange(body);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  }

  if (application.status === 'DECLINED') {
    return (
      <section aria-live="polite">
        <h2>We can't offer you this loan right now</h2>
        <p>We'll send you a letter explaining the main reasons within the required time frame.</p>
      </section>
    );
  }
  if (application.status === 'REFERRED') {
    return <section aria-live="polite"><h2>An underwriter is reviewing your application</h2></section>;
  }

  const { amount, termMonths, apr, monthlyPayment, offerExpiresAt } = application;
  const totalRepaid = (monthlyPayment ?? 0) * termMonths;

  return (
    <section aria-live="polite">
      <h2>Your loan offer</h2>
      <dl>
        <dt>Amount</dt><dd>{money.format(amount)}</dd>
        <dt>Term</dt><dd>{termMonths} months</dd>
        <dt>APR</dt><dd>{apr}%</dd>
        <dt>Monthly payment</dt><dd>{money.format(monthlyPayment ?? 0)}</dd>
        <dt>Total repaid (approx.)</dt><dd>{money.format(totalRepaid)}</dd>
        {offerExpiresAt && <><dt>Offer valid until</dt><dd>{new Date(offerExpiresAt).toLocaleDateString()}</dd></>}
      </dl>
      {error && <p role="alert">{error}</p>}
      {application.status === 'APPROVED' && (
        <button onClick={accept} disabled={busy}>{busy ? 'Accepting…' : 'Accept and sign'}</button>
      )}
      {application.status === 'ACCEPTED' && <p>Accepted. We're sending the money to your account.</p>}
      {application.status === 'FUNDED' && <p>Funded. The money is in your account.</p>}
    </section>
  );
}
```

In a real product the exact disclosure wording and layout (APR prominence, total cost of credit) is set by compliance for each jurisdiction, and the total repaid would come from the server, not be calculated in the browser.

## Cloud Deployment

On AWS, the origination service runs as a Deployment on **Amazon EKS** behind an Application Load Balancer and API gateway. Main managed services:

- **Amazon Aurora PostgreSQL** (Multi-AZ) for applications, decisions and the outbox.
- **Amazon MSK** (managed Apache Kafka) for the `loan.*` topics.
- **AWS Secrets Manager** for database and bureau credentials, injected through IRSA (IAM roles for service accounts); **AWS KMS** for encryption at rest, including stored credit reports in **Amazon S3**.
- **AWS PrivateLink / NAT with egress allow-listing** for the outbound bureau connection; mTLS to core banking.
- **Amazon CloudWatch** for logs, metrics and alarms, fed by the **OpenTelemetry** collector (ADOT) running in the cluster.

```hcl
resource "aws_rds_cluster" "loan_origination" {
  cluster_identifier              = "loan-origination"
  engine                          = "aurora-postgresql"
  engine_version                  = "16.4"
  database_name                   = "origination"
  master_username                 = "los_admin"
  manage_master_user_password     = true
  storage_encrypted               = true
  kms_key_id                      = aws_kms_key.lending.arn
  backup_retention_period         = 35
  deletion_protection             = true
  db_subnet_group_name            = aws_db_subnet_group.private.name
  vpc_security_group_ids          = [aws_security_group.los_db.id]
  enabled_cloudwatch_logs_exports = ["postgresql"]
}

resource "aws_rds_cluster_instance" "loan_origination" {
  count               = 2
  identifier          = "loan-origination-${count.index}"
  cluster_identifier  = aws_rds_cluster.loan_origination.id
  instance_class      = "db.r6g.large"
  engine              = aws_rds_cluster.loan_origination.engine
  publicly_accessible = false
}
```

**Security.** Credit reports and income are sensitive personal data: encrypt at rest and in transit, restrict which roles can read raw reports, mask them in logs, and record every access. Bureau credentials are scoped to the permissible purpose of the product. Underwriter overrides require an authenticated, named user.

**Scaling.** Application volume is bursty (marketing campaigns, payday, seasonal). Scale pods with the Horizontal Pod Autoscaler on CPU and request rate; the bureau call is the bottleneck, so apply a client-side rate limit and circuit breaker that turns a bureau outage into "we'll get back to you" rather than an error. Kafka consumers scale with partitions.

**Observability.** Trace each application across gateway, service, bureau and core banking with OpenTelemetry, using the application id as a span attribute (never the applicant's name). Publish business metrics to CloudWatch: applications per minute, decision mix (approved, referred, declined), bureau latency and error rate, time from accepted to funded, and outbox lag. Alarm on a sudden shift in the approval rate, which often signals a policy or data bug rather than a change in customers.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | Digital channels accept applications 24/7; funding may follow core banking hours | Multi-AZ Aurora and EKS; if the bureau is down, accept the application and decide later instead of failing |
| Latency | Automated decisions in seconds for instant-decision products | Synchronous bureau call with a timeout, in-process policy, no synchronous calls to notifications |
| Consistency | Exactly one application per idempotency key, at most one open application per applicant, exactly-once funding | Unique constraints, partial unique index, optimistic locking (`@Version`), idempotent disbursement keyed by application id |
| Audit | Every decision reproducible: inputs, policy version, reasons, actor, time | Decision records, stored bureau data reference, append-only events |
| Compliance | Consent before pull, disclosures, adverse action reasons, fair lending, data retention | Consent check in the service, reason codes on every decline, compliance-owned policy and retention rules per jurisdiction |
| Privacy | Least access to credit and income data | KMS encryption, role-based access, masked logs and traces |

## Runnable Example

The example in [`examples/banking/loan-origination`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/loan-origination) is a Spring Boot 3 service that implements the flow on this page for an unsecured personal loan: idempotent submission, consent and duplicate checks, a stubbed credit bureau, the `UnderwritingPolicy` (score bands, risk-based APR, amortized payment, DTI), underwriter decisions on referred files, offer acceptance with a 30-day expiry, and idempotent funding. The `LoanStatus` enum and `LoanApplication` enforce the state machine, and events named after the Kafka topics are published with `ApplicationEventPublisher` and consumed by `LoanEventListener`. It runs on H2 with seeded applicants and needs no external services.

```bash
cd examples/banking/loan-origination
mvn spring-boot:run      # http://localhost:8080
mvn verify               # unit + API tests
```

Happy path (Marcus, score 701):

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

Rule violation (a second open application for Marcus):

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

| Class | Package | Responsibility |
|---|---|---|
| `LoanApplication` | `domain` | Aggregate root; enforces legal status transitions and offer expiry |
| `LoanStatus` | `domain` | Lifecycle enum and allowed transitions |
| `Applicant` | `domain` | Customer with verified monthly income |
| `LoanEvents` | `domain` | Event records named after the Kafka topics |
| `BusinessRuleException` | `domain` | Rule violation with a code mapped to HTTP |
| `LoanApplicationRepository`, `ApplicantRepository` | `repository` | Spring Data JPA access |
| `UnderwritingPolicy` | `service` | Score bands, risk-based APR, payment and DTI decision |
| `LoanOriginationService` | `service` | Submit, referral decision, accept, fund; publishes events |
| `LoanApplicationController` | `api` | REST endpoints under `/api/applications` |
| `ApiExceptionHandler` | `api` | Maps rule violations to `ProblemDetail` responses |
| `CreditBureauGateway`, `StubCreditBureauGateway` | `integration` | Credit report port and deterministic stub |
| `DisbursementGateway`, `StubDisbursementGateway` | `integration` | Idempotent funding port and in-memory stub |
| `LoanEventListener` | `integration` | Stand-in for the Kafka consumers |

## UML Diagrams

### Class Diagram

The controller delegates to `LoanOriginationService`, which coordinates the repositories, the two integration ports, the pure `UnderwritingPolicy` and the event publisher. `LoanApplication` owns its `LoanStatus` and guards every transition.

```mermaid
classDiagram
    class LoanApplicationController {
        +submit(idempotencyKey, request) LoanApplicationResponse
        +get(id) LoanApplicationResponse
        +forApplicant(applicantId) List
        +resolveReferral(id, request) LoanApplicationResponse
        +accept(id) LoanApplicationResponse
        +fund(id) LoanApplicationResponse
    }
    class LoanOriginationService {
        +submit(idempotencyKey, applicantId, amount, termMonths, creditCheckConsent) LoanApplication
        +resolveReferral(id, approve, note) LoanApplication
        +acceptOffer(id) LoanApplication
        +fund(id) LoanApplication
        +get(id) LoanApplication
    }
    class UnderwritingPolicy {
        +evaluate(creditScore, monthlyDebt, monthlyIncome, amount, termMonths) Result
        ~aprFor(creditScore) BigDecimal
        ~monthlyPayment(principal, aprPercent, termMonths) BigDecimal
    }
    class LoanApplication {
        -UUID id
        -String idempotencyKey
        -String applicantId
        -BigDecimal amount
        -int termMonths
        -LoanStatus status
        -BigDecimal apr
        -BigDecimal monthlyPayment
        -BigDecimal debtToIncome
        -Instant offerExpiresAt
        -String disbursementReference
        +recordDecision(outcome, apr, monthlyPayment, debtToIncome, reasons, now, offerExpiresAt)
        +resolveReferral(approve, note, now, offerExpiresAt)
        +acceptOffer(now)
        +markFunded(disbursementReference)
        -transitionTo(next)
    }
    class LoanStatus {
        <<enumeration>>
        SUBMITTED
        REFERRED
        APPROVED
        DECLINED
        ACCEPTED
        FUNDED
        WITHDRAWN
        +canTransitionTo(next) boolean
    }
    class Applicant {
        -String id
        -String fullName
        -BigDecimal monthlyIncome
    }
    class LoanApplicationRepository {
        <<interface>>
        +findByIdempotencyKey(key) Optional
        +existsByApplicantIdAndStatusIn(applicantId, statuses) boolean
    }
    class ApplicantRepository {
        <<interface>>
    }
    class CreditBureauGateway {
        <<interface>>
        +pull(applicantId) CreditReport
    }
    class DisbursementGateway {
        <<interface>>
        +disburse(applicationId, applicantId, amount) String
    }
    class StubCreditBureauGateway
    class StubDisbursementGateway
    class LoanEvents {
        ApplicationSubmitted
        ApplicationDecided
        OfferAccepted
        LoanFunded
    }
    class LoanEventListener {
        +onSubmitted(event)
        +onDecided(event)
        +onAccepted(event)
        +onFunded(event)
    }
    class BusinessRuleException {
        +code() Code
    }
    LoanApplicationController --> LoanOriginationService
    LoanOriginationService --> UnderwritingPolicy
    LoanOriginationService --> LoanApplicationRepository
    LoanOriginationService --> ApplicantRepository
    LoanOriginationService --> CreditBureauGateway
    LoanOriginationService --> DisbursementGateway
    LoanOriginationService ..> LoanEvents : publishes
    LoanEventListener ..> LoanEvents : consumes
    CreditBureauGateway <|.. StubCreditBureauGateway
    DisbursementGateway <|.. StubDisbursementGateway
    LoanApplicationRepository --> LoanApplication
    ApplicantRepository --> Applicant
    LoanApplication --> LoanStatus
    LoanApplication ..> BusinessRuleException : throws
```

### Sequence Diagram (control flow)

One `POST /api/applications` through the code. The `alt` shows the duplicate-application rule rejecting the request before any credit pull.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as LoanApplicationController
    participant Service as LoanOriginationService
    participant Repo as LoanApplicationRepository
    participant Applicants as ApplicantRepository
    participant Bureau as CreditBureauGateway
    participant Policy as UnderwritingPolicy
    participant Publisher as ApplicationEventPublisher
    participant Listener as LoanEventListener
    participant Handler as ApiExceptionHandler
    Client->>Controller: POST /api/applications
    Controller->>Service: submit(idempotencyKey, applicantId, amount, termMonths, consent)
    Service->>Repo: findByIdempotencyKey(key)
    Repo-->>Service: empty
    Service->>Applicants: findById(applicantId)
    Applicants-->>Service: Applicant
    Service->>Repo: existsByApplicantIdAndStatusIn(applicantId, OPEN)
    alt open application exists
        Repo-->>Service: true
        Service-->>Handler: BusinessRuleException DUPLICATE_APPLICATION
        Handler-->>Client: 409 ProblemDetail
    else no open application
        Repo-->>Service: false
        Service->>Repo: save(new LoanApplication)
        Service->>Publisher: publishEvent(ApplicationSubmitted)
        Publisher->>Listener: onSubmitted
        Service->>Bureau: pull(applicantId)
        Bureau-->>Service: CreditReport
        Service->>Policy: evaluate(score, monthlyDebt, monthlyIncome, amount, termMonths)
        Policy-->>Service: Result APPROVED
        Service->>Service: recordDecision(...)
        Service->>Publisher: publishEvent(ApplicationDecided)
        Publisher->>Listener: onDecided
        Service-->>Controller: LoanApplication
        Controller-->>Client: 201 LoanApplicationResponse
    end
```

### State Diagram

The `LoanStatus` lifecycle exactly as `canTransitionTo` allows; any other move throws `BusinessRuleException` with code `ILLEGAL_STATE` (HTTP 409).

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED
    SUBMITTED --> APPROVED
    SUBMITTED --> REFERRED
    SUBMITTED --> DECLINED
    SUBMITTED --> WITHDRAWN
    REFERRED --> APPROVED
    REFERRED --> DECLINED
    REFERRED --> WITHDRAWN
    APPROVED --> ACCEPTED
    APPROVED --> WITHDRAWN
    ACCEPTED --> FUNDED
    DECLINED --> [*]
    FUNDED --> [*]
    WITHDRAWN --> [*]
```

### Activity Diagram

The decision logic inside `UnderwritingPolicy.evaluate`.

```mermaid
flowchart TD
    S(["evaluate called"]) --> A{"creditScore below MIN_SCORE 580?"}
    A -->|Yes| D1["DECLINED: CREDIT_SCORE_BELOW_MINIMUM"]
    A -->|No| B["apr = aprFor(creditScore)"]
    B --> C["payment = monthlyPayment(amount, apr, termMonths)"]
    C --> E["dti = (monthlyDebt + payment) / monthlyIncome"]
    E --> F{"dti above HARD_MAX_DTI 0.50?"}
    F -->|Yes| D2["DECLINED: DEBT_TO_INCOME_TOO_HIGH"]
    F -->|No| G{"creditScore below AUTO_APPROVE_SCORE 680?"}
    G -->|Yes| G1["add SCORE_IN_REVIEW_BAND"]
    G -->|No| H
    G1 --> H{"dti above AUTO_APPROVE_MAX_DTI 0.43?"}
    H -->|Yes| H1["add DTI_IN_REVIEW_BAND"]
    H -->|No| I
    H1 --> I{"reviewReasons empty?"}
    I -->|Yes| OK["APPROVED"]
    I -->|No| REF["REFERRED"]
```

## AI Opportunities

1. **Document extraction for income verification.** Use OCR and LLM-based extraction on payslips, tax forms and bank statements to fill income and employer fields. *Data:* uploaded documents, labelled examples. *Control:* confidence thresholds with human review below them, fraud checks for edited documents, and never letting extracted values bypass verification rules.
2. **Cash-flow underwriting.** Models that use bank transaction data (with consent, via open banking where available) to assess affordability for thin-file applicants. *Data:* categorised transactions, repayment outcomes. *Control:* model risk management (validation, monitoring for drift), explainable reason codes for declines, and fair lending testing for disparate impact.
3. **Application fraud detection.** Score applications for synthetic identity, stacking (many loans in a short time) and mule patterns. *Data:* device, velocity and identity signals, past fraud labels. *Control:* false positives block real customers, so route high scores to review rather than auto-decline, and keep fraud and credit reasons separate in notices.
4. **Underwriter copilot.** An LLM agent that summarises a referred file, highlights policy exceptions and drafts the decision note. *Data:* the application, bureau summary, documents and the credit policy text. *Control:* the human makes and owns the decision; the agent cannot change status; prompts and outputs are logged for audit; sensitive data stays within approved model hosting.
5. **Adverse action and customer communication drafting.** Generate plain-language explanations from reason codes. *Data:* reason code catalogue, approved templates. *Control:* wording must stay within compliance-approved templates; the reasons themselves must come from the decision record, never be invented by the model.

## Common Pitfalls

- **Using `double` for money and rates.** Rounding drift shows up as payment mismatches between the offer, the agreement and the ledger. Use decimal types end to end, including JSON and the database.
- **Computing DTI without the new loan.** It approves people who cannot afford the payment. Price first, then check affordability.
- **No idempotency on submit or funding.** Retries create duplicate applications, duplicate hard pulls and, worst, double disbursements.
- **Status as a free-text field updated anywhere.** Without a guarded state machine you will find funded-but-declined loans. Put transitions in the domain model and test the illegal ones.
- **Hard-coding policy thresholds without versioning.** When the risk team changes a cut-off, you can no longer explain last month's decisions. Store the policy version on every decision.
- **Logging credit reports and income.** It creates a privacy incident in your log platform. Log ids and outcomes, not personal data.
- **Treating "declined" as an error response.** A decline is a valid business outcome (HTTP 201 with status DECLINED and reasons), not a 4xx. Reserve errors for invalid requests.
- **Assuming one country's rules apply everywhere.** Notice timing, consent, rate caps and affordability rules vary by jurisdiction and product; keep them configurable and owned by compliance.
- **Publishing events outside the transaction.** A rollback after publishing sends an offer letter for a loan that does not exist. Use an outbox.

## Interview Questions

### Junior

**1. Why is loan status modelled as an enum with allowed transitions instead of a string?**
It makes illegal states impossible to represent by accident. The domain object checks each move (for example ACCEPTED to FUNDED is allowed, DECLINED to FUNDED is not), and tests can cover every illegal transition.

**2. What is debt-to-income and why must it include the new loan's payment?**
DTI is total monthly debt payments divided by gross monthly income. The question underwriting asks is "can they afford this loan on top of what they already owe", so the new payment at the offered rate must be part of the numerator.

**3. Why use `BigDecimal` for amounts and rates?**
Binary floating point cannot represent many decimal values exactly, so sums and roundings drift. `BigDecimal` with an explicit scale and rounding mode gives the exact cents that appear on disclosures and in the ledger.

### Mid-Level

**1. How do you make `POST /applications` safe to retry?**
Require an `Idempotency-Key` header, store it with a unique constraint on the application, and on a repeated key return the original result without pulling credit again. Handle the race where two requests with the same key arrive together by relying on the unique constraint and returning the winner.

**2. How do you enforce "one open application per applicant" under concurrency?**
A read-then-insert check alone races. Back it with a database constraint such as a partial unique index on `applicant_id` where status is open, or take a lock on the applicant row, and translate the constraint violation into a 409.

**3. Core banking timed out during funding. What do you do?**
Do not assume failure. Retry with the same idempotency reference (the application id), or query core banking by that reference, and only mark the loan funded when the booking is confirmed. Run a reconciliation job that compares accepted-but-not-funded applications with ledger bookings.

### Senior / Architect

**1. Design the system so the credit risk team can change policy weekly without a code deploy.**
Key points: separate the decision engine or rules from workflow code; version every policy and store the version on each decision; champion/challenger or shadow mode to compare a new policy before switching; approval workflow and audit for changes; regression tests replaying historical applications; ability to roll back.

**2. The credit bureau is down for two hours during a marketing campaign. What should the system do?**
Key points: circuit breaker and timeout on the bureau call; accept and persist applications with a "pending decision" status rather than failing; queue them for automatic retry when the bureau recovers; tell customers clearly; consider a secondary bureau where contracts allow; protect against a thundering herd on recovery with rate limits; alert on bureau error rate.

**3. How do you prove to a regulator why a specific applicant was declined two years ago?**
Key points: immutable decision record with inputs (the bureau data used, income), policy and model versions, reason codes and timestamps; stored reference to the original bureau report under retention rules; ability to replay the decision with the same policy version; audit trail of human overrides; event log of every state change; retention periods set per jurisdiction.

## Further Learning

- Credit scoring models and scorecard development
- Fair lending and disparate impact testing
- Model risk management (for example the US SR 11-7 supervisory guidance)
- Consumer credit disclosure rules in your market (for example Truth in Lending in the US, the Consumer Credit Directive in the EU)
- Open banking and account information APIs for income verification
- Transactional outbox and idempotent consumer patterns
- Loan amortization and APR calculation methods
- Mortgage origination data standards (for example MISMO)

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
