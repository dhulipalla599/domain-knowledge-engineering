---
title: "Lab Orders and Results"
domain: "Healthcare"
generated: '2026-12-31'
author: naveenks720
reviewer: dhulipalla599
example: examples/healthcare/lab-orders-and-results
---

# Lab Orders and Results

> **Domain:** Healthcare · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 31, 2026

> **Runnable code:** [`examples/healthcare/lab-orders-and-results`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/lab-orders-and-results)

## Explain It Like I'm Five

Imagine your bike makes a funny noise, so you ask the bike shop to check one part. You write a note that says which part, put your name on it, and tie it to the bike. The shop looks at the part and writes the answer on a card with your name. If the answer is "the brakes are broken, don't ride!", they don't just post the card. They phone you right away and ask you to say it back, so they know you heard it.

In a hospital, the note is the lab order, the part is the specimen, the card is the result, and the phone call is the critical value notification.

## Business Overview

A clinician orders a test, someone collects a specimen from the patient, a laboratory analyzes it, and the result returns to the clinician, who acts on it. Software has to keep the order, the specimen and the result tied to the right patient the whole way.

Why the business cares:

- **Patient safety.** A result filed under the wrong patient, or a dangerous value nobody reads, can cause direct harm.
- **Speed.** Emergency, surgery and discharge decisions often wait for a result. Turnaround time is one of the main measures of a laboratory.
- **Cost and revenue.** Repeated tests waste money and blood. Payers may refuse tests that lack a supporting diagnosis or are repeated too soon.
- **Regulation.** In the United States, laboratories that test human specimens for care are regulated under CLIA, which covers areas such as report content, corrected reports and alerts for critical values. Many laboratories elsewhere work to ISO 15189, and national rules differ.
- **Patient experience.** Patients increasingly read results in a portal, sometimes before their clinician does. US information blocking rules generally discourage delaying release, with defined exceptions, and some states add their own rules.

In the value chain, this capability follows registration and the clinical encounter. It feeds the electronic health record, clinical decisions, billing and public health reporting.

## Real-World Example

Rosa Delgado, 67, visits the fictional **Larkfield Health** clinic with muscle weakness. She takes a medicine that can raise potassium.

1. **Order.** Dr. Okafor orders a potassium test in the electronic health record (EHR). No other potassium order is open for Rosa, so it is accepted as `PLACED`.
2. **Collection.** Phlebotomist Tom Reyes scans Rosa's wristband. It matches the order. He draws the blood and prints a label with an accession number. The order is now `COLLECTED`.
3. **Receipt.** The laboratory scans the tube 50 minutes later, inside the four-hour limit that Larkfield uses for this test. The order is `IN_PROCESS`.
4. **Result.** The analyzer reports 6.8 mmol/L. Larkfield's critical limit is 6.5, so the final result is flagged `CRITICAL_HIGH`, and an alert is raised.
5. **Notification.** Nurse Silva answers the page and reads back "6.8". The system stores who acknowledged it and when.
6. **Review.** Dr. Okafor treats Rosa, then signs off the result. The order is `REVIEWED`.
7. **Correction.** The laboratory later finds that the specimen was hemolyzed: damaged blood cells had leaked potassium. A repeat measurement supports a corrected value of 4.8. It is stored as version 2, version 1 stays visible as history, and the order returns to Dr. Okafor for another review.

Laboratories handle hemolyzed specimens differently: many would cancel the result and ask for a new specimen instead of reporting a corrected number.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Ordering clinician | Fast, clear results with abnormal values easy to see | Missing a critical value among many normal ones |
| Phlebotomist | A clear list of what to collect, from whom, in which tube | Labeling a tube for the wrong patient |
| Laboratory technologist | Good specimens with readable labels | Reporting a wrong value |
| Nurse | Critical values that reach a person who can act | Alerts with no patient context, or too many alerts |
| Patient | Few needle sticks, results they can understand | Bad news with no explanation, or a lost result |
| Laboratory director | Proof that procedures were followed | A failed inspection or a harmful error |
| Billing team | Orders with a valid diagnosis and test code | Denied claims |

## Use Case Diagram

