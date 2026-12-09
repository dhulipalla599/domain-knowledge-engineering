---
title: "First Notice of Loss and Claims Processing"
domain: "Insurance"
generated: '2026-12-09'
author: naveenks720
reviewer: dhulipalla599
example: examples/insurance/first-notice-of-loss-and-claims-processing
---

# First Notice of Loss and Claims Processing

> **Domain:** Insurance · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 09, 2026

> **Runnable code:** [`examples/insurance/first-notice-of-loss-and-claims-processing`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/insurance/first-notice-of-loss-and-claims-processing)

## Explain It Like I'm Five

Imagine your class has a "broken toy box". When your toy breaks, you go to the teacher and say "my robot's arm snapped at break time". The teacher writes it down straight away, checks that the robot really is on the list of toys the box looks after, and asks a few questions to be sure it is a real accident. If everything checks out, the teacher takes some money from the box and gives you enough for a new arm, minus the small amount you agreed to pay yourself. Telling the teacher is the very first step, and nothing else can happen until you do it.

In insurance, telling the teacher is the **First Notice of Loss**, and everything the teacher does afterwards is **claims processing**.

## Business Overview

**First Notice of Loss (FNOL)** is the moment a policyholder, broker or third party tells the insurer that something has happened that may be covered: a car crash, a burst pipe, a burglary, a storm. **Claims processing** is everything that follows: recording the notice, confirming coverage, setting a reserve, investigating, assessing the damage, agreeing a settlement, paying and closing the claim.

Why the business cares:

- **Money.** Claims are an insurer's largest outgoing cost. Small leaks (paying above the limit, forgetting the deductible, paying a duplicate) add up across thousands of claims. Fraud detection and recovery (subrogation, salvage) protect margins.
- **Reserving and finance.** Every open claim carries a **reserve**, the insurer's estimate of what it will eventually cost. Reserves feed the balance sheet, reinsurance recoveries and solvency reporting, so they must be set early and kept current.
- **Customer experience.** The claim is the moment the customer finds out whether the product they paid for works. Fast, empathetic FNOL and quick payment drive retention; slow or opaque handling drives complaints.
- **Regulation.** Most jurisdictions regulate claims handling: acknowledgement and decision timelines, fair treatment, written reasons for denial, complaint handling and record keeping. The detail differs by country and, in the United States, by state, so engineers should treat deadlines as configuration owned by compliance, not constants.

Where it sits in the value chain:

```text
Product → Quote & rating → Underwriting → Policy administration → Billing → CLAIMS → Reinsurance, finance & reporting
```

Claims consumes policy data (who is covered, for what, between which dates, with which limits and deductibles) and produces the loss data that pricing, underwriting and reinsurance teams use to price the next year.

## Real-World Example

**Amara Collins** holds a home policy `HO-1001` with the fictional insurer **Harbourline Mutual**. Cover: fire, storm, theft and escape of water, limit 300,000, deductible 1,000.

1. **Loss.** On a Saturday a pipe under Amara's kitchen sink bursts and floods the ground floor.
2. **FNOL.** On Tuesday Amara opens the Harbourline app, picks her policy, chooses "Water leak", enters the date, a description and a rough estimate of 12,000, and uploads photos. The app sends the notice with an idempotency key, so a double tap does not create two claims.
3. **Registration.** The claims system records claim `CLM-000003`, confirms the policy was in force on Saturday and that escape of water is covered, and sets an initial reserve of 12,000.
4. **Triage.** A fraud score comes back low and the notice is only three days after the loss, so the claim goes to the standard property queue rather than the Special Investigations Unit (SIU).
5. **Acknowledgement.** Amara gets a claim number and a message explaining next steps. An emergency plumber and drying company are booked through the insurer's supplier network.
6. **Assessment.** Field adjuster **Ravi Menon** (`adj-07`) inspects the house and agrees damage of 11,000 with Amara.
7. **Settlement.** The system applies the 1,000 deductible: payable is 10,000. Ravi is within his settlement authority, so he approves.
8. **Payment.** The payments service pays 10,000 to Amara's bank account and the reserve drops to zero. The claim is closed after a short window for supplementary items.

Had Amara reported a **flood** from a nearby river instead, the notice would still be recorded, but the claim would be denied with a written reason because flood is not on her policy.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Policyholder / claimant | An easy way to report, a claim number, fast and fair payment, clear updates | Being ignored, repeating their story, an unexplained denial |
| Broker / agent | Visibility of their clients' claims, ability to report on their behalf | Losing the client because of a poor claim experience |
| FNOL / contact-centre handler | A guided script, policy lookup, duplicate warnings | Missing a mandatory question, creating duplicate claims |
| Claims adjuster | Complete notice data, coverage summary, reserve and settlement tools within their authority | Paying an uncovered loss, exceeding authority, backlog |
| SIU investigator | Well-explained referrals with the indicators that triggered them | Floods of false positives; missed organised fraud |
| Claims finance / actuary | Accurate, timely reserves and payment data | Reserve surprises, unreconciled payments |
| Compliance officer | Evidence that deadlines, reasons and fair-treatment rules were followed | Regulatory findings, missing audit trail |
| Third-party suppliers (repairers, loss assessors) | Clear instructions and timely payment | Unpaid invoices, conflicting instructions |
| Reinsurer | Notification of large or catastrophe losses | Late notification that breaches treaty terms |

## Use Case Diagram

