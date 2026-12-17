---
title: "Fraud Detection"
domain: "Banking"
generated: '2026-12-17'
author: naveenks720
reviewer: dhulipalla599
example: examples/banking/fraud-detection
---

# Fraud Detection

> **Domain:** Banking · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 17, 2026

> **Runnable code:** [`examples/banking/fraud-detection`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/fraud-detection)

## Explain It Like I'm Five

Imagine a school librarian who knows every child well. She knows Mia always borrows two picture books on Tuesdays. One day "Mia" walks up wanting forty books at once, on a Saturday, wearing a coat the librarian has never seen. The librarian doesn't shout "thief!"; she just says, "Let me check with your mum first." Most of the time it really is Mia, and she gets her books a minute later. But sometimes it isn't, and the books stay safe.

A bank's fraud detection works the same way: it learns what is normal for each customer and pauses, questions or stops the payments that don't fit, in the fraction of a second before the money moves.

## Business Overview

Fraud detection is the set of controls that decides, for each payment or account action, whether it is likely to be made by someone other than the genuine customer (or by the customer under deception), and what to do about it. In a bank it usually covers:

- **Transaction fraud**: card-not-present and card-present card fraud, account takeover leading to transfers, and payment fraud on ACH, wires and real-time rails.
- **Authorised push payment (APP) scams**: the genuine customer is tricked into sending money. The customer authenticates correctly, so classic "is it really them?" signals do not help.
- **Application and first-party fraud**: synthetic identities and "bust-out" behaviour on credit products. This page focuses on transaction fraud; onboarding is covered in [Customer Onboarding and KYC](customer-onboarding-and-kyc.md).

Why the business cares:

| Driver | Why it matters |
|---|---|
| Direct losses | The bank often absorbs unauthorised losses. Who bears the loss depends on the rail and the country: for example US consumer electronic transfers fall under Regulation E, card disputes follow card-network chargeback rules, and the UK introduced mandatory reimbursement for many APP scams on Faster Payments in 2024. |
| Customer experience | Every false decline annoys a genuine customer and can lose the bank the card's "top of wallet" position. False positives usually outnumber true fraud by a wide margin, so precision matters as much as recall. |
| Regulation | Banks must have effective controls, monitor them and file reports where required. In the EU, PSD2 strong customer authentication allows exemptions based on transaction risk analysis only if the bank keeps fraud rates under set limits. |
| Operations cost | Each alert costs analyst time. A model that flags too much makes the case queue unworkable. |

Where it sits in the value chain: fraud screening is an **inline decision** in every payment path (card authorization, transfers, bill pay, real-time payments), plus an **offline investigation** function (case management, customer contact, chargebacks and recovery). It is distinct from, but works closely with, **AML transaction monitoring**, which looks for money laundering patterns after the fact and leads to suspicious activity reports. Many banks run both on a shared "financial crime" platform.

## Real-World Example

**Harborview Bank** issues debit cards and runs a mobile banking app. **Asha Verma**, a customer in Ohio, usually spends around 85 USD per card payment from her iPhone.

1. **14:05 UTC.** A card-not-present payment of 1,250.00 USD arrives from *Northwind Electronics*, an online electronics merchant. The card network routes the authorization to Harborview's processor, which calls the fraud service synchronously.
2. **Scoring (about 30 ms).** The fraud service loads Asha's profile and recent history. The model returns a low base score, but rules add points: the amount is more than five times her average, the IP geolocation is Portugal, and the device fingerprint has never been seen. Total score 80 of 100, above the 70 block threshold.
3. **Decision.** The service answers `BLOCK`. The processor declines the authorization with a "suspected fraud" response code. A case (alert) opens in the analyst queue, and the bank's messaging service sends Asha a push notification: "Did you just try to pay 1,250.00 USD at Northwind Electronics?"
4. **Customer response.** Asha taps "No, that wasn't me." The case is confirmed as fraud automatically, the card is blocked at the processor, and a replacement card is ordered. If she had tapped "Yes", the case would close as a false positive and she could retry the purchase.
5. **Follow-up.** Analyst **Rafael Mendes** reviews linked activity: two other customers had the same new device fingerprint this week. He links the cases, and the confirmed labels feed the next model retraining.
6. **Later the same day**, Asha buys groceries for 42.50 USD at home on her usual phone. Score 5, `ALLOW`, no friction.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Customer | Payments that just work, fast help when something is wrong | Losing money, or a declined card at the checkout |
| Fraud analyst | A prioritised queue, all evidence on one screen, quick actions | Alert floods, missing a fraud ring, unclear rules |
| Fraud strategy / risk manager | Tunable rules and thresholds, loss and false-positive metrics | Rising losses or a decline-rate spike after a change |
| Data scientist / model owner | Clean labelled data, feature parity between training and serving | Model drift, label leakage, failing model validation |
| Card / payments operations | A decision within the network's response-time budget | Timeouts that force stand-in processing |
| Compliance and model risk | Documented, explainable, auditable decisions | Regulatory findings, unfair treatment of customers |
| Customer service agent | Clear reason a payment was blocked, a way to unblock | Angry customers and no explanation to give |

## Use Case Diagram