```mermaid
flowchart LR
    clinician["👤 Ordering clinician"]
    phleb["👤 Phlebotomist"]
    tech["👤 Laboratory technologist"]
    nurse["👤 Nurse"]
    patient["👤 Patient"]
    director["👤 Laboratory director"]
    billing["👤 Billing team"]
    subgraph lab["Lab Orders and Results System"]
        uc1(["Place lab order"])
        uc2(["Check for duplicate order"])
        uc3(["Collect specimen"])
        uc4(["Verify patient identity"])
        uc5(["Receive specimen"])
        uc6(["Record result"])
        uc7(["Acknowledge critical value"])
        uc8(["Review result"])
        uc9(["View order history"])
    end
    clinician --> uc1
    clinician --> uc8
    phleb --> uc3
    tech --> uc5
    tech --> uc6
    nurse --> uc7
    patient --> uc9
    director --> uc9
    billing --> uc9
    uc1 -.->|include| uc2
    uc3 -.->|include| uc4
    uc7 -.->|extend| uc6
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Place lab order | Ordering clinician | Request a test | Order is `PLACED` |
| Check for duplicate order | Ordering clinician | Avoid an unneeded test | No duplicate, or an override reason is stored |
| Collect specimen | Phlebotomist | Take the right specimen | Order is `COLLECTED` with an accession number |
| Verify patient identity | Phlebotomist | Be sure who the patient is | Wristband matches the order |
| Receive specimen | Laboratory technologist | Accept only usable specimens | Order is `IN_PROCESS` |
| Record result | Laboratory technologist | Report a value | A new result version is stored and flagged |
| Acknowledge critical value | Nurse | Confirm the message arrived | Read-back matches; person and time are stored |
| Review result | Ordering clinician | Take responsibility for the result | Order is `REVIEWED` |
| View order history | Patient, director, billing | See what happened | Order, all result versions and alerts are shown |

Each viewer should see only what their role allows. A patient sees released results, while billing needs codes and dates, not values.

## Key Terms

| Term | Plain-English meaning |
|---|---|
| EHR | Electronic health record: where clinicians order tests and read results |
| LIS | Laboratory information system: runs the work inside the laboratory |
| Specimen | The material tested, such as blood, urine or tissue |
| Accession number | The laboratory's identifier for a received specimen or group of tests |
| Placer and filler order numbers | The order's ID in the ordering system (placer) and in the laboratory (filler) |
| Analyte | The thing being measured, such as potassium |
| Panel | Several tests ordered together under one name |
| Reference range | Values expected in a comparison population. It can vary by laboratory, method, age and sex |
| Critical value | A result that may need immediate action; each organization defines its list |
| Preliminary, final, corrected | An early result, the official result, and a change to an official result |
| LOINC and UCUM | Standard codes for tests, and standard notation for units |
| HL7 v2 and FHIR | Common standards for exchanging orders (`ORM`/`OML`, `ServiceRequest`) and results (`ORU`, `DiagnosticReport`, `Observation`) |

## Process Flow

The clinician places an order and the system looks for a duplicate. At the bedside, the phlebotomist scans the wristband, collects the specimen and labels it. The laboratory accepts the specimen or rejects it, which sends the order back for a new collection. The result is checked, stored as a new version and flagged. A critical value also raises an alert that a person must acknowledge. The clinician then reviews the result. A later correction repeats the last steps.

```mermaid
flowchart TD
    A["Clinician places order"] --> B{"Duplicate order?"}
    B -->|"Yes, no reason given"| C["Refuse order"]
    B -->|"No, or override reason"| D["Order PLACED"]
    D --> E["Scan wristband"]
    E --> F{"Same patient?"}
    F -->|No| G["Stop collection"]
    F -->|Yes| H["Collect and label: COLLECTED"]
    H --> I{"Within stability limit?"}
    I -->|"No: reject specimen"| D
    I -->|Yes| J["IN_PROCESS"]
    J --> K["Result arrives"]
    K --> L{"Unit and status valid?"}
    L -->|No| M["Refuse and route to work queue"]
    L -->|Yes| N["Store new version: RESULTED"]
    N --> O{"Critical value?"}
    O -->|Yes| P["Page clinician"]
    P --> Q["Read back and acknowledge"]
    Q --> R["Clinician reviews: REVIEWED"]
    O -->|No| R
    R -.->|"Laboratory corrects result"| N
```

The diagram shows a final result. A preliminary result is stored and flagged in the same way, but the order stays `IN_PROCESS`.

```mermaid
sequenceDiagram
    actor C as Clinician
    actor P as Phlebotomist
    participant E as EHR
    participant L as Lab service
    participant S as LIS and analyzer
    C->>E: Order potassium test
    E->>L: Place order
    L-->>E: Order PLACED
    P->>L: Scan wristband and collect
    L-->>P: Accession number for the label
    S->>L: Specimen received
    S->>L: Final result 4.2 mmol/L
    L->>L: Check unit, store version 1, flag NORMAL
    L-->>E: Result available
    C->>E: Open result
    E->>L: Review order
    L-->>E: Order REVIEWED
```

## Business Rules and Edge Cases

The first column shows whether the runnable example enforces the rule.

| In example | Rule | What goes wrong without it |
|---|---|---|
| Yes | **Duplicate check.** Refuse an order when the same test is still open, or was ordered inside its minimum repeat interval, unless the clinician gives a reason. | Extra needle sticks and denied claims. A hard block with no override is also unsafe. |
| Yes | **Patient match.** The scanned wristband must match the order. | Right value, wrong patient. |
| Yes | **Stability limit.** Reject a specimen received too long after collection, but keep the order. | A changed specimen gives a false value, or the patient's test is forgotten. |
| Yes | **Exact unit.** Refuse a result in an unexpected unit instead of guessing. | Glucose of 5.4 mmol/L is normal; read as 5.4 mg/dL it looks deadly. |
| Yes | **Immutable versions.** A correction is a new version. Earlier versions stay visible. | Nobody can prove what the clinician saw when they made a decision. |
| Yes | **Correction reopens review.** | The clinician never learns that the value changed. |
| Yes | **Critical value loop.** Review is blocked until each alert is acknowledged with a matching read-back. | The page was sent, but nobody received it. |
| Yes | **Late messages.** A preliminary result that arrives after the final one is refused. | Old data replaces new data. |
| Yes | **Idempotent messages.** A repeated message ID returns the first result. The same ID with different content is an error. | Interface retries create false versions and extra pages. |
| No | **Escalation.** If nobody acknowledges in the allowed time, contact the next person. | The alert waits for someone who has gone home. |
| No | **Unsolicited results.** A result can arrive without an electronic order, for example after downtime. Match it by hand. | Results are lost or attached by a guess. |
| No | **Public health reporting.** Some conditions must be reported, and the list depends on the jurisdiction. | A legal duty is missed. |

Collection time, receipt time and report time are three different facts. Clinicians read trends by **collection time**. Sorting by report time can make an improving patient look worse.

## From Business to System

| Business concept | System component | Data entity | Event |
|---|---|---|---|
| Place an order | `OrderService.place` | `lab_order` | `lab.order.placed` |
| Cancel before collection | `OrderService.cancel` | `lab_order.status` | `lab.order.cancelled` |
| Collect a specimen | `OrderService.collect` | `lab_order.accession_number` | `lab.specimen.collected` |
| Accept or reject a specimen | `OrderService.receive` | `lab_order.status`, `rejection_reason` | `lab.specimen.received`, `lab.specimen.rejected` |
| Interpret a value | `LabTest.interpret` | `lab_test` | none |
| Report or correct a result | `ResultService.record` | `lab_result` | `lab.result.recorded` |
| Alert on a critical value | `ResultService.record`, `CriticalValueNotifier` | `critical_alert` | `lab.result.critical` |
| Read back and acknowledge | `ResultService.acknowledge` | `critical_alert` | `lab.critical.acknowledged` |
| Sign off | `ResultService.review` | `lab_order.reviewed_by` | `lab.order.reviewed` |

## Architecture

```mermaid
flowchart LR
    ehr["EHR"]
    ui["React results inbox"]
    lis["LIS and analyzers"]
    engine["Interface engine (HL7 v2, FHIR)"]
    subgraph eks["Amazon EKS"]
        api["Lab service (Spring Boot)"]
        notify["Notification service"]
        portal["Patient portal service"]
        bill["Billing adapter"]
    end
    db[("PostgreSQL")]
    kafka{{"Apache Kafka"}}
    pager["Paging provider"]
    ehr --> engine
    lis --> engine
    engine --> api
    ui --> api
    api --> db
    db -->|"outbox relay"| kafka
    kafka --> notify
    kafka --> portal
    kafka --> bill
    kafka --> engine
    notify --> pager