```mermaid
flowchart LR
    policyholder["👤 Policyholder"]
    broker["👤 Broker"]
    handler["👤 FNOL handler"]
    adjuster["👤 Claims adjuster"]
    siu["👤 SIU investigator"]
    finance["👤 Claims finance"]
    subgraph claims["Harbourline Claims System"]
        uc1(["Report loss"])
        uc2(["Verify coverage"])
        uc3(["Set initial reserve"])
        uc4(["Score fraud risk"])
        uc5(["Investigate suspicious claim"])
        uc6(["Assess and settle claim"])
        uc7(["Issue claim payment"])
        uc8(["Track claim status"])
        uc9(["Deny claim with reason"])
    end
    policyholder --> uc1
    broker --> uc1
    handler --> uc1
    policyholder --> uc8
    adjuster --> uc6
    siu --> uc5
    finance --> uc7
    uc1 -.->|include| uc2
    uc1 -.->|include| uc3
    uc1 -.->|include| uc4
    uc5 -.->|extend| uc4
    uc9 -.->|extend| uc2
    uc6 -.->|include| uc7
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Report loss | Policyholder, broker or FNOL handler | Notify the insurer of a loss once | A claim is recorded with a claim number, even if it is later denied |
| Verify coverage | System (on behalf of the handler) | Check policy period and peril | Claim marked coverage confirmed, or denied with a reason |
| Set initial reserve | System | Record expected cost early | Reserve set, capped at the policy limit |
| Score fraud risk | System | Spot claims needing investigation | Fraud score stored; high scores or late notice routed to SIU |
| Investigate suspicious claim | SIU investigator | Confirm or clear fraud indicators | Claim cleared back to adjusting, or denied |
| Assess and settle claim | Claims adjuster | Agree the loss and the payable amount | Payable amount calculated after deductible and limit, claim approved |
| Issue claim payment | Claims finance | Pay the right party exactly once | Payment reference recorded, reserve released |
| Track claim status | Policyholder | Know what is happening | Current status and next step visible |
| Deny claim with reason | Claims adjuster or system | Decline an uncovered loss fairly | Claim denied with a recorded, communicable reason |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| FNOL (First Notice of Loss) | The first report that a loss has happened; opens the claim |
| Date of loss | When the damage happened. Coverage is judged on this date, not the report date |
| Peril | The cause of loss, such as fire, storm, theft, collision or escape of water |
| Coverage verification | Checking the policy was in force on the date of loss and covers the peril |
| Reserve | The insurer's current estimate of what a claim will cost; updated as facts emerge |
| Deductible (excess) | The part of each loss the policyholder pays themselves |
| Limit | The maximum the policy pays for a loss or section |
| Adjuster (loss adjuster) | The person who investigates the loss and agrees the amount |
| SIU (Special Investigations Unit) | The team that investigates suspected fraud |
| Settlement authority | The maximum amount an individual handler may approve without escalation |
| Subrogation | Recovering what was paid from a third party who caused the loss |
| Indemnity vs expense | Indemnity is paid to or for the claimant; expense is the cost of handling (assessors, lawyers) |

## Process Flow

A notice arrives through an app, a web form, a phone call or a broker. The system first deduplicates (same idempotency key, or an open claim for the same policy, date and peril), then **records the notice** as a claim before deciding anything, because regulators and good practice expect every notice to be logged. It checks coverage: if the policy was not in force on the date of loss or the peril is excluded, the claim is denied with a reason. Otherwise an initial reserve is set and the claim is triaged: fraud indicators and late notice route it to the SIU; everything else goes to an adjuster. The adjuster assesses the loss, the system applies the deductible and the limit, and the payment is issued. The claim closes once payment is confirmed.

```mermaid
flowchart TD
    A["Notice of loss received"] --> B{"Same Idempotency-Key seen?"}
    B -->|Yes| B1["Return existing claim"]
    B -->|No| C{"Policy exists?"}
    C -->|No| C1["Reject: unknown policy (404)"]
    C -->|Yes| D{"Open claim for same policy, date and peril?"}
    D -->|Yes| D1["Reject: duplicate (409)"]
    D -->|No| E["Record claim and set initial reserve"]
    E --> F{"In force on loss date and peril covered?"}
    F -->|No| F1["Deny with written reason"]
    F -->|Yes| G["Coverage confirmed"]
    G --> H{"Fraud score high or late notice?"}
    H -->|Yes| H1["Refer to SIU"]
    H1 --> H2{"Investigation clears claim?"}
    H2 -->|No| F1
    H2 -->|Yes| G
    H -->|No| I["Adjuster assesses loss"]
    I --> J{"Assessed loss above deductible?"}
    J -->|No| J1["Close without payment"]
    J -->|Yes| K["Approve payable = min(loss - deductible, limit)"]
    K --> L["Issue payment"]
    L --> M{"Payment confirmed?"}
    M -->|No| L1["Retry with same payment key, alert finance"]
    L1 --> L
    M -->|Yes| N["Release reserve and close claim"]
```

```mermaid
sequenceDiagram
    actor PH as Policyholder
    participant App as Claims portal
    participant CS as Claims service
    participant PAS as Policy admin system
    participant FR as Fraud scoring
    participant K as Kafka
    actor ADJ as Adjuster
    participant PAY as Payments service
    PH->>App: Report burst pipe, photos, estimate
    App->>CS: POST /api/claims (Idempotency-Key)
    CS->>PAS: Get policy as at loss date
    PAS-->>CS: In force, WATER_ESCAPE covered
    CS->>FR: Score claim
    FR-->>CS: Score 10
    CS->>K: claims.fnol-received
    CS-->>App: 201 CLM-000003 COVERAGE_CONFIRMED
    App-->>PH: Claim number and next steps
    ADJ->>CS: POST /api/claims/3/settlement (11000)
    CS->>K: claims.settled (10000)
    K->>PAY: claims.settled
    PAY->>PAY: Pay 10000 to policyholder
    PAY->>K: claims.payment-issued
    K->>CS: claims.payment-issued
    CS-->>PH: Payment notification
```

## Business Rules and Edge Cases

- **Coverage follows the date of loss, not the report date.** A loss on the last day of the policy reported a week after expiry is usually covered (subject to notice conditions). A loss on the day after a mid-term cancellation is not. Compare dates as dates in the policy's time zone, and check what the contract says about inception and expiry times; conventions differ by market.
- **Record every notice, even uncovered ones.** Rejecting an FNOL at the API boundary loses the audit trail and the chance to send a reasoned denial. Validate the shape of the request, but deny coverage as a recorded business decision.
- **Idempotent intake.** Mobile apps retry, call-centre agents double-click, brokers resend files. Use a client-supplied idempotency key, and separately detect probable duplicates (same policy, loss date and peril while a claim is open). Probable duplicates may be legitimate (two separate storms in a day are rare but multiple claimants for one accident are common), so many insurers warn or link rather than block; this example blocks for clarity.
- **Late notice.** Most policies require notice "as soon as reasonably practicable". Late notice is often a fraud indicator and can affect coverage, but whether an insurer may deny for late notice alone varies by jurisdiction and policy wording; many require showing prejudice. Treat it as a referral trigger, not an automatic denial.
- **Money arithmetic.** Use decimal types, never floating point. Apply the deductible and limit in the order the policy wording specifies; this example deducts first, then caps at the limit, but some products cap first or apply per-item limits and sub-limits. Round once, at the end, in the policy currency.
- **Reserves never go negative and must be released on payment or closure.** A paid claim with a leftover reserve overstates liabilities.
- **Settlement authority.** Adjusters have personal limits; payments above them need a second approver. Enforce it in the service, not only in the UI.
- **Payment exactly once.** Payment calls fail ambiguously (timeout after the bank accepted). Use the claim or payment id as the payment idempotency key and reconcile against bank statements before retrying manually.
- **Partial failure between database and Kafka.** Writing the claim and publishing `claims.fnol-received` are two systems. Use a transactional outbox so an event is never published for a rolled-back claim, or lost for a committed one.
- **Regulatory clocks.** Acknowledgement, decision and payment deadlines start from receipt of notice or of proof of loss, depending on the rule. Store the received timestamp in UTC and let compliance own the deadline configuration per jurisdiction.
- **Sanctions and payee checks.** Many insurers screen payees against sanctions lists before paying, and check the payee is entitled (for example a mortgage lender named on a home policy).

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Report loss (FNOL) | `ClaimController.reportLoss` → `ClaimService.reportLoss` | `claim` | `claims.fnol-received` |
| Duplicate / replay protection | `ClaimRepository` queries, unique `idempotency_key` | `claim` | none |
| Coverage verification | `Policy.isInForceOn`, `Policy.coversPeril` | `policy` (snapshot from policy admin) | `claims.coverage-denied` when it fails |
| Initial reserve | `ClaimService.reportLoss` (capped at limit) | `claim.reserve_amount`, `claim_reserve` (production) | `claims.fnol-received` carries it |
| Fraud triage | `FraudScoringClient` | `claim.fraud_score` | `claims.referred-to-siu` |
| Assess and settle | `ClaimService.settle`, `Policy.payableFor` | `claim`, `claim_payment` | `claims.settled` |
| Payment | Payments service (`PaymentGateway` in the example) | `claim_payment` | `claims.payment-issued` |
| Lifecycle and audit | `Claim.moveTo`, `ClaimStatus` | `claim.status`, `claim_status_history` | every event above |

## Architecture

```mermaid
flowchart LR
    portal["Customer portal (React)"]
    desk["Adjuster desktop (React)"]
    gw["API gateway"]
    claims["Claims service"]
    pay["Payments service"]
    notify["Notification service"]
    siuSvc["SIU case service"]
    db[("Claims DB (PostgreSQL)")]
    paydb[("Payments DB (PostgreSQL)")]
    docs[("Documents (Amazon S3)")]
    kafka{{"Apache Kafka (Amazon MSK)"}}
    pas["Policy admin system"]
    fraud["Fraud scoring"]
    bank["Bank / disbursement"]
    portal --> gw
    desk --> gw
    gw --> claims
    claims --> db
    claims --> docs
    claims --> pas
    claims --> fraud
    claims --> kafka
    kafka --> pay
    kafka --> notify
    kafka --> siuSvc
    pay --> paydb
    pay --> bank
    pay --> kafka
    kafka --> claims
