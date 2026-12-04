---
title: "Medical Claims and Billing (Revenue Cycle)"
domain: "Healthcare"
generated: '2026-12-04'
author: dhulipalla599
reviewer: naveenks720
example: examples/healthcare/medical-claims-and-billing-revenue-cycle
---

# Medical Claims and Billing (Revenue Cycle)

> **Domain:** Healthcare · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 04, 2026

> **Runnable code:** [`examples/healthcare/medical-claims-and-billing-revenue-cycle`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/medical-claims-and-billing-revenue-cycle)

## Explain It Like I'm Five

Imagine you fix your friend's bike, and your friend's grandma has promised to pay for bike repairs. You write a note to grandma: "I fixed a flat tyre and a squeaky chain, please pay me." Grandma checks the note, says "I only pay this much for flat tyres," sends you part of the money, and tells you how much your friend still owes. Then you ask your friend for the rest. If your note is messy or you wait too long to send it, grandma may not pay at all.

Medical billing is that note: the doctor's office (you) sends a claim to the insurance company (grandma), gets paid what the contract allows, and bills the patient (your friend) for the remainder.

## Business Overview

The **revenue cycle** is everything a provider (hospital, clinic, physician group) does to get paid for care: registration and eligibility, charge capture, coding, claim creation and **scrubbing**, submission, payer adjudication, **payment posting**, denial management and patient billing. This page focuses on the middle-to-end of that chain: turning a coded encounter into a **claim**, getting it accepted by the payer, and posting the **remittance** that says what was paid, what was written off and what the patient owes.

Why the business cares:

- **Revenue:** a clinic is paid weeks after care is delivered. Every rejected, denied or late claim delays or permanently loses cash. Days in accounts receivable (A/R) and first-pass acceptance rate are standard health metrics for a billing office.
- **Risk and regulation:** billing a payer for services not documented, or coded to a higher level than supported, can be fraud or abuse. In the US the False Claims Act, the Anti-Kickback Statute and payer audits apply; HIPAA mandates the X12 transaction standards (837 claim, 835 remittance, 276/277 status) and protects the PHI inside every claim. Other countries use different schemes (for example activity-based funding, national tariffs or e-invoicing to public insurers), so the exact transactions and rules vary by country.
- **Customer experience:** a confusing or wrong patient bill is one of the most common patient complaints. Price-transparency and surprise-billing rules (such as the US No Surprises Act) raise the stakes.

Position in the value chain: **patient access** (scheduling, registration, eligibility) → **clinical care and documentation** (EHR) → **mid-cycle** (charge capture, coding) → **back-end revenue cycle** (claims, remittance, denials, patient collections) → finance and the general ledger. The payer side runs a mirror process (claims adjudication), and clearinghouses sit between the two.

## Real-World Example

**Maplewood Family Clinic** (fictional) treats **Maya Okafor**, who is insured by the fictional **Bluepine Health Plan**.

1. **Encounter.** Maya visits with a sore throat. Dr. Lee documents the visit; a coder assigns ICD-10-CM `J02.9` (acute pharyngitis, unspecified) and two CPT codes: `99213` (established patient office visit) at a charge of 180.00 and `87880` (rapid strep test) at 45.00. Total billed: 225.00.
2. **Claim build.** The practice-management system creates claim `clm-1001` for encounter `enc-5001`, linking both lines to diagnosis pointer 1.
3. **Scrubbing.** Before sending, the scrubber checks that each line points to a real diagnosis, charges are positive, the service date is not in the future, and Bluepine's 90-day timely-filing window has not passed. All pass.
4. **Submission.** The claim goes to the clearinghouse as an 837P. The clearinghouse and payer return an acknowledgement (999 and 277CA) accepting it, with payer claim control number `PCN-CLM-1001`.
5. **Adjudication.** Bluepine prices the claim against its contract with Maplewood. Its allowed amount is 173.00: it pays 143.00, Maya owes a 30.00 copay, and 52.00 is a contractual write-off.
6. **Remittance.** An 835 arrives with trace number `EFT-1001`: paid 143.00, adjustment `CO-45` 52.00 (charge exceeds fee schedule) and `PR-3` 30.00 (copay). 143 + 52 + 30 = 225, so it balances. The claim becomes **PAID**.
7. **Patient billing.** The 30.00 patient responsibility triggers a patient statement. Maya pays online, and the account balance reaches zero.

Meanwhile claim `clm-1004` for another patient is **rejected** by the clearinghouse because the member ID is unknown. A biller fixes the demographics from the insurance card and resubmits it the same day, well within the filing limit.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Patient | A clear, correct bill that matches their benefits | Surprise bills, being billed for what insurance should cover |
| Provider / clinician | Documentation that supports what is billed, minimal admin work | Audits, payment clawbacks, losing time to paperwork |
| Medical coder | Accurate code sets and documentation to code from | Upcoding/downcoding errors, compliance findings |
| Billing specialist | Clean claims, fast rejection and denial work queues | Missed filing deadlines, unworkable backlogs |
| Payment poster | Remittances that match deposits and claims automatically | Unbalanced ERAs, unmatched money, double posting |
| Payer (health plan) | Correct standard claims with valid member and provider data | Fraud, duplicate claims, overpayment |
| Clearinghouse | Valid X12 files and correct payer routing | Malformed files, PHI leaks |
| Revenue cycle director / CFO | Low days in A/R, high first-pass yield, predictable cash | Write-offs, cash-flow dips, regulatory penalties |
| Compliance officer | Auditable trail of who billed what and why | False Claims Act exposure, HIPAA breaches |

## Use Case Diagram