```

- **Interface engine.** Each EHR and LIS uses its own version of HL7 messages. The engine translates them, so the lab service sees one clean API. It also keeps the raw messages for investigation.
- **Lab service.** Orders, results and critical alerts live in one service and one database because their rules must be checked in one transaction. A review must never slip past a new alert.
- **Notification service.** Paging is slow and can fail, so it retries and escalates on its own. A paging outage must not stop results from being stored.
- **Portal and billing.** They consume events, keep only the data they need, and can be down without affecting care.

## Data Model

```sql
CREATE TABLE lab_test (
    code            text PRIMARY KEY,            -- LOINC
    name            text NOT NULL,
    unit            text NOT NULL,               -- UCUM
    ref_low         numeric(12,3) NOT NULL,
    ref_high        numeric(12,3) NOT NULL,
    critical_low    numeric(12,3),
    critical_high   numeric(12,3),
    stability_hours int NOT NULL,
    min_repeat_days int NOT NULL DEFAULT 0
);

CREATE TABLE lab_order (
    id                  text PRIMARY KEY,
    placer_order_number text NOT NULL UNIQUE,    -- safe retries
    patient_id          text NOT NULL,
    ordered_by          text NOT NULL,
    test_code           text NOT NULL REFERENCES lab_test (code),
    override_reason     text,
    status              text NOT NULL CHECK (status IN
        ('PLACED','COLLECTED','IN_PROCESS','RESULTED','REVIEWED','CANCELLED')),
    accession_number    text UNIQUE,
    placed_at           timestamptz NOT NULL,
    collected_at        timestamptz,
    received_at         timestamptz,
    rejection_reason    text,
    reviewed_by         text,
    version             bigint NOT NULL DEFAULT 0
);

-- Stops two simultaneous requests from both passing the duplicate check.
CREATE UNIQUE INDEX one_open_order_per_test ON lab_order (patient_id, test_code)
    WHERE status IN ('PLACED','COLLECTED','IN_PROCESS') AND override_reason IS NULL;

CREATE TABLE lab_result (                        -- insert only
    id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id       text NOT NULL REFERENCES lab_order (id),
    result_version int  NOT NULL,
    message_id     text NOT NULL UNIQUE,         -- safe redelivery
    numeric_value  numeric(12,3) NOT NULL,
    unit           text NOT NULL,
    status         text NOT NULL CHECK (status IN ('PRELIMINARY','FINAL','CORRECTED')),
    flag           text NOT NULL,                -- stored: limits may change later
    reported_at    timestamptz NOT NULL,
    UNIQUE (order_id, result_version)
);

CREATE TABLE critical_alert (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id        text NOT NULL REFERENCES lab_order (id),
    result_id       bigint NOT NULL UNIQUE REFERENCES lab_result (id),
    critical_value  numeric(12,3) NOT NULL,
    raised_at       timestamptz NOT NULL,
    acknowledged_by text,
    acknowledged_at timestamptz
);

CREATE TABLE outbox (                            -- production only, not in the example
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    topic      text  NOT NULL,
    event_key  text  NOT NULL,                   -- order ID
    payload    jsonb NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);
