---
title: "Claims Fraud Detection"
domain: "Insurance"
generated: '2026-12-23'
author: naveenks720
reviewer: dhulipalla599
example: examples/insurance/claims-fraud-detection
---

# Claims Fraud Detection

> **Domain:** Insurance · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 23, 2026

> **Runnable code:** [`examples/insurance/claims-fraud-detection`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/insurance/claims-fraud-detection)

## Explain It Like I'm Five

Imagine your class shares a jar of coins that buys a new toy when somebody's toy breaks. Almost everyone who asks is telling the truth, so the teacher usually helps right away. But one day a child who joined the jar yesterday says their most expensive toy is broken, and wants the coins put in the same pocket that another child's coins went into last week. That is a bit odd, so the teacher says "let me check first" and asks some kind questions. Sometimes there is a good reason, like two sisters sharing a pocket, and the child gets the coins. Sometimes the toy was never broken, and the jar stays full for everyone else.

In insurance, the jar is the premium pool, the "bit odd" signs are **fraud indicators**, and **claims fraud detection** decides which claims to pay quickly and which ones a person should check first.

## Business Overview

**Claims fraud detection** screens each claim for signs that it is false, exaggerated or staged, and sends the suspicious ones to a specialist team, usually called the **Special Investigations Unit (SIU)**. It covers a wide range of behaviour:

- **Opportunistic (soft) fraud:** a real loss that is inflated, such as adding a laptop to a genuine burglary.
- **Planned (hard) fraud:** a staged collision, a deliberate fire, or a loss that never happened.
- **Organised fraud:** rings of claimants, repairers or clinics that repeat a pattern across many policies and insurers.
- **Supplier and insider fraud:** inflated invoices, or staff who divert payments.

Why the business cares:

- **Money.** Fraudulent payments raise claims cost, which feeds into every customer's premium. Money is much easier to protect before payment than to recover afterwards.
- **Customer experience.** Most claims are honest. Each false alarm delays someone who has just had a loss, so the goal is not "catch everything" but "catch enough, while paying honest people fast".
- **Regulation and law.** Insurers must handle claims fairly and promptly even while they investigate. Many US states require insurers to report suspected fraud to a state bureau, and some require an SIU or an anti-fraud plan. The UK has shared industry bodies and databases. Data protection law limits what can be collected, shared and decided automatically. Details differ by country and state.
- **Operations.** Investigators are few and expensive. The system's real product is a short, well-explained queue.

Where it sits in the value chain:

```text
Quote & rating → Underwriting → Policy administration → FNOL → FRAUD SCREENING → Adjusting → Payment → Recovery
                                                                  ↺ repeated whenever the claim changes
```

Screening starts at the First Notice of Loss (FNOL) and repeats as the claim evolves. Confirmed outcomes feed back into underwriting, pricing and model training.

## Real-World Example

**Dylan Mercer** (claimant `C-501`) buys motor cover from the fictional insurer **Harbourline Mutual** on 20 November for a car insured at 10,000.

1. **Loss.** On 2 December Dylan reports the car as badly damaged by an unknown driver. The claim `CLM-2041` is reported on 4 December for 9,200.
2. **Screening.** The claims service sends version 1 of the claim to fraud screening. Three indicators fire: the loss is 12 days after inception (25 points), the payout account was already used by a different claimant (40), and the anomaly model finds the amount unusual (20). The score is 85 and the referral threshold is 60.
3. **Hold.** The claim becomes `REFERRED` and its payment is held. Dylan sees "We are reviewing your claim", with a contact person. Dylan does not see the score or the reasons.
4. **Investigation.** SIU investigator **Hana Sørensen** (`siu-04`) takes the case. The shared account links to `CLM-1001` and `CLM-1002`, whose photos show the same damaged bumper.
5. **Finding.** Hana writes report 88 and proposes fraud. The system refuses to let Hana approve their own finding, so SIU manager **Tomás Reyes** (`siu-09`) reviews the evidence and approves. The case becomes `FRAUD_CONFIRMED`.
6. **Decision.** The claims adjuster, not the fraud system, repudiates the claim in writing, based on the evidence and the policy terms. Compliance files any required report.

The same week, **Ines Calder** also triggers the shared-account indicator. Hana finds a joint account held by two spouses, clears the claim, and the payment is released that day. When Ines later adds a repair invoice, the claim is screened again, but the same indicator does not send it back to the SIU.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Claimant (policyholder or third party) | Fast payment, respectful treatment, a way to challenge a decision | Being treated as a criminal because of a computer score |
| Claims adjuster | A clear "pay" or "wait" signal and a reason | Stalled claims and angry customers they cannot explain things to |
| SIU investigator | A short queue, explained indicators, links between claims | Hundreds of weak referrals, missing evidence |
| SIU manager | Control of quality, workload and approvals | A wrongful accusation, or a ring nobody noticed |
| Fraud analyst / data scientist | Reliable outcome labels, a safe way to change rules | Biased or stale training data, silent model drift |
| Claims payments team | An unambiguous hold or release | Paying a held claim, or holding money for no reason |
| Compliance officer | Audit trail, fairness evidence, required reports on time | Unfair-claims findings, privacy breaches, missed reports |
| Industry fraud bureau / law enforcement | Well-formed referrals with evidence | Incomplete or unlawfully shared data |

## Use Case Diagram

