---
title: "Anti-Money Laundering (AML) Monitoring"
domain: "Banking"
generated: '2026-12-30'
author: dhulipalla599
reviewer: naveenks720
example: examples/banking/anti-money-laundering-aml-monitoring
---

# Anti-Money Laundering (AML) Monitoring

> **Domain:** Banking · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 30, 2026

> **Runnable code:** [`examples/banking/anti-money-laundering-aml-monitoring`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/anti-money-laundering-aml-monitoring)

## Explain It Like I'm Five

Imagine a school where any child who brings more than ten sweets must tell the teacher where they came from. One child brings nine sweets on Monday, nine on Wednesday and nine on Friday. Each day looks fine, but together it is a lot of sweets, and it looks as if the child is trying not to be asked. A helper who writes everything down notices the pattern and quietly tells the teacher. The helper does not shout "you stole them!", because there may be a good reason, like a birthday. The teacher looks into it and decides whether to call the head.

A bank does the same with money: software spots unusual patterns, people investigate them, and real suspicions are reported to the authorities without telling the customer.

## Business Overview

**Money laundering** means making the proceeds of crime look legitimate. It is often described in three stages: *placement* (getting the money into the financial system), *layering* (moving it around to hide its origin) and *integration* (using it as if it were clean). **AML monitoring** is the bank's ongoing check of customer transactions for signs of this, and of related crimes such as terrorist financing.

**Why the business cares**

- **Regulation.** Banks in most countries must monitor customers, keep records and report suspicion to a national financial intelligence unit (FIU). In the US this falls under the Bank Secrecy Act and reports go to FinCEN. In the UK they go to the National Crime Agency. Many countries base their laws on the recommendations of the Financial Action Task Force (FATF).
- **Risk.** Failures can lead to fines, limits on growth, personal liability for managers and loss of correspondent banks.
- **Cost.** Most alerts turn out to be harmless, and each one takes an analyst's time. Better detection saves money directly.
- **Customer experience.** Poor rules lead to needless questions and closed accounts for honest customers.

**Where it sits.** Customer onboarding (KYC) decides who the customer is and how risky they are. Payments and the core ledger produce transactions. AML monitoring reads both. It differs from its neighbours:

| Capability | Question it answers | Typical timing |
|---|---|---|
| Sanctions screening | Is this party on a prohibited list? | Before the payment leaves |
| Fraud detection | Is someone stealing from our customer? | In milliseconds, before approval |
| AML monitoring | Is our customer's behaviour suspicious over time? | Usually after booking, over days or months |

## Real-World Example

*Harborlight Bank*, a fictional US bank, has a business customer called Lantern Street Flowers LLC. Its KYC file describes a small florist with modest takings.

1. On Monday 7 December the florist deposits 9,400 USD in cash. On Wednesday it deposits 9,200 USD at another branch.
2. On Friday 11 December it deposits 9,600 USD at a third branch. No single deposit is above 10,000 USD, the level at which a US bank must file a currency transaction report. Together they come to 28,200 USD.
3. The monitoring engine matches the `STRUCTURING` scenario and raises an alert with the three transaction IDs.
4. Analyst Ana Novak takes the alert. The deposits do not fit the KYC profile, and the season does not explain them. A search of earlier alerts finds nothing.
5. Ana escalates the alert with a written narrative: who, what, when, where, and why it is suspicious. The filing clock starts, and the system sets a due date 30 days away.
6. Compliance officer Rui Castellan, who did not work on the alert, reviews the evidence and files a suspicious activity report (SAR).
7. Branch staff are not told, and the florist is not told. Harborlight keeps the account open while a separate committee decides on the relationship.

Had Ana found a signed contract for a series of large weddings paid in cash, she could have closed the alert with that reason.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Customer | Payments that work, fair treatment | Being questioned or closed down without cause |
| AML analyst | Clear evidence in one place, few false alarms | Missing a real case in a long queue |
| Compliance officer (BSA officer or MLRO) | Sound decisions, reports filed on time | Personal liability, late or poor reports |
| Scenario tuning team | Data on which rules find real cases | Changing a threshold without being able to defend it |
| Internal auditor and regulator | Proof of what was decided, by whom and why | Gaps in coverage or missing records |
| Financial intelligence unit | Timely, complete and useful reports | Defensive filing that hides the real cases |
| Core banking team | A feed that never slows down payments | Monitoring that blocks the ledger |

## Use Case Diagram

```mermaid
flowchart LR
    ledger["👤 Core banking system"]
    analyst["👤 AML analyst"]
    officer["👤 Compliance officer"]
    tuner["👤 Scenario tuning team"]
    auditor["👤 Internal auditor"]
    fiu["👤 Financial intelligence unit"]

    subgraph AML["AML Monitoring System"]
        uc1(["Monitor transaction"])
        uc2(["Raise alert"])
        uc3(["Investigate alert"])
        uc4(["Escalate alert"])
        uc5(["Close alert"])
        uc6(["File SAR"])
        uc7(["Check four eyes"])
        uc8(["Tune scenarios"])
        uc9(["Review audit trail"])
    end

    ledger --> uc1
    analyst --> uc3
    analyst --> uc5
    officer --> uc5
    officer --> uc6
    tuner --> uc8
    auditor --> uc9
    uc6 --> fiu
    uc2 -.->|extend| uc1
    uc4 -.->|extend| uc3
    uc6 -.->|include| uc7
```

