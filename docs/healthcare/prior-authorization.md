---
title: "Prior Authorization"
domain: "Healthcare"
generated: '2026-12-18'
author: dhulipalla599
reviewer: naveenks720
example: examples/healthcare/prior-authorization
---

# Prior Authorization

> **Domain:** Healthcare · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 18, 2026

> **Runnable code:** [`examples/healthcare/prior-authorization`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/prior-authorization)

## Explain It Like I'm Five

Imagine you want to go on a special school trip, and the trip costs your parents money. Before you go, your teacher sends a permission slip home, and your parents read it and decide "yes" or "not yet, tell us more". If you go without the signed slip, your parents might not pay for the trip. Some trips, like walking to the library, don't need a slip at all. And if the trip is tomorrow, your parents have to answer quickly.

Prior authorization is that permission slip: a doctor asks the patient's health plan "will you pay for this treatment?" before the treatment happens, and the plan must answer within a set time.

## Business Overview

**Prior authorization** (also called pre-authorization, pre-certification or "PA") is a utilization-management process in which a healthcare provider must get approval from a patient's health plan (the **payer**) before delivering certain services, procedures, drugs or equipment, as a condition of the payer covering them. If the provider skips it for a service that requires it, the later claim is usually denied, and in many contracts the provider cannot bill the patient for it either.

Why each side cares:

| Concern | Payer (health plan) | Provider (hospital, clinic) | Patient |
|---|---|---|---|
| Money | Controls spend on high-cost, high-variation services (advanced imaging, specialty drugs, elective surgery, therapy visits) | No auth means a denied claim and lost revenue | Surprise bills or delayed care |
| Risk | Avoids paying for care that does not meet medical-necessity criteria | Staff time; write-offs | Clinical harm from delay |
| Regulation | Must meet decision timeframes and notice rules set by regulators | Must document medical necessity | Has appeal rights |
| Experience | Prior auth is one of the top provider complaints about payers | "Prior auth burden" drives staffing costs | Waiting is stressful |

**Regulation varies by market.** In the United States, timeframes and notice rules depend on the line of business: Medicare Advantage, Medicaid and CHIP follow federal rules, commercial plans follow state law and ERISA rules, and many states have their own prior-auth statutes (some include "gold-carding" exemptions for providers with high approval rates). The CMS Interoperability and Prior Authorization Final Rule (CMS-0057-F) requires Medicare Advantage, Medicaid and CHIP payers covered by the rule to decide within 72 hours for expedited and 7 calendar days for standard requests (from January 2026), to give a specific reason for denials, and to offer a FHIR-based Prior Authorization API (from January 2027). Outside the US, private insurers and some public schemes use similar pre-approval steps, but with their own rules; never assume one universal timer.

**Where it sits in the value chain:**

```mermaid
flowchart LR
    A["Registration and eligibility"] --> B["Order or referral"]
    B --> C["Prior authorization"]
    C --> D["Scheduling"]
    D --> E["Service delivered"]
    E --> F["Claim submitted"]
    F --> G["Claim adjudication (checks auth number)"]
    G --> H["Payment or denial and appeal"]
```

Prior authorization sits between **eligibility verification** and **scheduling** on the provider side, and its output, the **authorization number**, is checked again by the payer's claims system weeks later. That makes it a revenue-cycle control as much as a clinical one.

## Real-World Example

**Northbrook Family Neurology** (a fictional clinic) sees **Elena Vasquez**, a 41-year-old member of **Harborview Health Plan** (a fictional payer), for frequent migraines that have changed in pattern. Dr. Samuel Lee orders an MRI of the brain without contrast (CPT 70551).

1. **Does it need auth?** When Dr. Lee signs the order in the EHR, a coverage-requirements check against Harborview's rules says: "70551 requires prior authorization for this plan."
2. **Eligibility.** The clinic's PA coordinator, Ravi Mehta, confirms Elena's coverage is active for the planned service date, January 10, 2027.
3. **Submission.** Ravi submits the request electronically: member ID, Dr. Lee's NPI, CPT 70551, ICD-10-CM G43.909 (migraine), 1 unit, service date, urgency "standard". The EHR attaches a unique request key so a network retry won't create a second case.
4. **Auto-adjudication.** Harborview's rules engine checks the request against its MRI policy. Migraine with a 1-unit MRI meets the criteria, so the system approves it instantly and returns authorization number **AUTH-C99C0AD7**, valid for the service date range.
5. **Notification.** The decision flows back to the EHR; Ravi schedules the MRI and the auth number is stored on the appointment.
6. **The other path.** The same day, another Harborview member at a different clinic asks for the same MRI with a diagnosis of dizziness (R42). It does not meet auto-approval criteria, so it is **pended** for clinical review. Nurse reviewer Grace Okafor and the plan's medical director review the notes. If they deny, the letter must name a specific reason (for example "no red-flag symptoms documented") and explain appeal rights; the ordering physician may request a **peer-to-peer** discussion.
7. **Claim.** After the MRI, the imaging centre bills Harborview with the auth number on the claim. The claims system matches it to the approved service, units and dates, and pays.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Patient / member | Timely care, a clear answer, no surprise bill | Treatment delayed or abandoned; denial they don't understand |
| Ordering provider (physician) | Fast approval with minimal paperwork | Time lost to forms and phone calls; care delayed |
| PA coordinator (provider staff) | One place to submit, track and attach documents | Missed auth leading to a denied claim; chasing faxes |
| Payer intake system / auto-adjudication | Complete, structured requests | Garbage data, duplicates, missing clinical info |
| Clinical reviewer (nurse, pharmacist) | A prioritised queue with all evidence in one view | Missing a deadline; inconsistent decisions |
| Medical director (physician reviewer) | Escalated cases with context; peer-to-peer scheduling | Wrongful denial, legal and regulatory exposure |
| Payer compliance team | Evidence that timeframes and notice rules were met | Regulatory audits, fines, bad star ratings |
| Claims adjudication (payer) | Reliable auth numbers to match against claims | Paying for unapproved services or wrongly denying approved ones |

## Use Case Diagram

