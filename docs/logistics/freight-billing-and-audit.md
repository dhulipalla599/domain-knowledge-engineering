---
title: "Freight Billing and Audit"
domain: "Logistics"
generated: '2026-12-28'
author: dhulipalla599
reviewer: naveenks720
example: examples/logistics/freight-billing-and-audit
---

# Freight Billing and Audit

> **Domain:** Logistics · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 28, 2026

> **Runnable code:** [`examples/logistics/freight-billing-and-audit`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/freight-billing-and-audit)

## Explain It Like I'm Five

Imagine you ask a neighbour to carry your toy box to Grandma's house, and you agree on five coins. Later the neighbour hands you a note asking for seven coins: five for carrying, and two for "waiting at the door". You check your promise, and you call Grandma to ask whether the box arrived and whether there really was any waiting. If there was no waiting, you say so, agree on five coins and pay. You also write down that you paid, so the same note cannot be used to ask you again next week.

In a real business, the neighbour is the **carrier**, the promise is the **rate agreement**, Grandma's answer is the **proof of delivery**, and checking the note before paying is the **freight audit**.

## Business Overview

**Freight billing and audit** covers everything between "the carrier moved the goods" and "the carrier was paid the right amount". The company buying transport receives the carrier's invoice, matches it to a shipment, works out what the contract says it should cost, compares the two, settles any difference and releases payment. This page takes the view of that buyer, usually a shipper or a third-party logistics provider (3PL). Carriers run the mirror image: rating, invoicing and collecting.

Why the business cares:

- **Cost control.** Freight prices have many parts: base rate, fuel surcharge, minimums and extra services. Each part is a chance for a wrong rate, a wrong weight or a duplicate bill.
- **Financial accuracy.** The transport cost is known, roughly, on the day the goods ship, but the invoice arrives later. Finance books an **accrual** in between, and a good audit keeps it close to reality.
- **Carrier relationships.** Carriers need predictable payment. Slow or careless disputes can cost a shipper capacity when trucks are scarce.
- **Regulation and contracts.** Rules on tax, invoice content, record keeping and time limits for disputes vary by country, transport mode and contract. In the US, for example, federal law sets time limits for contesting motor carrier charges and for suing over them. In many countries, value added tax and electronic invoicing rules decide what a valid invoice looks like. Confirm the specifics with legal and tax teams.
- **Better decisions.** Audited cost by lane, carrier and customer feeds pricing, budgeting and the next round of carrier negotiations.

**Where it sits in the value chain:** rate procurement → shipment booking → transport and tracking → proof of delivery → **freight billing and audit** → accounts payable, cost allocation and carrier scorecards.

## Real-World Example

**Brightmoor Home Goods** is a fictional retailer in Denver. It ships to Salt Lake City with **Halden Freight** (`HLDN`), a fictional trucking company. The contract rate on this lane rose from 2.50 to 2.65 USD per mile on 1 December 2026, plus a 24% fuel surcharge.

1. **Shipment.** `SHP-7002` is picked up on 28 November, travels 520 miles and is delivered on 30 November with a signed proof of delivery.
2. **Invoice.** On 10 December Halden sends invoice `HL-9002` for 1,858.72 USD: linehaul 1,378.00, fuel 330.72 and detention 150.00.
3. **Match.** The system finds the shipment, confirms the carrier and the proof of delivery, and sees no earlier invoice for it.
4. **Re-rate.** The pickup was in November, so the old rate applies: 520 × 2.50 = 1,300.00, plus 24% fuel = 312.00. The total is 1,612.00.
5. **Audit.** Linehaul is 78.00 too high, fuel is 18.72 too high, and nobody at Brightmoor authorized detention. The overcharge is 246.72, so the invoice goes to `IN_DISPUTE` and Halden is told why.
6. **Resolution.** Freight auditor **Priya Nolan** talks to **Owen Marsh** in Halden's billing team. Halden had applied the December rate by mistake and has no record to support the detention. They agree on 1,612.00.
7. **Payment.** Priya records the resolution and the invoice becomes `APPROVED`. Accounts payable pays 1,612.00 and it becomes `PAID`.
8. **Repeat.** A week later Halden's system resends the bill as `hl 9002`. It is refused as a duplicate.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Carrier billing team | Fast, clear answers and payment on time | Unexplained short payments and silent disputes |
| Freight auditor | Only the exceptions, with the evidence beside them | Hundreds of trivial differences to review by hand |
| Accounts payable clerk | Approved amounts that are safe to pay | Paying twice, or paying a disputed bill |
| Transport procurement manager | Contract rates applied as negotiated | Savings won in negotiation lost in billing |
| Finance controller | Accurate accruals and a complete audit trail | Surprises at month end and audit findings |
| Operations planner | Quick confirmation of extra services requested | Being chased weeks later about a forgotten wait |

## Use Case Diagram