The customer is missing on purpose: they must not interact with this system or learn of an alert.

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Monitor transaction | Core banking system | Check every booked transaction once | Transaction stored and scenarios run |
| Raise alert | Core banking system (indirectly) | Turn a pattern into work for a person | One active alert per customer and scenario |
| Investigate alert | AML analyst | Understand the activity | Evidence compared with the KYC profile |
| Escalate alert | AML analyst | Pass on a real suspicion | Narrative saved and due date set |
| Close alert | AML analyst or compliance officer | Finish a harmless alert | Reason recorded |
| File SAR | Compliance officer | Report the suspicion | Filing reference stored |
| Check four eyes | Compliance officer | Prevent one person deciding alone | Officer differs from the escalator |
| Tune scenarios | Scenario tuning team | Find more real cases with less noise | Approved, versioned settings |
| Review audit trail | Internal auditor | Reconstruct a decision | Full history of the alert |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| KYC / CDD | Know Your Customer and customer due diligence: checking who the customer is and what activity to expect |
| EDD | Enhanced due diligence: deeper checks for higher-risk customers |
| Scenario | A detection rule for one suspicious pattern, with thresholds and a time window |
| Structuring | Splitting cash into smaller amounts to avoid a report; "smurfing" when several people do it |
| Alert | A machine's hint that a person should look. It is not an accusation |
| Case | An investigation, which may group several alerts and customers |
| SAR / STR | Suspicious activity (or transaction) report sent to the FIU; the name depends on the country |
| CTR | US currency transaction report for cash above 10,000 USD in a business day. It is routine, and needs no suspicion |
| FIU | Financial intelligence unit: the national body that receives reports |
| MLRO / BSA officer | The named person responsible for reporting (UK and US terms) |
| Tipping off | Telling the customer or others about a report or investigation; often a criminal offence |
| False positive | An alert that turns out to be harmless |

## Process Flow

The ledger publishes each booked transaction. Monitoring stores it once and evaluates it with the customer's recent history. A match opens an alert, or adds evidence to one that is already open. An analyst investigates and either closes the alert with a reason or escalates it. A second person, the compliance officer, then files the report or closes the alert. Every step is recorded.

```mermaid
flowchart TD
    A["Transaction booked in ledger"] --> B{"Already received?"}
    B -- "Yes, same facts" --> C["Ignore replay"]
    B -- "Yes, different facts" --> D["Reject and investigate feed"]
    B -- "No" --> E["Store and run scenarios"]
    E --> F{"Scenario matched?"}
    F -- "No" --> G["No further action"]
    F -- "Yes" --> H{"Active alert for customer and scenario?"}
    H -- "Yes" --> I["Add evidence to alert"]
    H -- "No" --> J["Raise new alert"]
    I --> K["Analyst investigates"]
    J --> K
    K --> L{"Suspicious?"}
    L -- "No" --> M["Close with reason"]
    L -- "Yes" --> N["Escalate with narrative, set due date"]
    N --> O{"Independent officer agrees?"}
    O -- "No" --> M
    O -- "Yes" --> P["Submit SAR to FIU"]
    P --> Q{"FIU service accepts?"}
    Q -- "No" --> R["Stay escalated and retry"]
    R --> P
    Q -- "Yes" --> T["Store filing reference"]
```

```mermaid
sequenceDiagram
    actor Customer
    participant Ledger as Core banking ledger
    participant AML as AML monitoring
    actor Analyst as AML analyst
    actor Officer as Compliance officer
    participant FIU as Financial intelligence unit
    Customer->>Ledger: Deposit cash (third time this week)
    Ledger-->>Customer: Deposit receipt
    Ledger->>AML: Transaction booked
    AML->>AML: Run scenarios and raise alert
    Analyst->>AML: Take alert and review evidence
    Analyst->>AML: Escalate with narrative
    AML-->>Officer: Alert waiting, due date set
    Officer->>AML: Approve filing
    AML->>FIU: Submit SAR
    FIU-->>AML: Filing reference
    Note over Customer,FIU: The customer is never told
```

## Business Rules and Edge Cases

The figures below are illustrative settings for Harborlight. Real thresholds come from each bank's own risk assessment, and deadlines from local law.

- **Never tip off.** No customer-facing system may reveal an alert, a review or a report. This covers error messages, API responses, support screens and general logs. In the example, the transaction receipt says only `ACCEPTED`.
- **Four eyes.** The person who escalates cannot also file or close the escalated alert. Many banks require this as a control, although the exact split of duties varies.
- **The filing clock starts at suspicion.** In the US a SAR is generally due within 30 calendar days of first detecting facts that may be a basis for filing, or 60 days if no suspect is identified. An unreviewed alert does not usually start the clock, but alerts must be reviewed promptly. Other countries say "as soon as practicable" or set much shorter limits. The example sets the due date on escalation.
- **Late is still filed.** Rejecting a filing because the date has passed would make a bad situation worse. File it, flag it as late and explain why.
- **Use booking time, not arrival time.** A delayed branch file can bring Monday's deposit on Saturday. The engine must check every window that contains the late transaction, including those that end later.
- **Rolling windows, not calendar weeks.** Deposits on Saturday, Sunday and Monday are one pattern, even though they fall in two calendar weeks.
- **One transaction, once.** Kafka and batch feeds repeat messages. A replay with the same facts is ignored. The same ID with different facts is an upstream error and must be rejected loudly.
- **One active alert per pattern.** A fourth deposit adds evidence to the open alert. A new alert for each deposit would bury the analysts.
- **Closed means closed.** Closed and filed alerts are evidence. New activity opens a new alert, which can refer to the old one.
- **Cash reports are separate.** A single 12,000 USD cash deposit triggers a US CTR even when nothing is suspicious. A CTR does not replace a SAR, and one amount near the threshold is not proof of structuring.
- **An outage must not lose a report.** If the FIU channel is down, the alert stays escalated and the submission is retried with the same key, so it is never filed twice.

## From Business to System

| Business concept | Component | Data entity | Event |
|---|---|---|---|
| Transaction booked | `TransactionMonitoringService` | `account_transaction` | `payments.transaction-booked` (consumed) |
| Customer risk from KYC | `CustomerProfileRepository` | `customer_profile` | None; copied from the KYC system |
| Detection scenario | `ScenarioEngine`, `AmlPolicy` | Settings owned by compliance | None |
| Alert | `TransactionMonitoringService` | `aml_alert`, `aml_alert_transaction` | `aml.alert-raised` |
| Escalation | `AlertService.escalate` | `aml_alert.narrative`, `sar_due_by` | `aml.alert-escalated` |
| Closed as harmless | `AlertService.close` | `aml_alert.close_reason` | `aml.alert-closed` |
| SAR filed | `AlertService.fileSar`, `FiuGateway` | `aml_alert.filing_reference` | `aml.sar-filed` |
| Audit trail | `AuditTrailListener` | `audit_entry` | Consumes all `aml.*` events |

## Architecture