```mermaid
flowchart LR
    coordinator["👤 PA coordinator"]
    physician["👤 Ordering provider"]
    reviewer["👤 Clinical reviewer"]
    director["👤 Medical director"]
    claims["👤 Claims adjudication"]
    member["👤 Patient / member"]

    subgraph PAS["Prior Authorization System"]
        uc1(["Check if auth is required"])
        uc2(["Submit PA request"])
        uc3(["Verify member eligibility"])
        uc4(["Auto-adjudicate against policy"])
        uc5(["Review pended request"])
        uc6(["Deny with specific reason"])
        uc7(["Request peer-to-peer"])
        uc8(["Track request status"])
        uc9(["Validate auth on claim"])
    end

    physician --> uc1
    coordinator --> uc2
    coordinator --> uc8
    member --> uc8
    reviewer --> uc5
    director --> uc6
    physician --> uc7
    claims --> uc9
    uc2 -.->|include| uc3
    uc2 -.->|include| uc4
    uc6 -.->|extend| uc5
    uc7 -.->|extend| uc6
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Check if auth is required | Ordering provider | Know at order time whether PA is needed | No unnecessary requests; no missed ones |
| Submit PA request | PA coordinator | Ask the payer to approve a service | Request accepted, decision clock starts |
| Verify member eligibility | PA coordinator (via system) | Confirm coverage on the service date | Ineligible requests rejected up front |
| Auto-adjudicate against policy | Payer system | Approve clear-cut requests instantly | Approved with an authorization number |
| Review pended request | Clinical reviewer | Decide requests outside automatic criteria | Decision recorded before the deadline |
| Deny with specific reason | Medical director | Issue a defensible adverse determination | Denial with reason and appeal rights sent |
| Request peer-to-peer | Ordering provider | Discuss a denial physician-to-physician | Decision upheld or overturned with notes |
| Track request status | PA coordinator, Patient | See where the request is | Care is scheduled when approved |
| Validate auth on claim | Claims adjudication | Match a claim to an approved auth | Claim paid for the approved service and units |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Prior authorization (PA) | Approval from the health plan before a service is delivered, as a condition of coverage |
| Utilization management (UM) | The payer function that reviews whether care is medically necessary and appropriately used |
| Medical necessity criteria | The documented clinical rules a payer uses to decide (in-house or licensed criteria sets) |
| Authorization number | The ID the payer issues on approval; it goes on the claim |
| Pended | Not yet decided; waiting for clinical review or more information |
| Adverse determination | A denial (full or partial) based on medical necessity |
| Expedited vs standard | Urgent requests where waiting could seriously harm the patient get a shorter decision clock |
| Peer-to-peer | A call between the ordering physician and the payer's physician reviewer about a case |
| Retro authorization | Approval requested after the service was delivered (allowed only in limited situations) |
| Concurrent review | Ongoing authorization during an inpatient stay or course of therapy |
| X12 278 | The HIPAA standard EDI transaction for health care services review (prior auth) in the US |
| Da Vinci CRD / DTR / PAS | HL7 FHIR implementation guides for discovering requirements, collecting documentation and submitting prior auth |
| Gold carding | Exempting providers with consistently high approval rates from PA (some US states mandate it) |

## Process Flow

The provider's EHR (or a coordinator) first discovers whether the ordered service needs authorization. If it does, the coordinator confirms eligibility and submits a request with the codes, units, dates, urgency and supporting documentation. The payer validates it, starts the decision clock based on urgency, and runs automatic criteria. Clear-cut requests are approved immediately with an authorization number; everything else is pended for a nurse or pharmacist reviewer, who may ask for more information or escalate to a physician. Only clinicians issue medical-necessity denials, and every denial carries a specific reason and appeal rights. The decision goes back to the provider, the service is scheduled (or appealed), and the claims system later checks the auth number.

```mermaid
flowchart TD
    A["Provider orders service"] --> B{"PA required for this code and plan?"}
    B -- No --> S["Schedule service"]
    B -- Yes --> C{"Member eligible on service date?"}
    C -- No --> X1["Reject: not eligible, fix coverage first"]
    C -- Yes --> D["Submit PA request with idempotency key"]
    D --> E{"Duplicate key?"}
    E -- Yes --> R["Return original request"]
    E -- No --> F["Start decision clock: 72h expedited, 7 days standard"]
    F --> G{"Meets auto-approval criteria?"}
    G -- Yes --> H["Approve and issue authorization number"]
    G -- No --> I["Pend for clinical review"]
    I --> J{"Enough clinical information?"}
    J -- No --> K["Request more info from provider"]
    K --> J
    J -- Yes --> L{"Reviewer decision"}
    L -- Approve --> H
    L -- Deny --> M["Physician reviewer denies with specific reason"]
    M --> N["Send denial notice and appeal rights"]
    N --> O{"Peer-to-peer or appeal?"}
    O -- Overturned --> H
    O -- Upheld --> P["Patient and provider decide next step"]
    H --> Q["Notify provider"]
    Q --> S
    I --> T{"Deadline near?"}
    T -- Yes --> U["Escalate in queue and alert supervisor"]
```

```mermaid
sequenceDiagram
    participant EHR as Provider EHR
    participant GW as Payer API Gateway
    participant PA as Prior Auth Service
    participant ELIG as Eligibility Service
    participant RULES as Policy Rules
    participant BUS as Kafka
    participant NOTIFY as Provider Notification
    EHR->>GW: Submit PA request (Idempotency-Key)
    GW->>PA: Forward authenticated request
    PA->>ELIG: Is member covered on service date?
    ELIG-->>PA: Covered
    PA->>RULES: Evaluate service, diagnosis, units
    RULES-->>PA: Meets criteria
    PA->>PA: Approve, issue authorization number
    PA->>BUS: prior-auth.submitted
    PA->>BUS: prior-auth.decided (APPROVED)
    PA-->>EHR: 201 Created with auth number
    BUS->>NOTIFY: prior-auth.decided
    NOTIFY-->>EHR: Decision delivered to provider inbox