```mermaid
flowchart LR
    customer["👤 Customer"]
    processor["👤 Payment processor"]
    analyst["👤 Fraud analyst"]
    strategy["👤 Fraud strategy manager"]
    agent["👤 Customer service agent"]
    subgraph FraudDetectionSystem["Fraud Detection System"]
        uc1(["Screen transaction"])
        uc2(["Score with model and rules"])
        uc3(["Open fraud alert"])
        uc4(["Confirm activity with customer"])
        uc5(["Investigate and resolve alert"])
        uc6(["Block card"])
        uc7(["Tune rules and thresholds"])
        uc8(["Explain decision"])
    end
    processor --> uc1
    customer --> uc4
    analyst --> uc5
    strategy --> uc7
    agent --> uc8
    uc1 -.->|include| uc2
    uc3 -.->|extend| uc1
    uc4 -.->|extend| uc3
    uc6 -.->|extend| uc5
    uc8 -.->|include| uc2
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Screen transaction | Payment processor | Get an allow/review/block answer in real time | Decision returned within the latency budget and recorded |
| Score with model and rules | (included) | Combine model score with policy rules | Score, decision and reason codes |
| Open fraud alert | (extends screening) | Create a case for risky payments | Alert in the analyst queue, event published |
| Confirm activity with customer | Customer | Say "yes, it was me" or "no, it wasn't" | Alert auto-resolved or escalated |
| Investigate and resolve alert | Fraud analyst | Decide fraud or false positive | Alert closed with a label and note |
| Block card | (extends resolution) | Stop further losses | Card blocked at processor |
| Tune rules and thresholds | Fraud strategy manager | Balance losses against declines | New policy version deployed after review |
| Explain decision | Customer service agent | Tell the customer why a payment was stopped | Reason codes shown in plain language |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Risk score | A number (here 0-100) for how likely a payment is fraudulent |
| Reason code | A short label explaining what pushed the score up, e.g. `AMOUNT_SPIKE` |
| False positive | A genuine payment wrongly flagged or declined |
| Alert / case | A flagged item that a person or automated flow must resolve |
| Velocity | How many payments (or how much money) in a short time window |
| Account takeover (ATO) | A fraudster gains control of a real customer's login or card |
| APP scam | The real customer is tricked into authorising a payment to a fraudster |
| Step-up authentication | Asking for extra proof (one-time passcode, biometric) before allowing a payment |
| Chargeback | A card dispute that pulls money back from the merchant's bank through the card network |
| Card-not-present (CNP) | Online or phone payments where the physical card is not shown |
| Label | The confirmed outcome (fraud or genuine) used to train and measure models |
| Champion / challenger | Running a new model or rule set alongside the current one to compare results |

## Process Flow

A payment reaches the fraud service from the channel or processor. The service enriches it with the customer profile and recent behaviour, gets a model score, applies policy rules and returns a decision. `ALLOW` lets the payment continue. `REVIEW` holds it (or triggers step-up authentication) and opens an alert. `BLOCK` declines it and opens an alert. Alerts are resolved by the customer's response or by an analyst, and confirmed fraud blocks the card and starts recovery. Every outcome becomes a label for the next model.

```mermaid
flowchart TD
    A["Payment request arrives"] --> B{"Already screened? (same transaction id)"}
    B -->|Yes, same details| B1["Return original decision"]
    B -->|Yes, different details| B2["Reject as conflict"]
    B -->|No| C["Load profile and recent history"]
    C --> D{"Model responds in time?"}
    D -->|No| D1["Use rules-only fallback score"]
    D -->|Yes| E["Combine model score and rule points"]
    D1 --> E
    E --> F{"Score band"}
    F -->|Below review threshold| G["ALLOW: payment continues"]
    F -->|Review band| H["REVIEW: hold or step-up"]
    F -->|Block band| I["BLOCK: decline payment"]
    H --> J["Open alert and notify customer"]
    I --> J
    J --> K{"Customer or analyst outcome"}
    K -->|Genuine| L["Close as false positive"]
    K -->|Fraud| M["Confirm fraud and block card"]
    K -->|No response| N["Escalate to analyst queue"]
    N --> K
    M --> O["Dispute or recovery and labels for retraining"]
    L --> O
```

```mermaid
sequenceDiagram
    participant Proc as Payment processor
    participant FS as Fraud service
    participant Feat as Feature store
    participant Model as Risk model
    participant Bus as Kafka
    participant Case as Case management
    participant Msg as Customer messaging
    Proc->>FS: Screen payment
    FS->>Feat: Get profile and velocity
    Feat-->>FS: Features
    FS->>Model: Score
    Model-->>FS: Model score
    FS->>FS: Apply rules and thresholds
    FS-->>Proc: Decision BLOCK with reasons
    FS->>Bus: fraud.transaction.scored
    FS->>Bus: fraud.alert.raised
    Bus->>Case: Create case
    Bus->>Msg: Send was-this-you message
```

## Business Rules and Edge Cases

- **Latency budget beats completeness.** Card networks give issuers a limited time to answer, and if the issuer is too slow the network may apply stand-in processing. A slow model must time out to a rules-only fallback, never to "allow everything" or "block everything" by accident. Decide the fallback with the risk team and document it.
- **Idempotency on the transaction id.** Processors and channels retry. A retry must return the original decision without opening a second alert or publishing a second event. The same id with a different amount or customer is a bug or an attack and must be rejected.
- **A decline is not an error.** `BLOCK` is a normal business answer (HTTP 200). Reserve HTTP errors for invalid requests and rule violations in the workflow.
- **Hard rules override the score.** A card already blocked, a sanctioned counterparty or a customer-set travel lock must win regardless of what the model says.
- **Money and time units.** Compare amounts in a single currency (convert first) and with decimal types, never floating point. Velocity windows use the event time of the payment, not the time the service happened to process it, or late and replayed events skew features.
- **Thresholds are policy, not code constants.** They change often, must be versioned, and each decision should record which policy and model version produced it so it can be explained later.
- **Case workflow integrity.** Only the assigned analyst (or a supervisor) may close a case; closing needs a reason; final outcomes cannot be reopened silently. Two analysts acting at once must not both win (optimistic locking).
- **Confirmed fraud must stop the next payment.** Blocking the card is a side effect that must happen even if a downstream call fails: retry it from an event, not as a best-effort HTTP call.
- **Labels arrive late and are biased.** Chargebacks can arrive weeks after the payment, and blocked payments never get a "true" outcome. Training only on what was allowed teaches the model a skewed picture; keep a small, governed sample for unbiased evaluation where policy allows.
- **APP scams look genuine.** Device, location and authentication all match the real customer. These need payee-risk signals (new payee, payee account age, confirmation-of-payee mismatch) and customer warnings rather than identity checks.
- **Country rules differ.** Liability rules, reimbursement schemes, strong authentication requirements and permitted data sharing vary by country and payment rail. Do not hard-code one jurisdiction's rules as universal.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Customer's normal behaviour | Profile / feature store | `customer_profile` | (updated from payment events) |
| Screen a payment | Fraud decision service | `screening` | `fraud.transaction.scored` |
| Model score | Risk model adapter | (model version on `screening`) | - |
| Rules and thresholds | Risk policy component | Policy version | - |
| Open a case | Fraud decision service | `fraud_alert` | `fraud.alert.raised` |
| Ask "was this you?" | Customer messaging service | `customer_contact` | consumes `fraud.alert.raised` |
| Analyst investigation | Case management API and UI | `fraud_alert`, `alert_note` | - |
| Confirm fraud or false positive | Case management API | `fraud_alert` | `fraud.alert.resolved` |
| Block card | Card control adapter | Card status at processor | consumes `fraud.alert.resolved` |
| Retrain the model | Data platform | Labelled dataset | consumes all fraud topics |

## Architecture

```mermaid
flowchart LR
    proc["Card processor and payment channels"] -->|"REST screen call"| fds["Fraud decision service"]
    fds --> feat[("Feature store (Redis)")]
    fds --> model["Risk model endpoint"]
    fds --> pg[("PostgreSQL: screenings and alerts")]
    fds --> outbox[("Outbox table")]
    outbox --> relay["Outbox relay"]
    relay --> kafka{{"Apache Kafka"}}
    payments{{"Payment events"}} --> stream["Feature streaming job"]
    stream --> feat
    kafka --> cases["Case management service"]
    kafka --> msg["Customer messaging service"]
    kafka --> cardctl["Card control consumer"]
    kafka --> lake[("Data lake for training")]
    cardctl --> procapi["Card processor card-control API"]
    cases --> ui["Analyst UI (React)"]
    msg --> app["Mobile app and SMS"]