```mermaid
flowchart LR
    ledger["Core banking ledger"]
    kyc["KYC system"]
    ui["Analyst workbench (React)"]
    idp["Identity provider (OIDC)"]
    fiu["FIU filing channel"]

    subgraph eks["Amazon EKS"]
        mon["Monitoring service"]
        alertsvc["Alert service"]
        filing["Filing adapter"]
    end

    kafka[["Apache Kafka"]]
    db[("PostgreSQL")]
    archive[("S3 archive")]

    ledger -->|"payments.transaction-booked"| kafka
    kyc -->|"Customer profile changes"| kafka
    kafka --> mon
    mon --> db
    mon -->|"aml.alert-raised"| kafka
    ui --> alertsvc
    idp --> ui
    alertsvc --> db
    alertsvc -->|"aml.* events"| kafka
    alertsvc --> filing
    filing --> fiu
    kafka --> archive
```

- **Monitoring is separate from the ledger.** It consumes events, so a slow scenario never delays a payment. The cost is that detection happens shortly after booking, which suits AML.
- **Detection and alert handling are different jobs.** Detection is high volume and automatic. Alert handling is low volume, done by people and highly restricted. They scale and are secured differently.
- **Filing sits behind an adapter.** Each country has its own channel, format and acknowledgement. Only the adapter knows them.
- **Profiles are copied, not fetched.** A local copy keeps detection running when the KYC system is down, and records what the engine knew at the time.

The runnable example puts detection, alerts and filing in one Spring Boot service with the same internal boundaries. Splitting them is worthwhile only when volume or access rules demand it.

## Data Model

```sql
CREATE TABLE customer_profile (
    customer_id  varchar(40)  PRIMARY KEY,
    legal_name   varchar(255) NOT NULL,
    risk_rating  varchar(20)  NOT NULL CHECK (risk_rating IN ('STANDARD', 'HIGH'))
);

CREATE TABLE account_transaction (
    transaction_id        varchar(64)   PRIMARY KEY,   -- from the ledger, makes replays detectable
    customer_id           varchar(40)   NOT NULL REFERENCES customer_profile,
    type                  varchar(20)   NOT NULL,
    amount_usd            numeric(19,2) NOT NULL CHECK (amount_usd > 0),
    counterparty_country  char(2),
    booked_at             timestamptz   NOT NULL
);
CREATE INDEX ix_tx_customer_time ON account_transaction (customer_id, booked_at);

CREATE TABLE aml_alert (
    alert_id          varchar(36)  PRIMARY KEY,
    customer_id       varchar(40)  NOT NULL REFERENCES customer_profile,
    scenario          varchar(40)  NOT NULL,
    status            varchar(20)  NOT NULL,
    detected_at       timestamptz  NOT NULL,
    assignee          varchar(80),
    escalated_by      varchar(80),
    narrative         varchar(4000),
    sar_due_by        date,
    close_reason      varchar(255),
    filing_reference  varchar(80),
    version           integer      NOT NULL DEFAULT 0
);
-- One active alert per customer and scenario, guaranteed by the database.
CREATE UNIQUE INDEX ux_alert_active ON aml_alert (customer_id, scenario)
    WHERE status IN ('OPEN', 'IN_REVIEW', 'ESCALATED');

CREATE TABLE aml_alert_transaction (
    alert_id        varchar(36) NOT NULL REFERENCES aml_alert,
    transaction_id  varchar(64) NOT NULL REFERENCES account_transaction,
    PRIMARY KEY (alert_id, transaction_id)
);

CREATE TABLE audit_entry (
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    alert_id     varchar(36) NOT NULL REFERENCES aml_alert,
    topic        varchar(80) NOT NULL,
    actor        varchar(80) NOT NULL,
    occurred_at  timestamptz NOT NULL
);
```

This is the production schema. The example lets Hibernate create simpler tables with the same names, without the partial index and foreign keys. `amount_usd` holds the value converted at the booking-date rate, so thresholds compare like with like; a real table would also keep the original amount and currency.

```mermaid
erDiagram
    CUSTOMER_PROFILE ||--o{ ACCOUNT_TRANSACTION : makes
    CUSTOMER_PROFILE ||--o{ AML_ALERT : "is subject of"
    AML_ALERT ||--|{ AML_ALERT_TRANSACTION : "is supported by"
    ACCOUNT_TRANSACTION ||--o{ AML_ALERT_TRANSACTION : "is evidence in"
    AML_ALERT ||--o{ AUDIT_ENTRY : "is recorded in"
    CUSTOMER_PROFILE {
        varchar customer_id PK
        varchar legal_name
        varchar risk_rating
    }
    ACCOUNT_TRANSACTION {
        varchar transaction_id PK
        varchar customer_id FK
        varchar type
        numeric amount_usd
        char counterparty_country
        timestamptz booked_at
    }
    AML_ALERT {
        varchar alert_id PK
        varchar customer_id FK
        varchar scenario
        varchar status
        varchar escalated_by
        date sar_due_by
        varchar filing_reference
        integer version
    }
    AML_ALERT_TRANSACTION {
        varchar alert_id FK
        varchar transaction_id FK
    }
    AUDIT_ENTRY {
        bigint id PK
        varchar alert_id FK
        varchar topic
        varchar actor
        timestamptz occurred_at
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/transactions` | Receive a booked transaction (stands in for the Kafka consumer) |
| GET | `/api/alerts?status=OPEN` | List the work queue, oldest first |
| GET | `/api/alerts/{alertId}` | Read one alert |
| GET | `/api/alerts/{alertId}/audit` | Read the audit trail of an alert |
| POST | `/api/alerts/{alertId}/assign` | Take an alert |
| POST | `/api/alerts/{alertId}/escalate` | Record a suspicion with a narrative |
| POST | `/api/alerts/{alertId}/close` | Close with a reason |
| POST | `/api/alerts/{alertId}/sar` | File the report |

The `X-User` header stands in for the identity that production takes from a verified token. Filing a report:

```http
POST /api/alerts/7b0cf03e-f12b-4429-8200-038eef967163/sar
X-User: m.oduya
```

The request has no body, because the narrative and evidence are already on the alert. The response is `200 OK`:

```json
{
  "alertId": "7b0cf03e-f12b-4429-8200-038eef967163",
  "customerId": "C-1001",
  "scenario": "STRUCTURING",
  "status": "SAR_FILED",
  "transactionIds": ["TX-9001", "TX-9002", "TX-9003"],
  "assignee": "r.castellan",
  "sarDueBy": "2027-01-29",
  "filingReference": "SAR-967B8003"
}
```