```

```mermaid
erDiagram
    LAB_TEST ||--o{ LAB_ORDER : "is ordered as"
    LAB_ORDER ||--o{ LAB_RESULT : "has versions"
    LAB_ORDER ||--o{ CRITICAL_ALERT : "may raise"
    LAB_RESULT ||--o| CRITICAL_ALERT : "triggers"
    LAB_TEST {
        text code PK
        text unit
        numeric critical_low
        numeric critical_high
        int stability_hours
    }
    LAB_ORDER {
        text id PK
        text placer_order_number UK
        text patient_id
        text test_code FK
        text status
        text accession_number UK
    }
    LAB_RESULT {
        bigint id PK
        text order_id FK
        int result_version
        text message_id UK
        numeric numeric_value
        text status
        text flag
    }
    CRITICAL_ALERT {
        bigint id PK
        text order_id FK
        bigint result_id FK
        text acknowledged_by
        timestamptz acknowledged_at
    }
```

The model is simplified: one order asks for one numeric test. Real systems add panels with several analytes, a separate specimen table, text and microbiology results, and reference ranges by age and sex.

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/lab-orders` | Place an order |
| GET | `/api/lab-orders/{id}` | Order with all result versions and alerts |
| GET | `/api/patients/{patientId}/lab-orders` | A patient's orders, newest first |
| POST | `/api/lab-orders/{id}/cancel` | Cancel before collection |
| POST | `/api/lab-orders/{id}/specimen` | Record a collection and get the accession number |
| POST | `/api/specimens/{accessionNumber}/receipt` | Accept or reject the specimen in the laboratory |
| POST | `/api/lab-results` | Record a preliminary, final or corrected result |
| POST | `/api/critical-alerts/{id}/acknowledgement` | Read back and acknowledge a critical value |
| POST | `/api/lab-orders/{id}/review` | Sign off the order |

The most important endpoint is `POST /api/lab-results`.

Request:

```json
{
  "messageId": "LIS-7001",
  "accessionNumber": "ACC-1002",
  "status": "FINAL",
  "value": 6.8,
  "unit": "mmol/L"
}
```

Response, `201 Created` (a repeated message returns `200 OK` with the same body):

```json
{
  "id": 2,
  "orderId": "LO-1002",
  "version": 1,
  "status": "FINAL",
  "value": 6.8,
  "unit": "mmol/L",
  "flag": "CRITICAL_HIGH"
}
```

## Events

| Event (topic) | Producer | Consumers | Key fields |
|---|---|---|---|
| `lab.order.placed` | Lab service | Interface engine, collection list | `orderId`, `patientId`, `testCode` |
| `lab.order.cancelled` | Lab service | Interface engine | `orderId` |
| `lab.specimen.collected` | Lab service | Interface engine, turnaround reporting | `orderId`, `accessionNumber` |
| `lab.specimen.received` | Lab service | Turnaround reporting | `orderId`, `accessionNumber` |
| `lab.specimen.rejected` | Lab service | Collection list, quality team | `orderId`, `accessionNumber`, `reason` |
| `lab.result.recorded` | Lab service | EHR through the interface engine, portal, billing | `orderId`, `resultId`, `resultVersion`, `status`, `flag` |
| `lab.result.critical` | Lab service | Notification service | `orderId`, `alertId`, `orderedBy`, `testName`, `value`, `unit` |
| `lab.critical.acknowledged` | Lab service | Notification service (stops escalation) | `orderId`, `alertId`, `acknowledgedBy` |
| `lab.order.reviewed` | Lab service | EHR, quality reporting | `orderId`, `reviewedBy` |

- **Ordering.** The key is `orderId`, so events for one order stay in order inside one topic. Kafka gives no order across topics: an acknowledgement can be read before its alert. Consumers must handle that.
- **Idempotency.** Delivery is at least once. Consumers keep the highest `resultVersion` per order and ignore older ones. The notification service uses `alertId` to avoid paging twice.
- **Outbox.** Write the event in the same transaction as the data. Otherwise a crash between the two can store a critical value that never pages anyone.
- **Privacy.** Most events carry IDs, not values. `lab.result.critical` does contain a value, so restrict access to that topic and keep its retention short.

## Backend Implementation

> The **Java** tab is the runnable example's code. The **Python** tab uses FastAPI with SQLAlchemy, and the **Node.js** tab uses NestJS with TypeORM.

`ResultService.record` handles redelivery first, then refuses anything it cannot trust, and only then stores a new version. A critical value creates its alert in the same transaction.

=== "Java"

    ```java
    @Transactional
    public Recorded record(RecordResult command) {
        Optional<LabResult> replay = results.findByMessageId(command.messageId());
        if (replay.isPresent()) {
            if (!replay.get().hasSameContent(command.value(), command.unit(), command.status())) {
                throw RuleViolationException.conflict("MESSAGE_ID_REUSED",
                        "Message " + command.messageId() + " was already used for a different result");
            }
            return new Recorded(replay.get(), false);
        }
        LabOrder order = orders.findByAccessionNumber(command.accessionNumber()).orElseThrow(() ->
                RuleViolationException.notFound("UNKNOWN_ACCESSION", "No specimen " + command.accessionNumber()));
        LabTest test = catalog.findById(order.getTestCode()).orElseThrow();
        if (!test.getUnit().equals(command.unit())) {
            throw RuleViolationException.invalid("UNIT_MISMATCH",
                    "%s is reported in %s, not %s".formatted(test.getName(), test.getUnit(), command.unit()));
        }
        order.acceptResult(command.status());

        ResultFlag flag = test.interpret(command.value());
        int version = results.countByOrderId(order.getId()) + 1;
        LabResult result = results.save(new LabResult(order.getId(), version, command.messageId(),
                command.value(), command.unit(), command.status(), flag, clock.instant()));
        events.publishEvent(new LabEvent.ResultRecorded(order.getId(), result.getId(), version,
                result.getStatus(), flag));
        if (flag.isCritical()) {
            CriticalAlert alert = alerts.save(new CriticalAlert(order.getId(), result.getId(),
                    result.getNumericValue(), clock.instant()));
            events.publishEvent(new LabEvent.CriticalResultRaised(order.getId(), alert.getId(),
                    order.getOrderedBy(), test.getName(), result.getNumericValue(), result.getUnit()));
        }
        return new Recorded(result, true);
    }
    ```

=== "Python"

    ```python
    def record(self, command: RecordResult) -> Recorded:
        with self.session.begin():
            replay = self.results.find_by_message_id(command.message_id)
            if replay:
                if not replay.has_same_content(command.value, command.unit, command.status):
                    raise RuleViolation.conflict(
                        "MESSAGE_ID_REUSED",
                        f"Message {command.message_id} was already used for a different result")
                return Recorded(replay, created=False)

            order = self.orders.find_by_accession_number(command.accession_number)
            if order is None:
                raise RuleViolation.not_found(
                    "UNKNOWN_ACCESSION", f"No specimen {command.accession_number}")
            test = self.session.get_one(LabTest, order.test_code)
            if test.unit != command.unit:
                raise RuleViolation.invalid(
                    "UNIT_MISMATCH", f"{test.name} is reported in {test.unit}, not {command.unit}")
            order.accept_result(command.status)

            flag = test.interpret(command.value)  # Decimal, never float
            result = LabResult(
                order_id=order.id, result_version=self.results.count_by_order_id(order.id) + 1,
                message_id=command.message_id, numeric_value=command.value, unit=command.unit,
                status=command.status, flag=flag, reported_at=self.clock.now())
            self.session.add(result)
            self.session.flush()  # assigns result.id
            self.events.publish(ResultRecorded(
                order.id, result.id, result.result_version, result.status, flag))
            if flag.is_critical:
                alert = CriticalAlert(
                    order_id=order.id, result_id=result.id,
                    critical_value=result.numeric_value, raised_at=self.clock.now())
                self.session.add(alert)
                self.session.flush()
                self.events.publish(CriticalResultRaised(
                    order.id, alert.id, order.ordered_by, test.name, result.numeric_value, result.unit))
            return Recorded(result, created=True)
    ```

=== "Node.js"

    ```typescript
    async record(command: RecordResult): Promise<Recorded> {
      return this.dataSource.transaction(async (tx) => {
        const replay = await tx.findOneBy(LabResult, { messageId: command.messageId });
        if (replay) {
          if (!replay.hasSameContent(command.value, command.unit, command.status)) {
            throw RuleViolation.conflict('MESSAGE_ID_REUSED',
              `Message ${command.messageId} was already used for a different result`);
          }
          return { result: replay, created: false };
        }
        const order = await this.orders.findByAccessionNumber(tx, command.accessionNumber);
        if (!order) {
          throw RuleViolation.notFound('UNKNOWN_ACCESSION', `No specimen ${command.accessionNumber}`);
        }
        const test = await tx.findOneByOrFail(LabTest, { code: order.testCode });
        if (test.unit !== command.unit) {
          throw RuleViolation.invalid('UNIT_MISMATCH',
            `${test.name} is reported in ${test.unit}, not ${command.unit}`);
        }
        order.acceptResult(command.status);
        await tx.save(order);

        const flag = test.interpret(command.value); // Decimal from decimal.js, never number
        const resultVersion = (await tx.countBy(LabResult, { orderId: order.id })) + 1;
        const result = await tx.save(tx.create(LabResult, {
          orderId: order.id, resultVersion, messageId: command.messageId,
          numericValue: command.value, unit: command.unit, status: command.status,
          flag, reportedAt: this.clock.now(),
        }));
        await this.events.publish(tx, new ResultRecorded(
          order.id, result.id, resultVersion, result.status, flag));
        if (isCritical(flag)) {
          const alert = await tx.save(tx.create(CriticalAlert, {
            orderId: order.id, resultId: result.id,
            criticalValue: result.numericValue, raisedAt: this.clock.now(),
          }));
          await this.events.publish(tx, new CriticalResultRaised(
            order.id, alert.id, order.orderedBy, test.name, result.numericValue, result.unit));
        }
        return { result, created: true };
      });
    }
    ```

In all three versions, looking up an order by accession number also increases the order's version number. If a clinician reviews the order at the same moment, one of the two requests fails with `409` and must be retried.

The endpoint returns `201` for a new result and `200` for a repeated message:

=== "Java"

    ```java
    @PostMapping("/lab-results")
    public ResponseEntity<ResultResponse> record(@Valid @RequestBody ResultRequest body) {
        Recorded recorded = resultService.record(new RecordResult(body.messageId(), body.accessionNumber(),
                body.status(), body.value(), body.unit()));
        return ResponseEntity.status(recorded.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ResultResponse.from(recorded.result()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/lab-results", response_model=ResultResponse)
    def record(body: ResultRequest, response: Response,
               service: ResultService = Depends(get_result_service)):
        recorded = service.record(RecordResult(
            body.message_id, body.accession_number, body.status, body.value, body.unit))
        response.status_code = 201 if recorded.created else 200
        return ResultResponse.from_result(recorded.result)
    ```

=== "Node.js"

    ```typescript
    @Post('lab-results')
    async record(@Body() body: ResultRequest,
                 @Res({ passthrough: true }) res: Response): Promise<ResultResponse> {
      const recorded = await this.resultService.record({
        messageId: body.messageId, accessionNumber: body.accessionNumber,
        status: body.status, value: body.value, unit: body.unit,
      });
      res.status(recorded.created ? 201 : 200);
      return ResultResponse.from(recorded.result);
    }
    ```

Full source: [`ResultService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/healthcare/lab-orders-and-results/src/main/java/com/dke/healthcare/lab_orders_and_results/service/ResultService.java) and [`LabController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/healthcare/lab-orders-and-results/src/main/java/com/dke/healthcare/lab_orders_and_results/api/LabController.java).

## Frontend Screen

The clinician's result screen shows the current value, any history, and the critical alert that blocks the sign-off. The person has to type the value they heard; the screen does not fill it in.

```tsx
import { useCallback, useEffect, useState } from "react";

type Result = { id: number; version: number; status: string; value: number; unit: string; flag: string };
type Alert = { id: number; value: number; open: boolean; acknowledgedBy: string | null };
type Detail = { order: { id: string; status: string }; results: Result[]; alerts: Alert[] };

export function ResultReview({ orderId, user }: { orderId: string; user: string }) {
  const [detail, setDetail] = useState<Detail | null>(null);
  const [readBack, setReadBack] = useState("");
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    const res = await fetch(`/api/lab-orders/${orderId}`);
    if (res.ok) setDetail(await res.json());
    else setError("Could not load the order.");
  }, [orderId]);

  useEffect(() => { void load(); }, [load]);

  async function send(path: string, body: object) {
    setError("");
    const res = await fetch(path, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    if (!res.ok) setError((await res.json()).detail ?? "Request failed.");
    setReadBack("");
    await load();
  }

  if (!detail) return <p role="status">{error || "Loading…"}</p>;
  const [current, ...history] = detail.results;
  const openAlert = detail.alerts.find((a) => a.open);

  return (
    <section aria-label={`Result for order ${orderId}`}>
      {current ? (
        <p>
          <strong>{current.value} {current.unit}</strong> {current.flag.replace("_", " ")} ({current.status})
        </p>
      ) : <p>No result yet.</p>}

      {history.length > 0 && (
        <details>
          <summary>Earlier versions</summary>
          <ul>{history.map((r) => <li key={r.id}>v{r.version}: {r.value} {r.unit} ({r.status})</li>)}</ul>
        </details>
      )}

      {openAlert && (
        <form onSubmit={(e) => {
          e.preventDefault();
          void send(`/api/critical-alerts/${openAlert.id}/acknowledgement`,
            { acknowledgedBy: user, readBackValue: readBack });
        }}>
          <label>
            Critical value: type the value to confirm
            <input required inputMode="decimal" value={readBack} onChange={(e) => setReadBack(e.target.value)} />
          </label>
          <button>Acknowledge</button>
        </form>
      )}

      <button disabled={detail.order.status !== "RESULTED" || !!openAlert}
              onClick={() => void send(`/api/lab-orders/${orderId}/review`, { reviewedBy: user })}>
        Sign off
      </button>
      {error && <p role="alert">{error}</p>}
    </section>
  );
}
```

The disabled button is only a convenience. The server enforces the rule. In production, the server takes the user from the session, not from the request body.

## Cloud Deployment

- **Amazon EKS** runs the services across several Availability Zones.
- **Amazon RDS for PostgreSQL** (Multi-AZ) stores orders, results and alerts.
- **Amazon MSK** runs Kafka. An outbox relay publishes the events.
- **Amazon S3** keeps raw inbound messages, encrypted and with a retention policy.
- **AWS Direct Connect or VPN** links hospital networks and laboratory systems.

```hcl
resource "aws_db_instance" "lab" {
  identifier                      = "lab-orders"
  engine                          = "postgres"
  engine_version                  = "16"
  instance_class                  = "db.r6g.large"
  allocated_storage               = 200
  db_name                         = "lab"
  username                        = "lab_admin"
  manage_master_user_password     = true # kept in Secrets Manager
  multi_az                        = true
  storage_encrypted               = true
  kms_key_id                      = aws_kms_key.lab.arn
  db_subnet_group_name            = aws_db_subnet_group.private.name
  vpc_security_group_ids          = [aws_security_group.lab_db.id]
  backup_retention_period         = 35
  deletion_protection             = true
  enabled_cloudwatch_logs_exports = ["postgresql"]
}
```

- **Security.** Encrypt data in transit and at rest, give each pod its own IAM role, and keep the database in private subnets. In the United States, sign a Business Associate Addendum with AWS and use HIPAA-eligible services for patient data.
- **Scaling.** Results arrive in waves, often after morning collection rounds. Scale API pods on request load and consumers on lag. Give `lab.result.critical` its own consumer group so a backlog elsewhere cannot delay it.
- **Observability.** Use OpenTelemetry traces from inbound message to page, exported to CloudWatch and X-Ray. Alarm on unacknowledged critical alerts by age, refused messages, outbox age, and silence from an interface that normally sends traffic. Do not put names or values in spans and logs.

## Non-Functional Requirements

The targets below are examples. Agree on real ones with the laboratory and clinical leaders.

| Area | Expectation | How the design meets it |
|---|---|---|
| Availability | 99.95% for results; paper downtime procedure | Multi-AZ, independent consumers, interface engine queues messages during an outage |
| Latency | Result visible in seconds; critical page sent within a minute | Small transaction, dedicated topic and consumer group |
| Consistency | No review while an alert is open; no lost correction | One database transaction, version check on the order |
| Durability | No accepted result is lost | Acknowledge the sender only after commit; raw messages kept in S3 |
| Audit | Who ordered, collected, acknowledged, reviewed and viewed | Insert-only results, stored alerts, access log for each view |
| Retention | Set by country, state and test type | Policy per record type, legal hold support |
| Privacy | Smallest necessary access | Role and patient-relationship checks; IDs instead of values in most events |

The example does not implement sign-in, access logs or the outbox.

## Runnable Example

The example implements the flow on this page for single numeric tests: place an order with a duplicate check, collect with a patient match, receive or reject the specimen, record versioned results, acknowledge critical values, and review. It uses an in-memory H2 database, and Spring events replace Kafka. Four tests and two orders are seeded, so you can send a result at once.

Source: [`examples/healthcare/lab-orders-and-results`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/lab-orders-and-results)

```bash
cd examples/healthcare/lab-orders-and-results
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # build and tests
```

Send a critical potassium result for the seeded specimen:

```bash
curl -s -X POST localhost:8080/api/lab-results -H 'Content-Type: application/json' \
  -d '{"messageId":"LIS-7001","accessionNumber":"ACC-1002","status":"FINAL","value":6.8,"unit":"mmol/L"}'
```

```json
{"id":2,"orderId":"LO-1002","version":1,"status":"FINAL","value":6.8,"unit":"mmol/L","flag":"CRITICAL_HIGH"}
```

Then try to sign it off without acknowledging the alert. The response is `409 Conflict`:

```bash
curl -s -X POST localhost:8080/api/lab-orders/LO-1002/review -H 'Content-Type: application/json' \
  -d '{"reviewedBy":"dr.okafor"}'
```

```json
{"type":"about:blank","title":"Conflict","status":409,
 "detail":"Acknowledge the critical value before reviewing order LO-1002",
 "instance":"/api/lab-orders/LO-1002/review","code":"CRITICAL_NOT_ACKNOWLEDGED"}
```

| Class | Package | Responsibility |
|---|---|---|
| `LabOrder`, `OrderStatus` | `domain` | The order and its legal transitions |
| `LabTest`, `ResultFlag` | `domain` | Catalog entry; compares a value with reference and critical limits |
| `LabResult`, `ResultStatus` | `domain` | One immutable version of a result |
| `CriticalAlert` | `domain` | Critical value waiting for read-back and acknowledgement |
| `LabEvent`, `RuleViolationException` | `domain` | Event records with topic names; rule failures with a stable code |
| `LabOrderRepository`, `LabTestRepository`, `LabResultRepository`, `CriticalAlertRepository` | `repository` | Spring Data JPA access |
| `OrderService` | `service` | Place, collect, receive or reject, cancel |
| `ResultService` | `service` | Record results, raise and acknowledge critical alerts, review |
| `LabController`, `ApiModels`, `ApiExceptionHandler` | `api` | REST endpoints, bodies, `ProblemDetail` errors |
| `CriticalValueNotifier`, `StubCriticalValueNotifier` | `integration` | Port to the paging system, and its stub |
| `LabEventListeners` | `integration` | Stand-ins for the Kafka consumers, run after commit |
| `ClockConfig` | `integration` | Injectable clock |

## UML Diagrams

### Class Diagram

`LabController` delegates changes to two services. `LabOrder` protects its own lifecycle, `LabTest` interprets values, and `CriticalAlert` checks the read-back.

```mermaid
classDiagram
    class LabController {
        +place(body) OrderResponse
        +order(id) OrderDetailResponse
        +forPatient(patientId) List~OrderResponse~
        +cancel(id) OrderResponse
        +collect(id, body) OrderResponse
        +receive(accessionNumber) OrderResponse
        +record(body) ResponseEntity~ResultResponse~
        +acknowledge(id, body) AlertResponse
        +review(id, body) OrderDetailResponse
    }
    class ApiExceptionHandler {
        ~ruleViolation(ex) ProblemDetail
        ~concurrentChange(ex) ProblemDetail
    }
    class OrderService {
        +place(command) LabOrder
        +collect(orderId, scannedPatientId, collectedAt) LabOrder
        +receive(accessionNumber) LabOrder
        +cancel(orderId) LabOrder
        -rejectDuplicate(command, test)
    }
    class ResultService {
        +record(command) Recorded
        +acknowledge(alertId, person, readBackValue) CriticalAlert
        +review(orderId, clinician) OrderView
        +view(orderId) OrderView
    }
    class LabOrder {
        -String id
        -String placerOrderNumber
        -String patientId
        -OrderStatus status
        -String accessionNumber
        +collect(accessionNumber, collectedAt)
        +receive(receivedAt)
        +rejectSpecimen(reason)
        +acceptResult(incoming)
        +review(clinician)
        +cancel()
    }
    class LabTest {
        -String code
        -String unit
        -BigDecimal criticalLow
        -BigDecimal criticalHigh
        +interpret(value) ResultFlag
    }
    class LabResult {
        -String orderId
        -int resultVersion
        -String messageId
        -BigDecimal numericValue
        +hasSameContent(value, unit, status) boolean
    }
    class CriticalAlert {
        -String orderId
        -BigDecimal criticalValue
        -String acknowledgedBy
        +acknowledge(person, readBackValue, now)
        +isOpen() boolean
    }
    class OrderStatus {
        <<enumeration>>
        PLACED
        COLLECTED
        IN_PROCESS
        RESULTED
        REVIEWED
        CANCELLED
        +next() Set~OrderStatus~
        +isOpen() boolean
    }
    class ResultStatus {
        <<enumeration>>
        PRELIMINARY
        FINAL
        CORRECTED
    }
    class ResultFlag {
        <<enumeration>>
        CRITICAL_LOW
        LOW
        NORMAL
        HIGH
        CRITICAL_HIGH
        +isCritical() boolean
    }
    class LabEvent {
        <<interface>>
        +topic() String
        +orderId() String
    }
    class CriticalResultRaised {
        <<record>>
    }
    class LabOrderRepository {
        <<interface>>
    }
    class LabTestRepository {
        <<interface>>
    }
    class LabResultRepository {
        <<interface>>
    }
    class CriticalAlertRepository {
        <<interface>>
    }
    class LabEventListeners {
        +onCriticalResult(event)
        +onAnyEvent(event)
    }
    class CriticalValueNotifier {
        <<interface>>
        +notifyClinician(event)
    }
    class StubCriticalValueNotifier {
        +sent() List~CriticalResultRaised~
    }
    LabController --> OrderService
    LabController --> ResultService
    LabController --> LabOrderRepository
    OrderService --> LabOrderRepository
    OrderService --> LabTestRepository
    ResultService --> LabOrderRepository
    ResultService --> LabTestRepository
    ResultService --> LabResultRepository
    ResultService --> CriticalAlertRepository
    LabOrderRepository ..> LabOrder
    LabTestRepository ..> LabTest
    LabResultRepository ..> LabResult
    CriticalAlertRepository ..> CriticalAlert
    LabOrder --> OrderStatus
    LabTest ..> ResultFlag
    LabResult --> ResultStatus
    LabResult --> ResultFlag
    OrderService ..> LabEvent : publishes
    ResultService ..> LabEvent : publishes
    LabEvent <|.. CriticalResultRaised
    LabEventListeners ..> LabEvent : listens
    LabEventListeners --> CriticalValueNotifier
    CriticalValueNotifier <|.. StubCriticalValueNotifier
```

The diagram shows one event record; the other eight also implement `LabEvent`.

### Sequence Diagram (control flow)

This follows `POST /api/lab-results`. The listener runs only after the commit, so nobody is paged about a result that was rolled back.

```mermaid
sequenceDiagram
    participant Client
    participant LabController
    participant ResultService
    participant Repos as Repositories
    participant LabOrder
    participant LabTest
    participant Publisher as ApplicationEventPublisher
    participant LabEventListeners
    participant Notifier as CriticalValueNotifier
    Client->>LabController: POST /api/lab-results
    LabController->>ResultService: record(command)
    ResultService->>Repos: findByMessageId(messageId)
    Repos-->>ResultService: empty
    ResultService->>Repos: findByAccessionNumber(accessionNumber)
    Repos-->>ResultService: order
    ResultService->>Repos: findById(testCode)
    Repos-->>ResultService: test
    alt Unit does not match the catalog
        ResultService-->>LabController: RuleViolationException UNIT_MISMATCH
        LabController-->>Client: 422 ProblemDetail from ApiExceptionHandler
    else Unit matches
        ResultService->>LabOrder: acceptResult(FINAL)
        ResultService->>LabTest: interpret(value)
        LabTest-->>ResultService: CRITICAL_HIGH
        ResultService->>Repos: save(LabResult)
        ResultService->>Publisher: publishEvent(ResultRecorded)
        ResultService->>Repos: save(CriticalAlert)
        ResultService->>Publisher: publishEvent(CriticalResultRaised)
        Note over ResultService,Publisher: Transaction commits
        Publisher->>LabEventListeners: onCriticalResult(event)
        LabEventListeners->>Notifier: notifyClinician(event)
        ResultService-->>LabController: Recorded with created true
        LabController-->>Client: 201 ResultResponse
    end
```

### State Diagram

These are the transitions in `OrderStatus.next()`. A preliminary result does not change the state, and neither does a correction while the order is still `RESULTED`.

```mermaid
stateDiagram-v2
    [*] --> PLACED : place
    PLACED --> COLLECTED : collect
    PLACED --> CANCELLED : cancel
    COLLECTED --> IN_PROCESS : receive
    COLLECTED --> PLACED : rejectSpecimen
    IN_PROCESS --> RESULTED : acceptResult FINAL
    RESULTED --> REVIEWED : review
    REVIEWED --> RESULTED : acceptResult CORRECTED
    CANCELLED --> [*]
```

### Activity Diagram

The decisions inside `ResultService.record`, in the order the code makes them.

```mermaid
flowchart TD
    A(["record(command)"]) --> B{"Message ID seen before?"}
    B -->|Yes| C{"Same content?"}
    C -->|Yes| D(["Return first result, created = false"])
    C -->|No| E["409 MESSAGE_ID_REUSED"]
    B -->|No| F{"Accession number known?"}
    F -->|No| G["404 UNKNOWN_ACCESSION"]
    F -->|Yes| H{"Unit matches catalog?"}
    H -->|No| I["422 UNIT_MISMATCH"]
    H -->|Yes| J{"Result status allowed for order status?"}
    J -->|No| K["409 RESULT_NOT_ALLOWED"]
    J -->|Yes| L["Interpret value and save new version"]
    L --> M["Publish ResultRecorded"]
    M --> N{"Critical flag?"}
    N -->|Yes| O["Save CriticalAlert and publish CriticalResultRaised"]
    N -->|No| P(["Return result, created = true"])
    O --> P
```

## AI Opportunities

| Use case | Data it needs | Main risk or control |
|---|---|---|
| **Wrong-patient detection.** Flag a result that does not fit the patient's earlier values. | Result history, collection data, confirmed mix-ups | False alarms delay care. Send flags to a technologist; never change or hide a result automatically. |
| **Duplicate and test-choice advice.** Suggest that a test is unneeded or that another fits better. | Orders, diagnoses, guidelines, override reasons | Biased past ordering patterns. Show the reason, let the clinician decide, and check results by patient group. |
| **Plain-language explanations for patients.** An LLM drafts an explanation of a result. | Released result, reference range, approved education text | Wrong or alarming text. Ground it in approved content, exclude sensitive results at first, and require clinician review where policy says so. |
| **Mapping local test codes to LOINC.** Suggest codes for a new laboratory. | Local names, units, specimen types, LOINC table | A plausible but wrong code corrupts trends. A person approves each mapping. |
| **Turnaround prediction.** Warn that a specimen will probably be late. | Time stamps, workload, staffing, courier data | Predictions drift when work changes. Monitor accuracy and use it only for planning. |

Software that influences diagnosis or treatment may be regulated as a medical device. This depends on its function and the country, so involve regulatory experts early. Send patient data to a model provider only under a suitable agreement.

## Common Pitfalls

- **Updating a result in place.** Insert a new version. The old value is evidence of what the clinician saw.
- **Treating "page sent" as "clinician informed".** Track acknowledgement and escalate when it is missing.
- **Hard-coding reference ranges.** They depend on laboratory, method and patient. Store the range or flag used with each result.
- **Using floating-point numbers.** Use decimals. Also keep the number of decimal places reported, because it can carry meaning: 5.0 and 5 are not the same precision.
- **Assuming every result is a number.** Expect `<0.01`, `Positive`, `See comment` and long text. The example leaves these out on purpose.
- **Converting units silently.** Refuse and investigate, or convert only through a reviewed table for that analyte.
- **Matching patients by name.** Use verified identifiers and send uncertain matches to a person.
- **Closing the order when a specimen is rejected.** The clinician still needs the test.
- **Trusting message order.** Interfaces retry and replay. Check the order's state and version.
- **Dropping messages you cannot process.** Put them in a work queue that somebody owns.

## Interview Questions

### Junior

**1. What is the difference between an order, a specimen and a result?**
The order is the clinician's request. The specimen is the material collected for it. The result is the laboratory's answer. One order can need several specimens, for example after a rejection, and can have several result versions.

**2. Why is a corrected result stored as a new row?**
Someone may have treated the patient based on the first value. Both versions, with their times, are needed for care, audit and legal reasons.

**3. The laboratory system sends the same result twice. What should happen?**
The second message has the same message ID, so the service returns the stored result. It creates no new version and sends no second page.

### Mid-Level

**1. How do you stop a clinician from signing off while a new critical result is being saved?**
Check for open alerts inside the review transaction, and make both operations change the order's version. If they overlap, one fails and is retried. A check in the user interface alone is not enough.

**2. Should the duplicate check block the order?**
It should stop the order and allow an override with a recorded reason. Repeating a test can be correct, for example to watch a changing value. A partial unique index covers simultaneous requests, and override reasons show whether the interval is set well.

**3. A preliminary result arrives after the final one. What do you do?**
Refuse it as a normal result, because the final one is newer in meaning. Keep the message and make it visible to support staff. Do not decide by arrival time alone.

### Senior / Architect

**1. Design critical value notification so that no alert is lost.**
Key points: save the alert in the same transaction as the result; use an outbox; keep a consumer group only for critical alerts; use `alertId` for idempotency; escalate on a durable timer through an on-call schedule; alarm on the age of open alerts from the database, independent of Kafka; define a manual phone procedure; and test the complete path regularly.

**2. You must connect 40 hospitals with different EHR and laboratory systems. How?**
Key points: an interface engine with one internal model; configuration for each site instead of code branches; LOINC and UCUM mapping with an owner; raw message storage and replay; a work queue for errors; conformance tests before go-live; monitoring for silent interfaces; and HL7 v2 and FHIR side by side for years.

**3. Should results be released to patients at once?**
Key points: law and policy differ by place, and US information blocking rules matter; make release a configurable policy by test type and jurisdiction, with recorded exceptions; let patients choose how they are notified; handle proxy access and teenagers' privacy; show corrections clearly; and separate "available to the patient" from "reviewed by the clinician".

## Further Learning

- HL7 v2 order and result messages (`OML`, `ORM`, `ORU`)
- HL7 FHIR resources: `ServiceRequest`, `Specimen`, `Observation`, `DiagnosticReport`
- LOINC, UCUM and SNOMED CT
- CLIA regulations for laboratories in the United States
- ISO 15189, the quality standard for medical laboratories
- IHE Laboratory Testing Workflow (LTW) profile
- HIPAA Privacy and Security Rules, and the 21st Century Cures Act information blocking rules
- Transactional outbox and idempotent consumer patterns

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
