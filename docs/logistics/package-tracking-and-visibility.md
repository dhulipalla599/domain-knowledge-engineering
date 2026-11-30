---
title: "Package Tracking and Visibility"
domain: "Logistics"
generated: '2026-11-30'
author: dhulipalla599
reviewer: naveenks720
example: examples/logistics/package-tracking-and-visibility
---

# Package Tracking and Visibility

> **Domain:** Logistics · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** November 30, 2026

> **Runnable code:** [`examples/logistics/package-tracking-and-visibility`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/package-tracking-and-visibility)

## Explain It Like I'm Five

Imagine you post a birthday card to your grandma, and every time someone along the way touches the envelope, they put a sticker on it: "picked up", "at the big sorting building", "in the van". If you could peek at the stickers from home, you would always know where the card is. Sometimes a sticker gets forgotten, and sometimes two people stick on the same sticker, and sometimes a sticker shows up late because the helper forgot to tell anyone. A good sticker-reader still tells you the right story. And if the van comes three times and grandma is never home, the card goes back to you.

Package tracking turns thousands of these "stickers" (scans) from many hands into one clear, trustworthy answer to the question every customer asks: "Where is my parcel, and when will it arrive?"

## Business Overview

**Package tracking and visibility** is the capability that collects physical events about a parcel (scans at pickup, sortation hubs, delivery vans and the doorstep) from the carrier's own network and from partner carriers, and turns them into a current status, a history (timeline) and an expected delivery date for shippers, recipients and internal teams.

Why the business cares:

- **Customer experience and cost:** "Where is my order?" contacts are a large share of contact-centre volume for parcel carriers and online retailers. Proactive, accurate updates deflect those contacts; wrong updates (for example "delivered" when it was not) create them.
- **Revenue:** shippers choose carriers partly on visibility quality. Large e-commerce shippers often require tracking data feeds, and some service-level agreements pay or penalise based on on-time delivery measured from scan data.
- **Risk and claims:** proof of delivery (scan, timestamp, location, sometimes photo or signature) is the evidence used to resolve lost-parcel and non-delivery claims and chargebacks.
- **Regulation:** tracking data contains personal data (recipient address, sometimes phone number and photos of the doorstep), so data-protection rules such as GDPR in the EU/UK apply. Customs regimes for cross-border parcels depend on accurate status data, and postal regulators in some countries set quality-of-service reporting obligations. Which rules apply depends on country and on whether the carrier is a designated postal operator.
- **Operations:** the same events drive exception management (stuck parcels, missed connections), capacity planning and driver performance.

Where it sits in the value chain: **booking / label creation → first-mile pickup → linehaul and hub sortation → last-mile delivery → returns**. Tracking is not a single step; it is the observation layer across all of them, and it feeds customer service, billing (for example re-delivery fees), claims and analytics.

## Real-World Example

**Bramble & Oak Home Goods**, an online homeware retailer, ships a lamp to **Priya Raman** in Leeds with the fictional carrier **Kestrel Parcel**. Tracking number `KP1000000001`, promised delivery 1 December.

1. **Label created (27 Nov).** Bramble & Oak's warehouse system books the shipment and prints the label. Kestrel Parcel creates the parcel record with status `LABEL_CREATED`. Priya gets an email with a tracking link. Nothing has physically happened yet, which is why mature carriers show "We're expecting your parcel" instead of "Shipped".
2. **Picked up (28 Nov, 16:05).** The driver scans the parcel at the Sheffield depot collection. Status becomes `IN_TRANSIT`.
3. **Hub scans (28 Nov 22:30 and 29 Nov 06:40).** Arrival and departure scans at the Midlands hub. The departure scan reaches the platform before the arrival scan, because the hub's scanner batch upload was delayed. The platform stores the arrival scan in the timeline but does not move the status backwards.
4. **Out for delivery (30 Nov, 07:30).** The Leeds delivery unit loads the parcel into a van. Status `OUT_FOR_DELIVERY`; Priya gets an SMS "Your parcel is out for delivery today". The handheld device retried the upload over a weak mobile signal, so the same scan arrived twice; only one SMS went out because the platform deduplicated by event id.
5. **Delivered (30 Nov, 11:48).** Driver scans "delivered, left with neighbour at no. 14", with a photo. Status `DELIVERED`, which is terminal.
6. **Late noise.** At 19:00 a misread barcode at the hub produces an "out for delivery" scan for the same tracking number. The platform rejects it as an illegal transition from `DELIVERED` and routes it to a data-quality queue, so Priya's page keeps saying "Delivered".

Meanwhile, a second parcel, `KP1000000002` to Bristol, has had two failed attempts. On the third failed attempt the platform moves it to `RETURN_TO_SENDER` and notifies both the recipient and the shipper, Lumen Lane Electronics. (The number of attempts before return differs by carrier, service and country; three is the rule in this example.)

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Recipient (consumer) | A simple, correct status and a believable delivery window; timely alerts | Being told "delivered" when nothing arrived; missing the delivery |
| Shipper (retailer/merchant) | API/webhook feeds of status for their own order pages; proof of delivery for disputes | Contact-centre floods; refunding goods that were actually delivered |
| Customer service agent | Full timeline including internal events and photos, in one screen | Contradictory data between systems; no evidence for a claim |
| Delivery driver / depot staff | Fast scanning that works offline | Scans lost when the device has no signal; being blamed for system errors |
| Hub operations / exception team | Lists of parcels that are stuck, missorted or late | Finding problems only after the customer complains |
| Partner carrier (last-mile or cross-border) | A clear event format and mapping to send their scans | Rejected feeds, disputes over who lost the parcel |
| Claims and finance | Proof-of-delivery evidence and status history | Paying claims that cannot be disproved |
| Data protection officer | Minimal personal data exposed on public tracking pages; retention limits | A tracking number exposing a recipient's name and address to anyone |

## Use Case Diagram