| Refusal | Status | `code` |
|---|---|---|
| Caller is not a compliance officer | 403 | `NOT_COMPLIANCE_OFFICER` |
| Caller escalated the alert | 403 | `FOUR_EYES_REQUIRED` |
| Alert is not escalated yet | 409 | `NOT_ESCALATED` |
| Filing service is down | 502 | `FIU_UNAVAILABLE` |

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `payments.transaction-booked` | Core banking ledger | Monitoring | `transactionId`, `customerId`, `type`, `amountUsd`, `bookedAt` |
| `aml.alert-raised` | Monitoring | Audit trail, workbench queue | `alertId`, `customerId`, `scenario` |
| `aml.alert-escalated` | Alert service | Audit trail, officer notifications | `alertId`, `sarDueBy`, `actor` |
| `aml.alert-closed` | Alert service | Audit trail, scenario tuning | `alertId`, `reason`, `actor` |
| `aml.sar-filed` | Alert service | Audit trail, KYC risk review | `alertId`, `filingReference`, `late` |

- **Ordering.** Use `customerId` as the Kafka message key, so one customer's events stay in order within a partition. Order of arrival is still not order of booking, which is why the engine uses `bookedAt`.
- **Idempotency.** Delivery is usually at least once. The ledger's `transactionId` is the primary key, so a replay does nothing. Consumers of `aml.*` events should deduplicate on `alertId` and event type.
- **No lost events.** Write events to an outbox table in the same database transaction as the change, then publish them.
- **Confidentiality.** Restrict the `aml.*` topics with access control lists. Even the existence of `aml.sar-filed` for a customer is confidential. Send IDs, never narratives.

## Backend Implementation

> The **Java** tab is the runnable example's code. The **Python** tab uses FastAPI with SQLAlchemy, and the **Node.js** tab uses NestJS with TypeORM.

The key rule: a report is filed once, only from an escalated alert, and only by an officer who did not escalate it.

=== "Java"

    ```java
    /** Files once, and only with a second pair of eyes. A late report is still filed, and flagged. */
    @Transactional
    public AmlAlert fileSar(String alertId, String officer) {
        AmlAlert alert = get(alertId);
        requireIndependentOfficer(alert, officer);
        if (alert.getStatus() == AlertStatus.SAR_FILED) {
            return alert;
        }
        if (alert.getStatus() != AlertStatus.ESCALATED) {
            throw new RuleViolationException(HttpStatus.CONFLICT, "NOT_ESCALATED",
                    "Only an escalated alert can be filed; this one is " + alert.getStatus());
        }
        String reference = fiuGateway.submit(alert);
        alert.markFiled(reference);
        boolean late = today().isAfter(alert.getSarDueBy());
        events.publishEvent(new AmlEvent.SarFiled(
                alertId, alert.getCustomerId(), reference, late, officer, clock.instant()));
        return alert;
    }

    private void requireIndependentOfficer(AmlAlert alert, String user) {
        if (!policy.complianceOfficers().contains(user)) {
            throw new RuleViolationException(HttpStatus.FORBIDDEN, "NOT_COMPLIANCE_OFFICER",
                    "Only a compliance officer can decide on an escalated alert");
        }
        if (user.equals(alert.getEscalatedBy())) {
            throw new RuleViolationException(HttpStatus.FORBIDDEN, "FOUR_EYES_REQUIRED",
                    "The person who escalated an alert cannot also decide on it");
        }
    }
    ```

=== "Python"

    ```python
    # Methods of AlertService. The caller's session.begin() block is the transaction.
    def file_sar(self, alert_id: str, officer: str) -> AmlAlert:
        """Files once, and only with a second pair of eyes. A late report is still filed, and flagged."""
        alert = self.get(alert_id)
        self._require_independent_officer(alert, officer)
        if alert.status is AlertStatus.SAR_FILED:
            return alert
        if alert.status is not AlertStatus.ESCALATED:
            raise RuleViolation(409, "NOT_ESCALATED",
                                f"Only an escalated alert can be filed; this one is {alert.status.name}")
        reference = self.fiu_gateway.submit(alert)
        alert.mark_filed(reference)
        late = self._today() > alert.sar_due_by
        self.events.publish(SarFiled(alert_id, alert.customer_id, reference, late, officer, self.clock.now()))
        return alert

    def _require_independent_officer(self, alert: AmlAlert, user: str) -> None:
        if user not in self.policy.compliance_officers:
            raise RuleViolation(403, "NOT_COMPLIANCE_OFFICER",
                                "Only a compliance officer can decide on an escalated alert")
        if user == alert.escalated_by:
            raise RuleViolation(403, "FOUR_EYES_REQUIRED",
                                "The person who escalated an alert cannot also decide on it")
    ```

=== "Node.js"

    ```typescript
    // Methods of AlertService.
    /** Files once, and only with a second pair of eyes. A late report is still filed, and flagged. */
    async fileSar(alertId: string, officer: string): Promise<AmlAlert> {
      return this.dataSource.transaction(async (tx) => {
        const alert = await this.get(alertId, tx);
        this.requireIndependentOfficer(alert, officer);
        if (alert.status === AlertStatus.SAR_FILED) {
          return alert;
        }
        if (alert.status !== AlertStatus.ESCALATED) {
          throw new RuleViolation(409, 'NOT_ESCALATED',
            `Only an escalated alert can be filed; this one is ${alert.status}`);
        }
        const reference = await this.fiuGateway.submit(alert);
        alert.markFiled(reference);
        await tx.save(alert);
        const late = this.today() > alert.sarDueBy; // ISO dates (YYYY-MM-DD) compare as text
        await this.events.publish(
          new SarFiled(alertId, alert.customerId, reference, late, officer, this.clock.now()), tx);
        return alert;
      });
    }

    private requireIndependentOfficer(alert: AmlAlert, user: string): void {
      if (!this.policy.complianceOfficers.has(user)) {
        throw new RuleViolation(403, 'NOT_COMPLIANCE_OFFICER',
          'Only a compliance officer can decide on an escalated alert');
      }
      if (user === alert.escalatedBy) {
        throw new RuleViolation(403, 'FOUR_EYES_REQUIRED',
          'The person who escalated an alert cannot also decide on it');
      }
    }
    ```

The endpoint stays thin and leaves every decision to the service:

=== "Java"

    ```java
    @PostMapping("/alerts/{alertId}/sar")
    public AlertResponse fileSar(@PathVariable String alertId, @RequestHeader("X-User") String user) {
        return AlertResponse.from(alertService.fileSar(alertId, user));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/alerts/{alert_id}/sar")
    def file_sar(
        alert_id: str,
        x_user: Annotated[str, Header()],
        service: Annotated[AlertService, Depends(get_alert_service)],
    ) -> AlertResponse:
        return AlertResponse.from_alert(service.file_sar(alert_id, x_user))
    ```

=== "Node.js"

    ```typescript
    @Post('alerts/:alertId/sar')
    @HttpCode(200)
    async fileSar(@Param('alertId') alertId: string, @Headers('x-user') user: string): Promise<AlertResponse> {
      return AlertResponse.from(await this.alertService.fileSar(alertId, user));
    }
    ```

Detection is a pure function, which makes it easy to test and to replay:

=== "Java"

    ```java
    /** Several cash deposits, each at or below the reporting threshold, that together exceed it. */
    Optional<Hit> structuring(AccountTransaction tx, CustomerProfile customer, List<AccountTransaction> nearby) {
        if (!looksStructured(tx)) {
            return Optional.empty();
        }
        int minimumCount = customer.getRiskRating() == RiskRating.HIGH ? 2 : 3;
        for (List<AccountTransaction> window : windowsContaining(tx, nearby, Scenario.STRUCTURING)) {
            List<AccountTransaction> deposits = window.stream().filter(this::looksStructured).toList();
            if (deposits.size() >= minimumCount
                    && total(deposits).compareTo(policy.cashReportThreshold()) > 0) {
                return Optional.of(hit(Scenario.STRUCTURING, deposits));
            }
        }
        return Optional.empty();
    }
    ```

=== "Python"

    ```python
    # Method of ScenarioEngine. All amounts are Decimal.
    def structuring(self, tx: AccountTransaction, customer: CustomerProfile,
                    nearby: list[AccountTransaction]) -> Hit | None:
        """Several cash deposits, each at or below the reporting threshold, that together exceed it."""
        if not self._looks_structured(tx):
            return None
        minimum_count = 2 if customer.risk_rating is RiskRating.HIGH else 3
        for window in self._windows_containing(tx, nearby, Scenario.STRUCTURING):
            deposits = [t for t in window if self._looks_structured(t)]
            if (len(deposits) >= minimum_count
                    and sum(t.amount_usd for t in deposits) > self.policy.cash_report_threshold):
                return Hit(Scenario.STRUCTURING, [t.transaction_id for t in deposits])
        return None
    ```

=== "Node.js"

    ```typescript
    // Method of ScenarioEngine. All amounts are Decimal (decimal.js), never number.
    /** Several cash deposits, each at or below the reporting threshold, that together exceed it. */
    structuring(tx: AccountTransaction, customer: CustomerProfile, nearby: AccountTransaction[]): Hit | undefined {
      if (!this.looksStructured(tx)) {
        return undefined;
      }
      const minimumCount = customer.riskRating === RiskRating.HIGH ? 2 : 3;
      for (const window of this.windowsContaining(tx, nearby, Scenario.STRUCTURING)) {
        const deposits = window.filter((t) => this.looksStructured(t));
        const total = deposits.reduce((sum, t) => sum.plus(t.amountUsd), new Decimal(0));
        if (deposits.length >= minimumCount && total.gt(this.policy.cashReportThreshold)) {
          return { scenario: Scenario.STRUCTURING, transactionIds: deposits.map((t) => t.transactionId) };
        }
      }
      return undefined;
    }
    ```

Full source: [`examples/banking/anti-money-laundering-aml-monitoring`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/anti-money-laundering-aml-monitoring)

## Frontend Screen

The officer's decision panel shows the deadline and evidence. It disables filing for the person who took the alert, as a hint only: the server makes the real check.

```tsx
import { useState } from "react";

type Alert = {
  alertId: string;
  customerId: string;
  scenario: string;
  status: "OPEN" | "IN_REVIEW" | "ESCALATED" | "SAR_FILED" | "CLOSED_NO_ACTION";
  transactionIds: string[];
  assignee: string | null;
  sarDueBy: string | null;
  filingReference: string | null;
};

type Props = { alert: Alert; currentUser: string; onChange: (alert: Alert) => void };

export function SarDecisionPanel({ alert, currentUser, onChange }: Props) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const ownWork = alert.assignee === currentUser;

  async function fileSar() {
    setBusy(true);
    setError(null);
    try {
      const res = await fetch(`/api/alerts/${encodeURIComponent(alert.alertId)}/sar`, {
        method: "POST",
        headers: { "X-User": currentUser }, // production: the session or token identifies the user
      });
      const body = await res.json();
      if (res.ok) onChange(body as Alert);
      else setError(body.detail ?? "The report could not be filed.");
    } catch {
      setError("No connection. It is safe to try again: a report is never filed twice.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <section aria-labelledby="sar-title">
      <h2 id="sar-title">{alert.scenario} alert for {alert.customerId}</h2>
      <p>Confidential. Do not discuss this alert with the customer.</p>
      {alert.sarDueBy && <p>File by <time dateTime={alert.sarDueBy}>{alert.sarDueBy}</time></p>}
      <ul>{alert.transactionIds.map((id) => <li key={id}>{id}</li>)}</ul>

      {alert.status === "ESCALATED" && (
        <button onClick={fileSar} disabled={busy || ownWork}>
          {busy ? "Filing…" : "File report"}
        </button>
      )}
      {alert.status === "ESCALATED" && ownWork && <p>A second person must decide on this alert.</p>}
      {alert.filingReference && <p role="status">Filed: {alert.filingReference}</p>}
      {error && <p role="alert">{error}</p>}
    </section>
  );
}
```

## Cloud Deployment

| Need | AWS service |
|---|---|
| Run the services | Amazon EKS across three Availability Zones |
| Transactions and alerts | Amazon RDS for PostgreSQL, Multi-AZ |
| Events | Amazon MSK (managed Apache Kafka) |
| Long-term evidence | Amazon S3 with Object Lock |
| Keys and secrets | AWS KMS and AWS Secrets Manager |

Evidence must survive mistakes and insiders, so the archive bucket is the resource to get right:

```hcl
resource "aws_s3_bucket" "aml_evidence" {
  bucket              = "harborlight-aml-evidence"
  object_lock_enabled = true # also turns on versioning
}

resource "aws_s3_bucket_object_lock_configuration" "aml_evidence" {
  bucket = aws_s3_bucket.aml_evidence.id

  rule {
    default_retention {
      mode  = "COMPLIANCE" # nobody, including root, can shorten it
      years = 5            # confirm with legal: periods differ by country
    }
  }
}

resource "aws_s3_bucket_server_side_encryption_configuration" "aml_evidence" {
  bucket = aws_s3_bucket.aml_evidence.id

  rule {
    bucket_key_enabled = true
    apply_server_side_encryption_by_default {
      sse_algorithm     = "aws:kms"
      kms_master_key_id = aws_kms_key.aml.arn
    }
  }
}

resource "aws_s3_bucket_public_access_block" "aml_evidence" {
  bucket                  = aws_s3_bucket.aml_evidence.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}
```

Test with `GOVERNANCE` mode first, because `COMPLIANCE` mode cannot be undone before the period ends.

- **Security.** Run AML in its own namespace, ideally its own AWS account, with its own KMS key. Use OIDC roles for analysts and officers, and log reads as well as writes. Give pods AWS permissions through EKS Pod Identity or IAM roles for service accounts. Keep names, narratives and "alert" labels out of shared logs and dashboards.
- **Scaling.** Scale monitoring pods on Kafka consumer lag, up to the number of partitions. A few very active customers can make a hot partition, so measure lag for each partition.
- **Observability.** Send OpenTelemetry traces and metrics through a collector to CloudWatch. Alert on business signals: transactions received compared with the ledger's count, alerts per scenario, age of the oldest open alert, and escalated alerts close to their due date. A scenario that suddenly produces nothing is often a broken feed.

## Non-Functional Requirements

The targets are examples for Harborlight, to be agreed with compliance.

| Quality | Expectation | How the design meets it |
|---|---|---|
| Completeness | Every booked transaction is monitored | Daily reconciliation of counts and sums with the ledger, and replay from Kafka |
| Availability | 99.9% for the workbench; detection may catch up after an outage | Several pods, Multi-AZ database, durable topics |
| Latency | Alerts within minutes of booking | Streaming consumption and an index on customer and time |
| Consistency | No duplicate alerts or reports | Row lock per customer, partial unique index, optimistic locking, idempotent filing |
| Explainability | Any alert can be explained years later | Pure scenarios, stored evidence and versioned settings |
| Confidentiality | Only authorised staff can see alerts | Separate service, roles, restricted topics and access logs |
| Retention | Set by law, often five years or more | S3 Object Lock and database archiving, then deletion under privacy rules |

## Runnable Example

The example implements Harborlight's monitoring flow as one Spring Boot service. It stores booked transactions once, runs three scenarios (structuring, rapid movement and high-risk country), and raises or extends alerts. Analysts can take, escalate and close alerts, and an independent compliance officer files the report through a stub FIU gateway. It uses an in-memory H2 database and needs no external services.

Source: [`examples/banking/anti-money-laundering-aml-monitoring`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/banking/anti-money-laundering-aml-monitoring)

```bash
cd examples/banking/anti-money-laundering-aml-monitoring
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

The seed data holds two recent deposits for `C-1001`. Post the third, which completes the pattern:

```bash
curl -s -X POST localhost:8080/api/transactions -H 'Content-Type: application/json' \
  -d "{\"transactionId\":\"TX-9003\",\"customerId\":\"C-1001\",\"type\":\"CASH_DEPOSIT\",\"amountUsd\":9600.00,\"bookedAt\":\"$(date -u +%FT%TZ)\"}"
```

```json
{"transactionId":"TX-9003","result":"ACCEPTED"}
```

The receipt does not mention the alert, but `GET /api/alerts` now lists it. After `r.castellan` has taken and escalated it (the commands are in the example's README), the same person tries to file it:

```bash
curl -s -X POST localhost:8080/api/alerts/$ID/sar -H 'X-User: r.castellan'
```

```json
{"type":"about:blank","title":"Forbidden","status":403,
 "detail":"The person who escalated an alert cannot also decide on it",
 "instance":"/api/alerts/7b0cf03e-f12b-4429-8200-038eef967163/sar","code":"FOUR_EYES_REQUIRED"}