```mermaid
flowchart LR
    coder["👤 Medical coder"]
    biller["👤 Billing specialist"]
    poster["👤 Payment poster"]
    patient["👤 Patient"]
    clearinghouse["👤 Clearinghouse"]
    payer["👤 Payer"]
    subgraph RCM["Revenue Cycle System"]
        uc1(["Create claim from encounter"])
        uc2(["Scrub claim"])
        uc3(["Submit claim"])
        uc4(["Record acknowledgement"])
        uc5(["Work rejection"])
        uc6(["Post remittance"])
        uc7(["Bill patient balance"])
        uc8(["Appeal denial"])
    end
    coder --> uc1
    biller --> uc3
    biller --> uc5
    clearinghouse --> uc4
    payer --> uc6
    poster --> uc6
    patient --> uc7
    uc3 -.->|include| uc2
    uc3 -.->|include| uc4
    uc5 -.->|extend| uc4
    uc6 -.->|include| uc7
    uc8 -.->|extend| uc6
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Create claim from encounter | Medical coder | Turn coded services into one billable claim | DRAFT claim with lines and diagnoses, one per encounter |
| Scrub claim | Billing specialist (system) | Catch errors before the payer does | No edit failures; claim eligible for submission |
| Submit claim | Billing specialist | Send the claim to the payer | Claim SUBMITTED and transmitted as an 837 |
| Record acknowledgement | Clearinghouse | Learn whether the payer accepted the claim into adjudication | Claim ACCEPTED with a payer claim control number |
| Work rejection | Billing specialist | Fix front-end rejections and resubmit | Corrected claim resubmitted within the filing limit |
| Post remittance | Payer / payment poster | Apply the 835 payment and adjustments | Balanced posting; claim PAID or DENIED |
| Bill patient balance | Patient | Collect patient responsibility | Statement sent and paid |
| Appeal denial | Billing specialist | Recover payment for a wrongly denied claim | Appeal filed with supporting documentation |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Claim (837P / 837I) | The bill sent to the payer. 837P is professional (physician), 837I is institutional (hospital); CMS-1500 and UB-04 are their paper forms. |
| CPT / HCPCS | Codes for what was done (procedures, visits, supplies). |
| ICD-10-CM | Codes for why it was done (diagnoses). |
| Diagnosis pointer | A line-level link from a service to the diagnosis that justifies it. |
| Claim scrubbing | Automated pre-submission edits that catch errors before the payer sees the claim. |
| Rejection vs denial | A rejection is a front-end refusal (bad data, never adjudicated); a denial is a decision after adjudication not to pay. |
| Clearinghouse | Intermediary that validates, routes and translates claims and responses between providers and payers. |
| 999 / 277CA | Acknowledgements: 999 says the file was syntactically valid; 277CA says each claim was accepted or rejected. |
| ERA / 835 | Electronic remittance advice: what the payer paid and why, line by line. |
| CARC / group code | Claim Adjustment Reason Code explaining an adjustment, with a group: CO (contractual, provider writes off), PR (patient responsibility), OA (other), PI (payer initiated). |
| Allowed amount | The contracted price the payer recognises; billed minus allowed is usually a contractual write-off. |
| Timely filing limit | Deadline (set by payer contract or program rules) after the service date by which a claim must be received. |

## Process Flow

After the visit, the coded encounter becomes a claim. The scrubber runs edits; failures go to a work queue. A clean claim is submitted through the clearinghouse. Front-end rejections come back quickly and are corrected and resubmitted. Accepted claims are adjudicated by the payer, which sends an 835 remittance (and usually an EFT payment). Posting applies payment and adjustments to the claim; any patient responsibility is billed to the patient; denials go to the denial-management team for correction or appeal.

```mermaid
flowchart TD
    A["Coded encounter"] --> B["Create claim"]
    B --> C{"Already billed for this encounter?"}
    C -->|yes| C1["Stop: duplicate claim"]
    C -->|no| D["Scrub claim"]
    D --> E{"Edits pass?"}
    E -->|no| E1["Billing work queue"]
    E1 --> F{"Within timely filing?"}
    F -->|yes| D
    F -->|no| F1["Write off as untimely"]
    E -->|yes| G["Submit 837 via clearinghouse"]
    G --> H{"277CA accepted?"}
    H -->|rejected| E1
    H -->|accepted| I["Payer adjudicates"]
    I --> J["Receive 835 remittance"]
    J --> K{"Balances to billed amount?"}
    K -->|no| K1["Posting exception queue"]
    K -->|yes| L{"Paid amount > 0?"}
    L -->|no| M["Claim DENIED: denial management or appeal"]
    L -->|yes| N["Claim PAID"]
    N --> O{"Patient responsibility > 0?"}
    O -->|yes| P["Send patient statement"]
    O -->|no| Q["Account closed"]
```

```mermaid
sequenceDiagram
    actor Coder as Medical coder
    participant PM as Billing system
    participant CH as Clearinghouse
    participant Payer as Payer
    actor Patient
    Coder->>PM: Finalise coded encounter
    PM->>PM: Create claim and scrub
    PM->>CH: 837P claim
    CH-->>PM: 999 file accepted
    CH->>Payer: Route claim
    Payer-->>CH: 277CA claim accepted
    CH-->>PM: 277CA with payer claim number
    Payer->>Payer: Adjudicate against contract
    Payer-->>PM: 835 remittance and EFT
    PM->>PM: Balance and post payment
    PM->>Patient: Statement for copay
    Patient-->>PM: Pays balance
```

## Business Rules and Edge Cases

- **Timely filing.** Each payer has a deadline counted from the date of service (or discharge). Values differ widely by payer, contract and program; Medicare fee-for-service, for example, uses one calendar year from the date of service. Store the limit per payer, compute it in one place, and alert well before the deadline, not on it. Corrected claims and appeals often have their own deadlines.
- **One claim per encounter.** Re-creating a claim on retry is duplicate billing, which payers deny and auditors notice. Enforce a unique encounter key and make creation idempotent. Corrections use a replacement or void claim (frequency codes 7 and 8 on the 837), not a fresh original.
- **Money must balance.** On an 835, billed = paid + sum of all CAS adjustments at claim and line level. Use decimal types, never floating point. An ERA that does not balance is a posting exception, not something to "round".
- **Rejection is not denial.** A rejected claim was never adjudicated and can simply be fixed and resent. A denied claim needs a corrected claim or an appeal. Treating them the same leads to wrong work queues and missed deadlines.
- **Patient responsibility comes only from the payer.** Deductible (PR-1), coinsurance (PR-2) and copay (PR-3) come from the remittance. Do not bill the patient the full charge while the claim is pending; contracts and laws often forbid balance billing above the allowed amount.
- **Idempotent remittance posting.** ERAs get re-delivered and re-downloaded. Key the posting on the payer's trace number plus claim, so the same payment is never posted twice. Reversals (a takeback with claim status 22) arrive as negative postings, not deletes.
- **Partial failure across systems.** A submission can succeed at the clearinghouse while your database write fails. Persist the state change and the outbound message together (transactional outbox) and make the transmission idempotent with a claim-level control number.
- **Secondary and tertiary payers.** After the primary pays, the remaining balance may be billed to a secondary payer with the primary's adjudication attached (coordination of benefits). Never send to both at once.
- **Code-set versions.** CPT, HCPCS and ICD-10 codes change on fixed annual or quarterly schedules. Validate codes against the version in effect on the service date, not on the submission date.
- **PHI everywhere.** Claims contain diagnoses and identifiers. Logs, events and analytics copies must follow the minimum-necessary principle.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Coded encounter becomes a claim | Claims service | `claim`, `claim_line` | — |
| Scrubbing edits | Claim scrubber (rules engine) | `claim` (edit results) | — |
| Submit to clearinghouse | Claims service + clearinghouse adapter | `claim.submitted_at` | `rcm.claim-submitted` |
| 999 / 277CA acknowledgement | Clearinghouse adapter | `claim.status`, `payer_claim_control_number` | `rcm.claim-acknowledged` |
| Rejection work queue | Billing work-queue service | `work_item` | consumes `rcm.claim-acknowledged` |
| 835 remittance posting | Remittance service | `remittance`, `remittance_adjustment` | `rcm.remittance-posted` |
| Patient statement | Patient billing service | `patient_statement` | consumes `rcm.remittance-posted` |
| Payer rules (filing limit) | Payer configuration | `payer` | — |

## Architecture

```mermaid
flowchart LR
    UI["Billing workbench (React)"] --> GW["API gateway"]
    EHR["EHR / coding system"] -->|"coded encounters"| CLM
    GW --> CLM["Claims service"]
    GW --> REM["Remittance service"]
    CLM --> CLMDB[("Claims DB (PostgreSQL)")]
    REM --> REMDB[("Remittance DB (PostgreSQL)")]
    CLM --> CHA["Clearinghouse adapter"]
    CHA -->|"837P"| CH["Clearinghouse"]
    CH -->|"999 / 277CA"| CHA
    CH -->|"835 ERA"| REM
    BANK["Bank EFT feed"] --> REM
    CLM --> K{{"Apache Kafka"}}
    CHA --> K
    REM --> K
    K --> WQ["Work-queue service"]
    K --> PB["Patient billing service"]
    K --> AN["RCM analytics"]
    PB --> PORTAL["Patient portal / statements"]