```mermaid
flowchart LR
    recipient["👤 Recipient"]
    shipper["👤 Shipper"]
    driver["👤 Driver / depot staff"]
    partner["👤 Partner carrier"]
    agent["👤 Customer service agent"]
    exceptions["👤 Exception team"]
    subgraph Tracking["Kestrel Parcel Tracking Platform"]
        uc1(["Record scan event"])
        uc2(["Deduplicate scan"])
        uc3(["Update parcel status"])
        uc4(["Track parcel"])
        uc5(["Notify recipient of milestone"])
        uc6(["Subscribe to status webhooks"])
        uc7(["Investigate parcel history"])
        uc8(["Return parcel to sender"])
        uc9(["Handle tracking exception"])
    end
    driver --> uc1
    partner --> uc1
    recipient --> uc4
    shipper --> uc6
    shipper --> uc4
    agent --> uc7
    exceptions --> uc9
    uc1 -.->|include| uc2
    uc1 -.->|include| uc3
    uc5 -.->|extend| uc3
    uc8 -.->|extend| uc3
    uc9 -.->|extend| uc3
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Record scan event | Driver / depot staff, Partner carrier | Report a physical event on a parcel | Scan stored once, status updated if it is the newest event |
| Deduplicate scan | (included) | Ignore re-sent scans | Same event id never applied twice |
| Update parcel status | (included) | Keep the current status correct | Legal transition applied, or the scan rejected / kept as history only |
| Track parcel | Recipient, Shipper | Know where the parcel is and when it will arrive | Status, promised date and timeline shown without exposing personal data |
| Notify recipient of milestone | (extends status update) | Proactively inform the recipient | One message per milestone (out for delivery, delivered, missed, delayed) |
| Subscribe to status webhooks | Shipper | Receive status changes in their own systems | Webhook delivered for each status change, retried on failure |
| Investigate parcel history | Customer service agent | Resolve a "where is my parcel" or claim | Full internal timeline with proof of delivery |
| Return parcel to sender | (extends status update) | Stop endless delivery attempts | Parcel moves to `RETURN_TO_SENDER` after the attempt limit |
| Handle tracking exception | Exception team | Fix stuck, damaged or missorted parcels | Exception resolved and the parcel back in flow |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Tracking number | The identifier printed on the label (often as a barcode) that customers use to look up a parcel |
| Scan / scan event | A record that someone or something read the parcel's barcode at a place and time, with a code saying what happened |
| Milestone | A customer-meaningful step (picked up, out for delivery, delivered) as opposed to every internal scan |
| Status | The single current state shown to customers, derived from the scans |
| Proof of delivery (POD) | Evidence of delivery: timestamp, GPS location, signature, photo or safe-place note |
| Delivery attempt / failed attempt | A visit where the driver could not deliver (nobody home, access problem); usually leaves a card |
| Return to sender (RTS) | Sending the parcel back to the shipper after delivery fails or is refused |
| Exception | Anything off the happy path: damaged, address problem, held in customs, missed connection |
| EDD / ETA | Estimated delivery date / estimated time of arrival, often recalculated after each scan |
| Promised date | The delivery date committed to when the shipment was booked; used for on-time measurement |
| First mile / linehaul / last mile | Pickup to first hub / hub-to-hub trunk transport / final delivery to the door |
| Late (out-of-order) arrival | A scan that reaches the system after a newer scan for the same parcel has already been processed |

## Process Flow

A label is created at booking, so the parcel exists in the tracking system before it physically moves. From then on, scans arrive from handheld devices, sortation-line scanners and partner-carrier feeds. Each scan is validated (known tracking number, sane timestamp), deduplicated by its event id, and compared with the newest scan already applied. Newer scans may move the status along the lifecycle; older ones only join the timeline. Status changes are published as events that drive customer notifications, shipper webhooks, ETA recalculation and exception monitoring. The flow ends at a terminal status, `DELIVERED` or `RETURN_TO_SENDER`.

```mermaid
flowchart TD
    A["Shipper books shipment, label created"] --> B["Parcel status LABEL_CREATED"]
    B --> C["Scan arrives from device or partner"]
    C --> D{"Tracking number known?"}
    D -- No --> D1["Reject 404, send to data-quality queue"]
    D -- Yes --> E{"Timestamp in the future?"}
    E -- Yes --> E1["Reject 422, flag device clock"]
    E -- No --> F{"Event id seen before?"}
    F -- Yes --> F1["Return DUPLICATE, no side effects"]
    F -- No --> G{"Older than newest applied scan?"}
    G -- Yes --> G1["Store in timeline only (LATE_ARRIVAL)"]
    G -- No --> H{"Legal status transition?"}
    H -- No --> H1["Reject 409, route to exception team"]
    H -- Yes --> I["Apply status and store scan"]
    I --> J{"Status changed?"}
    J -- No --> C
    J -- Yes --> K["Publish parcel-status-changed"]
    K --> L["Notify recipient, webhook to shipper, recalc ETA"]
    L --> M{"Terminal status?"}
    M -- "No" --> C
    M -- "Yes (DELIVERED or RETURN_TO_SENDER)" --> N["Close tracking, keep POD for claims"]
```

```mermaid
sequenceDiagram
    actor Driver
    participant Device as Handheld scanner
    participant Ingest as Scan ingestion API
    participant Tracking as Tracking service
    participant Kafka as Kafka
    participant Notify as Notification service
    actor Recipient
    participant Shipper as Shipper system
    Driver->>Device: Scan parcel into van
    Device->>Ingest: POST scan (eventId, OUT_FOR_DELIVERY)
    Ingest->>Tracking: Validate and record scan
    Tracking->>Tracking: Deduplicate, check order, apply transition
    Tracking->>Kafka: tracking.scan-recorded
    Tracking->>Kafka: tracking.parcel-status-changed
    Tracking-->>Ingest: 201 APPLIED
    Kafka->>Notify: parcel-status-changed
    Notify->>Recipient: SMS "Out for delivery today"
    Kafka->>Shipper: Webhook status update
    Recipient->>Tracking: GET tracking page
    Tracking-->>Recipient: Status, promised date, timeline
```

## Business Rules and Edge Cases

- **Idempotency is mandatory.** Handheld devices retry on poor signal; partner feeds resend whole batches. Deduplicate on the carrier's event id (or a hash of tracking number + scan code + timestamp + location when no id exists). A duplicate must not create a second timeline entry, a second SMS or a second webhook.
- **Scans arrive out of order.** Offline devices upload hours later; batch files from partners are not sorted. Order by *when the scan happened* (`occurredAt`), not when it was received, and never move the status backwards because of an older scan. Keep both timestamps: received time is what you need to measure feed latency.
- **Scans go missing.** A parcel may go from "picked up" straight to "delivered" with no hub scans. The state machine must allow forward skips; rejecting them leaves the parcel stuck in transit forever.
- **Terminal states are terminal (mostly).** After `DELIVERED`, a new "out for delivery" scan is usually a misread barcode or a reused label. Reject it from the customer view and send it to an exception queue. Some carriers do allow a correction path (for example "delivered in error" reopening the parcel); that should be an explicit, audited operation, not a normal scan.
- **Attempt limits vary.** How many failed attempts before return to sender, and whether the parcel goes to a pickup point first, depends on the carrier, service and country. Keep it configurable per service.
- **Time zones and clocks.** Store instants in UTC and the location's time zone separately for display. Device clocks drift; reject or quarantine scans dated in the future beyond a small tolerance.
- **Promised date versus ETA.** The promised date is a commitment fixed at booking and used for on-time measurement and SLA penalties. The ETA is a prediction that changes. Never overwrite one with the other.
- **Partial failure.** The status update and the outgoing event must be consistent: use a transactional outbox (or equivalent) so a rolled-back status change never sends "delivered" to a customer.
- **Personal data.** Anyone with a tracking number can usually see the public page, so show city-level location and no recipient name or full address. Proof-of-delivery photos may show a person or a home; restrict access and apply retention limits according to the applicable data-protection law.
- **Multi-carrier mapping.** Each partner has its own scan codes. Normalise them into your canonical scan types in one place, keep the original code, and alert on unmapped codes instead of silently dropping them.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Label created at booking | Booking service (upstream) → Tracking service | `parcel` | `tracking.parcel-created` (upstream) |
| Physical scan by driver, hub or partner | Scan ingestion API / partner adapters | `tracking_event` (raw) | `tracking.scan-received` (raw topic) |
| Deduplicate, order and apply scan | Tracking service | `tracking_event`, `parcel` | `tracking.scan-recorded` |
| Status change (milestone) | Tracking service | `parcel.status`, `status_history` | `tracking.parcel-status-changed` |
| Failed attempt and return to sender | Tracking service (`Parcel.applyScan`) | `parcel.failed_attempts` | `tracking.parcel-status-changed` (`RETURN_TO_SENDER`) |
| Recipient alert | Notification service | `notification` | consumes `tracking.parcel-status-changed` |
| Shipper webhook | Webhook dispatcher | `webhook_subscription`, delivery log | consumes `tracking.parcel-status-changed` |
| Public tracking page | Tracking query API + read model | read model / cache | built from `tracking.scan-recorded` |
| Proof of delivery | POD service + object storage | `proof_of_delivery` | `tracking.scan-recorded` (`DELIVERED`) |
| Exception handling | Exception monitor | exception case | `tracking.exception-raised` |

## Architecture

```mermaid
flowchart LR
    devices["Handheld scanners"] --> gw["API Gateway"]
    sorters["Hub sortation scanners"] --> gw
    partners["Partner carriers (EDI / webhooks)"] --> adapters["Partner adapter service"]
    gw --> ingest["Scan ingestion service"]
    adapters --> raw[("Kafka: tracking.scan-received")]
    ingest --> raw
    raw --> tracking["Tracking service"]
    tracking --> pg[("PostgreSQL: parcel, tracking_event")]
    tracking --> outbox["Outbox relay"]
    outbox --> bus[("Kafka: tracking.scan-recorded / tracking.parcel-status-changed")]
    bus --> notify["Notification service"]
    bus --> webhooks["Webhook dispatcher"]
    bus --> readmodel["Tracking read model builder"]
    bus --> eta["ETA service"]
    bus --> exc["Exception monitor"]
    notify --> sms["SMS / email provider"]
    webhooks --> shippers["Shipper systems"]
    readmodel --> cache[("Read store / cache")]
    cache --> query["Tracking query API"]
    query --> web["Tracking web page and app"]
    pod["POD service"] --> s3[("Object storage: POD photos")]
    tracking --> pod