```

| Class | Package | Responsibility |
|---|---|---|
| `AmlController` | `api` | REST endpoints for transactions and alerts |
| `ApiModels`, `ApiExceptionHandler` | `api` | Request and response records; errors as `ProblemDetail` with a stable `code` |
| `TransactionMonitoringService` | `service` | Stores a transaction once, runs the scenarios, raises or extends alerts |
| `ScenarioEngine` | `service` | Pure detection rules over look-back windows |
| `AlertService` | `service` | Assign, escalate, close and file, with the four-eyes rule |
| `AmlPolicy`, `RuleViolationException` | `service` | Compliance-owned settings; a refused rule with its HTTP status |
| `AmlAlert`, `AlertStatus` | `domain` | The alert and its legal state changes |
| `AccountTransaction`, `CustomerProfile`, `AuditEntry` | `domain` | Booked transaction, KYC extract, audit line |
| `Scenario`, `TransactionType`, `RiskRating` | `domain` | Enums for patterns, transaction kinds and customer risk |
| `AmlEvent` | `domain` | Domain events, each with its Kafka topic name |
| `AuditTrailListener` | `integration` | Writes every event to the audit trail |
| `FiuGateway`, `StubFiuGateway` | `integration` | Port to the financial intelligence unit, and its stub |
| `AmlConfig` | `integration` | Clock and policy wiring |
| Four repositories | `repository` | Spring Data access, including the customer row lock |

## UML Diagrams

### Class Diagram

The controller calls two services. `TransactionMonitoringService` handles the automatic side and `AlertService` the human side. `AmlAlert` guards its own state changes, and all events share the sealed `AmlEvent` interface.

```mermaid
classDiagram
    class AmlController {
        +receive(TransactionRequest) ResponseEntity
        +list(AlertStatus) List
        +get(String) AlertResponse
        +auditTrail(String) List
        +assign(String, String) AlertResponse
        +escalate(String, String, EscalateRequest) AlertResponse
        +close(String, String, CloseRequest) AlertResponse
        +fileSar(String, String) AlertResponse
    }
    class TransactionMonitoringService {
        +monitor(AccountTransaction) boolean
        -raiseOrExtend(String, Hit) void
    }
    class ScenarioEngine {
        +evaluate(AccountTransaction, CustomerProfile, List) List
        ~structuring(AccountTransaction, CustomerProfile, List) Optional
        ~rapidMovement(AccountTransaction, List) Optional
        ~highRiskCountry(AccountTransaction) Optional
    }
    class AlertService {
        +findByStatus(AlertStatus) List
        +get(String) AmlAlert
        +assign(String, String) AmlAlert
        +escalate(String, String, String) AmlAlert
        +close(String, String, String) AmlAlert
        +fileSar(String, String) AmlAlert
    }
    class AmlPolicy {
        <<record>>
        +cashReportThreshold BigDecimal
        +sarFilingDays int
        +complianceOfficers Set
    }
    class AmlAlert {
        -alertId String
        -scenario Scenario
        -status AlertStatus
        -escalatedBy String
        -sarDueBy LocalDate
        +addEvidence(Collection) void
        +assignTo(String) void
        +escalate(String, String, LocalDate) void
        +close(String) void
        +markFiled(String) void
    }
    class AccountTransaction {
        -transactionId String
        -type TransactionType
        -amountUsd BigDecimal
        -bookedAt Instant
        +sameFactsAs(AccountTransaction) boolean
    }
    class CustomerProfile {
        -customerId String
        -riskRating RiskRating
    }
    class AuditEntry {
        -alertId String
        -topic String
        -actor String
    }
    class AlertStatus {
        <<enumeration>>
        OPEN
        IN_REVIEW
        ESCALATED
        SAR_FILED
        CLOSED_NO_ACTION
        +canMoveTo(AlertStatus) boolean
    }
    class Scenario {
        <<enumeration>>
        STRUCTURING
        RAPID_MOVEMENT
        HIGH_RISK_COUNTRY
        +window() Duration
    }
    class TransactionType {
        <<enumeration>>
        CASH_DEPOSIT
        WIRE_IN
        WIRE_OUT
    }
    class RiskRating {
        <<enumeration>>
        STANDARD
        HIGH
    }
    class AmlEvent {
        <<interface>>
        +alertId() String
        +actor() String
        +topic() String
    }
    class AlertRaised
    class AlertEscalated
    class AlertClosed
    class SarFiled
    class AuditTrailListener {
        +on(AmlEvent) void
    }
    class FiuGateway {
        <<interface>>
        +submit(AmlAlert) String
    }
    class StubFiuGateway
    class CustomerProfileRepository {
        <<interface>>
        +findForUpdate(String) Optional
    }
    class AccountTransactionRepository {
        <<interface>>
    }
    class AmlAlertRepository {
        <<interface>>
    }
    class AuditEntryRepository {
        <<interface>>
    }

    AmlController --> TransactionMonitoringService
    AmlController --> AlertService
    AmlController --> AuditEntryRepository
    TransactionMonitoringService --> ScenarioEngine
    TransactionMonitoringService --> CustomerProfileRepository
    TransactionMonitoringService --> AccountTransactionRepository
    TransactionMonitoringService --> AmlAlertRepository
    TransactionMonitoringService ..> AlertRaised : publishes
    ScenarioEngine --> AmlPolicy
    AlertService --> AmlPolicy
    AlertService --> AmlAlertRepository
    AlertService --> FiuGateway
    AlertService ..> AlertEscalated : publishes
    AlertService ..> AlertClosed : publishes
    AlertService ..> SarFiled : publishes
    FiuGateway <|.. StubFiuGateway
    AmlEvent <|.. AlertRaised
    AmlEvent <|.. AlertEscalated
    AmlEvent <|.. AlertClosed
    AmlEvent <|.. SarFiled
    AuditTrailListener ..> AmlEvent : listens to
    AuditTrailListener --> AuditEntryRepository
    CustomerProfileRepository ..> CustomerProfile
    AccountTransactionRepository ..> AccountTransaction
    AmlAlertRepository ..> AmlAlert
    AuditEntryRepository ..> AuditEntry
    AmlAlert --> AlertStatus
    AmlAlert --> Scenario
    AccountTransaction --> TransactionType
    CustomerProfile --> RiskRating
```

### Sequence Diagram (control flow)

This follows `POST /api/alerts/{alertId}/sar`. The listener runs synchronously, so the audit entry and the status change commit or roll back together.

```mermaid
sequenceDiagram
    actor Client
    participant C as AmlController
    participant S as AlertService
    participant R as AmlAlertRepository
    participant A as AmlAlert
    participant G as FiuGateway
    participant P as ApplicationEventPublisher
    participant L as AuditTrailListener
    participant H as ApiExceptionHandler
    Client->>C: POST /api/alerts/{alertId}/sar
    C->>S: fileSar(alertId, user)
    S->>R: findById(alertId)
    R-->>S: AmlAlert
    S->>S: requireIndependentOfficer(alert, user)
    alt User escalated the alert
        S-->>H: RuleViolationException FOUR_EYES_REQUIRED
        H-->>Client: 403 ProblemDetail
    else Independent officer and status is ESCALATED
        S->>G: submit(alert)
        G-->>S: filing reference
        S->>A: markFiled(reference)
        S->>P: publishEvent(SarFiled)
        P->>L: on(SarFiled)
        L->>L: save AuditEntry
        S-->>C: AmlAlert
        C-->>Client: 200 AlertResponse
    end
```

### State Diagram

These are the transitions allowed by `AlertStatus.canMoveTo`. Any other move gives HTTP 409, and the two end states are final.

```mermaid
stateDiagram-v2
    [*] --> OPEN
    OPEN --> IN_REVIEW : assignTo
    IN_REVIEW --> ESCALATED : escalate
    IN_REVIEW --> CLOSED_NO_ACTION : close
    ESCALATED --> SAR_FILED : markFiled
    ESCALATED --> CLOSED_NO_ACTION : close
    SAR_FILED --> [*]
    CLOSED_NO_ACTION --> [*]