```mermaid
flowchart LR
    carrier["👤 Carrier billing team"]
    auditor["👤 Freight auditor"]
    clerk["👤 Accounts payable clerk"]
    procurement["👤 Transport procurement manager"]
    controller["👤 Finance controller"]
    planner["👤 Operations planner"]

    subgraph system["Freight Billing and Audit System"]
        uc1(["Submit freight invoice"])
        uc2(["Match invoice to shipment"])
        uc3(["Audit charges against contract"])
        uc4(["Resolve dispute"])
        uc5(["Reject invoice"])
        uc6(["Release payment"])
        uc7(["Maintain rate agreements"])
        uc8(["Authorize accessorial"])
        uc9(["Review audit results"])
    end

    carrier --> uc1
    auditor --> uc4
    auditor --> uc5
    auditor --> uc9
    clerk --> uc6
    procurement --> uc7
    controller --> uc9
    planner --> uc8
    uc1 -.->|include| uc2
    uc1 -.->|include| uc3
    uc4 -.->|extend| uc3
    uc5 -.->|extend| uc3
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Submit freight invoice | Carrier billing team | Get paid for a delivered shipment | Invoice stored once and audited |
| Match invoice to shipment | System | Prove the bill belongs to real, delivered work | Shipment, carrier and proof of delivery confirmed |
| Audit charges against contract | System | Find differences line by line | Invoice is `APPROVED` or `IN_DISPUTE` |
| Resolve dispute | Freight auditor | Agree a fair amount with the carrier | Invoice is `APPROVED` at the agreed amount |
| Reject invoice | Freight auditor | Refuse a bill that needs to be reissued | Invoice is `REJECTED` and the shipment can be billed again |
| Release payment | Accounts payable clerk | Pay the approved amount once | Invoice is `PAID` with a payment reference |
| Maintain rate agreements | Transport procurement manager | Keep prices current | New agreement with clear effective dates |
| Authorize accessorial | Operations planner | Record extra services actually requested | Charge is accepted during the audit |
| Review audit results | Finance controller, freight auditor | See status, overcharges and evidence | Reliable cost and dispute reporting |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Linehaul | The base price for moving the goods from origin to destination |
| Fuel surcharge | An extra amount, often a percentage or a per-mile fee, that follows a published fuel price |
| Accessorial | A charge for an extra service, such as a liftgate or an inside delivery |
| Detention | A charge for keeping the driver or equipment waiting beyond the free time |
| Rate agreement | The contract price for a carrier and lane, valid between two dates |
| Lane | An origin and destination pair, such as Denver to Salt Lake City |
| SCAC | Standard Carrier Alpha Code, a short code that identifies a carrier, used mainly in North America |
| BOL | Bill of lading: the shipping document that describes the goods and acts as a receipt |
| POD | Proof of delivery: evidence that the goods arrived, such as a signature or photo |
| Tolerance | A difference small enough to pay without asking |
| Short pay | Paying less than the invoice, with a reason |
| Accrual | The cost finance books before the real invoice arrives |

## Process Flow

The carrier submits an invoice after delivery. The system first asks whether it has seen this bill before, then whether it can match the bill to a delivered shipment of that carrier. If so, it re-rates the shipment using the agreement in force on the pickup date and compares each charge. Differences within tolerance are approved automatically. Larger ones, and any accessorial nobody authorized, go to a freight auditor, who agrees an amount or rejects the invoice. Only approved invoices reach accounts payable.

```mermaid
flowchart TD
    A["Carrier submits invoice"] --> B{"Seen before?"}
    B -- "Yes" --> B1["Refuse as duplicate"]
    B -- "No" --> C{"Matches a delivered shipment?"}
    C -- "No" --> C1["Refuse with reason"]
    C1 --> C2["Carrier corrects the bill or sends the POD"]
    C2 --> A
    C -- "Yes" --> D["Re-rate using the contract at pickup date"]
    D --> E{"Lines authorized and within tolerance?"}
    E -- "Yes" --> F["Approve billed amount"]
    E -- "No" --> G["Open dispute and notify carrier"]
    G --> H{"Auditor decision"}
    H -- "Amount agreed" --> I["Approve agreed amount"]
    H -- "Bill must be reissued" --> J["Reject invoice"]
    J --> A
    F --> K["Pay once"]
    I --> K
    K --> L["Release accrual and record actual cost"]
```

```mermaid
sequenceDiagram
    actor Carrier as Carrier billing team
    participant Audit as Freight Audit Service
    participant TMS as Shipment data
    participant Rates as Rate agreements
    actor Clerk as Accounts payable clerk
    participant ERP as Accounts payable system
    Carrier->>Audit: Submit invoice
    Audit->>Audit: Check for duplicates
    Audit->>TMS: Find shipment and POD
    TMS-->>Audit: Delivered, carrier confirmed
    Audit->>Rates: Find agreement at pickup date
    Rates-->>Audit: Contract rate
    Audit->>Audit: Compare each charge line
    Audit-->>Carrier: Invoice approved
    Clerk->>Audit: Release payment
    Audit->>ERP: Pay with idempotency key
    ERP-->>Audit: Payment reference
    Audit-->>Clerk: Invoice paid
```

## Business Rules and Edge Cases

The amounts and choices below are the policy of the fictional Brightmoor. Real tolerances and evidence rules are set by each company and contract.

1. **The service date picks the rate, not the invoice date.** Here the pickup date decides. Some contracts use the tender or delivery date, so store the rule with the contract.
2. **Duplicates rarely look identical.** `HL-9002` and `hl 9002` are the same bill. Compare a normalized number per carrier, and back it with a unique constraint, because two requests can arrive at the same moment.
3. **One active invoice per shipment.** A new invoice number for an already billed shipment is refused unless the first invoice was rejected. Real operations also need **balance due** invoices for charges found later, and these should be a separate document type rather than a gap in the rule.
4. **No proof of delivery, no audit.** Many shippers require a POD before paying. Some contracts only need it on request.
5. **Tolerance is the smaller of two limits.** Brightmoor accepts up to 10.00 or 2% of the contract total, whichever is lower. A fixed amount alone is too generous on small shipments, and a percentage alone is too generous on large ones.
6. **Undercharges must not hide overcharges.** If linehaul is 50.00 too high and fuel is 50.00 too low, the totals match but the bill is still wrong. Sum the overcharges by line.
7. **Unauthorized extras are always disputed.** The tolerance covers small price differences, not services nobody requested.
8. **Repeated charge codes are refused.** Two `FUEL` lines could each match the contract and be approved together at double the price.
9. **The agreed amount has limits.** A resolution cannot go below the undisputed part or above the billed total.
10. **Never pay a disputed invoice, and never pay twice.** The status check blocks the first, and an idempotency key covers the case where payment succeeds but the response is lost. Some companies pay the undisputed part right away; that needs partial payments in the model.
11. **Money needs exact decimals and one rounding rule.** Round linehaul first, then calculate fuel on the rounded value, if that is what the contract says. Never compare amounts in different currencies.

## From Business to System

| Business concept or step | System component | Data entity | Event |
|---|---|---|---|
| Carrier submits invoice | `FreightInvoiceController`, `FreightAuditService.submit` | `freight_invoice`, `charge_line` | `freight.invoice.received` |
| Duplicate check | `FreightInvoiceRepository` and unique constraint | `freight_invoice.normalized_number` | none, request refused with 409 |
| Match to a delivered shipment | `FreightAuditService` | `shipment` | none, request refused with 422 |
| Re-rate from contract | `RateAgreement.expectedCharges` | `rate_agreement` | none, internal step |
| Audit within tolerance | `FreightInvoice.audit` | `charge_line.expected`, `charge_line.result` | `freight.invoice.approved` |
| Open dispute | `FreightInvoice.audit` | `freight_invoice.status` | `freight.invoice.disputed` |
| Resolve dispute | `FreightInvoice.resolve` | `freight_invoice.payable_amount` | `freight.invoice.approved` |
| Reject invoice | `FreightInvoice.reject` | `freight_invoice.note` | `freight.invoice.rejected` |
| Release payment | `PaymentGateway` | `freight_invoice.payment_reference` | `freight.invoice.paid` |

## Architecture

```mermaid
flowchart LR
    carrier["Carrier systems (EDI, API, portal)"]
    ui["Audit workbench (React)"]
    tms["Transport management system"]
    erp["ERP accounts payable"]

    subgraph platform["Freight billing platform"]
        intake["Invoice intake adapter"]
        audit["Freight audit service"]
        contracts["Contract rate service"]
        relay["Outbox relay"]
        notify["Carrier notification service"]
        cost["Freight cost service"]
    end

    db[("PostgreSQL")]
    kafka{{"Apache Kafka"}}
    docs[("Document store: invoices and PODs")]

    carrier --> intake
    intake --> audit
    intake --> docs
    ui --> audit
    tms -->|"shipment events"| kafka
    contracts -->|"agreement events"| kafka
    kafka --> audit
    audit --> db
    db --> relay
    relay --> kafka
    audit --> erp
    kafka --> notify
    kafka --> cost
    notify --> carrier