```mermaid
flowchart LR
    claimant["👤 Claimant"]
    adjuster["👤 Claims adjuster"]
    investigator["👤 SIU investigator"]
    manager["👤 SIU manager"]
    analyst["👤 Fraud analyst"]
    payments["👤 Claims payments team"]
    compliance["👤 Compliance officer"]
    bureau["👤 Fraud bureau"]
    subgraph fraud["Harbourline Fraud Detection System"]
        uc1(["Screen claim"])
        uc2(["Score indicators"])
        uc3(["Refer claim to SIU"])
        uc4(["Hold or release payment"])
        uc5(["Investigate case"])
        uc6(["Confirm fraud"])
        uc7(["Approve fraud finding"])
        uc8(["Tune rules and models"])
        uc9(["Report suspected fraud"])
    end
    claimant --> uc1
    adjuster --> uc1
    investigator --> uc5
    manager --> uc7
    analyst --> uc8
    payments --> uc4
    compliance --> uc9
    uc9 --> bureau
    uc1 -.->|include| uc2
    uc3 -.->|extend| uc1
    uc3 -.->|include| uc4
    uc6 -.->|extend| uc5
    uc6 -.->|include| uc7
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Screen claim | Claimant or adjuster, indirectly, by submitting or changing a claim | Check every version of a claim | Claim cleared, or referred with reasons |
| Score indicators | System | Turn facts into explained points | Score from 0 to 100 plus named indicators |
| Refer claim to SIU | System | Get a person to look at suspicious claims | Case in the SIU queue, payment held |
| Hold or release payment | Claims payments team | Stop money leaving while a check is open | Hold state matches the case state |
| Investigate case | SIU investigator | Establish the facts | Cleared, or fraud proposed with evidence |
| Confirm fraud | SIU investigator | Record a serious finding safely | `FRAUD_CONFIRMED` with evidence and two names |
| Approve fraud finding | SIU manager | Independent check | Finding approved by a different person |
| Tune rules and models | Fraud analyst | Better detection with fewer false alarms | New version tested, approved and deployed |
| Report suspected fraud | Compliance officer | Meet reporting duties | Report sent to the bureau where law requires or allows |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| SIU (Special Investigations Unit) | The team that investigates suspected fraud |
| Fraud indicator (red flag) | A fact that is more common in fraudulent claims; a reason to look, not proof |
| Fraud score | A number that ranks claims by suspicion so people know where to look first |
| Referral | Sending a claim from normal handling to the SIU |
| False positive | An honest claim that was flagged |
| Precision / recall | Share of flagged claims that really are fraud / share of all fraud that gets flagged |
| Hard vs soft fraud | A staged or invented loss vs exaggerating a real one |
| Link (network) analysis | Finding claims that share accounts, phones, addresses, vehicles or repairers |
| Entity resolution | Deciding that "J. Smith, 4 High St" and "John Smith, 4 High Street" are the same person |
| Payment hold | A block that stops a claim being paid while a check is open |
| Repudiation (denial) | The formal decision not to pay a claim, with reasons |
| Tipping off | Revealing to a suspect that they are being investigated, or why |

## Process Flow

Every time a claim is created or materially changed, the claims service publishes a new claim version. Fraud screening ignores versions it has already processed, evaluates rules, network links and a model, and stores a score with named indicators. Low scores are cleared automatically, with no human delay. High scores are referred: the payment is held and a case enters the SIU queue. An investigator takes the case, collects evidence, and either clears it, which releases the payment, or proposes fraud, which needs a second person's approval. The final decision to deny belongs to claims handling. All outcomes, including "not fraud", are fed back as labels.

```mermaid
flowchart TD
    A["Claim created or changed"] --> B{"Version already screened?"}
    B -->|"Same version"| B1["Return stored result"]
    B -->|"Older version"| B2["Reject as stale (409)"]
    B -->|"New version"| C["Evaluate rules and links"]
    C --> D{"Model available?"}
    D -->|Yes| E["Add model indicator"]
    D -->|No| E1["Use rules only and queue a re-score"]
    E --> F{"Score at or above threshold?"}
    E1 --> F
    F -->|No| G["Clear, unless a case is already open"]
    F -->|Yes| H{"Anything not already cleared by SIU?"}
    H -->|No| G
    H -->|Yes| I["Refer to SIU and hold payment"]
    I --> J["Investigator assigned"]
    J --> K{"Evidence of fraud?"}
    K -->|No| L["Clear case and release payment"]
    K -->|Yes| M{"Second person approves?"}
    M -->|No| J
    M -->|Yes| N["Fraud confirmed, hold stays"]
    N --> O["Adjuster decides, compliance reports"]
    G --> P["Claim continues to payment"]
    L --> P
```

The happy path for the business is a suspicious claim that is caught, checked and resolved correctly:

```mermaid
sequenceDiagram
    actor C as Claimant
    participant CS as Claims service
    participant K as Kafka
    participant F as Fraud screening service
    participant M as Anomaly model
    participant P as Payments service
    actor I as SIU investigator
    actor S as SIU manager
    C->>CS: Report loss
    CS->>K: claims.fnol-received (CLM-2041, version 1)
    K->>F: claims.fnol-received
    F->>M: Score claim facts
    M-->>F: 92
    F->>K: fraud.claim-screened (85)
    F->>K: fraud.claim-referred
    K->>P: fraud.claim-referred
    P->>P: Hold payment
    CS-->>C: We are reviewing your claim
    I->>F: Take case
    I->>S: Share evidence, report 88
    S-->>I: Approve finding
    I->>F: Confirm fraud with evidence and approver
    F->>K: fraud.case-closed (FRAUD_CONFIRMED)
    K->>CS: fraud.case-closed
    CS-->>C: Written decision with reasons
```

## Business Rules and Edge Cases

- **A score is not a decision.** A high score is a reason to look. Never connect it directly to a denial. Fair-claims rules expect a reasonable investigation, and data protection law in some places (for example Article 22 of the GDPR) restricts solely automated decisions with significant effects.
- **Serious findings need evidence and two people.** Require documented evidence and an approver who is not the investigator, enforced in the service, not just the screen.
- **Screen versions, not claims.** A claim changes: new amount, new bank account, new invoice. Screen each version, make each version idempotent, and reject versions that arrive late, or an old low score can overwrite a new high one.
- **A lower score must not close an open case.** Fraudsters adjust their claims when questioned. Once a person is looking, only a person closes it.
- **Do not re-refer what was already cleared.** After an investigator clears a shared account as a joint account, the same flag on the next version is noise. Refer again only when something new appears.
- **Shared data has innocent explanations.** Families share accounts, phones and addresses; brokers and law firms receive money for many clients. Maintain verified exceptions, with an expiry and an owner.
- **The bank account change just before payment.** This is a common point for account-takeover and insider fraud. A payee change must create a new version and be screened before money moves.
- **Events are too late to be the only guard.** If a hold travels by Kafka, a payment can leave before it arrives. The payments service must also check for a completed, clear screening of the current version immediately before paying.
- **The clock keeps running.** Many jurisdictions set deadlines for acknowledging, deciding or explaining delays. A referral rarely removes them; some rules allow more time if fraud is reasonably suspected and the claimant is told in writing. Track deadlines per jurisdiction and alert before they pass.
- **Partial failure.** If the model is down, fall back to rules and re-score later. Do not silently treat "no score" as "no risk", and do not stop every honest payment either. The fallback is a business decision; agree on it in advance.
- **Careful with words.** Tell the claimant that the claim is under review and what you need from them. Do not reveal detection rules. Equally, do not write "fraudster" in a file note: it may be disclosed in a complaint or a court case.
- **Coverage problems are not fraud.** A loss before the policy started may be a coverage question or an honest date mistake. Handle coverage in claims, and use the odd date only as an indicator.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Claim created or changed | Claims service, consumed by fraud screening | `ClaimFacts` with `claimVersion` | `claims.fnol-received`, `claims.claim-updated` (consumed) |
| Fraud indicators and score | `FraudScorer`, `Indicator`, `AnomalyModelClient` | `fraud_assessment` | `fraud.claim-screened` |
| Clear or refer | `FraudScreeningService.screen`, `FraudScreening.needsReferral` | `fraud_screening.status` | `fraud.claim-referred` |
| Payment hold and release | `FraudEventListener`, `PaymentHoldGateway` | Hold record in the payments service | Consumes `fraud.claim-referred`, `fraud.case-closed` |
| Investigation assignment | `FraudScreeningService.assign` | `fraud_screening.investigator_id`, `case_action` | none |
| Evidence and second approval | `FraudScreening.confirmFraud` | `fraud_screening.evidence`, `approver_id` | `fraud.case-closed` |
| Cleared reasons are remembered | `FraudScreening.clearAfterInvestigation` | `reviewed_indicator` | `fraud.case-closed` |

## Architecture

```mermaid
flowchart LR
    desk["SIU workbench (React)"]
    gw["API gateway"]
    claims["Claims service"]
    fraud["Fraud screening service"]
    pay["Payments service"]
    notify["Notification service"]
    model["Anomaly model endpoint"]
    links["Link analysis job"]
    kafka{{"Apache Kafka (Amazon MSK)"}}
    db[("Fraud DB (PostgreSQL)")]
    evidence[("Evidence store (Amazon S3)")]
    industry["Industry fraud databases"]
    bureau["Fraud bureau"]
    desk --> gw
    gw --> fraud
    claims --> kafka
    kafka --> fraud
    fraud --> db
    fraud --> evidence
    fraud --> model
    fraud --> industry
    fraud --> kafka
    fraud --> bureau
    kafka --> pay
    kafka --> claims
    kafka --> links
    links --> db
    claims --> notify
    pay -->|"check before paying"| fraud