```

### Activity Diagram

This is the decision logic of `AlertService.fileSar`. The person is checked before the state, and a repeated call returns the filed alert without sending anything.

```mermaid
flowchart TD
    A(["fileSar called"]) --> B{"Alert exists?"}
    B -- "No" --> B1["404 ALERT_NOT_FOUND"]
    B -- "Yes" --> C{"User is a compliance officer?"}
    C -- "No" --> C1["403 NOT_COMPLIANCE_OFFICER"]
    C -- "Yes" --> D{"User escalated this alert?"}
    D -- "Yes" --> D1["403 FOUR_EYES_REQUIRED"]
    D -- "No" --> E{"Already SAR_FILED?"}
    E -- "Yes" --> E1["Return existing alert"]
    E -- "No" --> F{"Status is ESCALATED?"}
    F -- "No" --> F1["409 NOT_ESCALATED"]
    F -- "Yes" --> G["Submit to FiuGateway"]
    G --> H{"Submitted?"}
    H -- "No" --> H1["502 FIU_UNAVAILABLE, still ESCALATED"]
    H -- "Yes" --> I["markFiled with reference"]
    I --> J["Set late flag if after sarDueBy"]
    J --> K["Publish SarFiled"]
    K --> M(["Return alert"])
```

## AI Opportunities

| Use case | Data it needs | Main risk or control |
|---|---|---|
| **Alert ranking.** A model scores alerts so that analysts see the most promising first | Past alerts with outcomes, transactions, KYC profile | Past decisions may be biased. Test by customer group, check samples of low-scored alerts, and validate the model independently |
| **Network detection.** Graph methods find groups of accounts that act together | Accounts, counterparties, shared devices and addresses | Links can be innocent, such as a family or shared office. Treat a result as a lead, and show the links behind it |
| **Narrative drafting.** An LLM drafts the SAR narrative from structured evidence | Alert, transactions, analyst's notes | Invented facts and data leakage. Allow only cited evidence, keep the model in an approved environment, and have a person edit and sign |
| **Research assistant.** An LLM agent gathers KYC notes, past alerts and public registers | Internal records, approved external sources | Mistaken identity and instructions hidden in web text. Use read-only tools, show sources and log each step |
| **Anomaly detection.** Unsupervised models compare a customer with similar customers | Longer transaction history, peer groups | Hard to explain. Give reasons per alert, and run beside the rules before relying on it |

People remain accountable for the decision to report. Check local rules on AI and automated decisions before using a model to close alerts by itself.

## Common Pitfalls

- **Treating an alert as guilt.** Most alerts are harmless. Do not block an account or label a customer because a rule fired.
- **Leaking through side channels.** A vague message such as "your account is under review by compliance" can tip off a customer. Agree neutral wording with legal, and check logs, emails and support tools.
- **Copying thresholds from elsewhere.** Settings must fit the bank's own customers and risks. Record why each value was chosen, and test below the threshold as well as above it.
- **Ignoring the feed.** A perfect rule finds nothing in missing data. Reconcile with the ledger every day.
- **Checking only the newest window.** Late transactions then slip through. Evaluate all windows that contain them, and test this case.
- **Using floating point for money.** Use `BigDecimal`, `Decimal` or `numeric`, and convert currencies once at a recorded rate.
- **Hard-coding the law.** Deadlines, limits and report formats differ by country and change. Keep them in dated, approved settings.
- **Changing history.** Never edit closed alerts, evidence or old settings. Add new versions instead.
- **Trusting the user interface.** A disabled button is not a control. Enforce separation of duties on the server.

## Interview Questions

### Junior

**1. What is structuring, and why can a simple check on each transaction not find it?**
Structuring splits a large cash amount into smaller ones to avoid a report. Each transaction is below the limit, so only the total over a time window shows the pattern.

**2. How does AML monitoring differ from fraud detection?**
Fraud detection usually protects the customer or bank from theft and must decide in real time. AML looks for customers who may be using the bank to hide crime. It often runs after booking and ends in a report, not a decline.

**3. Why must the transaction API not return "alert raised"?**
The response could reach the customer or branch staff. Telling a customer about a suspicion is tipping off, which is illegal in many countries.

### Mid-Level

**1. The Kafka topic delivers the same transaction twice. What should happen?**
The ledger's transaction ID is the primary key, so the second message finds an existing row and does nothing. If the ID matches but the facts differ, reject it and alert the feed's owner.

**2. Two deposits for one customer are processed at the same moment. How do you avoid two alerts?**
Key the topic by customer, lock the customer row while evaluating, and add a partial unique index on customer and scenario for active alerts. The index protects you even if the code is wrong.

**3. How would you test a scenario?**
Keep it a pure function. Test values at, just below and just above each threshold, window edges, late arrivals and different risk ratings. Then replay past data to see how alert numbers change.

### Senior / Architect

**1. Design monitoring for 50 million transactions a day. What are the main choices?**
- Partition by customer, and watch for hot customers.
- Use streaming for short windows and batch for long profiles, with one shared definition of each scenario.
- Keep running totals or partitioned tables, and handle late events explicitly.
- Reconcile with the ledger, and be able to replay any day with that day's settings.
- Isolate alert data, which is small in volume but highly sensitive.

**2. Compliance wants fewer false positives. How do you change scenarios safely?**
- Segment customers before moving thresholds.
- Run the new version in parallel, and compare which real cases each version finds.
- Sample activity below the threshold to measure what is missed.
- Require approval, versioning, an effective date and a way back.
- Judge results by useful reports as well as alert counts.

**3. The filing call times out. Did the FIU receive the report?**
- You cannot know, so model it: add a `FILING_PENDING` state.
- Do not hold a database transaction open during the call; use an outbox and a worker.
- Reuse the same submission key, and reconcile with acknowledgements.
- Alert people well before the due date, and have a manual filing procedure.
- Keep the request, response and times as evidence.

## Further Learning

- FATF Recommendations, the international standard for AML and counter-terrorist financing
- The US Bank Secrecy Act and the FFIEC BSA/AML Examination Manual
- The EU Anti-Money Laundering Regulation and the role of the new authority, AMLA
- The UK Proceeds of Crime Act 2002 and Money Laundering Regulations 2017
- The Wolfsberg Group's guidance on transaction monitoring
- Model risk management, including validation and explainability
- ISO 20022 payment messages, which carry richer party data for monitoring
- Graph analytics and entity resolution

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