```

**Service boundaries.** The **claims service** owns the claim record, its lifecycle and reserves: one aggregate, one database, one team. **Payments** is separate because it moves money, needs different controls (segregation of duties, sanctions screening, bank reconciliation) and is shared with other flows such as premium refunds. **Notifications** and the **SIU case service** react to events and can fail or lag without blocking intake. The **policy admin system** stays the source of truth for coverage; claims reads a point-in-time view of the policy rather than copying and editing it. Documents go to object storage because photos and reports are large and immutable.

## Data Model

```sql
CREATE TABLE policy_snapshot (
    policy_number   VARCHAR(20)   PRIMARY KEY,
    holder_name     VARCHAR(200)  NOT NULL,
    effective_from  DATE          NOT NULL,
    effective_to    DATE          NOT NULL,
    covered_perils  VARCHAR(500)  NOT NULL,
    coverage_limit  NUMERIC(14,2) NOT NULL,
    deductible      NUMERIC(14,2) NOT NULL,
    currency        CHAR(3)       NOT NULL DEFAULT 'GBP'
);

CREATE TABLE claim (
    id               BIGSERIAL     PRIMARY KEY,
    idempotency_key  VARCHAR(100)  NOT NULL UNIQUE,
    policy_number    VARCHAR(20)   NOT NULL REFERENCES policy_snapshot(policy_number),
    loss_date        DATE          NOT NULL,
    received_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    peril            VARCHAR(40)   NOT NULL,
    description      VARCHAR(2000),
    status           VARCHAR(30)   NOT NULL,
    status_reason    VARCHAR(500),
    fraud_score      SMALLINT,
    version          INT           NOT NULL DEFAULT 0
);
CREATE INDEX claim_duplicate_idx ON claim (policy_number, loss_date, peril)
    WHERE status NOT IN ('DENIED', 'CLOSED');