```

**Service boundaries.**

- **Fraud screening is separate from claims** because access differs: most claims staff must not see investigation notes, and rules change far more often than claim handling does. Claims receives only what it needs, "clear" or "under review".
- **Payments owns the hold.** The fraud service asks for a hold; only the service that moves money can enforce it. That is why payments both consumes events and makes a synchronous check.
- **The model sits behind an endpoint** so data scientists can release new versions independently, and so the rules still work when the model does not.
- **Link analysis runs as a separate job** because finding rings across millions of claims is heavy. It writes ready-to-read links, so the online path does a simple lookup.
- **Claims owns the denial.** Fraud supplies a finding and evidence, never a decision to the customer.

## Data Model

```sql
CREATE TABLE fraud_screening (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    claim_number          VARCHAR(30)  NOT NULL UNIQUE,
    claimant_id           VARCHAR(40)  NOT NULL,
    payout_account_token  VARCHAR(80)  NOT NULL,       -- token, never the raw account number
    claim_version         INT          NOT NULL CHECK (claim_version >= 1),
    score                 SMALLINT     NOT NULL CHECK (score BETWEEN 0 AND 100),
    status                VARCHAR(25)  NOT NULL CHECK (status IN
        ('SCREENED', 'CLEARED', 'REFERRED', 'UNDER_INVESTIGATION', 'FRAUD_CONFIRMED')),
    investigator_id       VARCHAR(40),
    approver_id           VARCHAR(40),
    evidence              TEXT,
    row_version           INT          NOT NULL DEFAULT 0,
    CONSTRAINT fraud_needs_two_people CHECK (
        status <> 'FRAUD_CONFIRMED'
        OR (evidence IS NOT NULL AND investigator_id IS NOT NULL
            AND approver_id IS NOT NULL AND approver_id <> investigator_id))
);
CREATE INDEX fraud_screening_account_idx ON fraud_screening (payout_account_token, claimant_id);
CREATE INDEX fraud_screening_queue_idx   ON fraud_screening (status, score DESC);

-- One immutable row per claim version: what we knew and how we scored it.
CREATE TABLE fraud_assessment (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    screening_id   BIGINT       NOT NULL REFERENCES fraud_screening (id),
    claim_version  INT          NOT NULL,
    score          SMALLINT     NOT NULL,
    indicators     JSONB        NOT NULL,
    input_facts    JSONB        NOT NULL,
    rules_version  VARCHAR(30)  NOT NULL,
    model_version  VARCHAR(30),                        -- null when the model was unavailable
    assessed_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (screening_id, claim_version)
);

-- Indicators an investigator has already examined and cleared.
CREATE TABLE reviewed_indicator (
    screening_id  BIGINT       NOT NULL REFERENCES fraud_screening (id),
    indicator     VARCHAR(40)  NOT NULL,
    PRIMARY KEY (screening_id, indicator)
);