```

**Why these boundaries.** The *claims service* owns the claim aggregate and its lifecycle, because every rule about what may be billed and when lives there. The *clearinghouse adapter* is separate because it speaks X12, handles files, retries and asynchronous acknowledgements, and is swapped when the practice changes clearinghouse. The *remittance service* owns money-in: it parses 835s, reassociates them with bank deposits, and balances them; it has a different team (payment posting), different volumes (batch files) and stricter financial controls. *Work queues*, *patient billing* and *analytics* only react to events, so they can evolve without touching the claim core.

## Data Model

```sql
CREATE TABLE payer (
    id                  varchar(40) PRIMARY KEY,
    name                varchar(200) NOT NULL,
    timely_filing_days  integer      NOT NULL CHECK (timely_filing_days > 0)
);

CREATE TABLE claim (
    id                          varchar(40)  PRIMARY KEY,
    encounter_id                varchar(40)  NOT NULL UNIQUE,      -- one claim per encounter
    patient_name                varchar(200) NOT NULL,
    member_id                   varchar(40)  NOT NULL,
    payer_id                    varchar(40)  NOT NULL REFERENCES payer(id),
    billing_provider_npi        char(10)     NOT NULL,
    service_date                date         NOT NULL,
    diagnosis_codes             varchar(200) NOT NULL,             -- ICD-10-CM, pointer order
    status                      varchar(20)  NOT NULL,
    total_charge                numeric(12,2) NOT NULL,
    paid_amount                 numeric(12,2),
    patient_responsibility      numeric(12,2),
    payer_claim_control_number  varchar(50),
    rejection_reason            varchar(500),
    remittance_trace            varchar(50),
    submitted_at                timestamptz,
    version                     bigint       NOT NULL DEFAULT 0
);
CREATE INDEX claim_status_idx ON claim (status, service_date);

CREATE TABLE claim_line (
    id                 bigserial    PRIMARY KEY,
    claim_id           varchar(40)  NOT NULL REFERENCES claim(id),
    line_number        integer      NOT NULL,
    procedure_code     varchar(10)  NOT NULL,
    units              integer      NOT NULL CHECK (units > 0),
    charge_amount      numeric(12,2) NOT NULL CHECK (charge_amount > 0),
    diagnosis_pointer  integer      NOT NULL,
    UNIQUE (claim_id, line_number)
);

CREATE TABLE remittance (
    id             bigserial     PRIMARY KEY,
    claim_id       varchar(40)   NOT NULL REFERENCES claim(id),
    trace_number   varchar(50)   NOT NULL,
    paid_amount    numeric(12,2) NOT NULL,
    posted_at      timestamptz   NOT NULL DEFAULT now(),
    UNIQUE (trace_number, claim_id)                                -- idempotent posting
);