```

**Service boundaries.** The **fraud decision service** sits on the hot path, so it does only what must happen synchronously: read features, score, decide, persist and write to the outbox. Everything slow or fallible (customer messaging, card blocks, analytics) is downstream of Kafka, so a messaging outage cannot slow card authorizations. **Feature computation** is a separate streaming job because it scales with total payment volume, not with screening requests, and because the same features must be available for training. **Case management** is separate because it has a different user (analysts), different availability needs and a long-lived workflow. In the runnable example the decision service and case actions live in one Spring Boot app for readability.

## Data Model

```sql
CREATE TABLE customer_profile (
    customer_id      VARCHAR(40) PRIMARY KEY,
    full_name        VARCHAR(200) NOT NULL,
    home_country     CHAR(2)      NOT NULL,
    average_amount   NUMERIC(19,2) NOT NULL,
    known_device_id  VARCHAR(100),
    card_blocked     BOOLEAN      NOT NULL DEFAULT FALSE,
    version          BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE screening (
    id              UUID PRIMARY KEY,
    transaction_id  VARCHAR(64)  NOT NULL UNIQUE,          -- idempotency key
    customer_id     VARCHAR(40)  NOT NULL REFERENCES customer_profile(customer_id),
    amount          NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    currency        CHAR(3)      NOT NULL,
    merchant_name   VARCHAR(200) NOT NULL,
    mcc             CHAR(4)      NOT NULL,
    country         CHAR(2)      NOT NULL,
    device_id       VARCHAR(100),
    occurred_at     TIMESTAMPTZ  NOT NULL,
    risk_score      SMALLINT     NOT NULL CHECK (risk_score BETWEEN 0 AND 100),
    decision        VARCHAR(10)  NOT NULL CHECK (decision IN ('ALLOW','REVIEW','BLOCK')),
    reasons         TEXT         NOT NULL,
    policy_version  VARCHAR(20),
    model_version   VARCHAR(40),
    screened_at     TIMESTAMPTZ  NOT NULL
);
CREATE INDEX ix_screening_velocity ON screening (customer_id, occurred_at);

CREATE TABLE fraud_alert (
    id               UUID PRIMARY KEY,
    screening_id     UUID         NOT NULL UNIQUE REFERENCES screening(id),
    transaction_id   VARCHAR(64)  NOT NULL,
    customer_id      VARCHAR(40)  NOT NULL REFERENCES customer_profile(customer_id),
    risk_score       SMALLINT     NOT NULL,
    status           VARCHAR(20)  NOT NULL
        CHECK (status IN ('OPEN','UNDER_REVIEW','CONFIRMED_FRAUD','FALSE_POSITIVE')),
    assigned_to      VARCHAR(100),
    resolution_note  VARCHAR(500),
    created_at       TIMESTAMPTZ  NOT NULL,
    resolved_at      TIMESTAMPTZ,
    version          BIGINT       NOT NULL DEFAULT 0
);
CREATE INDEX ix_alert_queue ON fraud_alert (status, risk_score DESC);

CREATE TABLE outbox_event (
    id           UUID PRIMARY KEY,
    topic        VARCHAR(100) NOT NULL,
    message_key  VARCHAR(100) NOT NULL,     -- customer_id, keeps per-customer order
    payload      JSONB        NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    published_at TIMESTAMPTZ
);
```

```mermaid
erDiagram
    CUSTOMER_PROFILE ||--o{ SCREENING : "is screened in"
    SCREENING ||--o| FRAUD_ALERT : "may open"
    CUSTOMER_PROFILE ||--o{ FRAUD_ALERT : "has"
    CUSTOMER_PROFILE {
        string customer_id PK
        string home_country
        decimal average_amount
        string known_device_id
        boolean card_blocked
    }
    SCREENING {
        uuid id PK
        string transaction_id UK
        string customer_id FK
        decimal amount
        int risk_score
        string decision
        string reasons
    }
    FRAUD_ALERT {
        uuid id PK
        uuid screening_id FK
        string customer_id FK
        string status
        string assigned_to
        string resolution_note
    }
    OUTBOX_EVENT {
        uuid id PK
        string topic
        string message_key
        string payload
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/screenings` | Screen one payment and return `ALLOW`, `REVIEW` or `BLOCK` (idempotent on `transactionId`) |
| GET | `/api/screenings/{transactionId}` | Look up a past decision (customer service, disputes) |
| GET | `/api/alerts?status=OPEN` | Analyst queue, highest risk first |
| POST | `/api/alerts/{id}/assign` | Analyst takes the case (`OPEN` to `UNDER_REVIEW`) |
| POST | `/api/alerts/{id}/resolve` | Close as `CONFIRMED_FRAUD` or `FALSE_POSITIVE` with a note |
| GET | `/api/customers/{customerId}` | Profile and card-blocked flag |

Example: `POST /api/screenings`

```json
{
  "transactionId": "TXN-20261217-0001",
  "customerId": "C-1001",
  "amount": 1250.00,
  "currency": "USD",
  "merchantName": "Northwind Electronics",
  "mcc": "5732",
  "country": "PT",
  "deviceId": "dev-new-laptop",
  "occurredAt": "2026-12-17T14:05:00Z"
}
```

Response `200 OK`:

```json
{
  "id": "4f710953-c2ba-4f07-b42b-3e7cf1bc8529",
  "transactionId": "TXN-20261217-0001",
  "customerId": "C-1001",
  "amount": 1250.00,
  "currency": "USD",
  "riskScore": 80,
  "decision": "BLOCK",
  "reasons": ["AMOUNT_SPIKE", "FOREIGN_COUNTRY", "NEW_DEVICE"]
}
```

## Events

| Event (topic) | Producer | Consumers | Key fields |
|---|---|---|---|
| `fraud.transaction.scored` | Fraud decision service | Data lake, model monitoring, feature streaming | `transactionId`, `customerId`, `riskScore`, `decision`, `reasons` |
| `fraud.alert.raised` | Fraud decision service | Case management, customer messaging | `alertId`, `transactionId`, `customerId`, `riskScore` |
| `fraud.alert.resolved` | Case management | Card control, data lake (labels), customer messaging | `alertId`, `transactionId`, `customerId`, `outcome`, `analyst` |

**Ordering.** Key every fraud topic by `customerId` so one customer's events stay in order within a partition (a resolution must not be processed before the alert it closes). There is no ordering across customers, and consumers must not assume one.

**Idempotency and delivery.** Publish through a transactional outbox so an event exists if and only if the database change committed. Kafka consumers get at-least-once delivery, so each consumer deduplicates on an event id (or on `alertId` plus outcome) and every side effect, especially "block card", must be safe to repeat. The example publishes inside the transaction with Spring events, which is fine in-process but is exactly what the outbox replaces in production.

**Payload hygiene.** Never put full card numbers (PAN) on the bus; use tokens. Card data in scope for PCI DSS should stay inside the smallest possible set of systems.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3); the Python tab uses FastAPI with SQLAlchemy and the Node.js tab uses NestJS with TypeORM.

The method that enforces the key business rule: idempotent screening, policy decision and alert creation
([`FraudDetectionService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/fraud-detection/src/main/java/com/dke/banking/fraud_detection/service/FraudDetectionService.java)).

=== "Java"

    ```java
    /** Score one payment and decide ALLOW / REVIEW / BLOCK. Safe to retry with the same transactionId. */
    @Transactional
    public Screening screen(TransactionDetails tx) {
        var existing = screenings.findByTransactionId(tx.transactionId());
        if (existing.isPresent()) {
            if (!existing.get().sameRequest(tx)) {
                throw new FraudRuleException(HttpStatus.CONFLICT,
                        "Transaction " + tx.transactionId() + " was already screened with different details");
            }
            return existing.get(); // retry: same answer, no second alert, no second event
        }
        CustomerProfile profile = findProfile(tx.customerId());

        long recent = screenings.countByCustomerIdAndOccurredAtBetween(
                tx.customerId(), tx.occurredAt().minus(VELOCITY_WINDOW), tx.occurredAt());
        var signals = new RiskPolicy.Signals(tx.amount(), profile.getAverageAmount(),
                profile.isForeign(tx.country()), recent, profile.isNewDevice(tx.deviceId()),
                profile.isCardBlocked(), riskModel.score(tx));
        var assessment = policy.assess(signals);

        Screening screening = screenings.save(
                Screening.of(tx, assessment.score(), assessment.decision(), assessment.reasons()));
        events.publishEvent(new FraudEvent.TransactionScored(tx.transactionId(), tx.customerId(),
                assessment.score(), assessment.decision(), assessment.reasons()));

        if (assessment.decision() != Decision.ALLOW) {
            FraudAlert alert = alerts.save(FraudAlert.open(screening));
            events.publishEvent(new FraudEvent.AlertRaised(alert.getId(), tx.transactionId(),
                    tx.customerId(), assessment.score()));
        }
        return screening;
    }
    ```

=== "Python"

    ```python
    VELOCITY_WINDOW = timedelta(minutes=10)

    def screen(db: Session, tx: TransactionDetails, risk_model: RiskModel,
               policy: RiskPolicy, events: EventPublisher) -> Screening:
        """Score one payment and decide ALLOW / REVIEW / BLOCK. Safe to retry with the same transaction_id."""
        existing = db.scalar(select(Screening).where(Screening.transaction_id == tx.transaction_id))
        if existing:
            if not existing.same_request(tx):
                raise FraudRuleError(409, f"Transaction {tx.transaction_id} was already screened with different details")
            return existing  # retry: same answer, no second alert, no second event
        profile = find_profile(db, tx.customer_id)

        recent = db.scalar(select(func.count()).select_from(Screening).where(
            Screening.customer_id == tx.customer_id,
            Screening.occurred_at.between(tx.occurred_at - VELOCITY_WINDOW, tx.occurred_at)))
        signals = Signals(tx.amount, profile.average_amount, profile.is_foreign(tx.country), recent,
                          profile.is_new_device(tx.device_id), profile.card_blocked, risk_model.score(tx))
        assessment = policy.assess(signals)

        screening = Screening.of(tx, assessment.score, assessment.decision, assessment.reasons)
        db.add(screening)
        events.publish(TransactionScored(tx.transaction_id, tx.customer_id,
                                         assessment.score, assessment.decision, assessment.reasons))
        if assessment.decision != Decision.ALLOW:
            alert = FraudAlert.open(screening)
            db.add(alert)
            events.publish(AlertRaised(alert.id, tx.transaction_id, tx.customer_id, assessment.score))
        db.commit()
        return screening
    ```

=== "Node.js"

    ```typescript
    // Score one payment and decide ALLOW / REVIEW / BLOCK. Safe to retry with the same transactionId.
    async screen(tx: TransactionDetails): Promise<Screening> {
      return this.dataSource.transaction(async (em) => {
        const existing = await em.findOneBy(Screening, { transactionId: tx.transactionId });
        if (existing) {
          if (!existing.sameRequest(tx)) {
            throw new ConflictException(`Transaction ${tx.transactionId} was already screened with different details`);
          }
          return existing; // retry: same answer, no second alert, no second event
        }
        const profile = await this.findProfile(em, tx.customerId);

        const from = new Date(tx.occurredAt.getTime() - VELOCITY_WINDOW_MS);
        const recent = await em.countBy(Screening, {
          customerId: tx.customerId, occurredAt: Between(from, tx.occurredAt),
        });
        const assessment = this.policy.assess({
          amount: tx.amount, averageAmount: profile.averageAmount, foreignCountry: profile.isForeign(tx.country),
          recentTransactions: recent, newDevice: profile.isNewDevice(tx.deviceId),
          cardBlocked: profile.cardBlocked, modelScore: await this.riskModel.score(tx),
        });

        const screening = await em.save(Screening.of(tx, assessment.score, assessment.decision, assessment.reasons));
        this.events.emit('fraud.transaction.scored', { transactionId: tx.transactionId, customerId: tx.customerId,
          riskScore: assessment.score, decision: assessment.decision, reasons: assessment.reasons });

        if (assessment.decision !== Decision.ALLOW) {
          const alert = await em.save(FraudAlert.open(screening));
          this.events.emit('fraud.alert.raised', { alertId: alert.id, transactionId: tx.transactionId,
            customerId: tx.customerId, riskScore: assessment.score });
        }
        return screening;
      });
    }
    ```

The controller endpoint that calls it
([`FraudController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/fraud-detection/src/main/java/com/dke/banking/fraud_detection/api/FraudController.java)):

=== "Java"

    ```java
    /** Real-time decision. A BLOCK or REVIEW is a normal answer (HTTP 200), not an error. */
    @PostMapping("/screenings")
    public ScreeningResponse screen(@Valid @RequestBody ScreeningRequest request) {
        return ScreeningResponse.from(service.screen(request.toDetails()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/screenings", response_model=ScreeningResponse)
    def screen_endpoint(request: ScreeningRequest, db: Session = Depends(get_db)) -> ScreeningResponse:
        """Real-time decision. A BLOCK or REVIEW is a normal answer (HTTP 200), not an error."""
        return ScreeningResponse.from_screening(
            screen(db, request.to_details(), risk_model, policy, events))
    ```

=== "Node.js"

    ```typescript
    // Real-time decision. A BLOCK or REVIEW is a normal answer (HTTP 200), not an error.
    @Post('screenings')
    @HttpCode(200)
    async screen(@Body(new ValidationPipe({ transform: true })) request: ScreeningRequest): Promise<ScreeningResponse> {
      return ScreeningResponse.from(await this.service.screen(request.toDetails()));
    }
    ```

## Frontend Screen

The analyst alert queue: open alerts sorted by risk, with assign and resolve actions.

```tsx
import { useEffect, useState } from "react";

type AlertStatus = "OPEN" | "UNDER_REVIEW" | "CONFIRMED_FRAUD" | "FALSE_POSITIVE";
interface FraudAlert {
  id: string;
  transactionId: string;
  customerId: string;
  riskScore: number;
  status: AlertStatus;
  assignedTo: string | null;
}

async function post<T>(url: string, body: unknown): Promise<T> {
  const res = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (!res.ok) throw new Error((await res.json()).detail ?? res.statusText);
  return res.json();
}

export function AlertQueue({ analyst }: { analyst: string }) {
  const [alerts, setAlerts] = useState<FraudAlert[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [notes, setNotes] = useState<Record<string, string>>({});

  const load = async () => {
    const [open, mine] = await Promise.all(
      ["OPEN", "UNDER_REVIEW"].map((s) => fetch(`/api/alerts?status=${s}`).then((r) => r.json()))
    );
    setAlerts([...open, ...mine.filter((a: FraudAlert) => a.assignedTo === analyst)]);
  };
  useEffect(() => { load().catch((e) => setError(String(e))); }, [analyst]);

  const act = async (fn: () => Promise<unknown>) => {
    setError(null);
    try { await fn(); await load(); } catch (e) { setError((e as Error).message); }
  };

  return (
    <section aria-labelledby="queue-title">
      <h2 id="queue-title">Fraud alerts</h2>
      {error && <p role="alert">{error}</p>}
      <table>
        <thead>
          <tr><th>Risk</th><th>Transaction</th><th>Customer</th><th>Status</th><th>Action</th></tr>
        </thead>
        <tbody>
          {alerts.map((a) => (
            <tr key={a.id}>
              <td>{a.riskScore}</td>
              <td>{a.transactionId}</td>
              <td>{a.customerId}</td>
              <td>{a.status}</td>
              <td>
                {a.status === "OPEN" ? (
                  <button onClick={() => act(() => post(`/api/alerts/${a.id}/assign`, { analyst }))}>Take case</button>
                ) : (
                  <>
                    <input
                      aria-label={`Note for ${a.transactionId}`}
                      value={notes[a.id] ?? ""}
                      onChange={(e) => setNotes({ ...notes, [a.id]: e.target.value })}
                    />
                    {(["CONFIRMED_FRAUD", "FALSE_POSITIVE"] as const).map((outcome) => (
                      <button key={outcome} disabled={(notes[a.id] ?? "").length < 10}
                        onClick={() => act(() => post(`/api/alerts/${a.id}/resolve`,
                          { outcome, analyst, note: notes[a.id] }))}>
                        {outcome === "CONFIRMED_FRAUD" ? "Confirm fraud" : "Not fraud"}
                      </button>
                    ))}
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
```

In production the analyst identity comes from the SSO token on the server, not from a prop; the prop here keeps the example small.

## Cloud Deployment

**Main AWS services**

| Concern | Service |
|---|---|
| Compute | Amazon EKS: decision service, case management, consumers, outbox relay as separate Deployments |
| Database | Amazon RDS for PostgreSQL or Aurora PostgreSQL, Multi-AZ |
| Event bus | Amazon MSK (managed Apache Kafka) |
| Feature store | Amazon ElastiCache for Redis (online features) |
| Model serving | Amazon SageMaker endpoint, or the model packaged inside the decision service for the lowest latency |
| Secrets and keys | AWS Secrets Manager, AWS KMS |
| Observability | OpenTelemetry Collector on EKS exporting to Amazon CloudWatch (metrics, logs) and AWS X-Ray (traces) |

The most important resource is the low-latency decision service. A Terraform snippet for its autoscaling and its MSK cluster:

```hcl
resource "aws_msk_cluster" "fraud" {
  cluster_name           = "fraud-events"
  kafka_version          = "3.6.0"
  number_of_broker_nodes = 3

  broker_node_group_info {
    instance_type   = "kafka.m5.large"
    client_subnets  = var.private_subnet_ids
    security_groups = [aws_security_group.msk.id]
    storage_info {
      ebs_storage_info { volume_size = 500 }
    }
  }

  encryption_info {
    encryption_at_rest_kms_key_arn = aws_kms_key.fraud.arn
    encryption_in_transit {
      client_broker = "TLS"
      in_cluster    = true
    }
  }

  client_authentication {
    sasl { iam = true }
  }
}

resource "kubernetes_horizontal_pod_autoscaler_v2" "fraud_decision" {
  metadata {
    name      = "fraud-decision"
    namespace = "fraud"
  }
  spec {
    min_replicas = 6
    max_replicas = 40
    scale_target_ref {
      api_version = "apps/v1"
      kind        = "Deployment"
      name        = "fraud-decision"
    }
    metric {
      type = "Resource"
      resource {
        name = "cpu"
        target {
          type                = "Utilization"
          average_utilization = 50
        }
      }
    }
  }
}
```

**Security.** Private subnets only; the processor reaches the service over mutual TLS or a private link. IAM Roles for Service Accounts (IRSA) give each pod only the MSK topics and secrets it needs. Card numbers are tokenised before they reach this service, keeping it as far out of PCI DSS scope as possible. Analyst access goes through SSO with role-based permissions, and every case action is audited.

**Scaling.** Keep a high minimum replica count and scale early (low CPU target): payment peaks such as holiday sales arrive fast, and cold pods add latency. Spread pods across availability zones with topology spread constraints. Scale Kafka consumers by partition count.

**Observability.** Instrument with the OpenTelemetry Java agent. Key metrics: p99 screening latency, decision mix (allow/review/block rate), model timeout rate, alert queue age, and confirmed-fraud rate per policy version. Alarm in CloudWatch on sudden shifts in block rate, which usually mean a bad rule or model deploy rather than a fraud wave. Never log card numbers or full personal data.

## Non-Functional Requirements

| Requirement | Expectation | How the design meets it |
|---|---|---|
| Availability | The screening path is as critical as authorization itself; aim for multi-AZ, no single point of failure | Stateless pods across AZs, Multi-AZ database, documented fallback when the service is unreachable (processor stand-in rules agreed with the risk team) |
| Latency | Tens of milliseconds at p99 for the decision, well inside the processor's overall response budget | Features pre-computed in Redis, model timeout with rules-only fallback, no synchronous calls to slow downstream systems |
| Consistency | One decision per transaction id; case actions never lost or double-applied | Unique constraint on `transaction_id`, optimistic locking on alerts, transactional outbox |
| Audit | Every decision reproducible: inputs, score, reasons, model and policy version | Immutable `screening` rows with versions recorded; append-only case notes; retention per local record-keeping rules |
| Explainability | Analysts and customer service can say why a payment was stopped | Reason codes on every decision; model explanations (for example feature attributions) stored with high-risk decisions |
| Compliance | Data protection, card data security, model risk governance | Tokenised card data (PCI DSS), minimised personal data (GDPR or local equivalent), independent model validation before release |

## Runnable Example

The example implements the decision service and the analyst workflow in one Spring Boot 3 application. `POST /api/screenings` scores a payment with a stubbed model plus four rules (amount spike, foreign country, velocity, new device), answers `ALLOW`, `REVIEW` or `BLOCK`, and opens a `FraudAlert` for anything not allowed. It enforces idempotency on `transactionId` (HTTP 409 on reuse with different details), the alert lifecycle in the entity (HTTP 409 on illegal transitions), and that only the assigned analyst may resolve (HTTP 403). Confirmed fraud blocks the card through an event listener. Kafka, the model and the card processor are replaced by in-process stand-ins, so it runs with no external services.

Source: [`examples/banking/fraud-detection`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/fraud-detection)

```bash
cd examples/banking/fraud-detection
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the unit and API tests
```

Screen an everyday payment:

```bash
curl -s -X POST localhost:8080/api/screenings -H 'Content-Type: application/json' \
  -d '{"transactionId":"TXN-20261217-0002","customerId":"C-1001","amount":42.50,"currency":"USD","merchantName":"Greenleaf Market","mcc":"5411","country":"US","deviceId":"dev-asha-iphone","occurredAt":"2026-12-17T14:20:00Z"}'
```

```json
{"id":"b4a3cc0e-22e9-434f-be80-e650919ee2cc","transactionId":"TXN-20261217-0002","customerId":"C-1001","amount":42.50,"currency":"USD","riskScore":5,"decision":"ALLOW","reasons":[]}
```

Resolve the seeded alert before anyone has taken it (rule violation):

```bash
curl -s -X POST localhost:8080/api/alerts/b3e9d4a1-0000-4000-8000-000000000001/resolve \
  -H 'Content-Type: application/json' \
  -d '{"outcome":"FALSE_POSITIVE","analyst":"r.mendes","note":"Customer confirmed the purchase"}'
```

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Alert b3e9d4a1-0000-4000-8000-000000000001 cannot move from OPEN to FALSE_POSITIVE","instance":"/api/alerts/b3e9d4a1-0000-4000-8000-000000000001/resolve"}
```

| Class | Package | Responsibility |
|---|---|---|
| `FraudDetectionApplication` | root | Spring Boot entry point |
| `CustomerProfile` | domain | Behavioural baseline and card-blocked flag |
| `TransactionDetails` | domain | The payment being screened (value record) |
| `Screening` | domain | Stored decision with score and reasons; idempotency check |
| `Decision` | domain | `ALLOW` / `REVIEW` / `BLOCK` |
| `FraudAlert` | domain | Analyst case; enforces lifecycle transitions |
| `AlertStatus` | domain | Lifecycle enum and allowed next states |
| `FraudEvent` | domain | Sealed event records named after Kafka topics |
| `CustomerProfileRepository`, `ScreeningRepository`, `FraudAlertRepository` | repository | Spring Data JPA access and velocity count |
| `RiskPolicy` | service | Rule points, thresholds and final decision |
| `FraudDetectionService` | service | Screen, assign, resolve; idempotency and analyst rules |
| `FraudRuleException` | service | Rule violation carrying an HTTP status |
| `FraudController` and request/response records | api | REST endpoints and DTOs |
| `ApiExceptionHandler` | api | Maps errors to `ProblemDetail` |
| `RiskModel`, `StubRiskModel` | integration | Model scoring port and deterministic stub |
| `CardControlGateway`, `InMemoryCardControlGateway` | integration | Card-block port and in-memory stub |
| `FraudEventListeners` | integration | `@EventListener` stand-ins for Kafka consumers |

## UML Diagrams

### Class Diagram

The controller delegates to `FraudDetectionService`, which combines repositories, the `RiskModel` port and the pure `RiskPolicy`, and publishes `FraudEvent` records that `FraudEventListeners` consume.

```mermaid
classDiagram
    class FraudController {
        +screen(ScreeningRequest) ScreeningResponse
        +alerts(AlertStatus) List~AlertResponse~
        +assign(UUID, Assign) AlertResponse
        +resolve(UUID, Resolve) AlertResponse
    }
    class FraudDetectionService {
        +screen(TransactionDetails) Screening
        +assign(UUID, String) FraudAlert
        +resolve(UUID, AlertStatus, String, String) FraudAlert
    }
    class RiskPolicy {
        +REVIEW_THRESHOLD int
        +BLOCK_THRESHOLD int
        +assess(Signals) Assessment
    }
    class RiskModel {
        <<interface>>
        +score(TransactionDetails) int
    }
    class StubRiskModel
    class CardControlGateway {
        <<interface>>
        +blockCard(String, String)
    }
    class InMemoryCardControlGateway
    class CustomerProfile {
        -customerId String
        -averageAmount BigDecimal
        -cardBlocked boolean
        +isForeign(String) boolean
        +isNewDevice(String) boolean
        +blockCard()
    }
    class Screening {
        -transactionId String
        -riskScore int
        -decision Decision
        +sameRequest(TransactionDetails) boolean
    }
    class FraudAlert {
        -status AlertStatus
        -assignedTo String
        +open(Screening) FraudAlert
        +assign(String)
        +resolve(AlertStatus, String)
    }
    class Decision {
        <<enumeration>>
        ALLOW
        REVIEW
        BLOCK
    }
    class AlertStatus {
        <<enumeration>>
        OPEN
        UNDER_REVIEW
        CONFIRMED_FRAUD
        FALSE_POSITIVE
    }
    class FraudEvent {
        <<interface>>
    }
    class FraudEventListeners {
        +onScored(TransactionScored)
        +onAlertRaised(AlertRaised)
        +onAlertResolved(AlertResolved)
    }
    class ScreeningRepository
    class FraudAlertRepository
    class CustomerProfileRepository
    FraudController --> FraudDetectionService
    FraudDetectionService --> RiskPolicy
    FraudDetectionService --> RiskModel
    FraudDetectionService --> ScreeningRepository
    FraudDetectionService --> FraudAlertRepository
    FraudDetectionService --> CustomerProfileRepository
    FraudDetectionService ..> FraudEvent : publishes
    StubRiskModel ..|> RiskModel
    InMemoryCardControlGateway ..|> CardControlGateway
    FraudEventListeners ..> FraudEvent : consumes
    FraudEventListeners --> CardControlGateway
    Screening --> Decision
    FraudAlert --> AlertStatus
    FraudAlert ..> Screening : opened from
```

### Sequence Diagram (control flow)

One `POST /api/screenings` request through the code, including the idempotency conflict branch.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as FraudController
    participant Service as FraudDetectionService
    participant Repo as ScreeningRepository
    participant Model as StubRiskModel
    participant Policy as RiskPolicy
    participant Publisher as ApplicationEventPublisher
    participant Listener as FraudEventListeners
    Client->>Controller: POST /api/screenings
    Controller->>Service: screen(details)
    Service->>Repo: findByTransactionId(id)
    alt id exists with different details
        Repo-->>Service: existing Screening
        Service-->>Controller: throw FraudRuleException 409
        Controller-->>Client: 409 ProblemDetail
    else new transaction
        Repo-->>Service: empty
        Service->>Repo: countByCustomerIdAndOccurredAtBetween
        Service->>Model: score(tx)
        Model-->>Service: modelScore
        Service->>Policy: assess(signals)
        Policy-->>Service: Assessment
        Service->>Repo: save(Screening)
        Service->>Publisher: TransactionScored
        Publisher->>Listener: onScored
        opt decision is REVIEW or BLOCK
            Service->>Publisher: AlertRaised
            Publisher->>Listener: onAlertRaised
        end
        Service-->>Controller: Screening
        Controller-->>Client: 200 ScreeningResponse
    end
```

### State Diagram

The `AlertStatus` lifecycle exactly as `allowedNext()` defines it; any other move throws and becomes HTTP 409.

```mermaid
stateDiagram-v2
    [*] --> OPEN : FraudAlert.open
    OPEN --> UNDER_REVIEW : assign
    UNDER_REVIEW --> CONFIRMED_FRAUD : resolve
    UNDER_REVIEW --> FALSE_POSITIVE : resolve
    CONFIRMED_FRAUD --> [*]
    FALSE_POSITIVE --> [*]
```

### Activity Diagram

The decision logic inside `RiskPolicy.assess`.

```mermaid
flowchart TD
    S["assess(signals)"] --> B{"cardBlocked?"}
    B -->|Yes| BX["Return 100, BLOCK, CARD_BLOCKED"]
    B -->|No| M["score = modelScore"]
    M --> M2{"modelScore at least 20?"}
    M2 -->|Yes| M3["add reason MODEL_HIGH_RISK"]
    M2 -->|No| A
    M3 --> A{"amount above 5x average?"}
    A -->|Yes| A1["+35 AMOUNT_SPIKE"]
    A -->|No| F
    A1 --> F{"foreign country?"}
    F -->|Yes| F1["+25 FOREIGN_COUNTRY"]
    F -->|No| V
    F1 --> V{"3 or more in last 10 minutes?"}
    V -->|Yes| V1["+30 HIGH_VELOCITY"]
    V -->|No| D
    V1 --> D{"new device?"}
    D -->|Yes| D1["+15 NEW_DEVICE"]
    D -->|No| C
    D1 --> C["cap score at 100"]
    C --> T{"score band"}
    T -->|"70 or more"| TB["BLOCK"]
    T -->|"40 to 69"| TR["REVIEW"]
    T -->|"below 40"| TA["ALLOW"]
```

## AI Opportunities

1. **Supervised transaction scoring.** Gradient-boosted trees or neural networks on transaction, device and behavioural features. *Data:* historical payments with confirmed fraud labels and chargebacks. *Risk/control:* label delay and selection bias; drift as fraudsters adapt. Monitor score distributions, validate independently before release (for example under a model risk framework such as the US SR 11-7 guidance), and run challengers in shadow mode.
2. **Graph analytics for fraud rings and mule accounts.** Link customers, devices, payees and IP addresses to spot clusters that individual scores miss. *Data:* device fingerprints, payee accounts, login events. *Risk/control:* false associations (shared family devices, public Wi-Fi); keep humans in the loop for actions on linked accounts.
3. **Analyst copilot.** An LLM agent summarises the case, gathers related transactions and drafts the resolution note. *Data:* case history, screening reasons, customer contact logs (read-only tools). *Risk/control:* hallucinated facts and data leakage. Ground every statement in retrieved records, never let the agent close cases or block cards on its own, and keep prompts and outputs in the audit trail.
4. **Scam conversation detection.** NLP on in-app chat or payment references to spot APP scam patterns (impersonation, investment or romance scams) and show a targeted warning. *Data:* message text, payee history. *Risk/control:* privacy and consent rules for using message content differ by country; explain warnings without accusing the customer.
5. **Explainable reasons for customers and agents.** Turn feature attributions into plain-language reasons for customer service. *Data:* model explanations per decision. *Risk/control:* explanations must be faithful to the model and must not reveal enough detail to help fraudsters game it; automated-decision rules (for example GDPR Article 22 in the EU) may require meaningful information and a way to contest.

## Common Pitfalls

- **Treating a decline as an exception.** Returning HTTP 4xx or 5xx for `BLOCK` makes processors retry or fail open. A decision is a successful response.
- **No timeout on the model call.** One slow dependency turns into authorization timeouts across the bank. Set strict timeouts and a tested fallback.
- **Training-serving skew.** Features computed one way in batch for training and another way in real time for serving. Use one feature definition for both.
- **Using processing time for velocity.** Replays and late events inflate or deflate counts. Use the payment's own timestamp.
- **Fire-and-forget side effects.** Blocking a card through a best-effort HTTP call that can fail silently. Drive it from a durable event with retries and idempotency.
- **Hard-coded thresholds.** Every tuning change needs a deploy and loses history. Version policy and record the version with each decision.
- **Measuring only fraud caught.** Ignoring false-positive rate and customer friction leads to "safe" settings that drive customers away. Track both, per segment.
- **Logging sensitive data.** Card numbers, full names and device data in logs widen PCI DSS and privacy scope. Tokenise and mask.
- **Assuming one country's rules.** Liability, reimbursement and authentication rules differ by jurisdiction and rail; keep them configurable.

## Interview Questions

### Junior

1. **Why should a blocked payment return HTTP 200 rather than an error?**
   Because blocking is a valid business outcome of a successful request. Errors signal that the request could not be processed, which can make callers retry or apply fallback behaviour such as approving by default.
2. **What is a false positive, and why does it matter?**
   A genuine payment flagged as fraud. It annoys customers, costs analyst time and lost revenue, and false positives usually far outnumber real fraud, so a small rate change has a large effect.
3. **What does idempotency mean for the screening endpoint?**
   Calling it again with the same transaction id returns the same decision without creating a second alert or event. A different payload under the same id is rejected.

### Mid-Level

1. **How would you compute "number of payments in the last 10 minutes" at scale?**
   Not with a database count per request. Use a streaming job (Kafka Streams or Flink) keyed by customer that maintains windowed counts in a low-latency store like Redis, using event time with a defined lateness allowance. Use the same definition offline for training.
2. **How do you ensure the "block card" action happens after a confirmed fraud, even if the card processor is down?**
   Write the resolution and an outbox event in one transaction; a relay publishes it to Kafka; an idempotent consumer calls the card-control API with retries and backoff, sending failures to a dead-letter topic with alerting. The block call itself is safe to repeat.
3. **Two analysts click "resolve" on the same alert at once. What happens?**
   With optimistic locking (a version column) the second update fails and gets HTTP 409. Combined with assignment rules (only the assigned analyst may resolve), the case ends with exactly one outcome and a clear audit trail.

### Senior / Architect

1. **Design a fraud decision service for card authorizations with a tight latency budget.**
   Key points: synchronous path limited to feature lookup, scoring and policy; pre-computed features; in-process or co-located model; strict timeouts and a defined fallback; multi-AZ stateless deployment; outbox for events; decision record with model and policy versions; capacity for peak; agreement with the processor on stand-in behaviour.
2. **How would you safely roll out a new model?**
   Key points: offline evaluation on a time-based holdout; shadow mode scoring live traffic without acting; champion/challenger on a small traffic share; compare fraud caught, false positives and customer impact per segment; independent validation and sign-off; quick rollback by switching model version; monitoring for drift after launch.
3. **How does your design change for APP scams on instant payments compared with card fraud?**
   Key points: the customer authenticates genuinely, so identity signals are weak; focus on payee risk (new payee, account age, confirmation-of-payee results, mule signals), behaviour during the session and scam-specific warnings; payments are irrevocable, so decisions must happen before submission; reimbursement rules differ by country (for example the UK scheme for Faster Payments); data sharing with receiving banks where allowed.

## Further Learning

- PCI DSS (Payment Card Industry Data Security Standard)
- EU PSD2 and its Regulatory Technical Standards on strong customer authentication
- US Regulation E (Electronic Fund Transfer Act) and card-network chargeback rules
- Model risk management guidance (for example the US Federal Reserve SR 11-7)
- EMV 3-D Secure for card-not-present authentication
- Streaming feature engineering with Apache Kafka Streams or Apache Flink
- Imbalanced classification and cost-sensitive evaluation (precision-recall, cost curves)
- Graph analytics for fraud rings and money mule detection

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