-- Append-only trail of what people did.
CREATE TABLE case_action (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    screening_id  BIGINT       NOT NULL REFERENCES fraud_screening (id),
    action        VARCHAR(30)  NOT NULL,
    actor_id      VARCHAR(40)  NOT NULL,
    note          TEXT,
    occurred_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
```

The two-person rule is also a database constraint, so a script or a future service cannot bypass it. The runnable example keeps only the latest assessment, storing its flags in a small `screening_indicator` table, and leaves out `fraud_assessment` and `case_action`.

```mermaid
erDiagram
    FRAUD_SCREENING ||--|{ FRAUD_ASSESSMENT : "scored as"
    FRAUD_SCREENING ||--o{ REVIEWED_INDICATOR : "already cleared"
    FRAUD_SCREENING ||--o{ CASE_ACTION : "worked through"
    FRAUD_SCREENING {
        bigint id PK
        string claim_number UK
        string claimant_id
        string payout_account_token
        int claim_version
        int score
        string status
        string investigator_id
        string approver_id
        string evidence
    }
    FRAUD_ASSESSMENT {
        bigint id PK
        bigint screening_id FK
        int claim_version
        int score
        json indicators
        json input_facts
        string rules_version
        string model_version
    }
    REVIEWED_INDICATOR {
        bigint screening_id FK
        string indicator
    }
    CASE_ACTION {
        bigint id PK
        bigint screening_id FK
        string action
        string actor_id
        datetime occurred_at
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/fraud-screenings` | Screen one version of a claim; safe to repeat |
| GET | `/api/fraud-screenings/{id}` | One screening with its indicators |
| GET | `/api/fraud-screenings?status=REFERRED` | SIU queue, highest score first |
| POST | `/api/fraud-screenings/{id}/investigation` | Assign an investigator |
| POST | `/api/fraud-screenings/{id}/outcome` | Clear the case or confirm fraud |
| GET | `/api/claims/{claimNumber}/payment-clearance` | Check by payments just before paying (production only) |

`POST /api/fraud-screenings`

```json
{
  "claimNumber": "CLM-2041",
  "claimVersion": 1,
  "claimantId": "C-501",
  "payoutAccountToken": "acct-tok-7781",
  "policyInception": "2026-11-20",
  "lossDate": "2026-12-02",
  "reportedOn": "2026-12-04",
  "claimedAmount": 9200,
  "insuredValue": 10000,
  "claimsLast12Months": 0
}
```

`201 Created` (a repeat of the same version returns `200 OK` with the stored result):

```json
{
  "id": 4,
  "claimNumber": "CLM-2041",
  "claimVersion": 1,
  "status": "REFERRED",
  "score": 85,
  "indicators": [
    { "code": "EARLY_LOSS", "points": 25, "description": "Loss within 30 days of policy inception" },
    { "code": "SHARED_PAYOUT_ACCOUNT", "points": 40, "description": "Payout account already used by a different claimant" },
    { "code": "MODEL_ANOMALY", "points": 20, "description": "Anomaly model rates the claim as unusual" }
  ],
  "investigatorId": null,
  "approverId": null,
  "evidence": null
}
```

This response is for staff tools only. In production, take `investigatorId` and `approverId` from each person's signed-in session, and record the approval as the approver's own action.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `fraud.claim-screened` | Fraud screening | Claims service, analytics, model monitoring | `claimNumber`, `claimVersion`, `score`, `indicators` |
| `fraud.claim-referred` | Fraud screening | Payments (hold), SIU workbench | `claimNumber`, `claimVersion`, `score`, `indicators` |
| `fraud.case-closed` | Fraud screening | Payments (release), claims service, compliance, model training | `claimNumber`, `outcome`, `closedBy` |

The service consumes `claims.fnol-received` and `claims.claim-updated` from the claims service.

- **Ordering.** Key every topic by `claimNumber`, so one claim's events stay in order within a topic. Kafka gives no order across topics: a "case closed" can be read before the matching "claim referred". Either publish hold-related events to one topic, or carry a sequence number and ignore anything older than the current state.
- **Idempotency.** Delivery is at least once. `(claimNumber, claimVersion)` is the natural deduplication key for screening, and hold and release are set operations that can be repeated.
- **Atomicity.** Write the state change and the event in one database transaction with a **transactional outbox**. A referral that commits without its event is a suspicious claim that gets paid.
- **Confidentiality.** Scores and indicators are sensitive. Restrict topic access, and give general consumers a reduced event.

## Backend Implementation

> The Java tab is the exact code from the runnable example (Spring Boot 3). The Python tab uses FastAPI with SQLAlchemy and the Node.js tab uses Express with TypeScript.

Full source: [`examples/insurance/claims-fraud-detection`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/insurance/claims-fraud-detection/src/main/java/com/dke/insurance/claims_fraud_detection).

### The key rule: `FraudScreeningService.screen`

=== "Java"

    ```java
    /** Screen one version of a claim. The score can clear or refer; it can never deny. */
    @Transactional
    public ScreeningResult screen(ClaimFacts facts) {
        if (facts.lossDate().isAfter(facts.reportedOn())) {
            throw new RuleViolationException(HttpStatus.UNPROCESSABLE_ENTITY, "LOSS_AFTER_REPORT",
                    "Loss date %s is after the report date %s".formatted(facts.lossDate(), facts.reportedOn()));
        }
        Optional<FraudScreening> existing = screenings.findByClaimNumber(facts.claimNumber());
        if (existing.isPresent()) {
            int latest = existing.get().getClaimVersion();
            if (facts.claimVersion() == latest) {
                return new ScreeningResult(existing.get(), false);   // redelivery: same answer, no new events
            }
            if (facts.claimVersion() < latest) {
                throw new RuleViolationException(HttpStatus.CONFLICT, "STALE_CLAIM_VERSION",
                        "Claim %s was already screened at version %d".formatted(facts.claimNumber(), latest));
            }
        }

        FraudScorer.Assessment assessment = scorer.assess(facts);
        FraudScreening screening = existing.orElseGet(
                () -> new FraudScreening(facts.claimNumber(), facts.claimantId()));
        screening.recordAssessment(facts.claimVersion(), facts.payoutAccountToken(),
                assessment.score(), assessment.indicators());
        events.publishEvent(new FraudEvent.ClaimScreened(facts.claimNumber(), facts.claimVersion(),
                assessment.score(), assessment.indicators()));

        if (screening.needsReferral(REFERRAL_THRESHOLD)) {
            screening.refer();
            events.publishEvent(new FraudEvent.ClaimReferred(facts.claimNumber(), facts.claimVersion(),
                    assessment.score(), assessment.indicators()));
        } else if (screening.getStatus() == ScreeningStatus.SCREENED) {
            screening.clearAutomatically();
        }   // otherwise keep the status: a lower score never closes an open investigation
        return new ScreeningResult(screenings.save(screening), existing.isEmpty());
    }
    ```

=== "Python"

    ```python
    REFERRAL_THRESHOLD = 60


    def screen(db: Session, facts: ClaimFacts) -> tuple[FraudScreening, bool]:
        """Screen one version of a claim. The score can clear or refer; it can never deny."""
        if facts.loss_date > facts.reported_on:
            raise RuleViolation(422, "LOSS_AFTER_REPORT",
                                f"Loss date {facts.loss_date} is after the report date {facts.reported_on}")
        existing = db.scalar(select(FraudScreening).where(FraudScreening.claim_number == facts.claim_number))
        if existing is not None:
            latest = existing.claim_version
            if facts.claim_version == latest:
                return existing, False  # redelivery: same answer, no new events
            if facts.claim_version < latest:
                raise RuleViolation(409, "STALE_CLAIM_VERSION",
                                    f"Claim {facts.claim_number} was already screened at version {latest}")

        assessment = scorer.assess(db, facts)
        screening = existing or FraudScreening(claim_number=facts.claim_number, claimant_id=facts.claimant_id,
                                               status=ScreeningStatus.SCREENED)
        screening.record_assessment(facts.claim_version, facts.payout_account_token,
                                    assessment.score, assessment.indicators)
        publish(ClaimScreened(facts.claim_number, facts.claim_version, assessment.score, assessment.indicators))

        if screening.needs_referral(REFERRAL_THRESHOLD):
            screening.refer()
            publish(ClaimReferred(facts.claim_number, facts.claim_version, assessment.score, assessment.indicators))
        elif screening.status == ScreeningStatus.SCREENED:
            screening.clear_automatically()
        # otherwise keep the status: a lower score never closes an open investigation
        db.add(screening)
        db.flush()  # assigns screening.id
        return screening, existing is None
    ```

=== "Node.js"

    ```typescript
    const REFERRAL_THRESHOLD = 60;

    /** Screen one version of a claim. The score can clear or refer; it can never deny. */
    export async function screen(facts: ClaimFacts): Promise<{ screening: FraudScreening; created: boolean }> {
      if (facts.lossDate > facts.reportedOn) { // ISO dates compare correctly as strings
        throw new RuleViolation(422, "LOSS_AFTER_REPORT",
          `Loss date ${facts.lossDate} is after the report date ${facts.reportedOn}`);
      }
      return db.transaction(async (tx) => {
        const existing = await tx.screenings.findByClaimNumber(facts.claimNumber);
        if (existing) {
          const latest = existing.claimVersion;
          if (facts.claimVersion === latest) {
            return { screening: existing, created: false }; // redelivery: same answer, no new events
          }
          if (facts.claimVersion < latest) {
            throw new RuleViolation(409, "STALE_CLAIM_VERSION",
              `Claim ${facts.claimNumber} was already screened at version ${latest}`);
          }
        }

        const { score, indicators } = await scorer.assess(tx, facts);
        const screening = existing ?? new FraudScreening(facts.claimNumber, facts.claimantId);
        screening.recordAssessment(facts.claimVersion, facts.payoutAccountToken, score, indicators);
        await publish(tx, new ClaimScreened(facts.claimNumber, facts.claimVersion, score, indicators));

        if (screening.needsReferral(REFERRAL_THRESHOLD)) {
          screening.refer();
          await publish(tx, new ClaimReferred(facts.claimNumber, facts.claimVersion, score, indicators));
        } else if (screening.status === "SCREENED") {
          screening.clearAutomatically();
        } // otherwise keep the status: a lower score never closes an open investigation
        return { screening: await tx.screenings.save(screening), created: !existing };
      });
    }
    ```

### The human rule: `FraudScreening.confirmFraud`

=== "Java"

    ```java
    /** Fraud is a serious finding: it needs evidence and a second person, never just a score. */
    public void confirmFraud(String investigatorId, String approverId, String evidence) {
        requireAssigned(investigatorId);
        if (evidence == null || evidence.isBlank()) {
            throw new RuleViolationException(HttpStatus.UNPROCESSABLE_ENTITY, "EVIDENCE_REQUIRED",
                    "Confirming fraud requires documented evidence; a score is not evidence");
        }
        if (approverId == null || approverId.isBlank() || approverId.equals(investigatorId)) {
            throw new RuleViolationException(HttpStatus.UNPROCESSABLE_ENTITY, "SECOND_APPROVER_REQUIRED",
                    "Confirming fraud requires approval by someone other than the investigator");
        }
        moveTo(ScreeningStatus.FRAUD_CONFIRMED);
        this.approverId = approverId;
        this.evidence = evidence;
    }
    ```

=== "Python"

    ```python
    def confirm_fraud(self, investigator_id: str, approver_id: str | None, evidence: str | None) -> None:
        """Fraud is a serious finding: it needs evidence and a second person, never just a score."""
        self._require_assigned(investigator_id)
        if not evidence or not evidence.strip():
            raise RuleViolation(422, "EVIDENCE_REQUIRED",
                                "Confirming fraud requires documented evidence; a score is not evidence")
        if not approver_id or not approver_id.strip() or approver_id == investigator_id:
            raise RuleViolation(422, "SECOND_APPROVER_REQUIRED",
                                "Confirming fraud requires approval by someone other than the investigator")
        self._move_to(ScreeningStatus.FRAUD_CONFIRMED)
        self.approver_id = approver_id
        self.evidence = evidence
    ```

=== "Node.js"

    ```typescript
    /** Fraud is a serious finding: it needs evidence and a second person, never just a score. */
    confirmFraud(investigatorId: string, approverId?: string, evidence?: string): void {
      this.requireAssigned(investigatorId);
      if (!evidence?.trim()) {
        throw new RuleViolation(422, "EVIDENCE_REQUIRED",
          "Confirming fraud requires documented evidence; a score is not evidence");
      }
      if (!approverId?.trim() || approverId === investigatorId) {
        throw new RuleViolation(422, "SECOND_APPROVER_REQUIRED",
          "Confirming fraud requires approval by someone other than the investigator");
      }
      this.moveTo("FRAUD_CONFIRMED");
      this.approverId = approverId;
      this.evidence = evidence;
    }
    ```

### The endpoint: `FraudScreeningController.screen`

=== "Java"

    ```java
    /** 201 for a claim's first screening, 200 for a replay or a newer version of the same claim. */
    @PostMapping
    public ResponseEntity<ScreeningResponse> screen(@Valid @RequestBody ScreenClaimRequest request) {
        var result = service.screen(request.toFacts());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ScreeningResponse.from(result.screening()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/fraud-screenings", response_model=ScreeningResponse)
    def screen_endpoint(request: ScreenClaimRequest, response: Response,
                        db: Session = Depends(get_db)) -> ScreeningResponse:
        """201 for a claim's first screening, 200 for a replay or a newer version of the same claim."""
        screening, created = screen(db, request.to_facts())
        db.commit()
        response.status_code = 201 if created else 200
        return ScreeningResponse.from_screening(screening)
    ```

=== "Node.js"

    ```typescript
    /** 201 for a claim's first screening, 200 for a replay or a newer version of the same claim. */
    router.post("/api/fraud-screenings", validate(ScreenClaimRequest), async (req, res, next) => {
      try {
        const { screening, created } = await screen(toFacts(req.body));
        res.status(created ? 201 : 200).json(toScreeningResponse(screening));
      } catch (err) {
        next(err); // the error middleware maps RuleViolation to problem+json
      }
    });
    ```

## Frontend Screen

The investigator's case panel matters most. It leads with the reasons rather than the number, treats "clear" and "confirm fraud" as equally normal outcomes, and explains the evidence rule before the server has to.

```tsx
import { useState, type FormEvent } from "react";

type Indicator = { code: string; points: number; description: string };
type Screening = {
  id: number; claimNumber: string; status: string; score: number;
  indicators: Indicator[]; investigatorId: string | null;
};
type Outcome = "CLEARED" | "FRAUD_CONFIRMED";

export function CasePanel({ screening, onClosed }: {
  screening: Screening;
  onClosed: (updated: Screening) => void;
}) {
  const [outcome, setOutcome] = useState<Outcome>("CLEARED");
  const [evidence, setEvidence] = useState("");
  const [approverId, setApproverId] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  const confirming = outcome === "FRAUD_CONFIRMED";

  async function submit(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const res = await fetch(`/api/fraud-screenings/${screening.id}/outcome`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          outcome, evidence, investigatorId: screening.investigatorId,
          approverId: confirming ? approverId : null,
        }),
      });
      const body = await res.json();
      if (!res.ok) throw new Error(body.detail ?? "Could not save the outcome");
      onClosed(body as Screening);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Network error, please try again");
    } finally {
      setSaving(false);
    }
  }

  return (
    <section aria-labelledby="case-title">
      <h2 id="case-title">Claim {screening.claimNumber}</h2>
      <h3>Why this claim was referred (score {screening.score})</h3>
      <ul>
        {screening.indicators.map((i) => (
          <li key={i.code}>{i.description} (+{i.points})</li>
        ))}
      </ul>
      <p>Indicators are reasons to look, not proof.</p>

      {screening.status === "UNDER_INVESTIGATION" && (
        <form onSubmit={submit}>
          <fieldset>
            <legend>Finding</legend>
            <label>
              <input type="radio" name="outcome" checked={!confirming} onChange={() => setOutcome("CLEARED")} />
              No fraud found: release payment
            </label>
            <label>
              <input type="radio" name="outcome" checked={confirming}
                     onChange={() => setOutcome("FRAUD_CONFIRMED")} />
              Fraud confirmed: keep payment on hold
            </label>
          </fieldset>
          <label>
            Evidence or explanation
            <textarea required value={evidence} onChange={(e) => setEvidence(e.target.value)} />
          </label>
          {confirming && (
            <label>
              Approved by (someone other than you)
              <input required value={approverId} onChange={(e) => setApproverId(e.target.value)} />
            </label>
          )}
          {error && <p role="alert">{error}</p>}
          <button type="submit" disabled={saving}>{saving ? "Saving..." : "Close case"}</button>
        </form>
      )}
    </section>
  );
}
```

## Cloud Deployment

**Main AWS services**

- **Amazon EKS** runs the fraud screening API, its Kafka consumers and the outbox relay as separate Deployments across several Availability Zones.
- **Amazon RDS for PostgreSQL**, Multi-AZ, holds screenings, assessments and case actions.
- **Amazon MSK** carries the `claims.*` and `fraud.*` topics.
- **Amazon SageMaker** can host the anomaly model behind a private endpoint.
- **Amazon S3** stores evidence, with versioning and Object Lock.
- **AWS KMS** and **AWS Secrets Manager** handle keys and credentials.

Evidence is the most delicate resource, because it may be needed in court and must not be changed quietly:

```hcl
resource "aws_s3_bucket" "evidence" {
  bucket              = "harbourline-siu-evidence"
  object_lock_enabled = true
}

resource "aws_s3_bucket_versioning" "evidence" {
  bucket = aws_s3_bucket.evidence.id
  versioning_configuration {
    status = "Enabled"
  }
}

resource "aws_s3_bucket_object_lock_configuration" "evidence" {
  bucket = aws_s3_bucket.evidence.id
  rule {
    default_retention {
      mode = "GOVERNANCE"
      days = var.evidence_retention_days # set by legal and compliance
    }
  }
  depends_on = [aws_s3_bucket_versioning.evidence]
}

resource "aws_s3_bucket_server_side_encryption_configuration" "evidence" {
  bucket = aws_s3_bucket.evidence.id
  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm     = "aws:kms"
      kms_master_key_id = aws_kms_key.siu.arn
    }
  }
}

resource "aws_s3_bucket_public_access_block" "evidence" {
  bucket                  = aws_s3_bucket.evidence.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}
```

`GOVERNANCE` mode lets a specially authorised role delete early, for example to honour a valid erasure request. `COMPLIANCE` mode allows nobody to, so agree on the mode with legal first.

**Security.** Use one KMS key for SIU data, separate from claims. Give each workload its own IAM role through EKS Pod Identity or IRSA. Restrict the workbench to SIU roles, and log reads as well as writes, because insiders look up their own cases. Store account numbers as tokens.

**Scaling.** Scale consumers on Kafka lag, up to the number of partitions. After a storm, claims surge and so do screenings; many honest claims will then look alike, so plan how thresholds and staffing change in a catastrophe.

**Observability.** Send OpenTelemetry traces, metrics and logs through a collector to CloudWatch. Track technical signals (consumer lag, model latency and error rate, outbox age) and business ones (referral rate, share of referrals confirmed, age of open holds, score distribution by model version). Alarm on a sudden drop in referrals as well as a rise: silence often means a broken feed. Do not put claimant data or account tokens in trace attributes.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | Reporting a loss must work even when fraud screening is down | Screening is asynchronous; claims wait in Kafka and only payment depends on a completed screening |
| Latency | Screening should finish within seconds, so simple claims can be paid the same day | Rules and prepared links are indexed lookups; the model call has a short timeout and a rules-only fallback |
| Consistency | No payment while a case is open | Synchronous check before payment, plus events; optimistic locking on `row_version` |
| Correctness under retries | Redelivery never creates a second case | Unique `claim_number`, versioned screening, idempotent hold and release |
| Audit | Any past decision can be explained: inputs, rules version, model version, people | Append-only `fraud_assessment` and `case_action`; evidence under Object Lock |
| Fairness | Detection does not disadvantage protected groups | Prohibited attributes excluded, proxies such as postcode reviewed, outcomes compared across groups where lawful |
| Privacy | Need-to-know access, limited retention, lawful sharing | Separate service, database and key; reduced events for general consumers; retention rules per jurisdiction |
| Timeliness | Referrals do not breach claim-handling deadlines | Deadline stored per claim, queue alerts on ageing holds |

The latency and freshness targets are design choices to agree with the claims team, not regulatory numbers.

## Runnable Example

The example is a Spring Boot 3 service that screens versioned claims, explains the score through named indicators, clears or refers the claim, holds and releases payment through an event listener, and takes a case through assignment to an outcome. It enforces the evidence, second-approver, assigned-investigator, stale-version and loss-date rules, with clear HTTP errors. It uses in-memory H2 with seeded claims; the model and payment system are deterministic stubs. The points and the threshold of 60 are invented for teaching.

Source: [`examples/insurance/claims-fraud-detection`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/insurance/claims-fraud-detection)

```bash
cd examples/insurance/claims-fraud-detection
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit + API tests
```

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

## UML Diagrams

### Class Diagram

The service coordinates; the entity owns the lifecycle and the human rules; the scorer owns the points. The listener stands in for the payments service's Kafka consumer.

```mermaid
classDiagram
    class FraudScreeningController {
        +screen(ScreenClaimRequest) ResponseEntity
        +get(Long) ScreeningResponse
        +byStatus(ScreeningStatus) List
        +assign(Long, AssignRequest) ScreeningResponse
        +close(Long, OutcomeRequest) ScreeningResponse
    }
    class FraudScreeningService {
        +screen(ClaimFacts) ScreeningResult
        +assign(Long, String) FraudScreening
        +close(Long, boolean, String, String, String) FraudScreening
        +get(Long) FraudScreening
        +byStatus(ScreeningStatus) List
    }
    class FraudScorer {
        +assess(ClaimFacts) Assessment
    }
    class ClaimFacts {
        <<record>>
        +String claimNumber
        +int claimVersion
        +String payoutAccountToken
    }
    class FraudScreening {
        -Long id
        -String claimNumber
        -String claimantId
        -int claimVersion
        -int score
        -ScreeningStatus status
        -Set indicators
        -Set reviewedIndicators
        +recordAssessment(int, String, int, Set) void
        +needsReferral(int) boolean
        +refer() void
        +clearAutomatically() void
        +assignTo(String) void
        +clearAfterInvestigation(String, String) void
        +confirmFraud(String, String, String) void
    }
    class ScreeningStatus {
        <<enumeration>>
        SCREENED
        CLEARED
        REFERRED
        UNDER_INVESTIGATION
        FRAUD_CONFIRMED
        +canMoveTo(ScreeningStatus) boolean
    }
    class Indicator {
        <<enumeration>>
        EARLY_LOSS
        LATE_REPORT
        FREQUENT_CLAIMS
        SHARED_PAYOUT_ACCOUNT
        MODEL_ANOMALY
        +points() int
        +description() String
    }
    class FraudScreeningRepository {
        <<interface>>
        +findByClaimNumber(String) Optional
        +existsByPayoutAccountTokenAndClaimantIdNot(String, String) boolean
        +findByStatusOrderByScoreDescIdAsc(ScreeningStatus) List
    }
    class FraudEvent {
        <<interface>>
        +topic() String
        +claimNumber() String
    }
    class ClaimScreened
    class ClaimReferred
    class CaseClosed
    class FraudEventListener {
        +onAnyEvent(FraudEvent) void
        +onClaimReferred(ClaimReferred) void
        +onCaseClosed(CaseClosed) void
    }
    class AnomalyModelClient {
        <<interface>>
        +anomalyScore(ClaimFacts) int
    }
    class PaymentHoldGateway {
        <<interface>>
        +hold(String) void
        +release(String) void
    }
    class RuleViolationException
    class ApiExceptionHandler
    FraudScreeningController --> FraudScreeningService
    FraudScreeningService --> FraudScorer
    FraudScreeningService --> FraudScreeningRepository
    FraudScreeningService ..> ClaimFacts
    FraudScreeningService ..> FraudEvent : publishes
    FraudScorer --> AnomalyModelClient
    FraudScorer --> FraudScreeningRepository
    FraudScreeningRepository ..> FraudScreening
    FraudScreening --> ScreeningStatus
    FraudScreening --> Indicator
    FraudScreening ..> RuleViolationException : throws
    FraudScreeningService ..> RuleViolationException : throws
    ApiExceptionHandler ..> RuleViolationException : handles
    FraudEvent <|.. ClaimScreened
    FraudEvent <|.. ClaimReferred
    FraudEvent <|.. CaseClosed
    FraudEventListener ..> FraudEvent : consumes
    FraudEventListener --> PaymentHoldGateway
    AnomalyModelClient <|.. StubAnomalyModelClient
    PaymentHoldGateway <|.. InMemoryPaymentHoldGateway
```

### Sequence Diagram (control flow)

One `POST /api/fraud-screenings` for a claim version that was not seen before. The stale-version branch is the main rule violation. Spring calls the listener synchronously, inside the transaction; Kafka would not.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as FraudScreeningController
    participant Service as FraudScreeningService
    participant Repo as FraudScreeningRepository
    participant Scorer as FraudScorer
    participant Model as AnomalyModelClient
    participant Entity as FraudScreening
    participant Publisher as ApplicationEventPublisher
    participant Listener as FraudEventListener
    Client->>Controller: POST /api/fraud-screenings
    Controller->>Service: screen(facts)
    Service->>Repo: findByClaimNumber(claimNumber)
    Repo-->>Service: Optional
    alt a newer version was already screened
        Service-->>Controller: throw RuleViolationException (STALE_CLAIM_VERSION)
        Controller-->>Client: 409 ProblemDetail
    else first or newer version
        Service->>Scorer: assess(facts)
        Scorer->>Repo: existsByPayoutAccountTokenAndClaimantIdNot(token, claimantId)
        Repo-->>Scorer: true
        Scorer->>Model: anomalyScore(facts)
        Model-->>Scorer: 92
        Scorer-->>Service: Assessment(85, indicators)
        Service->>Entity: recordAssessment(...)
        Service->>Publisher: publishEvent(ClaimScreened)
        Publisher->>Listener: onAnyEvent(ClaimScreened)
        Service->>Entity: needsReferral(60)
        Entity-->>Service: true
        Service->>Entity: refer()
        Service->>Publisher: publishEvent(ClaimReferred)
        Publisher->>Listener: onClaimReferred(ClaimReferred)
        Listener->>Listener: payments.hold(claimNumber)
        Service->>Repo: save(screening)
        Service-->>Controller: ScreeningResult
        Controller-->>Client: 201 or 200 ScreeningResponse
    end
```

### State Diagram

The `ScreeningStatus` enum and every transition it allows. There is no arrow from `REFERRED` to `FRAUD_CONFIRMED`, so a score alone can never produce a fraud finding.

```mermaid
stateDiagram-v2
    [*] --> SCREENED
    SCREENED --> CLEARED : clearAutomatically
    SCREENED --> REFERRED : refer
    CLEARED --> REFERRED : refer on new version
    REFERRED --> UNDER_INVESTIGATION : assignTo
    UNDER_INVESTIGATION --> CLEARED : clearAfterInvestigation
    UNDER_INVESTIGATION --> FRAUD_CONFIRMED : confirmFraud
    FRAUD_CONFIRMED --> [*]
```

### Activity Diagram

The decision logic inside `FraudScreeningService.screen`, with `needsReferral` expanded into its three checks.

```mermaid
flowchart TD
    S(["screen(facts)"]) --> A{"lossDate after reportedOn?"}
    A -->|Yes| A1(["422 LOSS_AFTER_REPORT"])
    A -->|No| B{"Screening exists for claim?"}
    B -->|Yes| C{"Compare claimVersion with latest"}
    C -->|Equal| C1(["Return stored screening"])
    C -->|Lower| C2(["409 STALE_CLAIM_VERSION"])
    C -->|Higher| D["scorer.assess"]
    B -->|No| D
    D --> E["recordAssessment and publish ClaimScreened"]
    E --> F{"score >= 60?"}
    F -->|No| K{"Status is SCREENED?"}
    F -->|Yes| G{"Status can move to REFERRED?"}
    G -->|No| K
    G -->|Yes| H{"All indicators already reviewed?"}
    H -->|Yes| K
    H -->|No| I["refer and publish ClaimReferred"]
    K -->|Yes| L["clearAutomatically"]
    K -->|No| M["Keep current status"]
    I --> Z(["Save and return"])
    L --> Z
    M --> Z
```

## AI Opportunities

| Use case | Data it needs | Main risk and control |
|---|---|---|
| **Supervised claim scoring** to rank claims better than fixed points | Past claims with investigated outcomes, as known at decision time | Labels exist only where someone looked, so the model repeats old habits. Investigate a small random sample of unflagged claims, test for bias, give reasons per score |
| **Graph analysis** to find organised rings | Links between people, accounts, phones, vehicles, repairers | Guilt by association. Show the link and why it matters; a link refers, it never decides |
| **Image and document checks** for reused photos, edited invoices or generated images | Claim photos, metadata, invoices, a history of image fingerprints | Detectors are imperfect and phones edit images by default. Treat as one indicator and ask for originals |
| **LLM case summary** that lays out the timeline and contradictions | Notes, statements, documents, call transcripts | Invented facts and leaked personal data. Link every statement to its source, keep the investigator responsible, and treat claimant documents as untrusted input that may contain instructions |
| **Investigator copilot agent** that gathers records and drafts next steps | Read-only access to claims, policy and link data | Too much power. Read-only tools, full logging, and no ability to close a case or contact a claimant |

Rules on AI differ by jurisdiction and are changing. Ask legal to classify each use, and keep an inventory of models, versions and owners.

## Common Pitfalls

- **Turning the score into a verdict.** Keep "refer" and "deny" in different services with different owners.
- **Celebrating accuracy.** Fraud is rare, so a model that flags nothing looks very accurate. Measure precision at the queue size the SIU can handle, value protected, and delay caused to honest customers.
- **Training on the future.** Fields such as "SIU notes present" or the final paid amount leak the answer. Store the facts as they were at each version and train on those.
- **Treating "not investigated" as "not fraud".** Keep "unknown" as its own label.
- **Screening once, at FNOL.** The bank account and the amount often change later. Screen every material change, and always before payment.
- **Relying only on an event to stop a payment.** Add the synchronous check.
- **Showing indicators in the customer portal or in shared logs.** Separate the staff view from the public status.
- **Hard-coding thresholds.** They change with seasons, products and staffing. Version them, test new values in shadow mode on live claims, and record which version made each decision.
- **Forgetting holds.** A hold without an owner and an age alert becomes a complaint.
- **Matching names exactly.** Simple equality misses variations, while loose matching accuses strangers. Use entity resolution with a confidence level, and show it.

## Interview Questions

### Junior

**1. What is the difference between a fraud indicator and proof of fraud?**
An indicator is a fact that is more common in fraudulent claims, such as a loss soon after the policy starts. Many honest claims have it too. Proof is evidence from an investigation, such as the same photo used in two claims. Indicators decide where to look; evidence supports the decision.

**2. Why does the API take a `claimVersion`?**
Claims change and messages can be repeated or arrive late. The version lets the service return the stored result for a repeat, reject an older one, and re-screen a newer one.

**3. Why is the status an enum with allowed transitions, not a free-text field?**
It makes illegal steps impossible. For example, a claim cannot go from `REFERRED` straight to `FRAUD_CONFIRMED` without an investigation, whichever caller asks.

### Mid-Level

**1. A new claim version scores lower than before while a case is open. What should happen?**
Store the new score and publish it, but keep the case open. The change may be a reaction to questions from the investigator. Only a person closes an investigation.

**2. How do you guarantee that a held claim is not paid?**
Events alone cannot, because they are delayed. The payments service checks synchronously that the current claim version has a completed screening and no open case, in the same step that authorises the payment. Events keep its local view fresh and trigger releases. If the check is unavailable, large payments wait.

**3. The SIU says most referrals are a waste of time. What do you do?**
Measure confirmed outcomes per indicator and per combination. Look for innocent patterns, such as joint accounts, and add verified exceptions. Test new weights on past claims and in shadow mode, then set the threshold according to investigator capacity. Watch the missed cases as well as the queue length.

### Senior / Architect

**1. Design fraud screening for an insurer with several product lines and countries.**
A strong answer covers:

- A shared platform (versioned screening, cases, audit) with rules, thresholds and deadlines configured per product and jurisdiction
- Data residency, and lawful grounds for sharing data across entities
- Asynchronous intake with a synchronous payment gate
- Independent release of rules and models, with shadow mode and rollback
- Separate access for SIU data

**2. How would you detect organised rings without slowing down claim intake?**
A strong answer covers:

- Entity resolution, then a graph built from events by a stream or batch job
- Precomputed links or community scores that the online path can look up by key
- Re-screening older open claims when a new link appears, because the first members of a ring look innocent
- Limits on very common nodes such as law firms or large repairers
- When a graph database is worth it, compared with PostgreSQL joins to a small depth

**3. Would you replace the rules with a machine-learning model?**
A strong answer covers:

- Usually combine them: rules for known patterns, legal needs and fast reaction; models for ranking and subtle signals
- Label bias, drift and adversaries who adapt
- Explanations that an investigator, and possibly a court, can understand
- Fallback when the model is unavailable
- Champion/challenger testing, a random control sample, and clear ownership of thresholds

## Further Learning

- NAIC model laws on insurance fraud prevention and unfair claims settlement practices (United States)
- GDPR, especially automated decision-making and profiling
- EU AI Act risk classification
- NIST AI Risk Management Framework
- Entity resolution and graph community detection
- Imbalanced classification: precision-recall curves, cost-sensitive learning and calibration
- Subrogation and claims recovery
- Transactional outbox and idempotent consumer patterns

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