```

- **Invoice intake adapter** turns each format (EDI, API, PDF extraction) into one internal invoice. Formats change often, while audit rules should not change with them.
- **Freight audit service** owns the invoice, the audit decision and the lifecycle. They stay in one transaction because "approved" and "payable amount" must never disagree.
- **Contract rate service** belongs to procurement, which has a different owner and pace of change. The audit service keeps a local read-only copy of agreements and shipments, so an outage in the TMS does not stop audits.
- **Carrier notification** and **freight cost** only react to events. If either is down, invoices still flow.
- **ERP accounts payable** stays the system that moves money. The audit service sends an approved amount and a key, and keeps the reference.

The runnable example contains the audit service only. Shipments and agreements are seeded, and Kafka and the ERP are stubs.

## Data Model

Production DDL. The names match the example, with an index and an outbox table added.

```sql
CREATE TABLE shipment (
    shipment_ref     text PRIMARY KEY,
    carrier_scac     text NOT NULL,
    lane             text NOT NULL,
    miles            integer NOT NULL CHECK (miles > 0),
    pickup_date      date NOT NULL,
    pod_received_at  timestamptz
);

CREATE TABLE shipment_authorized_accessorials (
    shipment_shipment_ref text NOT NULL REFERENCES shipment,
    code                  text NOT NULL,
    PRIMARY KEY (shipment_shipment_ref, code)
);

CREATE TABLE rate_agreement (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carrier_scac    text NOT NULL,
    lane            text NOT NULL,
    currency        char(3) NOT NULL,
    rate_per_mile   numeric(8,4) NOT NULL,
    minimum_charge  numeric(12,2) NOT NULL,
    fuel_percent    numeric(5,2) NOT NULL,
    liftgate_fee    numeric(12,2) NOT NULL,
    detention_fee   numeric(12,2) NOT NULL,
    effective_from  date NOT NULL,
    effective_to    date,                       -- exclusive; null means open-ended
    CHECK (effective_to IS NULL OR effective_to > effective_from)
);

CREATE TABLE freight_invoice (
    id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carrier_scac       text NOT NULL,
    invoice_number     text NOT NULL,           -- as the carrier wrote it
    normalized_number  text NOT NULL,           -- for the duplicate check
    shipment_ref       text NOT NULL REFERENCES shipment,
    invoice_date       date NOT NULL,
    currency           char(3) NOT NULL,
    status             text NOT NULL
        CHECK (status IN ('RECEIVED','IN_DISPUTE','APPROVED','REJECTED','PAID')),
    payable_amount     numeric(12,2),
    note               text,
    payment_reference  text,
    version            bigint NOT NULL DEFAULT 0,
    CONSTRAINT uq_carrier_invoice UNIQUE (carrier_scac, normalized_number)
);

-- One active invoice per shipment, even when two requests race.
CREATE UNIQUE INDEX uq_active_invoice_per_shipment
    ON freight_invoice (shipment_ref) WHERE status <> 'REJECTED';

CREATE TABLE charge_line (
    invoice_id  bigint NOT NULL REFERENCES freight_invoice,
    code        text NOT NULL,
    billed      numeric(12,2) NOT NULL CHECK (billed > 0),
    expected    numeric(12,2),
    result      text,
    PRIMARY KEY (invoice_id, code)
);