CREATE TABLE remittance_adjustment (
    id             bigserial     PRIMARY KEY,
    remittance_id  bigint        NOT NULL REFERENCES remittance(id),
    group_code     char(2)       NOT NULL,                         -- CO, PR, OA, PI
    reason_code    varchar(5)    NOT NULL,                         -- CARC
    amount         numeric(12,2) NOT NULL
);
```

The runnable example keeps the latest remittance on the `claim` row for brevity; production stores every remittance and adjustment, because claims can be paid, reversed and repaid.

```mermaid
erDiagram
    PAYER ||--o{ CLAIM : "billed to"
    CLAIM ||--|{ CLAIM_LINE : contains
    CLAIM ||--o{ REMITTANCE : "paid by"
    REMITTANCE ||--o{ REMITTANCE_ADJUSTMENT : explains
    PAYER {
        varchar id PK
        varchar name
        int timely_filing_days
    }
    CLAIM {
        varchar id PK
        varchar encounter_id UK
        varchar payer_id FK
        date service_date
        varchar status
        numeric total_charge
    }
    CLAIM_LINE {
        bigint id PK
        varchar claim_id FK
        varchar procedure_code
        numeric charge_amount
        int diagnosis_pointer
    }
    REMITTANCE {
        bigint id PK
        varchar claim_id FK
        varchar trace_number
        numeric paid_amount
    }
    REMITTANCE_ADJUSTMENT {
        bigint id PK
        bigint remittance_id FK
        char group_code
        varchar reason_code
        numeric amount
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/claims` | Create a DRAFT claim from a coded encounter (409 if the encounter is already billed) |
| GET | `/api/claims/{id}` | Read a claim with its lines and status |
| GET | `/api/claims?status=REJECTED` | Work-queue listing by status |
| POST | `/api/claims/{id}/submit` | Scrub, submit and record the clearinghouse acknowledgement |
| POST | `/api/claims/{id}/remittances` | Post an 835 remittance (must balance; idempotent on trace number) |

Example: post a remittance.

```json
POST /api/claims/clm-1003/remittances
{
  "traceNumber": "EFT-778812",
  "paidAmount": 152.00,
  "adjustments": [
    { "groupCode": "CO", "reasonCode": "45", "amount": 60.00 },
    { "groupCode": "PR", "reasonCode": "2",  "amount": 38.00 }
  ]
}
```

```json
200 OK
{
  "id": "clm-1003",
  "encounterId": "enc-5003",
  "patientName": "Grace Lindqvist",
  "payerId": "harbor-ma",
  "serviceDate": "2026-11-09",
  "diagnosisCodes": ["E11.9", "I10"],
  "status": "PAID",
  "totalCharge": 250.00,
  "paidAmount": 152.00,
  "patientResponsibility": 38.00,
  "payerClaimControlNumber": "PCN-HMA-88231",
  "rejectionReason": null,
  "lines": [
    { "lineNumber": 1, "procedureCode": "99214", "units": 1, "chargeAmount": 250.00, "diagnosisPointer": 1 }
  ]
}
```

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `rcm.claim-submitted` | Claims service | Analytics, clearinghouse adapter (in an async design) | `claimId`, `payerId`, `totalCharge` |
| `rcm.claim-acknowledged` | Clearinghouse adapter | Claims service, work-queue service, analytics | `claimId`, `accepted`, `payerClaimControlNumber`, `rejectionReason` |
| `rcm.remittance-posted` | Remittance service | Patient billing, general-ledger feed, analytics | `claimId`, `traceNumber`, `paidAmount`, `patientResponsibility` |

**Ordering:** key every topic by `claimId` so events for one claim stay in order within a partition. A 277CA can still arrive after an 835 in edge cases (payers are not always ordered), so consumers check the claim's current status rather than assuming sequence. **Idempotency:** consumers de-duplicate on `(claimId, eventType, traceNumber or control number)`; Kafka delivers at least once. **Publishing:** write events to an outbox table in the same transaction as the state change and relay them to Kafka, so a crash cannot lose or invent events. **PHI:** carry IDs and amounts, not diagnoses or names, unless the consumer genuinely needs them.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3); the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS with TypeORM.

The key business rules are the pre-submission scrub (timely filing and diagnosis pointers) and remittance balancing. Full source: [`examples/healthcare/medical-claims-and-billing-revenue-cycle`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/medical-claims-and-billing-revenue-cycle).

**Scrubbing rule** (`ClaimScrubber.scrub`):

=== "Java"

    ```java
    public List<String> scrub(Claim claim, Payer payer, LocalDate today) {
        List<String> errors = new ArrayList<>();
        int diagnosisCount = claim.diagnosisCodeList().size();
        if (diagnosisCount == 0) {
            errors.add("claim has no diagnosis codes");
        }
        if (claim.getLines().isEmpty()) {
            errors.add("claim has no service lines");
        }
        for (ClaimLine line : claim.getLines()) {
            if (line.getDiagnosisPointer() < 1 || line.getDiagnosisPointer() > diagnosisCount) {
                errors.add("line %d points to diagnosis %d but the claim has %d"
                        .formatted(line.getLineNumber(), line.getDiagnosisPointer(), diagnosisCount));
            }
            if (line.getUnits() < 1 || line.getChargeAmount().signum() <= 0) {
                errors.add("line %d must have at least 1 unit and a positive charge".formatted(line.getLineNumber()));
            }
        }
        if (claim.getServiceDate().isAfter(today)) {
            errors.add("service date %s is in the future".formatted(claim.getServiceDate()));
        }
        LocalDate deadline = claim.getServiceDate().plusDays(payer.getTimelyFilingDays());
        if (today.isAfter(deadline)) {
            errors.add("timely filing limit of %d days for %s passed on %s"
                    .formatted(payer.getTimelyFilingDays(), payer.getName(), deadline));
        }
        return errors;
    }
    ```

=== "Python"

    ```python
    from datetime import date, timedelta

    def scrub(claim: Claim, payer: Payer, today: date) -> list[str]:
        errors: list[str] = []
        diagnosis_count = len(claim.diagnosis_code_list())
        if diagnosis_count == 0:
            errors.append("claim has no diagnosis codes")
        if not claim.lines:
            errors.append("claim has no service lines")
        for line in claim.lines:
            if not 1 <= line.diagnosis_pointer <= diagnosis_count:
                errors.append(f"line {line.line_number} points to diagnosis "
                              f"{line.diagnosis_pointer} but the claim has {diagnosis_count}")
            if line.units < 1 or line.charge_amount <= 0:
                errors.append(f"line {line.line_number} must have at least 1 unit and a positive charge")
        if claim.service_date > today:
            errors.append(f"service date {claim.service_date} is in the future")
        deadline = claim.service_date + timedelta(days=payer.timely_filing_days)
        if today > deadline:
            errors.append(f"timely filing limit of {payer.timely_filing_days} days "
                          f"for {payer.name} passed on {deadline}")
        return errors
    ```

=== "Node.js"

    ```typescript
    import { Injectable } from '@nestjs/common';
    import { addDays, isAfter, formatISO } from 'date-fns';

    @Injectable()
    export class ClaimScrubber {
      scrub(claim: Claim, payer: Payer, today: Date): string[] {
        const errors: string[] = [];
        const diagnosisCount = claim.diagnosisCodeList().length;
        if (diagnosisCount === 0) errors.push('claim has no diagnosis codes');
        if (claim.lines.length === 0) errors.push('claim has no service lines');
        for (const line of claim.lines) {
          if (line.diagnosisPointer < 1 || line.diagnosisPointer > diagnosisCount) {
            errors.push(`line ${line.lineNumber} points to diagnosis ${line.diagnosisPointer} but the claim has ${diagnosisCount}`);
          }
          // chargeAmount is a decimal.js Decimal: never use floating point for money
          if (line.units < 1 || line.chargeAmount.lte(0)) {
            errors.push(`line ${line.lineNumber} must have at least 1 unit and a positive charge`);
          }
        }
        if (isAfter(claim.serviceDate, today)) {
          errors.push(`service date ${formatISO(claim.serviceDate, { representation: 'date' })} is in the future`);
        }
        const deadline = addDays(claim.serviceDate, payer.timelyFilingDays);
        if (isAfter(today, deadline)) {
          errors.push(`timely filing limit of ${payer.timelyFilingDays} days for ${payer.name} passed on ${formatISO(deadline, { representation: 'date' })}`);
        }
        return errors;
      }
    }
    ```

**Service and controller** (`ClaimService.submit`, `ClaimService.postRemittance`, `ClaimController`):

=== "Java"

    ```java
    @Transactional
    public Claim submit(String claimId) {
        Claim claim = get(claimId);
        List<String> errors = scrubber.scrub(claim, payer(claim.getPayerId()), LocalDate.now(clock));
        if (!errors.isEmpty()) {
            throw new ClaimRuleException("Claim " + claimId + " failed scrubbing: " + String.join("; ", errors));
        }
        claim.markSubmitted(clock.instant());
        events.publishEvent(new ClaimSubmitted(claim.getId(), claim.getPayerId(), claim.getTotalCharge()));

        Acknowledgement ack = clearinghouse.submit(claim);
        if (ack.accepted()) {
            claim.markAccepted(ack.payerClaimControlNumber());
        } else {
            claim.markRejected(ack.rejectionReason());
        }
        events.publishEvent(new ClaimAcknowledged(claim.getId(), ack.accepted(), ack.payerClaimControlNumber(), ack.rejectionReason()));
        return claim;
    }

    @Transactional
    public Claim postRemittance(String claimId, RemittanceRequest r) {
        Claim claim = get(claimId);
        if (r.traceNumber().equals(claim.getRemittanceTrace())) {
            return claim;
        }
        BigDecimal adjusted = r.adjustments().stream().map(AdjustmentRequest::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (r.paidAmount().add(adjusted).compareTo(claim.getTotalCharge()) != 0) {
            throw new ClaimRuleException("Remittance %s does not balance: paid %s + adjustments %s != billed %s"
                    .formatted(r.traceNumber(), r.paidAmount(), adjusted, claim.getTotalCharge()));
        }
        BigDecimal patientShare = r.adjustments().stream()
                .filter(a -> "PR".equals(a.groupCode()))
                .map(AdjustmentRequest::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        claim.applyRemittance(r.traceNumber(), r.paidAmount(), patientShare);
        events.publishEvent(new RemittancePosted(claim.getId(), r.traceNumber(), r.paidAmount(), patientShare));
        return claim;
    }

    // ClaimController
    @PostMapping("/{id}/submit")
    public ClaimResponse submit(@PathVariable String id) {
        return ClaimResponse.from(service.submit(id));
    }

    @PostMapping("/{id}/remittances")
    public ClaimResponse postRemittance(@PathVariable String id, @Valid @RequestBody RemittanceRequest request) {
        return ClaimResponse.from(service.postRemittance(id, request));
    }
    ```

=== "Python"

    ```python
    from decimal import Decimal
    from fastapi import APIRouter, Depends
    from sqlalchemy.orm import Session

    router = APIRouter(prefix="/api/claims")

    class ClaimService:
        def __init__(self, db: Session, scrubber, clearinghouse, events, clock):
            self.db, self.scrubber, self.clearinghouse, self.events, self.clock = db, scrubber, clearinghouse, events, clock

        def submit(self, claim_id: str) -> Claim:
            with self.db.begin():
                claim = self.get(claim_id)
                errors = self.scrubber.scrub(claim, self.payer(claim.payer_id), self.clock.today())
                if errors:
                    raise ClaimRuleException(f"Claim {claim_id} failed scrubbing: " + "; ".join(errors))
                claim.mark_submitted(self.clock.now())
                self.events.publish(ClaimSubmitted(claim.id, claim.payer_id, claim.total_charge))
                ack = self.clearinghouse.submit(claim)
                if ack.accepted:
                    claim.mark_accepted(ack.payer_claim_control_number)
                else:
                    claim.mark_rejected(ack.rejection_reason)
                self.events.publish(ClaimAcknowledged(claim.id, ack.accepted,
                                                      ack.payer_claim_control_number, ack.rejection_reason))
                return claim

        def post_remittance(self, claim_id: str, r: RemittanceRequest) -> Claim:
            with self.db.begin():
                claim = self.get(claim_id)
                if r.trace_number == claim.remittance_trace:
                    return claim
                adjusted = sum((a.amount for a in r.adjustments), Decimal("0"))
                if r.paid_amount + adjusted != claim.total_charge:
                    raise ClaimRuleException(f"Remittance {r.trace_number} does not balance: paid {r.paid_amount} "
                                             f"+ adjustments {adjusted} != billed {claim.total_charge}")
                patient_share = sum((a.amount for a in r.adjustments if a.group_code == "PR"), Decimal("0"))
                claim.apply_remittance(r.trace_number, r.paid_amount, patient_share)
                self.events.publish(RemittancePosted(claim.id, r.trace_number, r.paid_amount, patient_share))
                return claim

    @router.post("/{claim_id}/submit", response_model=ClaimResponse)
    def submit(claim_id: str, service: ClaimService = Depends(claim_service)):
        return ClaimResponse.from_claim(service.submit(claim_id))

    @router.post("/{claim_id}/remittances", response_model=ClaimResponse)
    def post_remittance(claim_id: str, request: RemittanceRequest, service: ClaimService = Depends(claim_service)):
        return ClaimResponse.from_claim(service.post_remittance(claim_id, request))
    ```

=== "Node.js"

    ```typescript
    import { Body, Controller, Injectable, Param, Post } from '@nestjs/common';
    import { EventEmitter2 } from '@nestjs/event-emitter';
    import { Decimal } from 'decimal.js';
    import { DataSource } from 'typeorm';

    @Injectable()
    export class ClaimService {
      constructor(private readonly ds: DataSource, private readonly scrubber: ClaimScrubber,
                  private readonly clearinghouse: ClearinghouseGateway, private readonly events: EventEmitter2,
                  private readonly clock: Clock) {}

      submit(claimId: string): Promise<Claim> {
        return this.ds.transaction(async (em) => {
          const claim = await this.get(em, claimId);
          const errors = this.scrubber.scrub(claim, await this.payer(em, claim.payerId), this.clock.today());
          if (errors.length) throw new ClaimRuleException(`Claim ${claimId} failed scrubbing: ${errors.join('; ')}`);
          claim.markSubmitted(this.clock.now());
          this.events.emit('rcm.claim-submitted', { claimId: claim.id, payerId: claim.payerId, totalCharge: claim.totalCharge });
          const ack = await this.clearinghouse.submit(claim);
          if (ack.accepted) claim.markAccepted(ack.payerClaimControlNumber);
          else claim.markRejected(ack.rejectionReason);
          this.events.emit('rcm.claim-acknowledged', { claimId: claim.id, ...ack });
          return em.save(claim);
        });
      }

      postRemittance(claimId: string, r: RemittanceRequest): Promise<Claim> {
        return this.ds.transaction(async (em) => {
          const claim = await this.get(em, claimId);
          if (r.traceNumber === claim.remittanceTrace) return claim;
          const adjusted = r.adjustments.reduce((sum, a) => sum.plus(a.amount), new Decimal(0));
          if (!new Decimal(r.paidAmount).plus(adjusted).equals(claim.totalCharge)) {
            throw new ClaimRuleException(`Remittance ${r.traceNumber} does not balance: paid ${r.paidAmount} + adjustments ${adjusted} != billed ${claim.totalCharge}`);
          }
          const patientShare = r.adjustments.filter((a) => a.groupCode === 'PR')
            .reduce((sum, a) => sum.plus(a.amount), new Decimal(0));
          claim.applyRemittance(r.traceNumber, new Decimal(r.paidAmount), patientShare);
          this.events.emit('rcm.remittance-posted', { claimId: claim.id, traceNumber: r.traceNumber, paidAmount: r.paidAmount, patientResponsibility: patientShare });
          return em.save(claim);
        });
      }
    }

    @Controller('api/claims')
    export class ClaimController {
      constructor(private readonly service: ClaimService) {}

      @Post(':id/submit')
      async submit(@Param('id') id: string): Promise<ClaimResponse> {
        return ClaimResponse.from(await this.service.submit(id));
      }

      @Post(':id/remittances')
      async postRemittance(@Param('id') id: string, @Body() request: RemittanceRequest): Promise<ClaimResponse> {
        return ClaimResponse.from(await this.service.postRemittance(id, request));
      }
    }
    ```

## Frontend Screen

The billing specialist's work queue: rejected claims with the reason and a resubmit action.

```tsx
import { useEffect, useState } from 'react';

type ClaimStatus = 'DRAFT' | 'SUBMITTED' | 'ACCEPTED' | 'REJECTED' | 'PAID' | 'DENIED';

interface Claim {
  id: string;
  patientName: string;
  payerId: string;
  serviceDate: string;
  status: ClaimStatus;
  totalCharge: number;
  rejectionReason: string | null;
}

interface Problem { title: string; detail: string }

export function RejectedClaimsQueue() {
  const [claims, setClaims] = useState<Claim[]>([]);
  const [message, setMessage] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);

  const load = async () => {
    const res = await fetch('/api/claims?status=REJECTED');
    setClaims(await res.json());
  };

  useEffect(() => { void load(); }, []);

  const resubmit = async (id: string) => {
    setBusyId(id);
    setMessage(null);
    const res = await fetch(`/api/claims/${id}/submit`, { method: 'POST' });
    if (res.ok) {
      const claim: Claim = await res.json();
      setMessage(`${claim.id} is now ${claim.status}`);
    } else {
      const problem: Problem = await res.json();
      setMessage(`${problem.title}: ${problem.detail}`);
    }
    setBusyId(null);
    await load();
  };

  const money = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });

  return (
    <section aria-labelledby="queue-title">
      <h2 id="queue-title">Rejected claims ({claims.length})</h2>
      {message && <p role="status">{message}</p>}
      <table>
        <thead>
          <tr><th>Claim</th><th>Patient</th><th>Payer</th><th>Service date</th><th>Charge</th><th>Reason</th><th /></tr>
        </thead>
        <tbody>
          {claims.map((c) => (
            <tr key={c.id}>
              <td>{c.id}</td>
              <td>{c.patientName}</td>
              <td>{c.payerId}</td>
              <td>{c.serviceDate}</td>
              <td>{money.format(c.totalCharge)}</td>
              <td>{c.rejectionReason}</td>
              <td>
                <button onClick={() => resubmit(c.id)} disabled={busyId === c.id}>
                  {busyId === c.id ? 'Submitting…' : 'Resubmit'}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
```

In a real workbench the biller first edits the demographics or codes in a claim editor; resubmitting an unchanged claim gets the same rejection.

## Cloud Deployment

- **Compute:** claims, remittance, clearinghouse-adapter, work-queue and patient-billing services as Deployments on **Amazon EKS**, with IAM Roles for Service Accounts (IRSA) for least-privilege AWS access.
- **Data:** **Amazon RDS for PostgreSQL** or **Aurora PostgreSQL** (Multi-AZ, encrypted with AWS KMS, automated backups and point-in-time recovery).
- **Events:** **Amazon MSK** (managed Apache Kafka) with TLS and IAM auth.
- **Files:** 837/835 batches in **Amazon S3** with SSE-KMS, versioning and Object Lock where retention rules apply; **AWS Transfer Family** if the clearinghouse uses SFTP.
- **Secrets:** clearinghouse credentials in **AWS Secrets Manager**, mounted via the Secrets Store CSI driver.
- **Edge:** Application Load Balancer + AWS WAF in front of the API; internal services reachable only inside the VPC.

```hcl
resource "aws_db_instance" "claims" {
  identifier                   = "rcm-claims"
  engine                       = "postgres"
  engine_version               = "16"
  instance_class               = "db.r6g.large"
  allocated_storage            = 200
  multi_az                     = true
  storage_encrypted            = true
  kms_key_id                   = aws_kms_key.phi.arn
  db_subnet_group_name         = aws_db_subnet_group.private.name
  vpc_security_group_ids       = [aws_security_group.claims_db.id]
  username                     = "rcm_admin"
  manage_master_user_password  = true
  backup_retention_period      = 35
  deletion_protection          = true
  performance_insights_enabled = true
  performance_insights_kms_key_id = aws_kms_key.phi.arn
}
```

**Security:** in the US, sign a Business Associate Addendum (BAA) with AWS and use only HIPAA-eligible services for PHI; encrypt in transit and at rest; restrict PHI access by role and log it (CloudTrail, database audit logs). **Scaling:** the claims API scales on CPU and request rate with the Horizontal Pod Autoscaler; remittance parsing is batch-heavy (large 835 files arrive at once), so scale its consumers on Kafka consumer lag (for example with KEDA). **Observability:** the OpenTelemetry Java agent emits traces and metrics through the AWS Distro for OpenTelemetry collector to **CloudWatch** (and X-Ray for traces). Track business metrics as well as technical ones: first-pass acceptance rate, rejections by reason, days in A/R, unbalanced ERAs and claims within 15 days of their filing deadline. Never put PHI in span attributes or log lines.

## Non-Functional Requirements

| Requirement | Expectation | How the design meets it |
|---|---|---|
| Availability | Billing workbench available in business hours of every time zone served; batch jobs can tolerate short outages | Multi-AZ RDS and EKS node groups; clearinghouse calls are async and retried, so a clearinghouse outage queues work instead of failing users |
| Latency | Claim read/submit under a second for the user; acknowledgements and remittances can take hours or days | Scrubbing is in-process; payer responses are consumed asynchronously |
| Consistency | Money is exact; a claim's status and balance are never contradictory | Single-aggregate transactions, `numeric` money, optimistic locking (`@Version`), balancing check, idempotent posting by trace number |
| Audit | Who created, changed, submitted and posted every claim, and with which data | Append-only status history and event log; original 837/835 files retained in S3 |
| Compliance | HIPAA privacy and security rules and X12 transaction standards in the US; national equivalents elsewhere; record retention per law and payer contracts | Encryption, least privilege, PHI minimisation in events and logs, retained source files, code-set validation by service date |
| Durability | No lost claim or payment | Transactional outbox, Kafka replication, PITR backups |

## Runnable Example

The example implements the claim lifecycle end to end with Spring Boot 3 and H2: create a claim from an encounter (one claim per encounter), scrub it (timely filing, diagnosis pointers, charges, future dates), submit it through a stub clearinghouse that accepts or rejects it, and post a balanced, idempotent 835 remittance that sets the claim to PAID or DENIED and computes patient responsibility. Domain events stand in for the Kafka topics and are consumed by an `@EventListener`.

Source: [`examples/healthcare/medical-claims-and-billing-revenue-cycle`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/healthcare/medical-claims-and-billing-revenue-cycle)

```bash
cd examples/healthcare/medical-claims-and-billing-revenue-cycle
mvn spring-boot:run      # http://localhost:8080
mvn verify               # unit + API tests
```

Submit the seeded clean claim:

```bash
curl -s -X POST localhost:8080/api/claims/clm-1001/submit
```

```json
{"id":"clm-1001","encounterId":"enc-5001","patientName":"Maya Okafor","payerId":"bluepine","serviceDate":"<today minus 10 days>",
 "diagnosisCodes":["J02.9"],"status":"ACCEPTED","totalCharge":225.00,"paidAmount":null,"patientResponsibility":null,
 "payerClaimControlNumber":"PCN-CLM-1001","rejectionReason":null,"lines":[{"lineNumber":1,"procedureCode":"99213","units":1,"chargeAmount":180.00,"diagnosisPointer":1},{"lineNumber":2,"procedureCode":"87880","units":1,"chargeAmount":45.00,"diagnosisPointer":1}]}
```

Try to submit the claim that missed Bluepine's 90-day filing limit:

```bash
curl -s -X POST localhost:8080/api/claims/clm-1002/submit
```

```json
{"type":"about:blank","title":"Billing rule violated","status":422,
 "detail":"Claim clm-1002 failed scrubbing: timely filing limit of 90 days for Bluepine Health Plan passed on <service date plus 90 days>",
 "instance":"/api/claims/clm-1002/submit"}
```

| Class | Package | Responsibility |
|---|---|---|
| `Claim` | `domain` | Claim aggregate: lines, totals, status changes through `moveTo` |
| `ClaimLine` | `domain` | One billed service with procedure code, units, charge, diagnosis pointer |
| `ClaimStatus` | `domain` | Lifecycle enum and legal transitions |
| `Payer` | `domain` | Health plan with its timely-filing limit |
| `ClaimEvents` | `domain` | `ClaimSubmitted`, `ClaimAcknowledged`, `RemittancePosted` |
| `ClaimRepository` | `repository` | Claims by ID, encounter and status |
| `PayerRepository` | `repository` | Payer lookup |
| `ClaimScrubber` | `service` | Pre-submission edits (pure function) |
| `ClaimService` | `service` | Create, submit, post remittance; publishes events |
| `ClaimRuleException` | `service` | Billing-rule violation, mapped to 422 |
| `NotFoundException` | `service` | Missing claim or payer, mapped to 404 |
| `ClaimController` | `api` | REST endpoints under `/api/claims` |
| `ClaimDtos` | `api` | Request/response records with validation |
| `ApiExceptionHandler` | `api` | Exceptions to `ProblemDetail` (400, 404, 409, 422) |
| `ClearinghouseGateway` | `integration` | Port to the clearinghouse |
| `StubClearinghouseGateway` | `integration` | Deterministic stub: member IDs starting `ZZ` are rejected |
| `ClaimEventListener` | `integration` | Stand-in for Kafka consumers |

## UML Diagrams

### Class Diagram

The controller depends only on the service; the service coordinates the scrubber, repositories, the clearinghouse port and the event publisher, while the `Claim` aggregate guards its own status.

```mermaid
classDiagram
    class ClaimController {
        +create(CreateClaimRequest) ResponseEntity
        +get(String id) ClaimResponse
        +byStatus(ClaimStatus) List
        +submit(String id) ClaimResponse
        +postRemittance(String id, RemittanceRequest) ClaimResponse
    }
    class ClaimService {
        +create(CreateClaimRequest) Claim
        +submit(String claimId) Claim
        +postRemittance(String claimId, RemittanceRequest) Claim
        +get(String claimId) Claim
        +byStatus(ClaimStatus) List
    }
    class ClaimScrubber {
        +scrub(Claim, Payer, LocalDate) List
    }
    class ClaimRepository {
        <<interface>>
        +findByEncounterId(String) Optional
        +findByStatusOrderByServiceDate(ClaimStatus) List
    }
    class PayerRepository {
        <<interface>>
    }
    class ClearinghouseGateway {
        <<interface>>
        +submit(Claim) Acknowledgement
    }
    class StubClearinghouseGateway
    class ClaimEventListener {
        +onSubmitted(ClaimSubmitted)
        +onAcknowledged(ClaimAcknowledged)
        +onRemittancePosted(RemittancePosted)
    }
    class Claim {
        -String id
        -String encounterId
        -ClaimStatus status
        -BigDecimal totalCharge
        -BigDecimal paidAmount
        -BigDecimal patientResponsibility
        -String remittanceTrace
        +addLine(String, int, BigDecimal, int)
        +markSubmitted(Instant)
        +markAccepted(String)
        +markRejected(String)
        +applyRemittance(String, BigDecimal, BigDecimal)
        -moveTo(ClaimStatus)
    }
    class ClaimLine {
        -int lineNumber
        -String procedureCode
        -int units
        -BigDecimal chargeAmount
        -int diagnosisPointer
    }
    class Payer {
        -String id
        -String name
        -int timelyFilingDays
    }
    class ClaimStatus {
        <<enumeration>>
        DRAFT
        SUBMITTED
        ACCEPTED
        REJECTED
        PAID
        DENIED
        +canMoveTo(ClaimStatus) boolean
    }
    class ClaimSubmitted {
        <<record>>
    }
    class ClaimAcknowledged {
        <<record>>
    }
    class RemittancePosted {
        <<record>>
    }
    ClaimController --> ClaimService
    ClaimService --> ClaimScrubber
    ClaimService --> ClaimRepository
    ClaimService --> PayerRepository
    ClaimService --> ClearinghouseGateway
    StubClearinghouseGateway ..|> ClearinghouseGateway
    ClaimService ..> ClaimSubmitted : publishes
    ClaimService ..> ClaimAcknowledged : publishes
    ClaimService ..> RemittancePosted : publishes
    ClaimEventListener ..> ClaimSubmitted : consumes
    ClaimEventListener ..> ClaimAcknowledged : consumes
    ClaimEventListener ..> RemittancePosted : consumes
    Claim "1" *-- "many" ClaimLine
    Claim --> ClaimStatus
    ClaimRepository ..> Claim
    PayerRepository ..> Payer
```

### Sequence Diagram (control flow)

`POST /api/claims/{id}/submit` through the code. A scrub failure throws before any state change, so the claim stays DRAFT and no event is published.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as ClaimController
    participant Service as ClaimService
    participant Repo as ClaimRepository
    participant Scrubber as ClaimScrubber
    participant CH as StubClearinghouseGateway
    participant Pub as ApplicationEventPublisher
    participant Listener as ClaimEventListener
    Client->>Controller: POST /api/claims/clm-1001/submit
    Controller->>Service: submit(id)
    Service->>Repo: findById(id)
    Repo-->>Service: Claim (DRAFT)
    Service->>Scrubber: scrub(claim, payer, today)
    alt edits failed
        Scrubber-->>Service: errors
        Service-->>Controller: throw ClaimRuleException
        Controller-->>Client: 422 ProblemDetail
    else clean claim
        Scrubber-->>Service: no errors
        Service->>Service: claim.markSubmitted(now)
        Service->>Pub: publishEvent(ClaimSubmitted)
        Pub->>Listener: onSubmitted
        Service->>CH: submit(claim)
        CH-->>Service: Acknowledgement(accepted)
        Service->>Service: claim.markAccepted(pccn)
        Service->>Pub: publishEvent(ClaimAcknowledged)
        Pub->>Listener: onAcknowledged
        Service-->>Controller: Claim (ACCEPTED)
        Controller-->>Client: 200 ClaimResponse
    end
```

### State Diagram

The `ClaimStatus` enum and its `next()` transitions; `Claim.moveTo` rejects anything else with HTTP 409.

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> SUBMITTED : submit (scrub passed)
    SUBMITTED --> ACCEPTED : 277CA accepted
    SUBMITTED --> REJECTED : 277CA rejected
    REJECTED --> SUBMITTED : resubmit
    ACCEPTED --> PAID : remittance paid > 0
    ACCEPTED --> DENIED : remittance paid = 0
    PAID --> [*]
    DENIED --> [*]
```

### Activity Diagram

The decision logic inside `ClaimScrubber.scrub`: every edit runs and adds to the error list, so the biller sees all problems at once instead of one per attempt.

```mermaid
flowchart TD
    S(["scrub(claim, payer, today)"]) --> D{"diagnosis codes empty?"}
    D -->|yes| D1["add: no diagnosis codes"]
    D -->|no| L
    D1 --> L{"service lines empty?"}
    L -->|yes| L1["add: no service lines"]
    L -->|no| LOOP
    L1 --> LOOP["for each line"]
    LOOP --> P{"pointer between 1 and diagnosis count?"}
    P -->|no| P1["add: bad diagnosis pointer"]
    P -->|yes| U
    P1 --> U{"units >= 1 and charge > 0?"}
    U -->|no| U1["add: bad units or charge"]
    U -->|yes| NEXT
    U1 --> NEXT{"more lines?"}
    NEXT -->|yes| LOOP
    NEXT -->|no| F{"service date after today?"}
    F -->|yes| F1["add: future service date"]
    F -->|no| T
    F1 --> T{"today after service date + timely filing days?"}
    T -->|yes| T1["add: timely filing passed"]
    T -->|no| R
    T1 --> R(["return errors"])
```

## AI Opportunities

1. **Denial prediction before submission.** A model scores each claim's denial risk and the likely reason (missing prior authorization, medical necessity, coding mismatch) so billers fix it first. *Data:* historical claims, 835 CARC/RARC outcomes, payer, codes, provider. *Risk/control:* models learn yesterday's payer behaviour, so monitor drift by payer; show the features behind each score; humans decide.
2. **Coding assistance from clinical notes.** NLP or LLM suggestions of CPT and ICD-10 codes from documentation. *Data:* clinical notes, final coded encounters, coding guidelines. *Risk/control:* suggesting a higher level than documented is a compliance risk (upcoding); require certified-coder review, cite the supporting text for each code, audit acceptance rates.
3. **Denial and appeal letter drafting.** An LLM agent gathers the remittance, the payer policy and relevant notes and drafts an appeal. *Data:* 835 details, payer medical policies, chart excerpts. *Risk/control:* hallucinated policy citations or clinical facts; ground the draft only in retrieved documents, keep PHI inside a HIPAA-compliant environment, and have a human sign every appeal.
4. **Remittance and payment matching.** ML matches EFT deposits and ERAs that do not reassociate cleanly and classifies posting exceptions. *Data:* bank files, 835 trace numbers, posting history. *Risk/control:* a wrong match misstates cash; auto-post only above a confidence threshold and keep a reversible audit trail.
5. **Patient payment estimates and propensity to pay.** Estimate out-of-pocket cost and suggest payment plans. *Data:* eligibility (270/271), contract rates, prior balances. *Risk/control:* bias and fairness in who is offered plans or sent to collections; explainability and regulatory limits on credit-like decisions.

## Common Pitfalls

- **Using `double` for money.** Rounding drift makes remittances fail to balance. Use `BigDecimal` / `numeric` and fixed scale everywhere, including JSON parsing.
- **Treating the 277CA acceptance as "paid".** Accepted only means the payer will adjudicate. Cash arrives (or not) with the 835 weeks later.
- **Creating a new claim to fix an old one.** Payers deny duplicates. Use replacement (frequency 7) or void (frequency 8) with the original payer claim control number.
- **Posting by claim ID alone.** Payers split, bundle, reverse and repay. Key postings on trace number, payer claim number and line, and support negative (reversal) postings.
- **Hard-coding a single filing limit.** Limits vary by payer, plan and contract, and corrected claims and appeals have their own. Make them configuration with an effective date.
- **Billing patients before adjudication.** Wait for patient responsibility from the payer, except for copays collected at the visit under the plan's rules.
- **Logging PHI.** Claim payloads in logs, traces or Kafka topics become an uncontrolled copy of protected data. Log IDs, not contents.
- **Ignoring code-set effective dates.** Validate CPT/HCPCS/ICD-10 against the version in force on the service date.
- **Synchronous calls to the clearinghouse in the user's request.** Real acknowledgements are asynchronous and can be slow; the example does it synchronously only for simplicity.

## Interview Questions

### Junior

1. **What is the difference between a rejection and a denial?**
   A rejection is refused at the front end (clearinghouse or payer intake) because of bad or missing data and was never adjudicated; fix and resubmit. A denial is an adjudication decision not to pay; it needs a corrected claim or an appeal.
2. **Why store money as `BigDecimal` or `numeric` rather than `double`?**
   Binary floating point cannot represent most decimal amounts exactly, so sums drift and balance checks fail. Decimal types give exact cents.
3. **What does a diagnosis pointer do?**
   It links each service line to the diagnosis (or diagnoses) on the claim that justify it, which payers use to judge medical necessity. A pointer to a non-existent diagnosis is a common rejection.

### Mid-Level

1. **How do you make remittance posting idempotent?**
   Key each posting on payer trace number + claim (and line), store it with a unique constraint, and treat a replay as a no-op. Handle reversals as separate negative postings so history is preserved.
2. **A clearinghouse call succeeds but your database commit fails. What happens and how do you prevent it?**
   The payer has a claim you think is still DRAFT, so it may be resent as a duplicate. Use a transactional outbox: commit the status change and an outbound message together, send from the outbox, and include a stable claim control number so retries are recognised.
3. **How would you implement timely-filing alerts?**
   Store limits per payer with effective dates, compute the deadline from the service date, index unsubmitted/rejected claims by deadline, and run a scheduled job that raises work items at thresholds (for example 30 and 15 days left) and emits metrics.

### Senior / Architect

1. **Design a claims platform for a 500-provider group with several clearinghouses.**
   Key points: claim aggregate service with clear lifecycle; clearinghouse adapters behind a port with async acknowledgements; Kafka keyed by claim ID with outbox; rules engine for payer edits with versioned configuration; S3 archive of raw X12; work queues by reason and deadline; PHI controls and audit; metrics on first-pass yield and A/R ageing.
2. **How do you model claim corrections, reversals and secondary billing without losing history?**
   Key points: immutable claim versions or event-sourced history; frequency codes 1/7/8 linked to the original payer claim number; remittance as append-only postings with reversals; per-payer balances on the account; coordination-of-benefits sequence (primary then secondary with primary adjudication data).
3. **The CFO wants real-time cash forecasting from claims data. What are the trade-offs?**
   Key points: accepted claims are not cash; use historical paid-to-billed ratios by payer and code, payment lag distributions and denial rates; event stream into an analytics store rather than querying OLTP; data freshness vs accuracy; PHI minimisation in the analytics copy; explain forecast confidence rather than a single number.

## Further Learning

- ASC X12 HIPAA transactions: 837P/837I, 835, 276/277, 277CA, 999
- CMS-1500 and UB-04 claim forms and the NUCC / NUBC data specifications
- CPT, HCPCS Level II and ICD-10-CM coding systems and their update cycles
- CARC and RARC code lists (claim adjustment and remittance advice remark codes)
- National Correct Coding Initiative (NCCI) edits
- HIPAA Privacy and Security Rules, and the CAQH CORE operating rules
- HL7 FHIR financial resources (Claim, ClaimResponse, ExplanationOfBenefit)
- Healthcare Financial Management Association (HFMA) revenue cycle KPIs

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