```

**Why these boundaries:**

- **Ingestion is separate from tracking.** Scanners and partners must never be blocked by business-rule processing. Ingestion only authenticates, validates shape and writes to a durable raw topic; it can absorb peak-season bursts while the tracking service catches up.
- **Partner adapters isolate carrier formats.** Each partner's codes, file formats and quirks are mapped to canonical `ScanType` in one place, so the tracking service has one input contract.
- **The tracking service owns the parcel state machine.** One owner for status means one place enforcing transitions, idempotency and ordering.
- **Reads are separated from writes.** Public tracking traffic is far higher than scan traffic and very spiky (every customer refreshes on delivery day). A read model behind a CDN serves it without loading the write database.
- **Notifications, webhooks, ETA and exceptions are downstream consumers.** They can fail, retry or be redeployed independently without affecting status correctness.

## Data Model

```sql
CREATE TABLE parcel (
    tracking_number      VARCHAR(20) PRIMARY KEY,
    shipper_id           UUID         NOT NULL,
    service_code         VARCHAR(20)  NOT NULL,
    destination_city     VARCHAR(100) NOT NULL,
    destination_postcode VARCHAR(12)  NOT NULL,
    promised_date        DATE         NOT NULL,
    status               VARCHAR(24)  NOT NULL DEFAULT 'LABEL_CREATED',
    failed_attempts      SMALLINT     NOT NULL DEFAULT 0,
    last_scan_at         TIMESTAMPTZ,
    version              BIGINT       NOT NULL DEFAULT 0,
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE tracking_event (
    id               BIGSERIAL,
    event_id         VARCHAR(64)  NOT NULL,
    tracking_number  VARCHAR(20)  NOT NULL REFERENCES parcel (tracking_number),
    scan_type        VARCHAR(24)  NOT NULL,
    source_code      VARCHAR(32),            -- partner's original scan code
    location         VARCHAR(100) NOT NULL,
    occurred_at      TIMESTAMPTZ  NOT NULL,
    received_at      TIMESTAMPTZ  NOT NULL,
    late_arrival     BOOLEAN      NOT NULL DEFAULT false,
    PRIMARY KEY (id, occurred_at),
    UNIQUE (event_id, occurred_at)
) PARTITION BY RANGE (occurred_at);
CREATE INDEX ix_tracking_event_parcel ON tracking_event (tracking_number, occurred_at);

CREATE TABLE status_history (
    id                 BIGSERIAL PRIMARY KEY,
    tracking_number    VARCHAR(20) NOT NULL REFERENCES parcel (tracking_number),
    previous_status    VARCHAR(24) NOT NULL,
    new_status         VARCHAR(24) NOT NULL,
    caused_by_event_id VARCHAR(64) NOT NULL,
    changed_at         TIMESTAMPTZ NOT NULL
);

CREATE TABLE proof_of_delivery (
    tracking_number  VARCHAR(20) PRIMARY KEY REFERENCES parcel (tracking_number),
    delivered_at     TIMESTAMPTZ NOT NULL,
    method           VARCHAR(20) NOT NULL,  -- SIGNATURE, PHOTO, SAFE_PLACE, NEIGHBOUR
    photo_key        VARCHAR(255),          -- object storage key, never a public URL
    latitude         NUMERIC(9,6),
    longitude        NUMERIC(9,6)
);

CREATE TABLE outbox (
    id           UUID PRIMARY KEY,
    topic        VARCHAR(100) NOT NULL,
    message_key  VARCHAR(64)  NOT NULL,
    payload      JSONB        NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);
```

On a partitioned PostgreSQL table, unique constraints must include the partition key, which is why `event_id` uniqueness is declared with `occurred_at`. If duplicates can carry different timestamps, deduplicate on a separate unpartitioned `seen_event(event_id)` table or in the consumer.

```mermaid
erDiagram
    PARCEL ||--o{ TRACKING_EVENT : "has scans"
    PARCEL ||--o{ STATUS_HISTORY : "changes status"
    PARCEL ||--o| PROOF_OF_DELIVERY : "proven by"
    PARCEL {
        varchar tracking_number PK
        uuid shipper_id
        date promised_date
        varchar status
        smallint failed_attempts
        timestamptz last_scan_at
        bigint version
    }
    TRACKING_EVENT {
        bigint id PK
        varchar event_id
        varchar tracking_number FK
        varchar scan_type
        timestamptz occurred_at
        timestamptz received_at
        boolean late_arrival
    }
    STATUS_HISTORY {
        bigint id PK
        varchar tracking_number FK
        varchar previous_status
        varchar new_status
        varchar caused_by_event_id
    }
    PROOF_OF_DELIVERY {
        varchar tracking_number PK
        timestamptz delivered_at
        varchar method
        varchar photo_key
    }
    OUTBOX {
        uuid id PK
        varchar topic
        varchar message_key
        jsonb payload
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/scans` | Ingest one scan event (idempotent on `eventId`) |
| POST | `/api/scans/batch` | Ingest a batch from a device or partner upload |
| GET | `/api/parcels/{trackingNumber}` | Customer-safe status, promised date and timeline |
| GET | `/internal/parcels/{trackingNumber}/history` | Full internal history incl. late/rejected scans and POD (agents only) |
| POST | `/api/webhook-subscriptions` | Shipper subscribes to status changes for its parcels |
| GET | `/api/parcels?shipperReference=...` | Shipper looks up its parcels by its own order reference |

`POST /api/scans` request:

```json
{
  "eventId": "EV-9001",
  "trackingNumber": "KP1000000001",
  "scanType": "OUT_FOR_DELIVERY",
  "location": "Leeds delivery unit",
  "occurredAt": "2026-11-30T07:30:00Z"
}
```

Response `201 Created` (a re-send of the same `eventId` returns `200 OK` with `"outcome": "DUPLICATE"`):

```json
{
  "eventId": "EV-9001",
  "trackingNumber": "KP1000000001",
  "outcome": "APPLIED",
  "status": "OUT_FOR_DELIVERY"
}
```

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `tracking.scan-received` | Scan ingestion, partner adapters | Tracking service | `eventId`, `trackingNumber`, `sourceCode`, `location`, `occurredAt`, `receivedAt` |
| `tracking.scan-recorded` | Tracking service | Read model builder, ETA service, analytics | `eventId`, `trackingNumber`, `scanType`, `location`, `occurredAt`, `lateArrival` |
| `tracking.parcel-status-changed` | Tracking service | Notification service, webhook dispatcher, exception monitor, claims | `trackingNumber`, `previousStatus`, `newStatus`, `causedByEventId`, `occurredAt` |
| `tracking.exception-raised` | Exception monitor | Exception team tooling, customer service | `trackingNumber`, `reason`, `detectedAt` |

**Ordering:** key every topic by `trackingNumber`, so all events for one parcel land in the same partition and are consumed in order. That gives order *of arrival*, not of occurrence; the tracking service still compares `occurredAt` with `last_scan_at` because scans arrive late.

**Idempotency:** Kafka producers and consumers give at-least-once delivery in most setups, so every consumer must tolerate duplicates: the tracking service dedupes on `eventId`, the notification service dedupes on `(trackingNumber, newStatus, causedByEventId)` so a redelivered status change never sends a second SMS. Publish through the transactional outbox so the database change and the event cannot disagree.

## Backend Implementation

> The Java tab is the runnable example's code; the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS + TypeORM.

The rule that matters most is in `TrackingService.recordScan`: reject future-dated scans, ignore duplicates, keep late arrivals as history only, and let the `Parcel` entity enforce the state machine. Full source: [`TrackingService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/package-tracking-and-visibility/src/main/java/com/dke/logistics/package_tracking_and_visibility/service/TrackingService.java), [`Parcel.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/package-tracking-and-visibility/src/main/java/com/dke/logistics/package_tracking_and_visibility/domain/Parcel.java).

=== "Java"

    ```java
    /** Ingests one carrier scan: idempotent, tolerant of late arrivals, strict about illegal moves. */
    @Transactional
    public ScanResult recordScan(String eventId, String trackingNumber, ScanType scanType,
                                 String location, Instant occurredAt) {
        Instant now = clock.instant();
        if (occurredAt.isAfter(now.plus(MAX_CLOCK_SKEW))) {
            throw new TrackingRuleException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Scan %s is dated %s, which is in the future".formatted(eventId, occurredAt));
        }
        Parcel parcel = parcels.findById(trackingNumber).orElseThrow(() -> new TrackingRuleException(
                HttpStatus.NOT_FOUND, "Unknown tracking number " + trackingNumber));
        if (events.existsByEventId(eventId)) {
            return new ScanResult(eventId, trackingNumber, ScanResult.Outcome.DUPLICATE, parcel.getStatus());
        }

        boolean late = parcel.isLateArrival(occurredAt);
        ParcelStatus previous = parcel.getStatus();
        if (!late) {
            parcel.applyScan(scanType, occurredAt); // throws IllegalStateException on an illegal move
        }
        events.save(new TrackingEvent(eventId, trackingNumber, scanType, location, occurredAt, now, late));

        publisher.publishEvent(new ScanRecorded(eventId, trackingNumber, scanType, location, occurredAt, late));
        if (parcel.getStatus() != previous) {
            publisher.publishEvent(new ParcelStatusChanged(
                    trackingNumber, previous, parcel.getStatus(), eventId, occurredAt));
        }
        return new ScanResult(eventId, trackingNumber,
                late ? ScanResult.Outcome.LATE_ARRIVAL : ScanResult.Outcome.APPLIED, parcel.getStatus());
    }

    // Parcel.java
    /** Applies an in-order scan and returns the new status; rejects illegal transitions. */
    public ParcelStatus applyScan(ScanType scan, Instant occurredAt) {
        ParcelStatus next = scan.impliedStatus();
        if (scan == ScanType.DELIVERY_FAILED && failedAttempts + 1 >= MAX_DELIVERY_ATTEMPTS) {
            next = ParcelStatus.RETURN_TO_SENDER;
        }
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(
                    "Parcel %s cannot move from %s to %s".formatted(trackingNumber, status, next));
        }
        if (scan == ScanType.DELIVERY_FAILED) {
            failedAttempts++;
        }
        status = next;
        lastScanAt = occurredAt;
        return status;
    }
    ```

=== "Python"

    ```python
    MAX_CLOCK_SKEW = timedelta(minutes=5)

    def record_scan(db: Session, publisher: EventPublisher, clock: Callable[[], datetime],
                    event_id: str, tracking_number: str, scan_type: ScanType,
                    location: str, occurred_at: datetime) -> ScanResult:
        now = clock()
        if occurred_at > now + MAX_CLOCK_SKEW:
            raise TrackingRuleError(422, f"Scan {event_id} is dated {occurred_at.isoformat()}, which is in the future")
        parcel = db.get(Parcel, tracking_number)
        if parcel is None:
            raise TrackingRuleError(404, f"Unknown tracking number {tracking_number}")
        if db.scalar(select(exists().where(TrackingEvent.event_id == event_id))):
            return ScanResult(event_id, tracking_number, Outcome.DUPLICATE, parcel.status)

        late = parcel.is_late_arrival(occurred_at)
        previous = parcel.status
        if not late:
            parcel.apply_scan(scan_type, occurred_at)  # raises IllegalTransition on an illegal move
        db.add(TrackingEvent(event_id=event_id, tracking_number=tracking_number, scan_type=scan_type,
                             location=location, occurred_at=occurred_at, received_at=now, late_arrival=late))

        publisher.publish(ScanRecorded(event_id, tracking_number, scan_type, location, occurred_at, late))
        if parcel.status != previous:
            publisher.publish(ParcelStatusChanged(tracking_number, previous, parcel.status, event_id, occurred_at))
        return ScanResult(event_id, tracking_number,
                          Outcome.LATE_ARRIVAL if late else Outcome.APPLIED, parcel.status)

    # models.py (Parcel)
    def apply_scan(self, scan: ScanType, occurred_at: datetime) -> ParcelStatus:
        nxt = scan.implied_status
        if scan is ScanType.DELIVERY_FAILED and self.failed_attempts + 1 >= MAX_DELIVERY_ATTEMPTS:
            nxt = ParcelStatus.RETURN_TO_SENDER
        if not self.status.can_move_to(nxt):
            raise IllegalTransition(f"Parcel {self.tracking_number} cannot move from {self.status} to {nxt}")
        if scan is ScanType.DELIVERY_FAILED:
            self.failed_attempts += 1
        self.status = nxt
        self.last_scan_at = occurred_at
        return self.status
    ```

=== "Node.js"

    ```typescript
    const MAX_CLOCK_SKEW_MS = 5 * 60 * 1000;

    @Injectable()
    export class TrackingService {
      constructor(
        @InjectRepository(Parcel) private readonly parcels: Repository<Parcel>,
        @InjectRepository(TrackingEvent) private readonly events: Repository<TrackingEvent>,
        private readonly publisher: EventEmitter2,
        private readonly clock: Clock,
      ) {}

      @Transactional()
      async recordScan(eventId: string, trackingNumber: string, scanType: ScanType,
                       location: string, occurredAt: Date): Promise<ScanResult> {
        const now = this.clock.now();
        if (occurredAt.getTime() > now.getTime() + MAX_CLOCK_SKEW_MS) {
          throw new UnprocessableEntityException(
            `Scan ${eventId} is dated ${occurredAt.toISOString()}, which is in the future`);
        }
        const parcel = await this.parcels.findOneBy({ trackingNumber });
        if (!parcel) throw new NotFoundException(`Unknown tracking number ${trackingNumber}`);
        if (await this.events.existsBy({ eventId })) {
          return { eventId, trackingNumber, outcome: 'DUPLICATE', status: parcel.status };
        }

        const late = parcel.isLateArrival(occurredAt);
        const previous = parcel.status;
        if (!late) parcel.applyScan(scanType, occurredAt); // throws ConflictException on an illegal move
        await this.parcels.save(parcel);
        await this.events.save(this.events.create({
          eventId, trackingNumber, scanType, location, occurredAt, receivedAt: now, lateArrival: late }));

        this.publisher.emit('tracking.scan-recorded', { eventId, trackingNumber, scanType, location, occurredAt, lateArrival: late });
        if (parcel.status !== previous) {
          this.publisher.emit('tracking.parcel-status-changed',
            { trackingNumber, previousStatus: previous, newStatus: parcel.status, causedByEventId: eventId, occurredAt });
        }
        return { eventId, trackingNumber, outcome: late ? 'LATE_ARRIVAL' : 'APPLIED', status: parcel.status };
      }
    }

    // parcel.entity.ts
    applyScan(scan: ScanType, occurredAt: Date): ParcelStatus {
      let next = IMPLIED_STATUS[scan];
      if (scan === 'DELIVERY_FAILED' && this.failedAttempts + 1 >= MAX_DELIVERY_ATTEMPTS) {
        next = 'RETURN_TO_SENDER';
      }
      if (!canMoveTo(this.status, next)) {
        throw new ConflictException(`Parcel ${this.trackingNumber} cannot move from ${this.status} to ${next}`);
      }
      if (scan === 'DELIVERY_FAILED') this.failedAttempts++;
      this.status = next;
      this.lastScanAt = occurredAt;
      return this.status;
    }
    ```

The controller endpoint that calls it returns `201` for a newly recorded scan and `200` for a duplicate. Full source: [`TrackingController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/package-tracking-and-visibility/src/main/java/com/dke/logistics/package_tracking_and_visibility/api/TrackingController.java).

=== "Java"

    ```java
    @PostMapping("/scans")
    public ResponseEntity<ScanResult> recordScan(@Valid @RequestBody ScanRequest req) {
        ScanResult result = tracking.recordScan(
                req.eventId(), req.trackingNumber(), req.scanType(), req.location(), req.occurredAt());
        HttpStatus status = result.outcome() == ScanResult.Outcome.DUPLICATE ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(result);
    }
    ```

=== "Python"

    ```python
    @router.post("/api/scans", response_model=ScanResult)
    def record_scan_endpoint(req: ScanRequest, response: Response, db: Session = Depends(get_db),
                             publisher: EventPublisher = Depends(get_publisher)) -> ScanResult:
        result = record_scan(db, publisher, utcnow, req.event_id, req.tracking_number,
                             req.scan_type, req.location, req.occurred_at)
        response.status_code = 200 if result.outcome is Outcome.DUPLICATE else 201
        return result
    ```

=== "Node.js"

    ```typescript
    @Post('scans')
    async recordScan(@Body() req: ScanRequestDto, @Res({ passthrough: true }) res: Response): Promise<ScanResult> {
      const result = await this.tracking.recordScan(
        req.eventId, req.trackingNumber, req.scanType, req.location, new Date(req.occurredAt));
      res.status(result.outcome === 'DUPLICATE' ? HttpStatus.OK : HttpStatus.CREATED);
      return result;
    }
    ```

## Frontend Screen

The public tracking page: status banner, promised date and a timeline, with no personal data beyond the destination city.

```tsx
import { useEffect, useState } from "react";

type ParcelStatus =
  | "LABEL_CREATED" | "IN_TRANSIT" | "OUT_FOR_DELIVERY" | "DELIVERY_ATTEMPTED"
  | "EXCEPTION" | "DELIVERED" | "RETURN_TO_SENDER";

interface Milestone { scanType: string; location: string; occurredAt: string; }
interface ParcelView {
  trackingNumber: string; shipperName: string; destinationCity: string;
  status: ParcelStatus; promisedDate: string; failedAttempts: number; timeline: Milestone[];
}

const LABELS: Record<ParcelStatus, string> = {
  LABEL_CREATED: "We're expecting your parcel",
  IN_TRANSIT: "On its way",
  OUT_FOR_DELIVERY: "Out for delivery today",
  DELIVERY_ATTEMPTED: "We missed you",
  EXCEPTION: "Delayed",
  DELIVERED: "Delivered",
  RETURN_TO_SENDER: "Returning to sender",
};

export function TrackingPage({ trackingNumber }: { trackingNumber: string }) {
  const [parcel, setParcel] = useState<ParcelView | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const ctrl = new AbortController();
    fetch(`/api/parcels/${encodeURIComponent(trackingNumber)}`, { signal: ctrl.signal })
      .then(async (r) => (r.ok ? r.json() : Promise.reject((await r.json()).detail ?? r.statusText)))
      .then(setParcel)
      .catch((e) => { if (!ctrl.signal.aborted) setError(String(e)); });
    return () => ctrl.abort();
  }, [trackingNumber]);

  if (error) return <p role="alert">We couldn't find that parcel. Check the tracking number and try again.</p>;
  if (!parcel) return <p aria-busy="true">Loading…</p>;

  const fmt = (iso: string) =>
    new Intl.DateTimeFormat(undefined, { dateStyle: "medium", timeStyle: "short" }).format(new Date(iso));

  return (
    <main>
      <h1>{LABELS[parcel.status]}</h1>
      <p>
        Parcel {parcel.trackingNumber} from {parcel.shipperName} to {parcel.destinationCity}.{" "}
        {parcel.status !== "DELIVERED" && <>Expected by {new Date(parcel.promisedDate).toLocaleDateString()}.</>}
      </p>
      {parcel.status === "DELIVERY_ATTEMPTED" && (
        <p>Attempt {parcel.failedAttempts} failed. We'll try again on the next working day.</p>
      )}
      <ol reversed aria-label="Tracking history">
        {[...parcel.timeline].reverse().map((m) => (
          <li key={`${m.occurredAt}-${m.scanType}`}>
            <time dateTime={m.occurredAt}>{fmt(m.occurredAt)}</time> · {m.scanType.replaceAll("_", " ").toLowerCase()} · {m.location}
          </li>
        ))}
      </ol>
    </main>
  );
}
```

## Cloud Deployment

**Main AWS services**

- **Amazon EKS** runs the ingestion, tracking, notification, webhook and query services as separate deployments.
- **Amazon MSK** (managed Apache Kafka) carries the `tracking.*` topics.
- **Amazon Aurora PostgreSQL** (or RDS for PostgreSQL) stores parcels and partitioned scan history; a reader endpoint serves internal history queries.
- **Amazon ElastiCache** or **DynamoDB** holds the public read model; **Amazon CloudFront** caches tracking pages and API responses for a short TTL.
- **Amazon API Gateway** (or an ALB with AWS WAF) fronts scanner and partner ingestion with authentication and rate limits.
- **Amazon S3** stores proof-of-delivery photos (private bucket, pre-signed URLs, lifecycle rules for retention).
- **Amazon SNS / SES** or a third-party CPaaS sends SMS and email.

**Terraform: the MSK cluster that carries tracking events**

```hcl
resource "aws_msk_cluster" "tracking" {
  cluster_name           = "tracking-events"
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
    encryption_in_transit {
      client_broker = "TLS"
      in_cluster    = true
    }
  }

  client_authentication {
    sasl { iam = true }
  }

  open_monitoring {
    prometheus {
      jmx_exporter  { enabled_in_broker = true }
      node_exporter { enabled_in_broker = true }
    }
  }

  tags = { domain = "logistics", capability = "tracking" }
}
```

**Security:** pods use IAM Roles for Service Accounts (IRSA) for MSK, S3 and Secrets Manager access; no static keys. Scanner devices authenticate with device certificates or short-lived tokens; partner feeds have per-partner credentials and per-partner topic ACLs. The public tracking API exposes only city-level data and is rate-limited per IP to deter tracking-number enumeration. POD photos are served only via short-lived pre-signed URLs to authorised agents and, where policy allows, to the recipient.

**Scaling:** scale the tracking service with KEDA or a custom HPA metric on Kafka consumer lag, not CPU; partitions (keyed by tracking number) bound the maximum parallelism, so size them for peak season. The query tier scales on request rate behind CloudFront. Pre-scale before known peaks (for example Black Friday and the run-up to Christmas in many markets).

**Observability:** OpenTelemetry SDKs in each service propagate trace context through Kafka headers, so one scan can be followed from ingestion to SMS. The OpenTelemetry Collector (for example AWS Distro for OpenTelemetry) exports traces to AWS X-Ray and metrics to Amazon CloudWatch. Key metrics: scan-to-status latency (`received_at` to commit), consumer lag per topic, duplicate rate, late-arrival rate per source, rejected-transition rate, unmapped partner codes, notification send failures. CloudWatch alarms on lag and on a sudden drop in scans from any depot or partner (a silent feed is a common failure).

## Non-Functional Requirements

| Requirement | Target (example) | How the design meets it |
|---|---|---|
| Ingestion availability | Accept scans even when downstream is degraded | Ingestion only writes to a durable Kafka topic; devices buffer offline and retry with the same `eventId` |
| Public tracking availability | Higher than the write path; tolerate database outages | Read model + CDN caching; the page shows the last known status with its timestamp |
| Freshness (scan to customer view) | Seconds to a few minutes under normal load | Streaming pipeline, lag-based autoscaling, lag alarms |
| Read latency | Low hundreds of ms at the 99th percentile for the public API | Key-value read model by tracking number, CDN caching |
| Consistency | Status never goes backwards; one notification per milestone | `occurredAt` ordering, state machine in one service, idempotent consumers, optimistic locking (`version`) |
| Audit | Every scan and status change explainable | Immutable `tracking_event` and `status_history`, both `occurred_at` and `received_at` stored, rejected scans kept in a quarantine topic |
| Data protection | Minimal exposure, defined retention | Customer-safe projection, encrypted storage, POD access control, retention and deletion jobs per jurisdiction |
| Evidence for claims | POD retrievable for the claim window | POD in S3 with object lock or lifecycle rules matched to the claims and legal retention period |

Targets differ by carrier and contract; treat the numbers as starting points to agree with the business, not standards.

## Runnable Example

The example implements the heart of the tracking service: scan ingestion with idempotency on the carrier's `eventId`, out-of-order (late) scan handling, a `ParcelStatus` state machine that tolerates missed scans but rejects anything after a terminal state, a three-attempt return-to-sender rule, rejection of future-dated scans, a customer-safe tracking view, and domain events (`ScanRecorded`, `ParcelStatusChanged`) consumed by a listener that sends milestone notifications through a stubbed `CustomerNotifier`. It runs on H2 with seeded parcels and needs no external services.

Source: [`examples/logistics/package-tracking-and-visibility`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/package-tracking-and-visibility)

```bash
cd examples/logistics/package-tracking-and-visibility
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit + API tests
```

Record an out-for-delivery scan (send it twice to see `200` and `"outcome":"DUPLICATE"`):

```bash
curl -s -X POST localhost:8080/api/scans -H 'Content-Type: application/json' \
  -d '{"eventId":"EV-9001","trackingNumber":"KP1000000001","scanType":"OUT_FOR_DELIVERY","location":"Leeds delivery unit","occurredAt":"2026-11-30T07:30:00Z"}'
```

```json
{"eventId":"EV-9001","trackingNumber":"KP1000000001","outcome":"APPLIED","status":"OUT_FOR_DELIVERY"}
```

Try to move a delivered parcel:

```bash
curl -s -X POST localhost:8080/api/scans -H 'Content-Type: application/json' \
  -d '{"eventId":"EV-9002","trackingNumber":"KP1000000003","scanType":"OUT_FOR_DELIVERY","location":"York delivery unit","occurredAt":"2026-11-30T07:30:00Z"}'
```

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Parcel KP1000000003 cannot move from DELIVERED to OUT_FOR_DELIVERY","instance":"/api/scans"}
```

| Class | Package | Responsibility |
|---|---|---|
| `Parcel` | `domain` | JPA entity; applies in-order scans, counts failed attempts, detects late arrivals |
| `ParcelStatus` | `domain` | Lifecycle enum with allowed transitions |
| `ScanType` | `domain` | Carrier scan codes and the status each implies |
| `TrackingEvent` | `domain` | Stored scan, unique by `eventId` |
| `ScanRecorded`, `ParcelStatusChanged` | `domain` | Domain events (stand-ins for Kafka topics) |
| `ParcelRepository`, `TrackingEventRepository` | `repository` | Spring Data JPA repositories |
| `TrackingService` | `service` | Clock-skew check, idempotency, late arrival, event publishing |
| `ScanResult`, `TrackingRuleException` | `service` | Scan outcome; rule violation carrying an HTTP status |
| `TrackingController` | `api` | `POST /api/scans`, `GET /api/parcels/{trackingNumber}` |
| `ScanRequest`, `ParcelView` | `api` | Request record and customer-safe response |
| `ApiExceptionHandler` | `api` | Maps errors to `ProblemDetail` (404, 409, 422, 400) |
| `TrackingEventListener` | `integration` | Consumes events, sends milestone notifications |
| `CustomerNotifier`, `InMemoryCustomerNotifier` | `integration` | Notification port and deterministic stub |

## UML Diagrams

### Class Diagram

The controller delegates to `TrackingService`, which loads `Parcel`, lets the entity enforce the `ParcelStatus` transitions, stores a `TrackingEvent` and publishes two event records that `TrackingEventListener` consumes.

```mermaid
classDiagram
    class TrackingController {
        +recordScan(ScanRequest req) ResponseEntity~ScanResult~
        +track(String trackingNumber) ParcelView
    }
    class TrackingService {
        -ParcelRepository parcels
        -TrackingEventRepository events
        -ApplicationEventPublisher publisher
        -Clock clock
        +recordScan(String eventId, String trackingNumber, ScanType scanType, String location, Instant occurredAt) ScanResult
        +getParcel(String trackingNumber) Parcel
        +timeline(String trackingNumber) List~TrackingEvent~
    }
    class ParcelRepository {
        <<interface>>
    }
    class TrackingEventRepository {
        <<interface>>
        +existsByEventId(String eventId) boolean
        +findByTrackingNumberOrderByOccurredAtAsc(String trackingNumber) List~TrackingEvent~
    }
    class Parcel {
        +int MAX_DELIVERY_ATTEMPTS$
        -String trackingNumber
        -ParcelStatus status
        -int failedAttempts
        -Instant lastScanAt
        -long version
        +isLateArrival(Instant occurredAt) boolean
        +applyScan(ScanType scan, Instant occurredAt) ParcelStatus
    }
    class TrackingEvent {
        -String eventId
        -String trackingNumber
        -ScanType scanType
        -Instant occurredAt
        -Instant receivedAt
        -boolean lateArrival
    }
    class ParcelStatus {
        <<enumeration>>
        LABEL_CREATED
        IN_TRANSIT
        OUT_FOR_DELIVERY
        DELIVERY_ATTEMPTED
        EXCEPTION
        DELIVERED
        RETURN_TO_SENDER
        +allowedNext() Set~ParcelStatus~
        +canMoveTo(ParcelStatus next) boolean
        +isTerminal() boolean
    }
    class ScanType {
        <<enumeration>>
        PICKED_UP
        ARRIVED_AT_HUB
        DEPARTED_HUB
        OUT_FOR_DELIVERY
        DELIVERY_FAILED
        DELIVERED
        EXCEPTION
        +impliedStatus() ParcelStatus
    }
    class ScanResult {
        <<record>>
        String eventId
        String trackingNumber
        Outcome outcome
        ParcelStatus status
    }
    class ScanRecorded {
        <<record>>
    }
    class ParcelStatusChanged {
        <<record>>
        ParcelStatus previousStatus
        ParcelStatus newStatus
    }
    class TrackingEventListener {
        +onScanRecorded(ScanRecorded event)
        +onStatusChanged(ParcelStatusChanged event)
    }
    class CustomerNotifier {
        <<interface>>
        +notify(String trackingNumber, String message)
    }
    class InMemoryCustomerNotifier
    TrackingController --> TrackingService
    TrackingService --> ParcelRepository
    TrackingService --> TrackingEventRepository
    TrackingService ..> ScanResult
    TrackingService ..> ScanRecorded : publishes
    TrackingService ..> ParcelStatusChanged : publishes
    ParcelRepository ..> Parcel
    TrackingEventRepository ..> TrackingEvent
    Parcel --> ParcelStatus
    TrackingEvent --> ScanType
    ScanType --> ParcelStatus
    TrackingEventListener ..> ScanRecorded : consumes
    TrackingEventListener ..> ParcelStatusChanged : consumes
    TrackingEventListener --> CustomerNotifier
    InMemoryCustomerNotifier ..|> CustomerNotifier
```

### Sequence Diagram (control flow)

One `POST /api/scans` through the code. The `alt` shows the duplicate short-circuit and the illegal-transition rejection that becomes a `409`.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as TrackingController
    participant Service as TrackingService
    participant Parcels as ParcelRepository
    participant Events as TrackingEventRepository
    participant Entity as Parcel
    participant Publisher as ApplicationEventPublisher
    participant Listener as TrackingEventListener
    participant Notifier as CustomerNotifier
    Client->>Controller: POST /api/scans (ScanRequest)
    Controller->>Service: recordScan(eventId, trackingNumber, scanType, location, occurredAt)
    Service->>Parcels: findById(trackingNumber)
    Parcels-->>Service: Parcel
    Service->>Events: existsByEventId(eventId)
    alt duplicate eventId
        Events-->>Service: true
        Service-->>Controller: ScanResult DUPLICATE
        Controller-->>Client: 200 OK
    else new scan
        Events-->>Service: false
        Service->>Entity: isLateArrival(occurredAt)
        Service->>Entity: applyScan(scanType, occurredAt)
        alt illegal transition
            Entity-->>Service: IllegalStateException
            Service-->>Controller: exception (transaction rolled back)
            Controller-->>Client: 409 ProblemDetail
        else legal transition
            Entity-->>Service: new ParcelStatus
            Service->>Events: save(TrackingEvent)
            Service->>Publisher: publishEvent(ScanRecorded)
            Publisher->>Listener: onScanRecorded
            Service->>Publisher: publishEvent(ParcelStatusChanged)
            Publisher->>Listener: onStatusChanged
            Listener->>Notifier: notify(trackingNumber, message)
            Service-->>Controller: ScanResult APPLIED
            Controller-->>Client: 201 Created
        end
    end
```

### State Diagram

The `ParcelStatus` lifecycle exactly as `allowedNext()` defines it. A scan that implies the current status (for example a second hub scan) keeps the status unless it is terminal.

```mermaid
stateDiagram-v2
    [*] --> LABEL_CREATED
    LABEL_CREATED --> IN_TRANSIT
    LABEL_CREATED --> OUT_FOR_DELIVERY
    LABEL_CREATED --> DELIVERED
    LABEL_CREATED --> EXCEPTION
    IN_TRANSIT --> OUT_FOR_DELIVERY
    IN_TRANSIT --> DELIVERED
    IN_TRANSIT --> EXCEPTION
    OUT_FOR_DELIVERY --> IN_TRANSIT
    OUT_FOR_DELIVERY --> DELIVERED
    OUT_FOR_DELIVERY --> DELIVERY_ATTEMPTED
    OUT_FOR_DELIVERY --> EXCEPTION
    OUT_FOR_DELIVERY --> RETURN_TO_SENDER : third failed attempt
    DELIVERY_ATTEMPTED --> IN_TRANSIT
    DELIVERY_ATTEMPTED --> OUT_FOR_DELIVERY
    DELIVERY_ATTEMPTED --> DELIVERED
    DELIVERY_ATTEMPTED --> EXCEPTION
    DELIVERY_ATTEMPTED --> RETURN_TO_SENDER
    EXCEPTION --> IN_TRANSIT
    EXCEPTION --> OUT_FOR_DELIVERY
    EXCEPTION --> DELIVERED
    EXCEPTION --> RETURN_TO_SENDER
    DELIVERED --> [*]
    RETURN_TO_SENDER --> [*]
```

### Activity Diagram

The decision logic inside `TrackingService.recordScan` and `Parcel.applyScan`.

```mermaid
flowchart TD
    A["recordScan called"] --> B{"occurredAt after now + MAX_CLOCK_SKEW?"}
    B -- Yes --> B1["throw TrackingRuleException 422"]
    B -- No --> C{"parcels.findById found?"}
    C -- No --> C1["throw TrackingRuleException 404"]
    C -- Yes --> D{"events.existsByEventId?"}
    D -- Yes --> D1["return DUPLICATE"]
    D -- No --> E{"parcel.isLateArrival?"}
    E -- Yes --> S["save TrackingEvent with lateArrival true"]
    E -- No --> F["next = scanType.impliedStatus()"]
    F --> G{"DELIVERY_FAILED and failedAttempts + 1 >= MAX_DELIVERY_ATTEMPTS?"}
    G -- Yes --> G1["next = RETURN_TO_SENDER"]
    G -- No --> H{"status.canMoveTo(next)?"}
    G1 --> H
    H -- No --> H1["throw IllegalStateException, 409"]
    H -- Yes --> I["increment failedAttempts if DELIVERY_FAILED, set status and lastScanAt"]
    I --> S2["save TrackingEvent"]
    S --> P["publish ScanRecorded"]
    S2 --> P
    P --> Q{"status changed?"}
    Q -- Yes --> Q1["publish ParcelStatusChanged"]
    Q -- No --> R["return APPLIED or LATE_ARRIVAL"]
    Q1 --> R
```

## AI Opportunities

1. **Predictive delivery ETA.** Predict delivery date and time window per parcel from scan history, route plans, hub throughput, weather and historical on-time performance. *Data:* scan events, network schedules, driver route sequences, external weather/traffic. *Risk/control:* over-confident windows destroy trust; publish calibrated intervals, monitor accuracy per region, and never replace the contractual promised date with the prediction.
2. **Stuck-parcel and anomaly detection.** Flag parcels whose scan pattern deviates from the normal route (no scan for longer than expected, missorted to the wrong hub, loops) before the customer notices. *Data:* scan sequences per lane, expected dwell times. *Risk/control:* alert fatigue for the exception team; tune precision, show the reason ("no scan for 30h on a lane that normally scans every 8h") and measure actioned versus ignored alerts.
3. **"Where is my parcel" assistant.** An LLM agent answers customer questions using the tracking API, delivery options and policy documents, and can rebook a delivery or open a claim through tools. *Data:* customer-safe tracking view, policies, delivery options. *Risk/control:* hallucinated promises and personal-data leakage; ground answers only in tool results, verify the customer before showing anything beyond the public view, restrict tools to allowed actions and log every conversation for review.
4. **Delivery-claim and POD fraud triage.** Score "not received" claims using POD GPS distance, photo checks and customer history. *Data:* POD metadata and images, claims history. *Risk/control:* bias and unfair denials; keep a human decision on rejections, explain the signals, and follow data-protection rules on automated decision-making where they apply.
5. **Partner scan-code mapping.** Use ML/LLM suggestions to map new or changed partner scan codes and free-text descriptions to canonical `ScanType`. *Data:* historical mappings, partner documentation, code frequency. *Risk/control:* a wrong mapping (for example "attempted" mapped to "delivered") is costly; require human approval before activating any mapping.

## Common Pitfalls

- **Ordering by received time.** Status flips backwards ("delivered" then "in transit") when a delayed hub scan arrives. Order by `occurredAt` and keep late arrivals as history only.
- **No idempotency.** Device retries cause duplicate SMS and duplicate webhooks. Dedupe on event id in ingestion *and* in every consumer.
- **A strict linear state machine.** Requiring every intermediate scan leaves parcels stuck when scans are missed. Allow forward skips; reject only what is genuinely impossible.
- **Treating `DELIVERED` as editable by any scan.** Misreads and reused labels overwrite a delivery. Make terminal states terminal and handle corrections as audited operations.
- **Showing raw scan codes to customers.** Internal codes confuse people and cause contacts. Map to a small set of customer milestones and plain-language messages.
- **Exposing personal data on public pages.** Names, full addresses or POD photos on a page anyone can open with a tracking number. Use a customer-safe projection and verified access for detail.
- **Mixing up promised date and ETA.** Overwriting the promised date with the latest ETA hides late deliveries from SLA reporting.
- **Publishing events outside the transaction.** A rollback after the "delivered" event was sent produces a false notification. Use an outbox.
- **Ignoring silent feeds.** A partner feed that stops sending looks like "no news". Alert on missing volume per source, not just on errors.
- **Local times without zones.** Cross-border parcels and daylight-saving changes produce impossible timelines. Store UTC instants plus the location's zone.

## Interview Questions

### Junior

1. **Why must scan ingestion be idempotent?**
   Devices and partners retry on timeouts and resend batches. Without idempotency the same scan creates duplicate timeline entries, notifications and webhooks. Dedupe on a stable event id with a unique constraint.
2. **What is the difference between the promised date and the ETA?**
   The promised date is the commitment made at booking and is used for on-time and SLA measurement. The ETA is a prediction that is recalculated as scans arrive. They are stored separately.
3. **Why does the public tracking page hide the recipient's name and address?**
   Anyone with the tracking number can see it, so it must show only what is needed (status, city, dates). Personal data is protected by data-protection law and exposing it enables fraud and stalking.

### Mid-Level

1. **A hub scan arrives two hours after the "out for delivery" scan. What should happen?**
   Store it in the timeline (it is real history) but do not change the status, because it is older than the newest applied scan. Compare `occurredAt` with `last_scan_at`, flag it as a late arrival and track the late-arrival rate per source.
2. **How do you keep Kafka events for one parcel in order?**
   Key messages by tracking number so they go to one partition and one consumer. That preserves arrival order; occurrence order still needs the `occurredAt` check. Avoid re-keying or parallel processing within a partition for the same key.
3. **How do you ensure a "delivered" SMS is never sent for a status change that was rolled back?**
   Write the status change and an outbox row in the same database transaction; a relay (polling or CDC such as Debezium) publishes outbox rows to Kafka. The notification consumer dedupes on the causing event id.

### Senior / Architect

1. **Design tracking for 20 million scans a day with a peak 5x higher in late November.**
   Strong answers cover: separate ingestion writing to a durable log; partitioning by tracking number and sizing partitions for peak; lag-based autoscaling; partitioned scan storage with retention; a separate read model and CDN for public traffic; backpressure and replay; load testing before peak; and monitoring of feed silence and lag.
2. **You are adding ten partner carriers for cross-border and last-mile delivery. How do you integrate their tracking?**
   Adapter per partner (API, webhook, EDI or file), canonical scan model with the original code preserved, mapping tables owned by operations with approval, alerting on unmapped codes and missing feeds, handling of partner tracking numbers versus your own, contractual data-quality SLAs, and replay for corrected feeds.
3. **How would you make the "delivered" status trustworthy enough to deny claims based on it?**
   Rich POD (GPS, photo, signature, safe-place), geofence check against the address, device time integrity, immutable audit trail, access controls and retention aligned to the claim window, anomaly detection on drivers or areas with high dispute rates, and a human review step for denials. Trade-offs include driver time per stop and the privacy implications of photos.

## Further Learning

- GS1 standards for logistics identifiers (SSCC, GTIN) and GS1 EPCIS for event-based visibility
- Universal Postal Union (UPU) EDI messaging standards for postal item tracking
- Event-driven architecture: transactional outbox and change data capture (for example Debezium)
- Apache Kafka partitioning, ordering guarantees and consumer group design
- RFC 9457 Problem Details for HTTP APIs
- GDPR principles of data minimisation and storage limitation as applied to delivery data
- Last-mile delivery operations: route planning, delivery attempts and pickup-point networks
- Probabilistic forecasting and calibration for ETA prediction

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