```

## Business Rules and Edge Cases

- **The decision clock starts at receipt, not at review.** Deadlines are measured from when the payer received the request, in calendar time (hours for expedited). Store `submittedAt` and `decisionDueAt` in UTC and compute queue priority from `decisionDueAt`. Different lines of business and jurisdictions use different clocks; make windows configuration, not constants.
- **Pending for "more info" does not always pause the clock.** Whether and how a request for additional information extends the deadline depends on the regulation and plan. Don't build a "pause timer" button without compliance sign-off.
- **Automation may approve, never deny.** Medical-necessity denials generally require review by a qualified clinician, and regulators scrutinise algorithm-driven denials. Encode this in the state machine (no `SUBMITTED -> DENIED` path), not just in the UI.
- **Denials need a specific reason.** "Not medically necessary" alone is not enough under many rules; capture structured reason codes plus free text, and the reviewer's identity.
- **Idempotency.** EHRs and clearinghouses retry. Without an idempotency key you get duplicate cases, double queue work and, worse, two auth numbers. Enforce uniqueness in the database and handle the race when two retries arrive at once.
- **Eligibility on the service date, not today.** A member covered today may not be covered on the scheduled date (plan year change, termination). Check against the service date, and re-check if the date moves.
- **Not every service needs auth.** Submitting for a service that doesn't need it wastes reviewer time; reject with a clear `AUTH_NOT_REQUIRED` so the provider can proceed.
- **Partial approvals.** A request for 24 therapy visits may be approved for 12. The approved units and date range, not the requested ones, must flow to claims.
- **Auth validity windows.** Approvals expire. A service delivered after the end date or above approved units will be denied at claim time.
- **Final means final.** An approved or denied request does not silently change; changes go through appeal, reopening or a new request, each with its own audit trail.
- **Partial failure.** The decision must be committed before the notification is sent, and the notification must be retried until delivered. Use an outbox so "decided but never told the provider" cannot happen.
- **PHI everywhere.** Requests carry diagnoses and clinical notes; logs, events and analytics must follow minimum-necessary rules.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Does this service need auth? | Coverage Requirements service (CRD) | `coverage_policy` | none |
| Member eligibility check | Eligibility adapter | external enrollment record | none |
| Submit PA request | Prior Auth service, `POST /api/prior-auths` | `prior_auth_request` | `prior-auth.submitted` |
| Supporting documents | Document service on S3 | `prior_auth_document` | `prior-auth.document-attached` |
| Auto-adjudication | Prior Auth service + policy rules | `coverage_policy`, `prior_auth_request` | `prior-auth.decided` (auto) |
| Clinical review queue | Reviewer workbench (React) + queue API | `prior_auth_request` where `status = PENDED` | none |
| Reviewer decision / denial | Prior Auth service, `POST /{id}/decision` | `prior_auth_request`, `prior_auth_audit` | `prior-auth.decided` |
| Notify provider | Notification service | `outbox_event` | consumes `prior-auth.decided` |
| Deadline monitoring | SLA monitor | `prior_auth_request.decision_due_at` | `prior-auth.sla-at-risk` |
| Claim matches auth | Claims adjudication | reads auth projection | consumes `prior-auth.decided` |

## Architecture

```mermaid
flowchart LR
    EHR["Provider EHR / portal"] --> APIGW["API Gateway (OAuth2)"]
    CH["Clearinghouse (X12 278)"] --> APIGW
    APIGW --> PAS["Prior Auth Service"]
    WB["Reviewer Workbench (React)"] --> PAS
    PAS --> PG[("PostgreSQL: requests, policies, audit, outbox")]
    PAS --> ELIG["Eligibility Service"]
    PAS --> DOCS["Document Service"]
    DOCS --> S3[("S3: clinical attachments")]
    PAS --> OUTBOX["Outbox relay"]
    OUTBOX --> KAFKA{{"Kafka: prior-auth.*"}}
    KAFKA --> NOTIF["Notification Service"]
    KAFKA --> SLA["SLA Monitor"]
    KAFKA --> CLAIMS["Claims Adjudication"]
    KAFKA --> ANALYTICS["UM Reporting"]
    NOTIF --> EHR