CREATE TABLE claim_reserve (
    id          BIGSERIAL     PRIMARY KEY,
    claim_id    BIGINT        NOT NULL REFERENCES claim(id),
    amount      NUMERIC(14,2) NOT NULL CHECK (amount >= 0),
    reason      VARCHAR(200)  NOT NULL,
    set_by      VARCHAR(50)   NOT NULL,
    set_at      TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE claim_payment (
    id                 BIGSERIAL     PRIMARY KEY,
    claim_id           BIGINT        NOT NULL REFERENCES claim(id),
    payee_name         VARCHAR(200)  NOT NULL,
    amount             NUMERIC(14,2) NOT NULL CHECK (amount > 0),
    approved_by        VARCHAR(50)   NOT NULL,
    payment_reference  VARCHAR(50)   UNIQUE,
    status             VARCHAR(20)   NOT NULL,
    created_at         TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE claim_status_history (
    id           BIGSERIAL    PRIMARY KEY,
    claim_id     BIGINT       NOT NULL REFERENCES claim(id),
    from_status  VARCHAR(30),
    to_status    VARCHAR(30)  NOT NULL,
    reason       VARCHAR(500),
    actor        VARCHAR(50)  NOT NULL,
    changed_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
```

Reserves and payments are append-only rows rather than columns overwritten in place, so finance can reconstruct the reserve at any past date. The runnable example simplifies this to `reserve_amount` and `paid_amount` columns on `claim`.

```mermaid
erDiagram
    POLICY_SNAPSHOT ||--o{ CLAIM : "covers"
    CLAIM ||--o{ CLAIM_RESERVE : "has"
    CLAIM ||--o{ CLAIM_PAYMENT : "pays"
    CLAIM ||--o{ CLAIM_STATUS_HISTORY : "records"
    POLICY_SNAPSHOT {
        string policy_number PK
        date effective_from
        date effective_to
        string covered_perils
        decimal coverage_limit
        decimal deductible
    }
    CLAIM {
        bigint id PK
        string idempotency_key UK
        string policy_number FK
        date loss_date
        string peril
        string status
        int fraud_score
    }
    CLAIM_RESERVE {
        bigint id PK
        bigint claim_id FK
        decimal amount
        string reason
    }
    CLAIM_PAYMENT {
        bigint id PK
        bigint claim_id FK
        decimal amount
        string payment_reference UK
        string status
    }
    CLAIM_STATUS_HISTORY {
        bigint id PK
        bigint claim_id FK
        string from_status
        string to_status
        string actor
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/claims` | Report a loss (FNOL); requires `Idempotency-Key` header |
| GET | `/api/claims/{id}` | Get one claim with status, reserve and payment |
| GET | `/api/claims?status=REFERRED_TO_SIU` | Work queue by status |
| POST | `/api/claims/{id}/settlement` | Adjuster settles: applies deductible and limit, triggers payment |
| POST | `/api/claims/{id}/documents` | Upload photos or reports (production only) |
| POST | `/api/claims/{id}/reserve` | Adjust the reserve with a reason (production only) |

Example: `POST /api/claims` with header `Idempotency-Key: fnol-7f3a`

```json
{
  "policyNumber": "HO-1001",
  "lossDate": "2026-12-06",
  "peril": "WATER_ESCAPE",
  "description": "Burst pipe under kitchen sink flooded the ground floor",
  "estimatedLoss": 12000
}
```

Response `201 Created` (a replay with the same key returns `200 OK` and the same body):

```json
{
  "id": 3,
  "claimNumber": "CLM-000003",
  "policyNumber": "HO-1001",
  "status": "COVERAGE_CONFIRMED",
  "statusReason": "Policy in force and peril covered",
  "peril": "WATER_ESCAPE",
  "lossDate": "2026-12-06",
  "reportedOn": "2026-12-09",
  "reserveAmount": 12000,
  "fraudScore": 10,
  "paidAmount": null,
  "paymentReference": null
}
```

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `claims.fnol-received` | Claims service | Notifications, analytics, reinsurance (large losses) | `claimId`, `policyNumber`, `peril`, `lossDate`, `reserveAmount` |
| `claims.coverage-denied` | Claims service | Notifications (denial letter), complaints/compliance | `claimId`, `reason` |
| `claims.referred-to-siu` | Claims service | SIU case service | `claimId`, `fraudScore`, `reason` |
| `claims.settled` | Claims service | Payments service, finance | `claimId`, `payableAmount`, `adjusterId` |
| `claims.payment-issued` | Payments service | Claims service (release reserve), notifications, finance | `claimId`, `amount`, `paymentReference` |

**Ordering.** Key every topic by `claimId` so all events of one claim land on one partition and are consumed in order. There is no ordering across claims, and consumers must not assume it.

**Idempotency.** Kafka delivery is at-least-once in practice. Consumers store processed event ids (or rely on natural keys such as `paymentReference`) and ignore repeats; the payments service must never pay twice for the same `claims.settled`. Producers write events through a **transactional outbox** in the claims database so the event and the state change commit together.

## Backend Implementation

> The Java tab is the exact code from the runnable example (Spring Boot 3). The Python tab uses FastAPI with SQLAlchemy and the Node.js tab uses Express with TypeScript.

Full source: [`examples/insurance/first-notice-of-loss-and-claims-processing`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/insurance/first-notice-of-loss-and-claims-processing/src/main/java/com/dke/insurance/first_notice_of_loss_and_claims_processing).

### The business rule: `ClaimService.reportLoss`

=== "Java"

    ```java
    static final int SIU_THRESHOLD = 70;
    static final int LATE_NOTICE_DAYS = 30;
    private static final List<ClaimStatus> NOT_OPEN = List.of(ClaimStatus.DENIED, ClaimStatus.CLOSED);

    /** First Notice of Loss: record every notice, then verify coverage and triage it. */
    @Transactional
    public ReportResult reportLoss(String idempotencyKey, String policyNumber, LocalDate lossDate,
                                   String peril, String description, BigDecimal estimatedLoss) {
        var replay = claims.findByIdempotencyKey(idempotencyKey);
        if (replay.isPresent()) {
            return new ReportResult(replay.get(), false);
        }
        Policy policy = policies.findById(policyNumber).orElseThrow(() ->
                new RuleViolationException(HttpStatus.NOT_FOUND, "Unknown policy " + policyNumber));
        if (claims.existsByPolicyNumberAndLossDateAndPerilAndStatusNotIn(policyNumber, lossDate, peril, NOT_OPEN)) {
            throw new RuleViolationException(HttpStatus.CONFLICT,
                    "An open claim already exists for policy %s, %s on %s".formatted(policyNumber, peril, lossDate));
        }

        LocalDate today = LocalDate.now(clock);
        Claim claim = claims.save(new Claim(idempotencyKey, policyNumber, lossDate, today, peril,
                description, estimatedLoss.min(policy.getCoverageLimit())));
        events.publishEvent(new ClaimEvent.FnolReceived(claim.getId(), policyNumber, peril, lossDate,
                claim.getReserveAmount()));

        if (!policy.isInForceOn(lossDate) || !policy.coversPeril(peril)) {
            String reason = policy.isInForceOn(lossDate)
                    ? "Peril " + peril + " is not covered by the policy"
                    : "Loss date is outside the policy period";
            claim.moveTo(ClaimStatus.DENIED, reason);
            events.publishEvent(new ClaimEvent.CoverageDenied(claim.getId(), reason));
            return new ReportResult(claim, true);
        }
        claim.moveTo(ClaimStatus.COVERAGE_CONFIRMED, "Policy in force and peril covered");

        int score = fraudScoring.score(policy, claim);
        claim.recordFraudScore(score);
        boolean lateNotice = ChronoUnit.DAYS.between(lossDate, today) > LATE_NOTICE_DAYS;
        if (score >= SIU_THRESHOLD || lateNotice) {
            String reason = lateNotice ? "Late notice of loss" : "Fraud score " + score;
            claim.moveTo(ClaimStatus.REFERRED_TO_SIU, reason);
            events.publishEvent(new ClaimEvent.ReferredToSiu(claim.getId(), score, reason));
        }
        return new ReportResult(claim, true);
    }
    ```

=== "Python"

    ```python
    SIU_THRESHOLD = 70
    LATE_NOTICE_DAYS = 30
    NOT_OPEN = (ClaimStatus.DENIED, ClaimStatus.CLOSED)


    def report_loss(db: Session, idempotency_key: str, policy_number: str, loss_date: date,
                    peril: str, description: str | None, estimated_loss: Decimal) -> tuple[Claim, bool]:
        """First Notice of Loss: record every notice, then verify coverage and triage it."""
        replay = db.scalar(select(Claim).where(Claim.idempotency_key == idempotency_key))
        if replay is not None:
            return replay, False
        policy = db.get(Policy, policy_number)
        if policy is None:
            raise RuleViolation(404, f"Unknown policy {policy_number}")
        duplicate = db.scalar(select(Claim.id).where(
            Claim.policy_number == policy_number, Claim.loss_date == loss_date,
            Claim.peril == peril, Claim.status.not_in(NOT_OPEN)))
        if duplicate is not None:
            raise RuleViolation(409, f"An open claim already exists for policy {policy_number}, {peril} on {loss_date}")

        today = clock.today()
        claim = Claim(idempotency_key=idempotency_key, policy_number=policy_number, loss_date=loss_date,
                      reported_on=today, peril=peril, description=description,
                      reserve_amount=min(estimated_loss, policy.coverage_limit))
        db.add(claim)
        db.flush()  # assigns claim.id
        publish(FnolReceived(claim.id, policy_number, peril, loss_date, claim.reserve_amount))

        if not policy.is_in_force_on(loss_date) or not policy.covers_peril(peril):
            reason = (f"Peril {peril} is not covered by the policy" if policy.is_in_force_on(loss_date)
                      else "Loss date is outside the policy period")
            claim.move_to(ClaimStatus.DENIED, reason)
            publish(CoverageDenied(claim.id, reason))
            return claim, True
        claim.move_to(ClaimStatus.COVERAGE_CONFIRMED, "Policy in force and peril covered")

        score = fraud_scoring.score(policy, claim)
        claim.fraud_score = score
        late_notice = (today - loss_date).days > LATE_NOTICE_DAYS
        if score >= SIU_THRESHOLD or late_notice:
            reason = "Late notice of loss" if late_notice else f"Fraud score {score}"
            claim.move_to(ClaimStatus.REFERRED_TO_SIU, reason)
            publish(ReferredToSiu(claim.id, score, reason))
        return claim, True
    ```

=== "Node.js"

    ```typescript
    const SIU_THRESHOLD = 70;
    const LATE_NOTICE_DAYS = 30;
    const NOT_OPEN: ClaimStatus[] = ["DENIED", "CLOSED"];

    /** First Notice of Loss: record every notice, then verify coverage and triage it. */
    export async function reportLoss(
      idempotencyKey: string, policyNumber: string, lossDate: string,
      peril: string, description: string | undefined, estimatedLoss: Decimal,
    ): Promise<{ claim: Claim; created: boolean }> {
      return db.transaction(async (tx) => {
        const replay = await tx.claims.findByIdempotencyKey(idempotencyKey);
        if (replay) return { claim: replay, created: false };

        const policy = await tx.policies.findById(policyNumber);
        if (!policy) throw new RuleViolation(404, `Unknown policy ${policyNumber}`);
        if (await tx.claims.existsOpen(policyNumber, lossDate, peril, NOT_OPEN)) {
          throw new RuleViolation(409, `An open claim already exists for policy ${policyNumber}, ${peril} on ${lossDate}`);
        }

        const today = clock.today(); // ISO date string, e.g. "2026-12-09"
        const claim = await tx.claims.insert({
          idempotencyKey, policyNumber, lossDate, reportedOn: today, peril, description,
          reserveAmount: Decimal.min(estimatedLoss, policy.coverageLimit), status: "REPORTED",
        });
        await publish(new FnolReceived(claim.id, policyNumber, peril, lossDate, claim.reserveAmount));

        const inForce = isInForceOn(policy, lossDate);
        if (!inForce || !coversPeril(policy, peril)) {
          const reason = inForce ? `Peril ${peril} is not covered by the policy` : "Loss date is outside the policy period";
          moveTo(claim, "DENIED", reason);
          await publish(new CoverageDenied(claim.id, reason));
          return { claim: await tx.claims.update(claim), created: true };
        }
        moveTo(claim, "COVERAGE_CONFIRMED", "Policy in force and peril covered");

        const score = await fraudScoring.score(policy, claim);
        claim.fraudScore = score;
        const lateNotice = daysBetween(lossDate, today) > LATE_NOTICE_DAYS;
        if (score >= SIU_THRESHOLD || lateNotice) {
          const reason = lateNotice ? "Late notice of loss" : `Fraud score ${score}`;
          moveTo(claim, "REFERRED_TO_SIU", reason);
          await publish(new ReferredToSiu(claim.id, score, reason));
        }
        return { claim: await tx.claims.update(claim), created: true };
      });
    }
    ```

### The endpoint: `ClaimController.reportLoss`

=== "Java"

    ```java
    /** FNOL intake. 201 for a new claim, 200 when the same Idempotency-Key is replayed. */
    @PostMapping
    public ResponseEntity<ClaimResponse> reportLoss(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                                    @Valid @RequestBody FnolRequest req) {
        var result = claimService.reportLoss(idempotencyKey, req.policyNumber(), req.lossDate(),
                req.peril().toUpperCase(), req.description(), req.estimatedLoss());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ClaimResponse.from(result.claim()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/claims", response_model=ClaimResponse)
    def report_loss_endpoint(req: FnolRequest, response: Response,
                             idempotency_key: str = Header(alias="Idempotency-Key"),
                             db: Session = Depends(get_db)) -> ClaimResponse:
        """FNOL intake. 201 for a new claim, 200 when the same Idempotency-Key is replayed."""
        claim, created = report_loss(db, idempotency_key, req.policy_number, req.loss_date,
                                     req.peril.upper(), req.description, req.estimated_loss)
        db.commit()
        response.status_code = 201 if created else 200
        return ClaimResponse.from_claim(claim)
    ```

=== "Node.js"

    ```typescript
    /** FNOL intake. 201 for a new claim, 200 when the same Idempotency-Key is replayed. */
    router.post("/api/claims", validate(FnolRequest), async (req, res) => {
      const idempotencyKey = req.header("Idempotency-Key");
      if (!idempotencyKey) throw new RuleViolation(400, "Idempotency-Key header is required");
      const body = req.body as FnolRequest;
      const { claim, created } = await reportLoss(idempotencyKey, body.policyNumber, body.lossDate,
        body.peril.toUpperCase(), body.description, new Decimal(body.estimatedLoss));
      res.status(created ? 201 : 200).json(toClaimResponse(claim));
    });
    ```

## Frontend Screen

The FNOL form is the screen that matters most: it must be quick on a phone, safe to resubmit, and honest about what happens next.

```tsx
import { useMemo, useState } from "react";

type Peril = "FIRE" | "STORM" | "THEFT" | "WATER_ESCAPE";
type Claim = { claimNumber: string; status: string; statusReason: string };
type Problem = { detail: string };

const PERILS: { value: Peril; label: string }[] = [
  { value: "WATER_ESCAPE", label: "Water leak or burst pipe" },
  { value: "STORM", label: "Storm damage" },
  { value: "FIRE", label: "Fire or smoke" },
  { value: "THEFT", label: "Theft or break-in" },
];

export function ReportLossForm({ policyNumber }: { policyNumber: string }) {
  // One key per form instance: a retry or double click reuses it and cannot create a second claim.
  const idempotencyKey = useMemo(() => crypto.randomUUID(), []);
  const today = new Date().toISOString().slice(0, 10);
  const [lossDate, setLossDate] = useState(today);
  const [peril, setPeril] = useState<Peril>("WATER_ESCAPE");
  const [description, setDescription] = useState("");
  const [estimatedLoss, setEstimatedLoss] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState<Claim | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function submit(e: React.FormEvent) {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      const res = await fetch("/api/claims", {
        method: "POST",
        headers: { "Content-Type": "application/json", "Idempotency-Key": idempotencyKey },
        body: JSON.stringify({ policyNumber, lossDate, peril, description, estimatedLoss: Number(estimatedLoss) }),
      });
      const body = await res.json();
      if (!res.ok) throw new Error((body as Problem).detail ?? "Something went wrong");
      setResult(body as Claim);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Network error, please try again");
    } finally {
      setSubmitting(false);
    }
  }

  if (result) {
    return (
      <section aria-live="polite">
        <h2>We have your claim: {result.claimNumber}</h2>
        <p>Status: {result.status.replaceAll("_", " ").toLowerCase()}. {result.statusReason}.</p>
        <p>An adjuster will contact you. Keep damaged items and receipts if you safely can.</p>
      </section>
    );
  }

  return (
    <form onSubmit={submit} aria-describedby="fnol-help">
      <p id="fnol-help">Policy {policyNumber}. Tell us what happened; you can add photos later.</p>
      <label>
        When did it happen?
        <input type="date" required max={today} value={lossDate} onChange={(e) => setLossDate(e.target.value)} />
      </label>
      <label>
        What happened?
        <select value={peril} onChange={(e) => setPeril(e.target.value as Peril)}>
          {PERILS.map((p) => <option key={p.value} value={p.value}>{p.label}</option>)}
        </select>
      </label>
      <label>
        Describe the damage
        <textarea maxLength={2000} value={description} onChange={(e) => setDescription(e.target.value)} />
      </label>
      <label>
        Rough estimate of the cost
        <input type="number" min={0} step="0.01" required value={estimatedLoss}
               onChange={(e) => setEstimatedLoss(e.target.value)} />
      </label>
      {error && <p role="alert">{error}</p>}
      <button type="submit" disabled={submitting}>{submitting ? "Sending..." : "Report loss"}</button>
    </form>
  );
}
```

## Cloud Deployment

**Main AWS services**

- **Amazon EKS** runs the claims, payments, notification and SIU services as separate Deployments in separate namespaces, spread across three Availability Zones.
- **Amazon RDS for PostgreSQL** (or Aurora PostgreSQL), Multi-AZ, one database per service.
- **Amazon MSK** for Kafka topics, with IAM authentication and TLS.
- **Amazon S3** for claim photos and documents, with Object Lock where retention rules require immutability.
- **AWS Secrets Manager** for database and bank credentials, mounted into pods through the Secrets Store CSI driver or fetched by the application.
- **AWS KMS** keys for RDS, MSK, S3 and Secrets Manager encryption.
- **Amazon CloudWatch** for logs, metrics and alarms; **AWS X-Ray** or CloudWatch Application Signals for traces.

**Terraform: the claims database**

```hcl
resource "aws_db_instance" "claims" {
  identifier                   = "claims-postgres"
  engine                       = "postgres"
  engine_version               = "16"
  instance_class               = "db.r6g.large"
  allocated_storage            = 100
  max_allocated_storage        = 500
  db_name                      = "claims"
  username                     = "claims_admin"
  manage_master_user_password  = true
  multi_az                     = true
  storage_encrypted            = true
  kms_key_id                   = aws_kms_key.claims.arn
  db_subnet_group_name         = aws_db_subnet_group.private.name
  vpc_security_group_ids       = [aws_security_group.claims_db.id]
  backup_retention_period      = 14
  deletion_protection          = true
  performance_insights_enabled = true
  auto_minor_version_upgrade   = true

  tags = {
    service            = "claims"
    data-classification = "confidential-pii"
  }
}
```

**Security.** Claims contain personal data and sometimes health data (injury claims), so treat the database and document bucket as highly sensitive: private subnets only, encryption at rest with customer-managed KMS keys, TLS in transit, IAM Roles for Service Accounts (IRSA) or EKS Pod Identity so each service gets only its own permissions. Separate the role that can approve settlements from the role that can release payments. Log every read of a claim file for audit.

**Scaling.** Intake is spiky: a storm can multiply FNOL volume many times over within hours. Scale the claims service with the Horizontal Pod Autoscaler on CPU and request rate, keep intake writes short, and push slow work (document processing, fraud scoring for complex claims, notifications) to Kafka consumers that can lag safely. Size MSK partitions for the catastrophe peak, not the average day.

**Observability.** Instrument services with the OpenTelemetry Java agent, send traces, metrics and logs to an OpenTelemetry Collector (or the AWS Distro for OpenTelemetry) running in the cluster, and export to CloudWatch. Useful signals: FNOL requests per minute by channel, coverage-denied ratio, SIU referral ratio, time from FNOL to first contact, consumer lag on `claims.settled`, and payment failures. Alarm on consumer lag and payment failures, because both mean customers are waiting for money.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | FNOL intake should be highly available, especially during catastrophe events when demand peaks | Multi-AZ EKS and RDS; intake depends only on the claims DB and policy lookup; downstream consumers are asynchronous |
| Latency | Submitting a notice should feel instant; a few hundred milliseconds at p95 is a reasonable target | Synchronous path does policy lookup, a fast fraud score and one insert; heavy work happens on events |
| Consistency | A claim and its events must never disagree; a payment must happen exactly once | Single-database transaction per state change, transactional outbox, idempotency keys on intake and payment |
| Audit | Every status change, reserve change and payment is traceable to a person or rule and a time | Append-only `claim_status_history`, `claim_reserve`, `claim_payment`; reasons are mandatory |
| Compliance | Jurisdiction-specific acknowledgement and decision deadlines, written denial reasons, data retention | Received timestamp stored in UTC, deadline rules held as configuration, denial reason captured at transition, retention policies on RDS backups and S3 |
| Privacy | Personal and possibly health data handled on a need-to-know basis | Role-based access, field-level masking in adjuster tools, encryption, access logging |
| Resilience | A failed policy lookup or fraud call must not lose a notice | Record first; if a dependency is down, keep the claim in `REPORTED` and complete coverage checks when it recovers |

## Runnable Example

The example is a Spring Boot 3 claims service that implements FNOL intake with idempotent replay, duplicate-claim protection, coverage verification on the date of loss and peril, an initial reserve capped at the limit, fraud and late-notice triage to the SIU, and settlement that applies the deductible then the limit and triggers payment through an event listener. It runs on an in-memory H2 database with seeded policies and needs no external services; the fraud model and payment system are deterministic stubs behind Java interfaces.

Source: [`examples/insurance/first-notice-of-loss-and-claims-processing`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/insurance/first-notice-of-loss-and-claims-processing)

```bash
cd examples/insurance/first-notice-of-loss-and-claims-processing
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit + API tests
```

Seeded policies are dated relative to today, so use a loss date from the last few days.

```bash
curl -s -X POST localhost:8080/api/claims \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: fnol-7f3a' \
  -d '{"policyNumber":"HO-1001","lossDate":"2026-12-06","peril":"WATER_ESCAPE","description":"Burst pipe","estimatedLoss":12000}'
```

```json
{"id":3,"claimNumber":"CLM-000003","policyNumber":"HO-1001","status":"COVERAGE_CONFIRMED","statusReason":"Policy in force and peril covered","peril":"WATER_ESCAPE","lossDate":"2026-12-06","reportedOn":"2026-12-09","reserveAmount":12000,"fraudScore":10,"paidAmount":null,"paymentReference":null}
```

```bash
curl -s -X POST localhost:8080/api/claims/3/settlement \
  -H 'Content-Type: application/json' -d '{"adjusterId":"adj-07","assessedLoss":11000}'
```

```json
{"id":3,"claimNumber":"CLM-000003","policyNumber":"HO-1001","status":"PAID","statusReason":"Payment issued","peril":"WATER_ESCAPE","lossDate":"2026-12-06","reportedOn":"2026-12-09","reserveAmount":0,"fraudScore":10,"paidAmount":10000.00,"paymentReference":"PAY-CLM-000003"}
```

Running the settlement call a second time returns `409 Conflict` with `"detail":"Claim CLM-000003 cannot move from PAID to APPROVED"`.

| Class | Package | Responsibility |
|---|---|---|
| `Claim` | `domain` | Claim entity; `moveTo` enforces legal transitions, `recordPayment` releases the reserve |
| `ClaimStatus` | `domain` | Lifecycle enum and allowed transitions |
| `Policy` | `domain` | `isInForceOn`, `coversPeril`, `payableFor` (deductible then limit) |
| `ClaimEvent` | `domain` | Sealed interface of event records, one per Kafka topic |
| `ClaimRepository`, `PolicyRepository` | `repository` | Spring Data JPA repositories |
| `ClaimService` | `service` | FNOL intake, coverage, triage, settlement, payment recording |
| `RuleViolationException` | `service` | Business-rule failure with an HTTP status |
| `ClaimController` | `api` | REST endpoints |
| `FnolRequest`, `SettlementRequest`, `ClaimResponse` | `api` | Validated request and response records |
| `ApiExceptionHandler` | `api` | Maps failures to `ProblemDetail` |
| `FraudScoringClient`, `StubFraudScoringClient` | `integration` | Fraud score port and deterministic stub |
| `PaymentGateway`, `StubPaymentGateway` | `integration` | Payment port and deterministic stub |
| `ClaimEventListener` | `integration` | Logs events by topic; consumes `ClaimSettled` to pay |

## UML Diagrams

### Class Diagram

The controller delegates to `ClaimService`, which owns the rules and talks to repositories, the fraud port and the event publisher. `ClaimEventListener` stands in for Kafka consumers and closes the loop by recording the payment.

```mermaid
classDiagram
    class ClaimController {
        +reportLoss(idempotencyKey, FnolRequest) ResponseEntity
        +settle(id, SettlementRequest) ClaimResponse
        +get(id) ClaimResponse
        +byStatus(ClaimStatus) List
    }
    class ClaimService {
        +reportLoss(idempotencyKey, policyNumber, lossDate, peril, description, estimatedLoss) ReportResult
        +settle(claimId, adjusterId, assessedLoss) Claim
        +recordPayment(claimId, amount, reference) void
        +get(claimId) Claim
        +byStatus(ClaimStatus) List
    }
    class Claim {
        -Long id
        -String idempotencyKey
        -String policyNumber
        -LocalDate lossDate
        -String peril
        -BigDecimal reserveAmount
        -int fraudScore
        -ClaimStatus status
        -BigDecimal paidAmount
        +moveTo(ClaimStatus, String) void
        +recordFraudScore(int) void
        +recordPayment(BigDecimal, String) void
        +getClaimNumber() String
    }
    class Policy {
        -String policyNumber
        -LocalDate effectiveFrom
        -LocalDate effectiveTo
        -String coveredPerils
        -BigDecimal coverageLimit
        -BigDecimal deductible
        +isInForceOn(LocalDate) boolean
        +coversPeril(String) boolean
        +payableFor(BigDecimal) BigDecimal
    }
    class ClaimStatus {
        <<enumeration>>
        REPORTED
        COVERAGE_CONFIRMED
        REFERRED_TO_SIU
        APPROVED
        PAID
        DENIED
        CLOSED
        +canMoveTo(ClaimStatus) boolean
    }
    class ClaimEvent {
        <<interface>>
        +topic() String
        +claimId() Long
    }
    class ClaimRepository {
        <<interface>>
        +findByIdempotencyKey(String) Optional
        +existsByPolicyNumberAndLossDateAndPerilAndStatusNotIn(...) boolean
        +findByStatusOrderByIdAsc(ClaimStatus) List
    }
    class PolicyRepository {
        <<interface>>
    }
    class FraudScoringClient {
        <<interface>>
        +score(Policy, Claim) int
    }
    class PaymentGateway {
        <<interface>>
        +pay(String, BigDecimal) String
    }
    class ClaimEventListener {
        +onAnyEvent(ClaimEvent) void
        +onClaimSettled(ClaimSettled) void
        +published() List
    }
    class ApiExceptionHandler
    class RuleViolationException
    ClaimController --> ClaimService
    ClaimService --> ClaimRepository
    ClaimService --> PolicyRepository
    ClaimService --> FraudScoringClient
    ClaimService ..> ClaimEvent : publishes
    ClaimService ..> RuleViolationException : throws
    ClaimRepository ..> Claim
    PolicyRepository ..> Policy
    Claim --> ClaimStatus
    ClaimEventListener ..> ClaimEvent : consumes
    ClaimEventListener --> PaymentGateway
    ClaimEventListener --> ClaimService
    ApiExceptionHandler ..> RuleViolationException : handles
    FraudScoringClient <|.. StubFraudScoringClient
    PaymentGateway <|.. StubPaymentGateway
```

### Sequence Diagram (control flow)

One `POST /api/claims` through the code. The duplicate check is the main rule-violation branch; a coverage failure is recorded and denied rather than rejected.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as ClaimController
    participant Service as ClaimService
    participant ClaimRepo as ClaimRepository
    participant PolicyRepo as PolicyRepository
    participant Fraud as FraudScoringClient
    participant Publisher as ApplicationEventPublisher
    participant Listener as ClaimEventListener
    Client->>Controller: POST /api/claims (Idempotency-Key)
    Controller->>Service: reportLoss(key, policyNumber, lossDate, peril, description, estimatedLoss)
    Service->>ClaimRepo: findByIdempotencyKey(key)
    ClaimRepo-->>Service: empty
    Service->>PolicyRepo: findById(policyNumber)
    PolicyRepo-->>Service: Policy
    Service->>ClaimRepo: existsByPolicyNumberAndLossDateAndPerilAndStatusNotIn(...)
    alt open claim already exists
        ClaimRepo-->>Service: true
        Service-->>Controller: throw RuleViolationException(409)
        Controller-->>Client: 409 ProblemDetail
    else no open duplicate
        ClaimRepo-->>Service: false
        Service->>ClaimRepo: save(new Claim)
        Service->>Publisher: publishEvent(FnolReceived)
        Publisher->>Listener: onAnyEvent(FnolReceived)
        Service->>Service: policy.isInForceOn and coversPeril
        Service->>Service: claim.moveTo(COVERAGE_CONFIRMED)
        Service->>Fraud: score(policy, claim)
        Fraud-->>Service: 10
        Service-->>Controller: ReportResult(claim, created=true)
        Controller-->>Client: 201 ClaimResponse
    end
```

### State Diagram

The `ClaimStatus` enum and its allowed transitions. `Claim.moveTo` throws for anything not drawn here, which the API returns as `409 Conflict`. The SIU decision path (`REFERRED_TO_SIU` back to `COVERAGE_CONFIRMED` or to `DENIED`) and closing are allowed by the enum but have no endpoint in the example.

```mermaid
stateDiagram-v2
    [*] --> REPORTED
    REPORTED --> COVERAGE_CONFIRMED : in force and peril covered
    REPORTED --> DENIED : not covered
    COVERAGE_CONFIRMED --> REFERRED_TO_SIU : fraud score or late notice
    COVERAGE_CONFIRMED --> APPROVED : settle
    COVERAGE_CONFIRMED --> DENIED : adjuster denies
    REFERRED_TO_SIU --> COVERAGE_CONFIRMED : investigation clears
    REFERRED_TO_SIU --> DENIED : fraud confirmed
    APPROVED --> PAID : payment issued
    PAID --> CLOSED
    DENIED --> CLOSED
    CLOSED --> [*]
```

### Activity Diagram

The decision logic inside `ClaimService.reportLoss`.

```mermaid
flowchart TD
    S(["reportLoss called"]) --> A{"findByIdempotencyKey present?"}
    A -->|Yes| A1(["Return ReportResult(existing, false)"])
    A -->|No| B{"Policy found?"}
    B -->|No| B1(["Throw RuleViolationException 404"])
    B -->|Yes| C{"Open claim for policy, lossDate, peril?"}
    C -->|Yes| C1(["Throw RuleViolationException 409"])
    C -->|No| D["Save Claim with reserve = min(estimatedLoss, coverageLimit)"]
    D --> E["Publish FnolReceived"]
    E --> F{"isInForceOn and coversPeril?"}
    F -->|No| F1["moveTo DENIED, publish CoverageDenied"]
    F1 --> R1(["Return ReportResult(claim, true)"])
    F -->|Yes| G["moveTo COVERAGE_CONFIRMED"]
    G --> H["fraudScoring.score and recordFraudScore"]
    H --> I{"score >= 70 or more than 30 days since loss?"}
    I -->|Yes| I1["moveTo REFERRED_TO_SIU, publish ReferredToSiu"]
    I1 --> R2(["Return ReportResult(claim, true)"])
    I -->|No| R2
```

## AI Opportunities

1. **Conversational and document-driven FNOL.** An LLM assistant guides the claimant through the notice in plain language, extracts structured fields (date, peril, location, injuries) from free text, call transcripts or uploaded documents, and asks follow-up questions. *Data:* policy summary, FNOL question sets, historical notices. *Control:* the model fills a form that the claimant confirms; it must not make or imply a coverage decision, and extracted dates and amounts need validation against the policy.
2. **Photo-based damage estimation.** Computer-vision models estimate repair cost for vehicle or property damage from photos, enabling fast-track settlement of simple claims. *Data:* labelled photos with final repair costs. *Control:* accuracy varies by vehicle type and damage pattern; use confidence thresholds, route low-confidence or high-value cases to humans, and watch for manipulated images.
3. **Fraud and SIU triage.** Models and network analysis score claims for indicators such as early-policy losses, repeated parties, or shared phone numbers across claims. *Data:* claims history, parties, payments, external databases where permitted. *Control:* explainability (investigators need the reasons), bias testing so protected characteristics or proxies such as postcode do not drive referrals unfairly, and a rule that a model score alone never denies a claim.
4. **Reserve recommendation.** Predict ultimate claim cost at FNOL to set better initial reserves and spot claims likely to become large. *Data:* historical claims with development to final cost. *Control:* actuarial oversight and monitoring for drift, especially after catastrophe events or inflation shocks.
5. **Adjuster copilot.** Summarise a claim file, draft letters, and point to the relevant policy wording. *Data:* claim notes, documents, policy wording. *Control:* citations to source documents, human review of every customer communication, and strict access control because claim files hold personal data.

## Common Pitfalls

- **Rejecting uncovered notices at the API.** You lose the audit trail and the chance to send a reasoned denial. Record first, decide second.
- **Checking coverage on today's date.** Coverage is judged on the date of loss. Using `now()` wrongly denies losses reported after renewal or expiry and wrongly accepts losses that happened before inception.
- **Floating-point money and hand-rolled rounding.** Use `BigDecimal` or `NUMERIC`, keep currency explicit, and round once.
- **Ignoring idempotency.** Retries create duplicate claims and, worse, duplicate payments. Use idempotency keys on intake and on payment.
- **Treating the claim as one mutable row.** Overwriting reserve and status columns destroys the history finance and regulators need. Keep append-only history tables.
- **Hard-coding regulatory deadlines.** They differ by country and state and change over time. Make them configuration owned by compliance.
- **Publishing events outside the transaction.** A `kafkaTemplate.send` before commit can announce a claim that was rolled back. Use an outbox.
- **Copying policy data into claims and editing it.** The policy admin system is the source of truth; take point-in-time reads and record which policy version was used.
- **Letting the UI enforce settlement authority.** Anyone with an API client can bypass it. Enforce limits in the service.
- **Assuming one claimant per claim.** A motor accident can involve the policyholder, passengers and third parties, each a separate claimant or feature with its own reserve. Model claimants and coverages early even if version one has only one.

## Interview Questions

### Junior

1. **What is a First Notice of Loss?**
   The first report to the insurer that a loss has happened. It opens the claim and captures who, what, when, where and which policy.
2. **Why do we check coverage against the date of loss rather than the date the claim is reported?**
   Because the policy covers events that happen while it is in force. A loss during the policy period reported after it expired is generally still covered, subject to the policy's notice conditions.
3. **What is a deductible and how does it affect the payment?**
   The part of a loss the policyholder bears. Payable is the assessed loss minus the deductible, capped at the limit (the exact order and any sub-limits depend on the policy wording). If the loss is at or below the deductible nothing is paid.

### Mid-Level

1. **How would you stop a mobile app retry from creating two claims?**
   Require an idempotency key generated per form submission, store it with a unique constraint, and return the existing claim on replay with `200`. Separately, detect probable duplicates by policy, loss date and peril and warn or block.
2. **How do you keep the claim database and Kafka consistent?**
   Write the state change and an outbox row in the same database transaction; a relay (polling publisher or change data capture such as Debezium) publishes outbox rows to Kafka. Consumers are idempotent because delivery is at-least-once.
3. **What is a reserve and when should it change?**
   The current estimate of the claim's ultimate cost. It is set at FNOL, revised when new information arrives (assessment, invoices, litigation), reduced when payments are made and released to zero when the claim closes. Every change is recorded with a reason.

### Senior / Architect

1. **Design FNOL intake for a catastrophe event where volume jumps many times over within hours.**
   Key points: keep the synchronous path minimal (validate, record, acknowledge); queue enrichment and fraud scoring on Kafka; autoscale intake pods and pre-size MSK partitions and RDS for the peak; protect the policy admin system with caching or a replicated policy view; degrade gracefully (accept the notice even when scoring is down); catastrophe coding to group claims for reinsurance; rate limits and back-pressure; observability on lag and time to first contact.
2. **How would you design payments so a claim is never paid twice and finance can reconcile?**
   Key points: separate payments service with its own ledger; payment idempotency key derived from claim and payment id; state machine for payment (requested, sent, confirmed, failed, reversed); bank reconciliation; segregation of duties between approver and releaser; sanctions and payee checks; compensating actions such as stop payment and recovery rather than deletes; events back to claims to release reserves.
3. **Claims must support several countries with different regulatory deadlines and denial rules. How do you structure it?**
   Key points: a jurisdiction-aware rules or configuration layer owned by compliance; deadlines computed from stored UTC timestamps and the policy's governing jurisdiction; templates for letters per market; data residency (possibly separate regions or databases); audit history that records which rule version applied; feature flags and test suites per jurisdiction.

## Further Learning

- ACORD data standards for property and casualty insurance (including FNOL and claims messages)
- Claims reserving basics, including case reserves and IBNR (incurred but not reported)
- Subrogation and salvage recovery processes
- Insurance fraud indicators and the role of Special Investigations Units
- Fair claims handling regulation in your target market (for example US state unfair claims settlement practices acts, or the UK FCA Insurance Conduct of Business Sourcebook)
- Transactional outbox pattern and change data capture with Kafka
- Data protection rules for personal and health data (for example GDPR)
- Catastrophe claims management and reinsurance loss notification

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