CREATE TABLE outbox_event (
    id            uuid PRIMARY KEY,
    topic         text NOT NULL,
    message_key   text NOT NULL,
    payload       jsonb NOT NULL,
    created_at    timestamptz NOT NULL DEFAULT now(),
    published_at  timestamptz
);
```

Overlapping agreements for the same carrier and lane would make the expected price ambiguous. PostgreSQL can prevent them with an exclusion constraint on a `daterange`.

```mermaid
erDiagram
    SHIPMENT ||--o{ SHIPMENT_AUTHORIZED_ACCESSORIALS : allows
    SHIPMENT ||--o{ FREIGHT_INVOICE : "billed by"
    FREIGHT_INVOICE ||--|{ CHARGE_LINE : contains
    RATE_AGREEMENT }o..o{ SHIPMENT : "prices by carrier, lane and date"
    FREIGHT_INVOICE ||..o{ OUTBOX_EVENT : emits

    SHIPMENT {
        text shipment_ref PK
        text carrier_scac
        text lane
        integer miles
        date pickup_date
        timestamptz pod_received_at
    }
    SHIPMENT_AUTHORIZED_ACCESSORIALS {
        text shipment_shipment_ref PK
        text code PK
    }
    RATE_AGREEMENT {
        bigint id PK
        text carrier_scac
        text lane
        numeric rate_per_mile
        numeric fuel_percent
        date effective_from
        date effective_to
    }
    FREIGHT_INVOICE {
        bigint id PK
        text carrier_scac UK
        text normalized_number UK
        text shipment_ref FK
        text status
        numeric payable_amount
        text payment_reference
    }
    CHARGE_LINE {
        bigint invoice_id PK
        text code PK
        numeric billed
        numeric expected
        text result
    }
    OUTBOX_EVENT {
        uuid id PK
        text topic
        text message_key
        jsonb payload
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/freight-invoices` | Submit and audit an invoice |
| GET | `/api/freight-invoices?status=IN_DISPUTE` | List invoices, optionally by status |
| GET | `/api/freight-invoices/{id}` | Read one invoice with its audited lines |
| POST | `/api/freight-invoices/{id}/resolution` | Close a dispute at an agreed amount |
| POST | `/api/freight-invoices/{id}/rejection` | Reject a disputed invoice |
| POST | `/api/freight-invoices/{id}/payment` | Pay an approved invoice |

A clean invoice, `POST /api/freight-invoices`:

```json
{
  "carrierScac": "HLDN",
  "invoiceNumber": "HL-9001",
  "shipmentRef": "SHP-7001",
  "invoiceDate": "2026-12-10",
  "currency": "USD",
  "charges": [
    {"code": "LINEHAUL", "amount": 1378.00},
    {"code": "FUEL", "amount": 330.72},
    {"code": "LIFTGATE", "amount": 75.00}
  ]
}
```

Response, `201 Created` (the `id` depends on what is already stored):

```json
{
  "id": 2,
  "carrierScac": "HLDN",
  "invoiceNumber": "HL-9001",
  "shipmentRef": "SHP-7001",
  "status": "APPROVED",
  "currency": "USD",
  "billedTotal": 1783.72,
  "overcharge": 0.00,
  "payableAmount": 1783.72,
  "note": null,
  "paymentReference": null,
  "charges": [
    {"code": "LINEHAUL", "billed": 1378.00, "expected": 1378.00, "result": "MATCHED"},
    {"code": "FUEL", "billed": 330.72, "expected": 330.72, "result": "MATCHED"},
    {"code": "LIFTGATE", "billed": 75.00, "expected": 75.00, "result": "MATCHED"}
  ]
}
```

A disputed invoice also returns `201`: it was received correctly, and the dispute is a business result rather than a request error. Rule violations return a `ProblemDetail` with a stable `code`, using `409` for conflicts such as `DUPLICATE_INVOICE` and `422` for unusable content such as `POD_MISSING`.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `freight.invoice.received` | Freight audit service | Audit trail, freight cost | `invoiceId`, `carrierScac`, `shipmentRef`, `billedTotal` |
| `freight.invoice.approved` | Freight audit service | Accounts payable work queue, freight cost | `invoiceId`, `shipmentRef`, `payableAmount`, `currency` |
| `freight.invoice.disputed` | Freight audit service | Carrier notification, auditor work queue | `invoiceId`, `carrierScac`, `invoiceNumber`, `overcharge` |
| `freight.invoice.rejected` | Freight audit service | Carrier notification, freight cost | `invoiceId`, `carrierScac`, `invoiceNumber`, `reason` |
| `freight.invoice.paid` | Freight audit service | Freight cost, carrier scorecards | `invoiceId`, `shipmentRef`, `amount`, `paymentReference` |

- **Ordering.** Use `invoiceId` as the message key. Kafka only keeps order within one partition of one topic, so `approved` and `paid`, which are separate topics, can be seen out of order. Consumers should include the invoice version and ignore older ones, or all events can share one topic.
- **Idempotency.** Delivery is normally at least once. Give each event a unique ID (the outbox `id`) and let consumers skip IDs they have processed. An accrual released twice is a real accounting error.
- **Publishing.** The example uses in-process Spring events, which listeners receive before the transaction commits. Production should write to `outbox_event` in the same transaction and publish from there, so an event never describes a change that was rolled back.

## Backend Implementation

> The **Java** tab is the runnable example's code. The **Python** tab uses FastAPI with SQLAlchemy, and the **Node.js** tab uses NestJS with TypeScript and `decimal.js`.

The key rule compares every line with the contract, then approves the invoice or opens a dispute:

=== "Java"

    ```java
    /** Compares every line with the contract, then approves the invoice or opens a dispute. */
    public void audit(Map<ChargeCode, BigDecimal> expectedCharges) {
        lines.forEach(line -> line.compareWith(expectedCharges.get(line.getCode())));

        boolean unauthorized = lines.stream().anyMatch(l -> l.getResult() == LineResult.NOT_AUTHORIZED);
        BigDecimal expectedTotal = expectedCharges.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tolerance = expectedTotal.multiply(TOLERANCE_RATE)
                .setScale(2, RoundingMode.HALF_UP).min(TOLERANCE_AMOUNT);

        if (unauthorized || overcharge().compareTo(tolerance) > 0) {
            moveTo(InvoiceStatus.IN_DISPUTE);
        } else {
            moveTo(InvoiceStatus.APPROVED);
            payableAmount = billedTotal();
        }
    }
    ```

=== "Python"

    ```python
    # Method of the SQLAlchemy model FreightInvoice. All amounts are Decimal.
    TOLERANCE_AMOUNT = Decimal("10.00")
    TOLERANCE_RATE = Decimal("0.02")

    def audit(self, expected_charges: dict[ChargeCode, Decimal]) -> None:
        """Compares every line with the contract, then approves the invoice or opens a dispute."""
        for line in self.lines:
            line.compare_with(expected_charges.get(line.code))

        unauthorized = any(l.result is LineResult.NOT_AUTHORIZED for l in self.lines)
        expected_total = sum(expected_charges.values(), Decimal("0.00"))
        tolerance = min(
            (expected_total * self.TOLERANCE_RATE).quantize(Decimal("0.01"), ROUND_HALF_UP),
            self.TOLERANCE_AMOUNT,
        )

        if unauthorized or self.overcharge() > tolerance:
            self._move_to(InvoiceStatus.IN_DISPUTE)
        else:
            self._move_to(InvoiceStatus.APPROVED)
            self.payable_amount = self.billed_total()
    ```

=== "Node.js"

    ```typescript
    // Method of the FreightInvoice entity. All amounts are Decimal, never number.
    /** Compares every line with the contract, then approves the invoice or opens a dispute. */
    audit(expectedCharges: Map<ChargeCode, Decimal>): void {
      this.lines.forEach((line) => line.compareWith(expectedCharges.get(line.code)));

      const unauthorized = this.lines.some((l) => l.result === LineResult.NOT_AUTHORIZED);
      const expectedTotal = [...expectedCharges.values()].reduce((a, b) => a.plus(b), new Decimal(0));
      const tolerance = Decimal.min(
        expectedTotal.times(TOLERANCE_RATE).toDecimalPlaces(2, Decimal.ROUND_HALF_UP),
        TOLERANCE_AMOUNT,
      );

      if (unauthorized || this.overcharge().greaterThan(tolerance)) {
        this.moveTo(InvoiceStatus.IN_DISPUTE);
      } else {
        this.moveTo(InvoiceStatus.APPROVED);
        this.payableAmount = this.billedTotal();
      }
    }
    ```

The endpoint stays thin. It validates the shape of the request and passes it to the service, which checks for duplicates, matches the shipment and runs the audit:

=== "Java"

    ```java
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse submit(@Valid @RequestBody SubmitInvoiceRequest request) {
        return InvoiceResponse.from(service.submit(request.carrierScac(), request.invoiceNumber(),
                request.shipmentRef(), request.invoiceDate(), request.currency(), request.toLines()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/freight-invoices", status_code=201, response_model=InvoiceResponse)
    def submit(
        request: SubmitInvoiceRequest,
        service: Annotated[FreightAuditService, Depends(get_service)],
    ) -> InvoiceResponse:
        invoice = service.submit(
            request.carrier_scac, request.invoice_number, request.shipment_ref,
            request.invoice_date, request.currency, request.to_lines(),
        )
        return InvoiceResponse.from_invoice(invoice)
    ```

=== "Node.js"

    ```typescript
    @Post() // in @Controller('api/freight-invoices'); NestJS answers a POST with 201 by default
    async submit(@Body() request: SubmitInvoiceRequest): Promise<InvoiceResponse> {
      const invoice = await this.service.submit(
        request.carrierScac, request.invoiceNumber, request.shipmentRef,
        request.invoiceDate, request.currency, request.toLines(),
      );
      return InvoiceResponse.from(invoice);
    }
    ```

Full source: [`FreightInvoice.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/logistics/freight-billing-and-audit/src/main/java/com/dke/logistics/freight_billing_and_audit/domain/FreightInvoice.java) and [`FreightInvoiceController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/logistics/freight-billing-and-audit/src/main/java/com/dke/logistics/freight_billing_and_audit/api/FreightInvoiceController.java).

## Frontend Screen

The dispute screen gives the auditor the billed and contract amounts side by side, and starts from the undisputed amount.

```tsx
import { useState } from "react";

type Charge = { code: string; billed: number; expected: number; result: string };
type Invoice = {
  id: number; invoiceNumber: string; carrierScac: string; currency: string;
  status: string; billedTotal: number; overcharge: number; charges: Charge[];
};

export function DisputeReview({ invoice, onResolved }: {
  invoice: Invoice;
  onResolved: (updated: Invoice) => void;
}) {
  const undisputed = (invoice.billedTotal - invoice.overcharge).toFixed(2);
  const [amount, setAmount] = useState(undisputed);
  const [note, setNote] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  const money = new Intl.NumberFormat("en-US", { style: "currency", currency: invoice.currency });

  async function resolve(event: React.FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const response = await fetch(`/api/freight-invoices/${invoice.id}/resolution`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ agreedAmount: amount, note }), // sent as text to keep exact cents
      });
      const body = await response.json();
      if (response.ok) onResolved(body);
      else setError(body.detail ?? "The dispute could not be resolved.");
    } catch {
      setError("The server could not be reached. Please try again.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <form onSubmit={resolve}>
      <h2>{invoice.carrierScac} invoice {invoice.invoiceNumber}</h2>
      <table>
        <thead>
          <tr><th>Charge</th><th>Billed</th><th>Contract</th><th>Result</th></tr>
        </thead>
        <tbody>
          {invoice.charges.map((c) => (
            <tr key={c.code}>
              <td>{c.code}</td>
              <td>{money.format(c.billed)}</td>
              <td>{money.format(c.expected)}</td>
              <td>{c.result.replaceAll("_", " ").toLowerCase()}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <p>Overcharge: <strong>{money.format(invoice.overcharge)}</strong></p>
      <label>
        Agreed amount
        <input type="number" step="0.01" min={undisputed} max={invoice.billedTotal}
               value={amount} onChange={(e) => setAmount(e.target.value)} required />
      </label>
      <label>
        Reason
        <input value={note} onChange={(e) => setNote(e.target.value)} required />
      </label>
      {error && <p role="alert">{error}</p>}
      <button disabled={saving || invoice.status !== "IN_DISPUTE"}>Approve agreed amount</button>
    </form>
  );
}
```

The browser limits are only a convenience. The server checks the range and the status again.

## Cloud Deployment

| Need | AWS service |
|---|---|
| Run the services | Amazon EKS across three Availability Zones |
| Invoice data | Amazon RDS for PostgreSQL, Multi-AZ |
| Events | Amazon MSK (managed Apache Kafka) |
| Invoice files and PODs | Amazon S3 with versioning, and Object Lock where retention rules need it |
| Secrets and keys | AWS Secrets Manager and AWS KMS |
| EDI partners over SFTP or AS2 | AWS Transfer Family |

The database holds the record of what was approved and paid, so it is the resource to protect most:

```hcl
resource "aws_db_instance" "freight_audit" {
  identifier     = "freight-audit"
  engine         = "postgres"
  engine_version = "16"
  instance_class = "db.r6g.large"

  allocated_storage     = 100
  max_allocated_storage = 500
  storage_encrypted     = true
  kms_key_id            = aws_kms_key.freight.arn

  db_name                     = "freight_audit"
  username                    = "freight_admin"
  manage_master_user_password = true # stored and rotated in Secrets Manager

  multi_az                  = true
  backup_retention_period   = 14 # enables point-in-time recovery
  deletion_protection       = true
  final_snapshot_identifier = "freight-audit-final"

  db_subnet_group_name            = aws_db_subnet_group.private.name
  vpc_security_group_ids          = [aws_security_group.freight_db.id]
  enabled_cloudwatch_logs_exports = ["postgresql"]
}
```

- **Security.** Use OIDC for people and OAuth2 client credentials or mutual TLS for carriers. A carrier may only see its own invoices, so take the carrier code from the token, not the request body. Separate the roles that resolve disputes and release payments. Give pods AWS permissions through EKS Pod Identity or IAM roles for service accounts.
- **Scaling.** Invoices often arrive in batches, for example after a weekly carrier run. Put a queue behind intake and scale workers on consumer lag. Audits of different invoices are independent, so they run well in parallel.
- **Observability.** Send OpenTelemetry traces and metrics through a collector to CloudWatch and AWS X-Ray, with the invoice ID on each span. Alert on business signals too: automatic approval rate, dispute age, duplicate refusals per carrier and outbox delay. A sudden drop in automatic approvals often means a rate was loaded wrongly.

## Non-Functional Requirements

The targets are examples for Brightmoor, to be agreed with the business.

| Quality | Expectation | How the design meets it |
|---|---|---|
| Availability | 99.9% for submission; payment can wait for a scheduled run | Several pods, Multi-AZ database, local copies of shipments and rates |
| Latency | Audit within 1 second at p95; batches finished overnight | Indexed lookups and no remote calls during the audit |
| Consistency | Status, payable amount and audited lines always agree | One transaction and optimistic locking with `version` |
| No double payment | Zero tolerated | Lifecycle check and an idempotency key at the gateway |
| Auditability | Any payment can be explained years later | Expected amount and result stored per line, the reason in `note`, and events kept as history |
| Retention | Set by tax and contract rules in each country | Lifecycle policies on S3 and database archiving |
| Compliance | Separation of duties and controlled rate changes | Separate roles, and dated agreements that are never overwritten |

## Runnable Example

The example implements the freight audit service in Java 21 and Spring Boot 3 with an in-memory H2 database. It accepts a carrier invoice, refuses duplicates and bills that cannot be matched, re-rates the shipment from the agreement in force at pickup, audits each charge, and then supports resolution, rejection and payment. Events are Spring application events named after the Kafka topics above, and the ERP is a deterministic stub. The seed data contains the Brightmoor scenario and one approved invoice.

Source: [`examples/logistics/freight-billing-and-audit`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/freight-billing-and-audit)

```bash
cd examples/logistics/freight-billing-and-audit
mvn spring-boot:run     # http://localhost:8080
mvn -B -ntp verify      # build and tests
```

Submit an invoice that uses the December rate for a November pickup and adds detention nobody authorized. It opens a dispute:

```bash
curl -s -X POST localhost:8080/api/freight-invoices \
  -H 'Content-Type: application/json' \
  -d '{"carrierScac":"HLDN","invoiceNumber":"HL-9002","shipmentRef":"SHP-7002",
       "invoiceDate":"2026-12-10","currency":"USD",
       "charges":[{"code":"LINEHAUL","amount":1378.00},
                  {"code":"FUEL","amount":330.72},
                  {"code":"DETENTION","amount":150.00}]}'
```

Expected response, `201 Created`:

```json
{
  "id": 2,
  "carrierScac": "HLDN",
  "invoiceNumber": "HL-9002",
  "shipmentRef": "SHP-7002",
  "status": "IN_DISPUTE",
  "currency": "USD",
  "billedTotal": 1858.72,
  "overcharge": 246.72,
  "payableAmount": null,
  "note": null,
  "paymentReference": null,
  "charges": [
    {"code": "LINEHAUL", "billed": 1378.00, "expected": 1300.00, "result": "OVERCHARGED"},
    {"code": "FUEL", "billed": 330.72, "expected": 312.00, "result": "OVERCHARGED"},
    {"code": "DETENTION", "billed": 150.00, "expected": 0.00, "result": "NOT_AUTHORIZED"}
  ]
}
```

Try to pay it while the dispute is open:

```bash
curl -s -X POST localhost:8080/api/freight-invoices/2/payment
```

Expected response, `409 Conflict`:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Invoice HL-9002 is IN_DISPUTE and cannot become PAID",
  "instance": "/api/freight-invoices/2/payment",
  "code": "ILLEGAL_TRANSITION"
}
```

| Class | Package | Responsibility |
|---|---|---|
| `FreightInvoice` | `domain` | Main entity: line audit, tolerance, dispute range and lifecycle |
| `ChargeLine`, `ChargeCode`, `LineResult` | `domain` | One billed charge, its type and its audit result |
| `InvoiceStatus` | `domain` | Lifecycle states and the allowed transitions |
| `RateAgreement` | `domain` | Contract price; re-rates a shipment into expected charges |
| `Shipment` | `domain` | Shipment facts: carrier, lane, pickup date, proof of delivery, authorized accessorials |
| `FreightInvoiceEvent` | `domain` | Sealed interface with the five domain events and their topic names |
| `RuleViolationException` | `domain` | A broken rule with a code, mapped to HTTP 409 or 422 |
| `FreightInvoiceRepository`, `ShipmentRepository`, `RateAgreementRepository` | `repository` | Persistence, duplicate lookups, agreement in force on a date |
| `FreightAuditService` | `service` | Matches, checks duplicates, audits, resolves, rejects, pays, publishes events |
| `FreightInvoiceController`, `ApiModels`, `ApiExceptionHandler` | `api` | REST endpoints, DTO records, `ProblemDetail` errors |
| `PaymentGateway`, `StubPaymentGateway` | `integration` | Accounts payable port and its idempotent in-memory stub |
| `FreightInvoiceListeners` | `integration` | Event consumers: audit trail and carrier notices |

## UML Diagrams

### Class Diagram

`FreightInvoice` holds the rules and `FreightAuditService` coordinates them. The service depends on the `PaymentGateway` interface, so the ERP can be replaced without touching the logic.

```mermaid
classDiagram
    class FreightInvoiceController {
        +submit(SubmitInvoiceRequest) InvoiceResponse
        +list(InvoiceStatus) List~InvoiceResponse~
        +get(Long) InvoiceResponse
        +resolve(Long, ResolveRequest) InvoiceResponse
        +reject(Long, RejectRequest) InvoiceResponse
        +pay(Long) InvoiceResponse
    }
    class ApiExceptionHandler {
        ~ruleViolation(RuleViolationException) ProblemDetail
        ~notFound(NoSuchElementException) ProblemDetail
        ~concurrentChange(RuntimeException) ProblemDetail
    }
    class FreightAuditService {
        +submit(carrierScac, invoiceNumber, shipmentRef, invoiceDate, currency, lines) FreightInvoice
        +resolve(Long, BigDecimal, String) FreightInvoice
        +reject(Long, String) FreightInvoice
        +pay(Long) FreightInvoice
        +get(Long) FreightInvoice
        +list(InvoiceStatus) List~FreightInvoice~
    }
    class FreightInvoice {
        -Long id
        -String carrierScac
        -String invoiceNumber
        -String normalizedNumber
        -String shipmentRef
        -InvoiceStatus status
        -BigDecimal payableAmount
        -String paymentReference
        +normalize(String)$ String
        +audit(Map expectedCharges) void
        +resolve(BigDecimal, String) void
        +reject(String) void
        +markPaid(String) void
        +requireTransition(InvoiceStatus) void
        +billedTotal() BigDecimal
        +overcharge() BigDecimal
        +undisputedAmount() BigDecimal
    }
    class ChargeLine {
        -ChargeCode code
        -BigDecimal billed
        -BigDecimal expected
        -LineResult result
        ~compareWith(BigDecimal) void
        ~overcharge() BigDecimal
    }
    class Shipment {
        -String shipmentRef
        -String carrierScac
        -String lane
        -int miles
        -LocalDate pickupDate
        -Instant podReceivedAt
        +hasProofOfDelivery() boolean
        +isAuthorized(ChargeCode) boolean
    }
    class RateAgreement {
        -BigDecimal ratePerMile
        -BigDecimal minimumCharge
        -BigDecimal fuelPercent
        -LocalDate effectiveFrom
        -LocalDate effectiveTo
        +expectedCharges(Shipment) Map
    }
    class InvoiceStatus {
        <<enumeration>>
        RECEIVED
        IN_DISPUTE
        APPROVED
        REJECTED
        PAID
        +canMoveTo(InvoiceStatus) boolean
    }
    class ChargeCode {
        <<enumeration>>
        LINEHAUL
        FUEL
        LIFTGATE
        DETENTION
        +isAccessorial() boolean
    }
    class LineResult {
        <<enumeration>>
        MATCHED
        OVERCHARGED
        UNDERCHARGED
        NOT_AUTHORIZED
    }
    class RuleViolationException {
        +conflict(String, String)$ RuleViolationException
        +invalid(String, String)$ RuleViolationException
    }
    class FreightInvoiceRepository {
        <<interface>>
        +existsByCarrierScacAndNormalizedNumber(String, String) boolean
        +existsByShipmentRefAndStatusNot(String, InvoiceStatus) boolean
        +findByStatusOrderById(InvoiceStatus) List~FreightInvoice~
    }
    class ShipmentRepository {
        <<interface>>
    }
    class RateAgreementRepository {
        <<interface>>
        +findInForce(String, String, LocalDate) Optional~RateAgreement~
    }
    class PaymentGateway {
        <<interface>>
        +pay(String, String, BigDecimal, String) String
    }
    class StubPaymentGateway
    class FreightInvoiceEvent {
        <<interface>>
        +invoiceId() Long
        +topic() String
    }
    class InvoiceReceived
    class InvoiceApproved
    class InvoiceDisputed
    class InvoiceRejected
    class InvoicePaid
    class FreightInvoiceListeners {
        +recordAuditTrail(FreightInvoiceEvent) void
        +notifyCarrier(InvoiceDisputed) void
        +getCarrierNotices() List~String~
    }

    FreightInvoiceController --> FreightAuditService
    ApiExceptionHandler ..> RuleViolationException : maps
    FreightAuditService --> FreightInvoiceRepository
    FreightAuditService --> ShipmentRepository
    FreightAuditService --> RateAgreementRepository
    FreightAuditService --> PaymentGateway
    FreightAuditService ..> FreightInvoiceEvent : publishes
    FreightInvoiceRepository ..> FreightInvoice
    ShipmentRepository ..> Shipment
    RateAgreementRepository ..> RateAgreement
    FreightInvoice "1" *-- "1..*" ChargeLine
    FreightInvoice --> InvoiceStatus
    FreightInvoice ..> RuleViolationException : throws
    ChargeLine --> ChargeCode
    ChargeLine --> LineResult
    Shipment --> ChargeCode : authorizes
    RateAgreement ..> Shipment : rates
    PaymentGateway <|.. StubPaymentGateway
    FreightInvoiceEvent <|.. InvoiceReceived
    FreightInvoiceEvent <|.. InvoiceApproved
    FreightInvoiceEvent <|.. InvoiceDisputed
    FreightInvoiceEvent <|.. InvoiceRejected
    FreightInvoiceEvent <|.. InvoicePaid
    FreightInvoiceListeners ..> FreightInvoiceEvent : consumes
```

### Sequence Diagram (control flow)

This follows `POST /api/freight-invoices` through the code. A duplicate stops before anything is stored, while a dispute is a normal outcome that still returns `201`.

```mermaid
sequenceDiagram
    actor Client
    participant Controller as FreightInvoiceController
    participant Service as FreightAuditService
    participant Invoices as FreightInvoiceRepository
    participant Shipments as ShipmentRepository
    participant Rates as RateAgreementRepository
    participant Invoice as FreightInvoice
    participant Publisher as ApplicationEventPublisher
    participant Listener as FreightInvoiceListeners
    participant Handler as ApiExceptionHandler

    Client->>Controller: POST /api/freight-invoices
    Controller->>Service: submit(...)
    Service->>Invoices: existsByCarrierScacAndNormalizedNumber
    Invoices-->>Service: true or false
    alt duplicate invoice number
        Service-->>Handler: RuleViolationException DUPLICATE_INVOICE
        Handler-->>Client: 409 ProblemDetail
    else new invoice
        Service->>Invoices: existsByShipmentRefAndStatusNot
        Invoices-->>Service: false
        Service->>Shipments: findById(shipmentRef)
        Shipments-->>Service: Shipment with POD
        Service->>Rates: findInForce(carrier, lane, pickupDate)
        Rates-->>Service: RateAgreement
        Service->>Invoices: saveAndFlush(invoice)
        Service->>Publisher: publishEvent(InvoiceReceived)
        Publisher->>Listener: recordAuditTrail
        Service->>Invoice: audit(expectedCharges)
        alt within tolerance
            Service->>Publisher: publishEvent(InvoiceApproved)
            Publisher->>Listener: recordAuditTrail
        else overcharged or not authorized
            Service->>Publisher: publishEvent(InvoiceDisputed)
            Publisher->>Listener: recordAuditTrail
            Publisher->>Listener: notifyCarrier
        end
        Service-->>Controller: FreightInvoice
        Controller-->>Client: 201 InvoiceResponse
    end
```

### State Diagram

These are the transitions allowed by `InvoiceStatus.canMoveTo`. `REJECTED` and `PAID` are final, and there is no path from `IN_DISPUTE` straight to `PAID`.

```mermaid
stateDiagram-v2
    [*] --> RECEIVED : submit
    RECEIVED --> APPROVED : audit within tolerance
    RECEIVED --> IN_DISPUTE : audit finds a problem
    IN_DISPUTE --> APPROVED : resolve
    IN_DISPUTE --> REJECTED : reject
    APPROVED --> PAID : markPaid
    REJECTED --> [*]
    PAID --> [*]
```

### Activity Diagram

This is the decision logic inside `FreightInvoice.audit`. Lines are judged one at a time, and the tolerance is applied to the sum of the overcharges.

```mermaid
flowchart TD
    A(["audit(expectedCharges)"]) --> B["Take the next charge line"]
    B --> C{"Contract amount exists?"}
    C -- "No" --> D["NOT_AUTHORIZED, expected 0.00"]
    C -- "Yes" --> E{"Billed compared with expected"}
    E -- "Equal" --> F["MATCHED"]
    E -- "Higher" --> G["OVERCHARGED"]
    E -- "Lower" --> H["UNDERCHARGED"]
    D --> I{"More lines?"}
    F --> I
    G --> I
    H --> I
    I -- "Yes" --> B
    I -- "No" --> J["tolerance = smaller of 10.00 and 2% of expected total"]
    J --> K{"Any line NOT_AUTHORIZED?"}
    K -- "Yes" --> L["Move to IN_DISPUTE"]
    K -- "No" --> M{"Overcharge above tolerance?"}
    M -- "Yes" --> L
    M -- "No" --> N["Move to APPROVED"]
    N --> O["payableAmount = billedTotal"]
    L --> P(["End"])
    O --> P
```

## AI Opportunities

| Use case | Data it needs | Main risk and control |
|---|---|---|
| **Read invoices from PDF and email**, turning them into charge lines | Past documents with verified values | A misread amount becomes a wrong payment. Check that lines add up to the total, require a confidence threshold, and send the rest to a person |
| **Classify free-text charges** ("wait time 2 hrs" becomes `DETENTION`) | Charge descriptions with their confirmed codes, per carrier | A wrong class can hide an unauthorized extra. Log the original text and let the contract rules decide the outcome |
| **Find unusual billing patterns**, such as near-duplicates or a carrier whose detention is rising | Audited invoice history, tracking and gate times | False alarms harm carrier relationships. Use scores to rank reviews, show the reasons, and do not reject automatically |
| **Dispute assistant** that gathers the contract clause, POD and tracking events and drafts a message to the carrier | Contracts, documents, events and past resolutions | Invented clauses or leaked rates. Cite the source for each claim, limit access to one carrier's data, and have an auditor approve before sending |
| **Predict accruals** for shipments not yet invoiced | Shipment details, contracts and billed history | Errors affect the financial statements. Compare with actuals each month and keep finance as the owner of the number |

The comparison with the contract and the payment decision should stay deterministic. They need to be exact, repeatable and easy to explain to a carrier or an external auditor.

## Common Pitfalls

- **Rating by today's contract.** Look up the agreement by the service date, and end-date old agreements instead of editing them.
- **Comparing only totals.** Errors in different lines can cancel out. Audit by line.
- **Matching duplicates on the exact number.** Normalize first, and also check the shipment.
- **Checking for duplicates only in code.** Two simultaneous requests can both pass. Add database constraints.
- **Using floating point for money.** Use `BigDecimal` or `numeric`, and agree on the rounding order with the business.
- **Treating a dispute as an error.** It is a normal state with an owner, a reason and an age. Returning a `4xx` for it makes carriers resend.
- **Sending every difference to a person.** Without a tolerance, the review often costs more than the difference.
- **Retrying payments without a key.** After a timeout you do not know whether the money moved. Reuse the same idempotency key.
- **Forgetting corrections.** Credit notes, balance due bills and reissued invoices are everyday work. Plan document types for them early.
- **Losing the evidence.** Store the expected amount and result at the time of the audit. Recalculating later with changed rates gives a different answer.

## Interview Questions

### Junior

**1. What is a freight audit?**
It checks a carrier's invoice before payment. The bill is matched to a delivered shipment, compared with the contract price and checked for duplicates. Correct bills are approved, and the others are disputed.

**2. Why should money not be stored as a `double`?**
Binary floating point cannot represent many decimal amounts exactly, so small errors appear in sums and comparisons. An invoice one cent over tolerance must be judged correctly, so use `BigDecimal` in Java and `numeric` in PostgreSQL.

**3. What is an accessorial charge, and how does the system decide whether to accept it?**
It is a fee for an extra service such as a liftgate or detention. The system accepts it only if it was authorized for that shipment, and then compares the amount with the contract fee.

### Mid-Level

**1. How do you prevent duplicate invoices when two requests arrive at the same time?**
Normalize the invoice number and check it to give a clear error, then rely on a unique constraint on carrier and normalized number, since both checks may pass at once. Map the constraint violation to `409`. A partial unique index does the same for one active invoice per shipment.

**2. The payment call times out. What do you do?**
Treat the result as unknown. Keep the invoice `APPROVED` and retry with the same idempotency key, so the payment system returns the first payment if it succeeded. Reconcile against the ERP to catch anything left over.

**3. Why sum the overcharges by line instead of comparing totals?**
A total can match while single lines are wrong, for example when linehaul is too high and fuel is too low. Comparing by line shows real contract errors and gives the carrier a specific reason.

### Senior / Architect

**1. Design an audit platform for many carriers that send invoices as EDI, API calls and PDFs.**

- An intake adapter per format, one internal invoice model, and the original document kept unchanged.
- A queue between intake and audit, with idempotent consumers and a place for unreadable messages.
- Local copies of shipments and agreements, plus a plan for invoices that arrive before their shipment data.
- Deterministic audit rules, with contract terms stored as dated data rather than code.
- Exception queues, onboarding tests per carrier, and metrics for automatic approval by carrier.

**2. Should a disputed invoice be held in full, or should the undisputed part be paid?**

- Paying the undisputed part helps the carrier's cash flow, but needs partial payments, remittance detail and more reconciliation.
- Holding the full amount is simpler, but may break payment terms or strain the relationship.
- Contract terms and local rules may decide the answer, so make it a policy per carrier.
- Model payments as their own records if partial payment is likely, instead of one `payable_amount`.

**3. Procurement finds that a rate was loaded wrongly for three months. How do you handle it?**

- Keep the old agreement version for history, and add a corrected one with a clear validity period and approval.
- Find affected invoices from the stored expected amounts and pickup dates, and re-audit them in a simulation first.
- Never change paid invoices. Create credit claims or balance due records linked to them.
- Check contract and legal time limits for claims, and agree the approach with the carriers.
- Add controls: a second approval for rate changes and an alert when dispute rates move suddenly.

## Further Learning

- ANSI X12 transaction sets 204 (load tender), 214 (shipment status), 210 (motor carrier freight invoice) and 820 (payment and remittance)
- UN/EDIFACT messages IFTMIN (transport instruction) and INVOIC (invoice)
- EN 16931, the European standard for electronic invoicing
- Incoterms, published by the International Chamber of Commerce, on which party pays for transport
- The CMR Convention on international road transport contracts
- Three-way matching and accrual accounting in accounts payable
- The transactional outbox and idempotent consumer patterns
- Fuel surcharge programs and published fuel price indexes

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