```

**Why these boundaries:**

- **Prior Auth Service** owns the request lifecycle, the decision clock and the decision itself. It is the only writer of `prior_auth_request`, so the state machine is enforced in one place.
- **Eligibility** is a separate, upstream domain (enrollment) with its own data and SLAs; PA only asks a yes/no question about a date.
- **Document Service** isolates large, sensitive attachments (clinical notes, images) from transactional data and lets you apply stricter access control and retention.
- **Notification, SLA monitoring, claims and reporting** react to events. They can be slow or down without blocking a decision, and new consumers can be added without touching PA.
- **The outbox relay** guarantees that every committed decision is published exactly once to Kafka from the service's point of view (consumers still deduplicate).

## Data Model

```sql
CREATE TABLE coverage_policy (
    service_code                text PRIMARY KEY,            -- CPT / HCPCS
    description                 text NOT NULL,
    auth_required               boolean NOT NULL,
    max_units                   integer NOT NULL,
    approved_diagnosis_prefixes text,                        -- simplified criteria
    effective_from              date NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE prior_auth_request (
    id                   uuid PRIMARY KEY,
    idempotency_key      text NOT NULL UNIQUE,
    member_id            text NOT NULL,
    provider_npi         char(10) NOT NULL,
    service_code         text NOT NULL REFERENCES coverage_policy(service_code),
    diagnosis_code       text NOT NULL,                      -- ICD-10-CM
    units                integer NOT NULL CHECK (units > 0),
    service_date         date NOT NULL,
    urgency              text NOT NULL CHECK (urgency IN ('STANDARD','EXPEDITED')),
    status               text NOT NULL CHECK (status IN ('SUBMITTED','PENDED','APPROVED','DENIED')),
    submitted_at         timestamptz NOT NULL,
    decision_due_at      timestamptz NOT NULL,
    decided_at           timestamptz,
    decided_by           text,
    decision_reason      text,
    authorization_number text UNIQUE,
    version              bigint NOT NULL DEFAULT 0,
    CHECK (status <> 'DENIED' OR (decided_by IS NOT NULL AND decision_reason IS NOT NULL))
);
CREATE INDEX ix_pa_queue ON prior_auth_request (status, decision_due_at);

CREATE TABLE prior_auth_document (
    id            uuid PRIMARY KEY,
    request_id    uuid NOT NULL REFERENCES prior_auth_request(id),
    s3_key        text NOT NULL,
    content_type  text NOT NULL,
    uploaded_at   timestamptz NOT NULL
);

CREATE TABLE prior_auth_audit (
    id           bigserial PRIMARY KEY,
    request_id   uuid NOT NULL REFERENCES prior_auth_request(id),
    from_status  text,
    to_status    text NOT NULL,
    actor        text NOT NULL,
    reason       text,
    occurred_at  timestamptz NOT NULL
);

CREATE TABLE outbox_event (
    id           uuid PRIMARY KEY,
    topic        text NOT NULL,
    aggregate_id uuid NOT NULL,
    payload      jsonb NOT NULL,
    created_at   timestamptz NOT NULL,
    published_at timestamptz
);
```

The runnable example implements `coverage_policy` and `prior_auth_request`; the other three tables are the production additions.

```mermaid
erDiagram
    COVERAGE_POLICY ||--o{ PRIOR_AUTH_REQUEST : governs
    PRIOR_AUTH_REQUEST ||--o{ PRIOR_AUTH_DOCUMENT : has
    PRIOR_AUTH_REQUEST ||--o{ PRIOR_AUTH_AUDIT : records
    PRIOR_AUTH_REQUEST ||--o{ OUTBOX_EVENT : emits
    COVERAGE_POLICY {
        text service_code PK
        text description
        boolean auth_required
        int max_units
        text approved_diagnosis_prefixes
    }
    PRIOR_AUTH_REQUEST {
        uuid id PK
        text idempotency_key UK
        text member_id
        text provider_npi
        text service_code FK
        text diagnosis_code
        int units
        date service_date
        text urgency
        text status
        timestamptz decision_due_at
        text authorization_number UK
    }
    PRIOR_AUTH_DOCUMENT {
        uuid id PK
        uuid request_id FK
        text s3_key
    }
    PRIOR_AUTH_AUDIT {
        bigint id PK
        uuid request_id FK
        text to_status
        text actor
        timestamptz occurred_at
    }
    OUTBOX_EVENT {
        uuid id PK
        text topic
        uuid aggregate_id
        jsonb payload
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/prior-auths` | Submit a request (requires `Idempotency-Key` header); 201 new, 200 replay |
| GET | `/api/prior-auths/{id}` | Get one request and its decision |
| GET | `/api/prior-auths?status=PENDED` | Clinical review queue, earliest deadline first |
| POST | `/api/prior-auths/{id}/decision` | Reviewer approves or denies a pended request |
| POST | `/api/prior-auths/{id}/documents` | Attach clinical documentation (production) |
| GET | `/api/coverage-policies/{serviceCode}` | Does this service need PA? (production; CRD in FHIR terms) |

Submit a request:

```json
POST /api/prior-auths
Idempotency-Key: ehr-7f3a-0001
Content-Type: application/json

{
  "memberId": "M-1001",
  "providerNpi": "1234567893",
  "serviceCode": "70551",
  "diagnosisCode": "G43.909",
  "units": 1,
  "serviceDate": "2027-01-10",
  "urgency": "STANDARD"
}
```

```json
HTTP/1.1 201 Created
Location: /api/prior-auths/c99c0ad7-b625-47d5-91cc-978d408630d5

{
  "id": "c99c0ad7-b625-47d5-91cc-978d408630d5",
  "memberId": "M-1001",
  "providerNpi": "1234567893",
  "serviceCode": "70551",
  "diagnosisCode": "G43.909",
  "units": 1,
  "serviceDate": "2027-01-10",
  "urgency": "STANDARD",
  "status": "APPROVED",
  "authorizationNumber": "AUTH-C99C0AD7",
  "decisionDueAt": "2026-12-25T15:09:31.952Z",
  "decidedAt": "2026-12-18T15:09:31.952Z",
  "decidedBy": "auto-adjudication",
  "decisionReason": "Meets 70551 criteria"
}
```

In US production systems this JSON API usually sits behind (or beside) the standards-based channels: the X12 278 transaction via clearinghouses and the FHIR Da Vinci PAS `Claim/$submit` operation, which maps to the same internal command.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `prior-auth.submitted` | Prior Auth Service | SLA Monitor, UM Reporting | `requestId`, `memberId`, `serviceCode`, `urgency`, `decisionDueAt` |
| `prior-auth.decided` | Prior Auth Service | Notification Service, Claims Adjudication, UM Reporting | `requestId`, `memberId`, `providerNpi`, `status`, `authorizationNumber`, `decidedBy`, `decidedLate`, `decidedAt` |
| `prior-auth.document-attached` | Document Service | Prior Auth Service (re-evaluate), Reviewer Workbench | `requestId`, `documentId`, `contentType` |
| `prior-auth.sla-at-risk` | SLA Monitor | Reviewer Workbench, supervisors' alerts | `requestId`, `decisionDueAt`, `minutesRemaining` |

**Ordering and idempotency:**

- Key every `prior-auth.*` message by `requestId`, so `submitted` always precedes `decided` for the same request within a partition.
- Consumers must be idempotent: the outbox relay and Kafka give at-least-once delivery. Notification Service stores `(requestId, status)` it has already sent; Claims keeps the latest decision by `decidedAt`/version.
- Keep PHI in events to the minimum needed (IDs and codes, not clinical notes), encrypt topics at rest and restrict consumer ACLs.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3); the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS + TypeORM to show the same logic.

The core business rule lives in `PriorAuthService.submit` ([full source](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/prior-authorization/src/main/java/com/dke/healthcare/prior_authorization/service/PriorAuthService.java)): idempotency, PA-required check, eligibility on the service date, the decision clock and "auto-approve, never auto-deny".

=== "Java"

    ```java
    @Transactional
    public SubmitResult submit(SubmitCommand cmd) {
        Optional<PriorAuthRequest> existing = requests.findByIdempotencyKey(cmd.idempotencyKey());
        if (existing.isPresent()) {
            return new SubmitResult(existing.get(), false); // provider retry: same answer, no duplicate case
        }

        CoveragePolicy policy = policies.findById(cmd.serviceCode())
                .orElseThrow(() -> RuleViolationException.unprocessable("UNKNOWN_SERVICE_CODE",
                        "No coverage policy for service code " + cmd.serviceCode()));
        if (!policy.isAuthRequired()) {
            throw RuleViolationException.unprocessable("AUTH_NOT_REQUIRED",
                    "Service " + cmd.serviceCode() + " does not require prior authorization");
        }
        if (!eligibility.isCovered(cmd.memberId(), cmd.serviceDate())) {
            throw RuleViolationException.unprocessable("MEMBER_NOT_ELIGIBLE",
                    "Member " + cmd.memberId() + " has no active coverage on " + cmd.serviceDate());
        }

        Instant now = clock.instant();
        PriorAuthRequest request = PriorAuthRequest.submit(UUID.randomUUID(), cmd.idempotencyKey(),
                cmd.memberId(), cmd.providerNpi(), cmd.serviceCode(), cmd.diagnosisCode(), cmd.units(),
                cmd.serviceDate(), cmd.urgency(), now);

        // Automation may approve; it never denies. Anything outside criteria goes to a clinician.
        if (policy.meetsAutoApprovalCriteria(cmd.diagnosisCode(), cmd.units())) {
            request.approve(AUTO_ADJUDICATOR, "Meets " + policy.getServiceCode() + " criteria", now);
        } else {
            request.pend("Outside auto-approval criteria; clinical review required");
        }
        requests.save(request);

        events.publishEvent(new PriorAuthSubmitted(request.getId(), request.getMemberId(),
                request.getServiceCode(), request.getUrgency(), request.getDecisionDueAt()));
        if (request.getStatus() == AuthStatus.APPROVED) {
            events.publishEvent(PriorAuthDecided.of(request));
        }
        return new SubmitResult(request, true);
    }
    ```

=== "Python"

    ```python
    AUTO_ADJUDICATOR = "auto-adjudication"

    def submit(self, cmd: SubmitCommand) -> SubmitResult:
        with self.session.begin():
            existing = self.session.scalar(
                select(PriorAuthRequest).where(PriorAuthRequest.idempotency_key == cmd.idempotency_key))
            if existing:
                return SubmitResult(existing, created=False)  # provider retry: same answer

            policy = self.session.get(CoveragePolicy, cmd.service_code)
            if policy is None:
                raise RuleViolation.unprocessable("UNKNOWN_SERVICE_CODE",
                                                  f"No coverage policy for service code {cmd.service_code}")
            if not policy.auth_required:
                raise RuleViolation.unprocessable("AUTH_NOT_REQUIRED",
                                                  f"Service {cmd.service_code} does not require prior authorization")
            if not self.eligibility.is_covered(cmd.member_id, cmd.service_date):
                raise RuleViolation.unprocessable("MEMBER_NOT_ELIGIBLE",
                                                  f"Member {cmd.member_id} has no active coverage on {cmd.service_date}")

            now = self.clock()
            request = PriorAuthRequest.submit(uuid4(), cmd, now)  # sets decision_due_at from urgency

            # Automation may approve; it never denies.
            if policy.meets_auto_approval_criteria(cmd.diagnosis_code, cmd.units):
                request.approve(AUTO_ADJUDICATOR, f"Meets {policy.service_code} criteria", now)
            else:
                request.pend("Outside auto-approval criteria; clinical review required")
            self.session.add(request)

        self.events.publish("prior-auth.submitted", PriorAuthSubmitted.of(request))
        if request.status == AuthStatus.APPROVED:
            self.events.publish("prior-auth.decided", PriorAuthDecided.of(request))
        return SubmitResult(request, created=True)
    ```

=== "Node.js"

    ```typescript
    const AUTO_ADJUDICATOR = 'auto-adjudication';

    async submit(cmd: SubmitCommand): Promise<SubmitResult> {
      const result = await this.dataSource.transaction(async (tx) => {
        const existing = await tx.findOneBy(PriorAuthRequest, { idempotencyKey: cmd.idempotencyKey });
        if (existing) return { request: existing, created: false }; // provider retry: same answer

        const policy = await tx.findOneBy(CoveragePolicy, { serviceCode: cmd.serviceCode });
        if (!policy) {
          throw RuleViolation.unprocessable('UNKNOWN_SERVICE_CODE', `No coverage policy for service code ${cmd.serviceCode}`);
        }
        if (!policy.authRequired) {
          throw RuleViolation.unprocessable('AUTH_NOT_REQUIRED', `Service ${cmd.serviceCode} does not require prior authorization`);
        }
        if (!(await this.eligibility.isCovered(cmd.memberId, cmd.serviceDate))) {
          throw RuleViolation.unprocessable('MEMBER_NOT_ELIGIBLE', `Member ${cmd.memberId} has no active coverage on ${cmd.serviceDate}`);
        }

        const now = this.clock.now();
        const request = PriorAuthRequest.submit(randomUUID(), cmd, now); // sets decisionDueAt from urgency

        // Automation may approve; it never denies.
        if (policy.meetsAutoApprovalCriteria(cmd.diagnosisCode, cmd.units)) {
          request.approve(AUTO_ADJUDICATOR, `Meets ${policy.serviceCode} criteria`, now);
        } else {
          request.pend('Outside auto-approval criteria; clinical review required');
        }
        await tx.save(request);
        return { request, created: true };
      });

      if (result.created) {
        this.events.emit('prior-auth.submitted', PriorAuthSubmitted.of(result.request));
        if (result.request.status === AuthStatus.APPROVED) {
          this.events.emit('prior-auth.decided', PriorAuthDecided.of(result.request));
        }
      }
      return result;
    }
    ```

The controller endpoint that calls it ([full source](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/prior-authorization/src/main/java/com/dke/healthcare/prior_authorization/api/PriorAuthController.java)) returns 201 for a new request and 200 for an idempotent replay:

=== "Java"

    ```java
    /** 201 for a new request, 200 when the Idempotency-Key was already used (safe provider retry). */
    @PostMapping
    public ResponseEntity<PriorAuthResponse> submit(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                                    @Valid @RequestBody SubmitPriorAuthRequest body) {
        SubmitResult result = service.submit(new SubmitCommand(idempotencyKey, body.memberId(),
                body.providerNpi(), body.serviceCode(), body.diagnosisCode(), body.units(),
                body.serviceDate(), body.urgency()));
        PriorAuthResponse response = PriorAuthResponse.from(result.request());
        return result.created()
                ? ResponseEntity.created(URI.create("/api/prior-auths/" + response.id())).body(response)
                : ResponseEntity.ok(response);
    }
    ```

=== "Python"

    ```python
    @router.post("/api/prior-auths", response_model=PriorAuthResponse)
    def submit(body: SubmitPriorAuthRequest, response: Response,
               idempotency_key: str = Header(alias="Idempotency-Key"),
               service: PriorAuthService = Depends(get_service)):
        result = service.submit(SubmitCommand(idempotency_key=idempotency_key, **body.model_dump()))
        dto = PriorAuthResponse.from_entity(result.request)
        if result.created:
            response.status_code = 201
            response.headers["Location"] = f"/api/prior-auths/{dto.id}"
        return dto
    ```

=== "Node.js"

    ```typescript
    @Post()
    async submit(
      @Headers('idempotency-key') idempotencyKey: string,
      @Body() body: SubmitPriorAuthRequest, // validated by class-validator
      @Res({ passthrough: true }) res: Response,
    ): Promise<PriorAuthResponse> {
      if (!idempotencyKey) throw new BadRequestException('Header Idempotency-Key is required');
      const result = await this.service.submit({ idempotencyKey, ...body });
      const dto = PriorAuthResponse.from(result.request);
      if (result.created) {
        res.status(201).location(`/api/prior-auths/${dto.id}`);
      } else {
        res.status(200);
      }
      return dto;
    }
    ```

## Frontend Screen

The most important internal screen is the clinical reviewer's queue: pended requests sorted by deadline, with approve/deny actions that enforce the "denial needs a reason" rule before the API does.

```tsx
import { useEffect, useState } from "react";

type Urgency = "STANDARD" | "EXPEDITED";
interface PriorAuth {
  id: string;
  memberId: string;
  serviceCode: string;
  diagnosisCode: string;
  units: number;
  urgency: Urgency;
  status: "SUBMITTED" | "PENDED" | "APPROVED" | "DENIED";
  decisionDueAt: string;
}

function hoursLeft(due: string): number {
  return Math.round((new Date(due).getTime() - Date.now()) / 3_600_000);
}

export function ReviewQueue({ reviewerId }: { reviewerId: string }) {
  const [items, setItems] = useState<PriorAuth[]>([]);
  const [reasons, setReasons] = useState<Record<string, string>>({});
  const [error, setError] = useState<string | null>(null);

  const load = () =>
    fetch("/api/prior-auths?status=PENDED")
      .then((r) => r.json())
      .then(setItems)
      .catch(() => setError("Could not load queue"));

  useEffect(() => { load(); }, []);

  async function decide(id: string, outcome: "APPROVED" | "DENIED") {
    const reason = reasons[id]?.trim() ?? "";
    if (outcome === "DENIED" && !reason) {
      setError("A denial needs a specific reason.");
      return;
    }
    const res = await fetch(`/api/prior-auths/${id}/decision`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ outcome, reviewerId, reason }),
    });
    if (!res.ok) {
      const problem = await res.json();
      setError(`${problem.code}: ${problem.detail}`);
      return;
    }
    setError(null);
    load();
  }

  return (
    <section aria-label="Clinical review queue">
      <h2>Pended prior authorizations ({items.length})</h2>
      {error && <p role="alert">{error}</p>}
      <table>
        <thead>
          <tr><th>Due in</th><th>Urgency</th><th>Member</th><th>Service</th><th>Dx</th><th>Units</th><th>Decision</th></tr>
        </thead>
        <tbody>
          {items.map((pa) => {
            const h = hoursLeft(pa.decisionDueAt);
            return (
              <tr key={pa.id} className={h < 24 ? "at-risk" : undefined}>
                <td>{h < 0 ? `Overdue ${-h}h` : `${h}h`}</td>
                <td>{pa.urgency}</td>
                <td>{pa.memberId}</td>
                <td>{pa.serviceCode}</td>
                <td>{pa.diagnosisCode}</td>
                <td>{pa.units}</td>
                <td>
                  <input
                    aria-label={`Reason for ${pa.id}`}
                    placeholder="Clinical rationale"
                    value={reasons[pa.id] ?? ""}
                    onChange={(e) => setReasons({ ...reasons, [pa.id]: e.target.value })}
                  />
                  <button onClick={() => decide(pa.id, "APPROVED")}>Approve</button>
                  <button onClick={() => decide(pa.id, "DENIED")}>Deny</button>
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </section>
  );
}
```

## Cloud Deployment

**Managed services on AWS:**

- **Amazon EKS** runs the Prior Auth, Eligibility adapter, Document, Notification and SLA Monitor services as separate Deployments.
- **Amazon RDS for PostgreSQL** (or Aurora PostgreSQL), Multi-AZ, encrypted with a customer-managed KMS key.
- **Amazon MSK** for the `prior-auth.*` topics, with TLS and IAM or SASL authentication.
- **Amazon S3** for clinical attachments (SSE-KMS, Object Lock where retention rules require it), behind the Document Service only.
- **Amazon API Gateway** or an ALB with AWS WAF in front of provider-facing APIs; **Amazon Cognito** or the payer's IdP for OAuth2.
- **AWS Secrets Manager** for DB and broker credentials, mounted via the Secrets Store CSI driver; **IAM Roles for Service Accounts** so each pod gets only its own permissions.

Only use AWS services covered by your Business Associate Addendum (BAA) for PHI.

```hcl
resource "aws_db_instance" "prior_auth" {
  identifier                   = "prior-auth-pg"
  engine                       = "postgres"
  engine_version               = "16"
  instance_class               = "db.r6g.large"
  allocated_storage            = 100
  db_name                      = "prior_auth"
  username                     = "pa_admin"
  manage_master_user_password  = true                # stored in Secrets Manager
  multi_az                     = true
  storage_encrypted            = true
  kms_key_id                   = aws_kms_key.phi.arn
  backup_retention_period      = 35
  deletion_protection          = true
  iam_database_authentication_enabled = true
  db_subnet_group_name         = aws_db_subnet_group.private.name
  vpc_security_group_ids       = [aws_security_group.prior_auth_db.id]
  performance_insights_enabled = true
  performance_insights_kms_key_id = aws_kms_key.phi.arn
}
```

**Security:** private subnets only; network policies so only the Prior Auth Service reaches its database; PHI never logged (mask member IDs and diagnosis codes in log patterns); audit every read of a request, not just writes.

**Scaling:** intake is spiky (Monday mornings, plan-year start in January). Scale the Prior Auth pods with the Horizontal Pod Autoscaler on CPU and request rate; scale consumers on Kafka consumer lag (for example with KEDA). Rules evaluation is stateless and scales horizontally.

**Observability:** instrument with the OpenTelemetry Java agent; export traces and metrics through the AWS Distro for OpenTelemetry collector to CloudWatch and X-Ray. Key metrics: requests submitted by urgency, auto-approval rate, pended queue depth, **minutes to deadline for the oldest pended request**, late decisions (`decidedLate = true`), notification delivery failures. Alarm well before a deadline is breached, not after.

## Non-Functional Requirements

| Area | Expectation | How the design meets it |
|---|---|---|
| Availability | Intake must accept requests 24/7, since expedited clocks run on weekends | Multi-AZ RDS, at least 3 pods across AZs, Kafka consumers can lag without blocking intake |
| Latency | Auto-adjudicated decisions returned synchronously (seconds), so the EHR can show them at order time | Rules evaluated in-process; eligibility call with tight timeout and cache |
| Consistency | One request, one decision, one auth number | Unique `idempotency_key`, optimistic locking (`version`), state machine in the entity |
| Deadline compliance | Every decision before `decision_due_at` | Queue sorted by deadline, SLA-at-risk events, alarms, `decidedLate` metric for reporting |
| Audit | Who changed what, when and why, retained per policy | `prior_auth_audit` table, reviewer identity mandatory on decisions, immutable final states |
| Compliance and privacy | HIPAA Privacy and Security Rules (US), or the local equivalent elsewhere | Encryption at rest and in transit, least-privilege IAM, PHI-minimal events, BAA-covered services |
| Delivery guarantee | Provider is always told the decision | Transactional outbox, idempotent consumers, retry with dead-letter topic |

## Runnable Example

The example implements Harborview Health Plan's intake and decision flow: a provider submits a PA request with an `Idempotency-Key`; `PriorAuthService` rejects unknown services, services that don't need auth and members not covered on the service date, starts a 7-day or 72-hour decision clock, then auto-approves requests that meet the `CoveragePolicy` criteria or pends them for a clinician. A reviewer approves or denies pended requests (denials need a reviewer and a reason); illegal transitions return 409. `PriorAuthSubmitted` and `PriorAuthDecided` events stand in for the `prior-auth.submitted` and `prior-auth.decided` Kafka topics, and a listener notifies the provider through a stub gateway.

Source: [`examples/healthcare/prior-authorization`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/prior-authorization)

```bash
cd examples/healthcare/prior-authorization
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # unit + API tests
```

Happy path, an MRI for migraine that meets criteria:

```bash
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

Rule violation, the member's coverage ended before the service date:

```bash
curl -s -X POST localhost:8080/api/prior-auths -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: ehr-7f3a-0002' \
  -d '{"memberId":"M-2002","providerNpi":"1234567893","serviceCode":"70551","diagnosisCode":"G43.909",
       "units":1,"serviceDate":"2027-01-10","urgency":"STANDARD"}'
```

```json
{"type":"about:blank","title":"Prior authorization rule violated","status":422,
 "detail":"Member M-2002 has no active coverage on 2027-01-10","instance":"/api/prior-auths","code":"MEMBER_NOT_ELIGIBLE"}
```

| Class | Package | Responsibility |
|---|---|---|
| `PriorAuthRequest` | `domain` | Entity; lifecycle transitions, decision deadline, auth number, denial rule |
| `AuthStatus` | `domain` | Lifecycle enum and its legal transitions |
| `Urgency` | `domain` | `STANDARD` / `EXPEDITED` and their decision windows |
| `CoveragePolicy` | `domain` | Per-service PA requirement and auto-approval criteria |
| `PriorAuthEvents` | `domain` | `PriorAuthSubmitted`, `PriorAuthDecided` and topic names |
| `RuleViolationException` | `domain` | Business rule failure with code and HTTP status |
| `PriorAuthRequestRepository` | `repository` | Requests, lookup by idempotency key, review queue |
| `CoveragePolicyRepository` | `repository` | Coverage policies by service code |
| `PriorAuthService` | `service` | Intake rules, idempotency, auto-adjudication, reviewer decisions |
| `PriorAuthController` | `api` | REST endpoints under `/api/prior-auths` |
| `SubmitPriorAuthRequest`, `DecisionRequest`, `PriorAuthResponse` | `api` | Validated request and response records |
| `ApiExceptionHandler` | `api` | Maps failures to `ProblemDetail` with a `code` |
| `EligibilityGateway`, `InMemoryEligibilityGateway` | `integration` | Coverage check port and stub |
| `ProviderNotificationGateway`, `InMemoryProviderNotificationGateway` | `integration` | Decision notification port and stub |
| `PriorAuthEventListener` | `integration` | Stand-in Kafka consumer for both topics |
| `ClockConfig` | `integration` | Injectable `Clock` for deadline calculations |

## UML Diagrams

### Class Diagram

The controller delegates to `PriorAuthService`, which coordinates repositories, the eligibility port and the event publisher; the lifecycle rules live on `PriorAuthRequest` and `AuthStatus`.

```mermaid
classDiagram
    class PriorAuthController {
        +submit(idempotencyKey, body) ResponseEntity
        +get(id) PriorAuthResponse
        +queue(status) List~PriorAuthResponse~
        +decide(id, body) PriorAuthResponse
    }
    class PriorAuthService {
        +submit(cmd) SubmitResult
        +decide(id, outcome, reviewerId, reason) PriorAuthRequest
        +get(id) PriorAuthRequest
        +queue(status) List~PriorAuthRequest~
    }
    class PriorAuthRequestRepository {
        <<interface>>
        +findByIdempotencyKey(key) Optional
        +findByStatusOrderByDecisionDueAtAsc(status) List
    }
    class CoveragePolicyRepository {
        <<interface>>
    }
    class PriorAuthRequest {
        -UUID id
        -String idempotencyKey
        -String serviceCode
        -int units
        -AuthStatus status
        -Instant decisionDueAt
        -String authorizationNumber
        +submit(...)$ PriorAuthRequest
        +approve(decidedBy, reason, at)
        +pend(reason)
        +deny(reviewerId, reason, at)
        +decidedLate() boolean
    }
    class CoveragePolicy {
        -String serviceCode
        -boolean authRequired
        -int maxUnits
        -String approvedDiagnosisPrefixes
        +meetsAutoApprovalCriteria(diagnosisCode, units) boolean
    }
    class AuthStatus {
        <<enumeration>>
        SUBMITTED
        PENDED
        APPROVED
        DENIED
        +canTransitionTo(next) boolean
    }
    class Urgency {
        <<enumeration>>
        STANDARD
        EXPEDITED
        +decisionWindow() Duration
    }
    class PriorAuthSubmitted {
        <<record>>
    }
    class PriorAuthDecided {
        <<record>>
        +of(request)$ PriorAuthDecided
    }
    class EligibilityGateway {
        <<interface>>
        +isCovered(memberId, serviceDate) boolean
    }
    class InMemoryEligibilityGateway
    class ProviderNotificationGateway {
        <<interface>>
        +notifyDecision(decision)
    }
    class InMemoryProviderNotificationGateway
    class PriorAuthEventListener {
        +onSubmitted(event)
        +onDecided(event)
    }
    class ApiExceptionHandler

    PriorAuthController --> PriorAuthService
    PriorAuthService --> PriorAuthRequestRepository
    PriorAuthService --> CoveragePolicyRepository
    PriorAuthService --> EligibilityGateway
    PriorAuthService ..> PriorAuthSubmitted : publishes
    PriorAuthService ..> PriorAuthDecided : publishes
    PriorAuthRequestRepository --> PriorAuthRequest
    CoveragePolicyRepository --> CoveragePolicy
    PriorAuthRequest --> AuthStatus
    PriorAuthRequest --> Urgency
    EligibilityGateway <|.. InMemoryEligibilityGateway
    ProviderNotificationGateway <|.. InMemoryProviderNotificationGateway
    PriorAuthEventListener ..> PriorAuthSubmitted : consumes
    PriorAuthEventListener ..> PriorAuthDecided : consumes
    PriorAuthEventListener --> ProviderNotificationGateway
    ApiExceptionHandler ..> PriorAuthController : handles errors
```

### Sequence Diagram (control flow)

One `POST /api/prior-auths` call through the code. The `alt` shows the main rule violation (member not covered on the service date) next to the auto-approval path.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as PriorAuthController
    participant Service as PriorAuthService
    participant Repo as PriorAuthRequestRepository
    participant Policies as CoveragePolicyRepository
    participant Elig as EligibilityGateway
    participant Publisher as ApplicationEventPublisher
    participant Listener as PriorAuthEventListener
    participant Notify as ProviderNotificationGateway
    participant Handler as ApiExceptionHandler
    Client->>Controller: POST /api/prior-auths (Idempotency-Key)
    Controller->>Service: submit(SubmitCommand)
    Service->>Repo: findByIdempotencyKey(key)
    Repo-->>Service: Optional.empty
    Service->>Policies: findById(serviceCode)
    Policies-->>Service: CoveragePolicy (authRequired = true)
    Service->>Elig: isCovered(memberId, serviceDate)
    alt member not covered
        Elig-->>Service: false
        Service-->>Handler: RuleViolationException MEMBER_NOT_ELIGIBLE
        Handler-->>Client: 422 ProblemDetail
    else covered
        Elig-->>Service: true
        Service->>Service: PriorAuthRequest.submit(...) sets decisionDueAt
        Service->>Service: meetsAutoApprovalCriteria then approve()
        Service->>Repo: save(request)
        Service->>Publisher: publishEvent(PriorAuthSubmitted)
        Publisher->>Listener: onSubmitted
        Service->>Publisher: publishEvent(PriorAuthDecided)
        Publisher->>Listener: onDecided
        Listener->>Notify: notifyDecision(event)
        Service-->>Controller: SubmitResult(created = true)
        Controller-->>Client: 201 Created PriorAuthResponse
    end
```

### State Diagram

The lifecycle exactly as `AuthStatus.canTransitionTo` allows it. There is no `SUBMITTED` to `DENIED` edge: automation can only approve or pend.

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED : PriorAuthRequest.submit()
    SUBMITTED --> APPROVED : approve() by auto-adjudication
    SUBMITTED --> PENDED : pend()
    PENDED --> APPROVED : approve() by reviewer
    PENDED --> DENIED : deny() with reviewer and reason
    APPROVED --> [*]
    DENIED --> [*]
```

### Activity Diagram

The decision logic inside `PriorAuthService.submit`.

```mermaid
flowchart TD
    A["submit(cmd)"] --> B{"findByIdempotencyKey present?"}
    B -- Yes --> B1["Return existing, created = false (200)"]
    B -- No --> C{"CoveragePolicy found?"}
    C -- No --> C1["422 UNKNOWN_SERVICE_CODE"]
    C -- Yes --> D{"policy.isAuthRequired()?"}
    D -- No --> D1["422 AUTH_NOT_REQUIRED"]
    D -- Yes --> E{"eligibility.isCovered(memberId, serviceDate)?"}
    E -- No --> E1["422 MEMBER_NOT_ELIGIBLE"]
    E -- Yes --> F["PriorAuthRequest.submit: status SUBMITTED, decisionDueAt = now + urgency window"]
    F --> G{"meetsAutoApprovalCriteria(diagnosisCode, units)?"}
    G -- Yes --> H["approve(auto-adjudication): APPROVED, authorizationNumber"]
    G -- No --> I["pend(): PENDED for clinical review"]
    H --> J["save, publish PriorAuthSubmitted and PriorAuthDecided"]
    I --> K["save, publish PriorAuthSubmitted"]
    J --> L["Return created = true (201)"]
    K --> L
```

## AI Opportunities

1. **Clinical document summarisation for reviewers.** An LLM extracts the facts that matter to the criteria (symptoms, duration, prior treatments tried, test results) from attached notes and cites the page each came from. *Data:* clinical attachments, the relevant policy. *Risk/control:* hallucinated or misattributed facts; require source citations, show the original text alongside, and keep the clinician as decision-maker.
2. **Criteria pre-check and "approvable" suggestions.** A model predicts which pended requests clearly meet criteria so they can be fast-tracked to approval. *Data:* historical requests, decisions and outcomes. *Risk/control:* only ever used to speed approvals, never to deny; monitor for bias across member groups and providers; regulators (for example CMS guidance for Medicare Advantage) expect medical-necessity decisions to consider the individual patient, not an algorithm alone.
3. **Requirements discovery at order time.** A model or rules assistant in the EHR suggests missing documentation before submission, reducing pends for "more information". *Data:* payer policies, the order, structured chart data. *Risk/control:* policies change; version the knowledge and show which policy version was used.
4. **Deadline and workload forecasting.** Forecast queue volume by service line and urgency to staff reviewers. *Data:* submission history, seasonality. *Risk/control:* low clinical risk; validate forecasts against actuals.
5. **Denial letter drafting.** An LLM drafts the plain-language explanation from the reviewer's structured reason codes. *Data:* reason codes, policy text, member-facing templates. *Risk/control:* letters are regulated notices; reviewer approves the text, and readability and required-content checks run before sending.

## Common Pitfalls

- **Treating the decision timer as a constant.** Hard-coding "7 days" breaks the first time you onboard a line of business or state with different rules. Make windows data, versioned by plan and effective date.
- **Letting the rules engine deny.** It is tempting to "close the loop" automatically. Build the state machine so automated denial is impossible, and log the actor on every decision.
- **No idempotency on intake.** Clearinghouse and EHR retries create duplicate cases and two auth numbers; the claim then matches one and the other sits in a queue. Use a client key plus a unique constraint.
- **Checking eligibility for today.** Always check the service date, and handle plan-year boundaries.
- **Ignoring partial approvals and validity windows.** Store approved units and dates separately from requested ones and send the approved values to claims.
- **Logging PHI.** Request bodies in debug logs, events with clinical notes, or diagnoses in metrics labels are all compliance incidents. Mask by default.
- **Sending the notification inside the transaction.** If the commit fails after an email or FHIR message went out, the provider holds a decision that doesn't exist. Use an outbox.
- **Not keeping the policy version.** When a decision is appealed months later, you must show which criteria applied on that day.
- **Forgetting pharmacy is different.** Drug prior authorization usually runs through pharmacy benefit managers and different standards (NCPDP ePA in the US); don't assume your medical PA flow covers it.

## Interview Questions

### Junior

1. **What is prior authorization and why do payers require it?**
   *Model answer:* Approval from the health plan before a service is delivered, as a condition of payment. Payers use it to make sure costly or high-variation services meet medical-necessity criteria; providers need it to get the claim paid.
2. **Why does the submit endpoint need an idempotency key?**
   *Model answer:* Providers' systems retry on timeouts. Without a key, each retry creates a new request, duplicating review work and possibly issuing two auth numbers. The key plus a unique constraint returns the original request instead.
3. **What is the difference between standard and expedited requests?**
   *Model answer:* Expedited is for cases where waiting could seriously jeopardise the patient's health; it has a much shorter decision window (72 hours under CMS-0057-F for covered payers vs 7 calendar days for standard). The system must compute and track the deadline per urgency.

### Mid-Level

1. **How would you enforce that automation never denies a request?**
   *Model answer:* Put it in the domain model: the lifecycle enum allows `SUBMITTED -> APPROVED | PENDED` only, and `deny()` requires a reviewer and a reason. The service never calls `deny` from auto-adjudication. Add tests for the illegal transition and record the actor on every decision for audit.
2. **The provider must be notified of every decision. How do you guarantee it?**
   *Model answer:* Transactional outbox: write the decision and an outbox row in the same DB transaction; a relay publishes to Kafka; the notification consumer is idempotent on `(requestId, status)` and retries with a dead-letter topic. Monitor undelivered notifications.
3. **How do you build the clinical review queue so deadlines aren't missed?**
   *Model answer:* Store `decisionDueAt` at submission, index `(status, decision_due_at)`, sort by it, emit "at risk" events at thresholds, alarm on the oldest pended item's minutes remaining, and report late decisions as a metric.

### Senior / Architect

1. **Design a prior authorization platform that accepts X12 278, FHIR (Da Vinci PAS) and a portal.**
   *Key points:* channel adapters translate to one internal command and canonical model; one PA service owns the lifecycle; idempotency per channel identifier; document service for attachments; consistent responses back on the originating channel; events for notifications, claims and reporting; contract tests per channel; versioned policy rules.
2. **How would you introduce ML to speed up decisions without creating regulatory risk?**
   *Key points:* approve-only or prioritise-only use; clinician always decides denials; explainability (which criteria were met, with citations); bias monitoring across demographics and providers; model and policy versioning stored with each decision; shadow mode before go-live; compliance and medical director sign-off; ability to turn it off per service line.
3. **Medical policies change on January 1. How do you roll out new criteria safely?**
   *Key points:* effective-dated policy versions; evaluate against the policy effective on the request date (or service date, per business rule); store the version used on every decision; backtest new rules against historical requests; staged rollout by service line; communicate changes to providers before the effective date; handle in-flight pended requests explicitly.

## Further Learning

- CMS Interoperability and Prior Authorization Final Rule (CMS-0057-F)
- HL7 FHIR Da Vinci implementation guides: Coverage Requirements Discovery (CRD), Documentation Templates and Rules (DTR), Prior Authorization Support (PAS)
- ASC X12 278 Health Care Services Review transaction
- NCPDP SCRIPT standard for electronic prior authorization (pharmacy)
- HIPAA Privacy and Security Rules
- Utilization management accreditation standards (for example URAC and NCQA)
- Transactional outbox and idempotent consumer patterns
- RFC 9457 Problem Details for HTTP APIs

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
