---
title: "Last-Mile Delivery"
domain: "Logistics"
generated: '2026-12-14'
author: dhulipalla599
reviewer: naveenks720
example: examples/logistics/last-mile-delivery
---

# Last-Mile Delivery

> **Domain:** Logistics · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 14, 2026

> **Runnable code:** [`examples/logistics/last-mile-delivery`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/last-mile-delivery)

## Explain It Like I'm Five

Imagine your grandma posts you a birthday present. It travels a long way on big trucks to a building near your house, and that part is easy. The tricky bit is the very last walk: a delivery person has to carry the box down your street, find your door, and hand it to a grown-up. If nobody is home, they leave a note and try again another day, and after a few tries they take it back so it does not get lost. When they do hand it over, they take a picture or ask for a signature, so everybody knows the present really arrived.

Last-mile delivery is that final walk from the local delivery station to the customer's door, and the business has to make it reliable, provable and affordable.

## Business Overview

**What it is.** Last-mile delivery is the final leg of a shipment: from a local delivery station (also called a depot, delivery unit or hub) to the recipient's address, parcel locker or pickup point. It covers dispatching parcels onto vans, cargo bikes or couriers, executing stops, capturing **proof of delivery (POD)**, handling **failed attempts**, and returning undeliverable parcels.

**Why the business cares.**

- **Cost.** The last mile is widely described in the industry as the most expensive part of parcel delivery, because each stop is a single, small, labour-heavy drop. Every failed attempt means a second (or third) drive to the same door.
- **Revenue and customer experience.** For e-commerce shippers, the doorstep moment *is* the brand. Missed windows, "delivered" parcels that never arrived and poor tracking drive complaints, refunds and lost repeat business.
- **Risk and fraud.** "Item not received" claims, parcels left in unsafe places and drivers marking stops delivered from the van are real losses. POD evidence (signature, photo, GPS) is what settles disputes with shippers and insurers.
- **Regulation.** Some goods carry legal obligations at handover, for example age-restricted products (alcohol, knives, certain medicines) where many jurisdictions require ID checks at the door. Rules differ by country and state, so carriers encode them per product and per market rather than as one universal rule. Driver working-time rules and data-protection law (POD photos and GPS are personal data) also apply.

**Where it sits in the value chain.**

Shipment booking → first mile (pickup) → line haul and sortation → **last mile** → returns / reverse logistics. It consumes the output of [route optimization](route-optimization.md) (which stops go on which route, in what order) and feeds [package tracking and visibility](package-tracking-and-visibility.md) with the most customer-visible scan events.

## Real-World Example

**Northgate Parcels** (fictional) runs a delivery station on the edge of a mid-sized city. Its shipper, the online wine shop **Cellar & Vine**, sends a case of wine to **Hana Kowalski**, Flat 2, 88 Kings Road.

1. **06:30 – Sortation.** The parcel `NG4412000189` arrives on the overnight truck and is sorted to route `R-0412`. The order data carries two flags from the shipper: `ageRestricted = true` and no safe place authorised. The stop is `ASSIGNED` to driver **Sam (DRV-17)**.
2. **08:15 – Load-out.** Sam scans the parcel onto the van. Status becomes `OUT_FOR_DELIVERY`; Hana receives an SMS: "Your parcel is out for delivery today."
3. **11:40 – First attempt.** Nobody answers. The driver app will not offer "safe place" for this parcel. Sam records `NO_ONE_HOME`; the scan is checked against the address location. Status: `ATTEMPTED` (1 of 3). Hana gets a "We missed you" message with a link to rebook.
4. **Next day, 09:05 – Second attempt.** Hana is home. The app prompts for an ID check. Sam checks her ID, photographs the handover and records her name. The proof is captured 12 m from the address point, inside the 150 m geofence.
5. **Close-out.** Status becomes `DELIVERED`, `delivery.completed` is published, Cellar & Vine's order system marks the order fulfilled, and the tracking page shows the delivery time.

The alternative path: had Hana missed the third attempt, the parcel would move to `RETURNED_TO_DEPOT`, she would be told to collect or rebook, and after the shipper's holding period it would go back to Cellar & Vine as a return.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Recipient (customer) | Accurate ETA, a choice of safe place, pickup point or reschedule, parcel in good condition | Parcel marked delivered but missing; wasted day waiting at home |
| Driver / courier | A clear stop list, an app that works offline, fair stop counts, quick POD capture | Being blamed for losses; impossible routes; app rejecting a genuine delivery |
| Delivery station manager | All routes dispatched on time, high first-attempt success, few returns | Vans leaving late, drivers short, parcels piling up in the cage |
| Dispatcher | Live view of route progress, ability to reassign stops | Silent failures: a van stalled with no scans |
| Shipper (e-commerce merchant) | Delivery confirmations and POD for disputes, returns handled per contract | Chargebacks, bad reviews, losing age-restricted product compliance |
| Customer service | Full stop history with evidence (photo, GPS, time) | Arguing a claim with no evidence |
| Compliance / legal | Age checks and data-retention rules followed | Fines for selling restricted goods to minors; POD photos kept too long |

## Use Case Diagram

```mermaid
flowchart LR
    driver["👤 Driver"]
    recipient["👤 Recipient"]
    dispatcher["👤 Dispatcher"]
    shipper["👤 Shipper"]
    custserv["👤 Customer service"]
    subgraph lmd["Last-Mile Delivery System"]
        uc1(["Dispatch parcel onto van"])
        uc2(["Confirm delivery with proof"])
        uc3(["Verify recipient age"])
        uc4(["Record failed attempt"])
        uc5(["Return parcel to depot"])
        uc6(["Notify recipient"])
        uc7(["Track route progress"])
        uc8(["Look up proof of delivery"])
        uc9(["Validate scan location"])
    end
    driver --> uc1
    driver --> uc2
    driver --> uc4
    dispatcher --> uc7
    recipient --> uc6
    shipper --> uc8
    custserv --> uc8
    uc2 -.->|include| uc9
    uc4 -.->|include| uc9
    uc3 -.->|extend| uc2
    uc5 -.->|extend| uc4
    uc1 -.->|include| uc6
    uc2 -.->|include| uc6
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Dispatch parcel onto van | Driver | Start today's attempt for a stop | Status `OUT_FOR_DELIVERY`, recipient told it is coming |
| Confirm delivery with proof | Driver | Close the stop as delivered | Status `DELIVERED` with signature/photo, time and location stored |
| Verify recipient age | Driver | Hand over a restricted item lawfully | ID check recorded before the delivery is accepted |
| Record failed attempt | Driver | Explain why the parcel could not be delivered | Status `ATTEMPTED`, attempt counter incremented, recipient can rebook |
| Return parcel to depot | Driver | Stop retrying after the last allowed attempt | Status `RETURNED_TO_DEPOT`, returns process starts |
| Notify recipient | Recipient | Know when the parcel arrives or why it did not | SMS/e-mail/push sent for each milestone |
| Validate scan location | Driver | Prove the driver was at the address | Scan within the geofence, or the action is rejected |
| Track route progress | Dispatcher | Spot late or stuck routes | Live list of stops and their statuses |
| Look up proof of delivery | Shipper / Customer service | Resolve a "not received" claim | Evidence retrieved by tracking number |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Delivery station / depot | The local building where parcels are sorted onto routes each morning |
| Route | One driver's list of stops for a shift, usually produced by route optimization |
| Stop | One address on a route; may hold several parcels |
| Load-out / dispatch | Scanning parcels onto the van; starts the attempt |
| Proof of delivery (POD) | Evidence of handover: signature, photo, recipient name, time and GPS position |
| Geofence | A radius around the address point inside which a delivery or attempt scan is accepted |
| Failed attempt / "carded" | The driver could not deliver and left a notice; counts against the attempt limit |
| First-attempt delivery rate | Share of parcels delivered on the first try; a core last-mile KPI |
| Safe place | A spot the customer authorised (porch, shed, neighbour) for unattended delivery |
| RTS / return to sender | Parcel goes back to the shipper after attempts or holding time run out |
| ETA window | The time range promised to the recipient for the visit |
| Out-of-delivery-area / exception | A parcel that cannot be completed normally (damaged, address not found, refused) |

## Process Flow

Each morning, parcels sorted to a route are `ASSIGNED` to a driver. At load-out the driver scans them onto the van (`OUT_FOR_DELIVERY`) and the recipient is notified. At the door the driver either captures proof of delivery, which the system validates (right driver, inside the geofence, correct proof type for signature-required or age-restricted items), or records a failed attempt with a reason. A failed attempt either schedules another try (`ATTEMPTED`) or, once the attempt limit is reached or the reason makes retrying pointless, sends the parcel back to the depot (`RETURNED_TO_DEPOT`). Every outcome becomes an event that tracking, customer communications, billing and the shipper consume.

```mermaid
flowchart TD
    A["Parcel sorted to route (ASSIGNED)"] --> B["Driver scans at load-out"]
    B --> C["OUT_FOR_DELIVERY, notify recipient"]
    C --> D{"Driver at the door"}
    D -->|Recipient or safe place available| E["Capture proof of delivery"]
    E --> F{"Proof valid?"}
    F -->|"Outside geofence, wrong driver or missing signature/ID"| G["Reject, driver must correct"]
    G --> D
    F -->|Yes| H["DELIVERED, publish delivery.completed"]
    D -->|Cannot deliver| I["Record failed attempt with reason"]
    I --> J{"Attempts left and reason retryable?"}
    J -->|Yes| K["ATTEMPTED, recipient may rebook"]
    K --> B
    J -->|No| L["RETURNED_TO_DEPOT"]
    L --> M["Hold for collection, then return to sender"]
```

```mermaid
sequenceDiagram
    actor Driver
    participant App as Driver app
    participant LMD as Delivery service
    participant DB as PostgreSQL
    participant Kafka as Kafka
    participant Comms as Notification service
    actor Recipient
    Driver->>App: Scan parcel at load-out
    App->>LMD: POST /deliveries/{id}/dispatch
    LMD->>DB: status = OUT_FOR_DELIVERY
    LMD->>Kafka: delivery.out-for-delivery
    Kafka->>Comms: consume
    Comms->>Recipient: "Out for delivery today"
    Driver->>App: Hand over, take photo
    App->>LMD: POST /deliveries/{id}/proof-of-delivery
    LMD->>LMD: Check driver, geofence, proof rules
    LMD->>DB: status = DELIVERED, store proof
    LMD->>Kafka: delivery.completed
    Kafka->>Comms: consume
    Comms->>Recipient: "Delivered"
    LMD-->>App: 200 DELIVERED
```

## Business Rules and Edge Cases

- **Proof must come from the door, not the van.** Validate the scan location against the address point. A fixed radius is a starting point; apartment blocks, campuses and rural addresses with poor geocodes need per-address tolerance and the device's reported GPS accuracy. Always store the raw coordinates for disputes.
- **Only the assigned driver closes the stop.** Reassignment mid-route happens (breakdowns, sickness); the reassignment must be recorded before the new driver's scans are accepted.
- **Proof type follows the parcel's flags.** Signature-required, high-value and age-restricted items cannot be left in a safe place. Age-check obligations are set by local law and the shipper's contract, so keep them as data per product category and market.
- **Safe place is a customer choice.** Unattended delivery only when the recipient authorised it, and always with a photo.
- **Attempt limits and non-retryable reasons.** Typical carriers allow a small number of attempts (often two or three) before holding or returning; the exact number is a contract term. Reasons such as "address not found" or "refused" should not burn further attempts.
- **Idempotency on mobile networks.** Driver apps work offline and retry. The same POD must not create two deliveries, two events or two notifications. Use the proof reference or a client-generated id as the idempotency key.
- **Offline and out-of-order scans.** A scan captured at 11:40 may arrive at 13:10. Store the device time *and* the server receive time; order by device time for the timeline but guard against clock skew.
- **Terminal states are terminal.** A delivered parcel cannot be "attempted"; corrections (wrong parcel scanned) go through an explicit, audited exception flow, not a status overwrite.
- **Partial failure.** The status change and its event must commit together (transactional outbox), or tracking will show "out for delivery" forever while billing already charged the delivery.
- **Money.** Shippers are often billed per delivered parcel and sometimes per attempt; drivers or delivery partners may be paid per stop. Each of these must count from the same event stream so the numbers reconcile.
- **Privacy.** POD photos may show faces or house interiors; retention periods and access controls follow data-protection law in each market.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Parcel sorted to a route | Route planning (upstream) → Delivery service | `delivery` (status `ASSIGNED`), `route` | `route.planned` (upstream) |
| Load-out scan | Delivery service `dispatch` | `delivery`, `delivery_attempt` | `delivery.out-for-delivery` |
| Proof of delivery | Delivery service `confirmDelivery` + `ProofOfDeliveryPolicy` | `delivery`, `proof_of_delivery` | `delivery.completed` |
| Failed attempt | Delivery service `recordFailedAttempt` | `delivery_attempt` | `delivery.attempt-failed` |
| Return to depot | Delivery entity attempt-limit rule | `delivery` (status `RETURNED_TO_DEPOT`) | `delivery.returned-to-depot` |
| Customer messages | Notification service | `notification` (in its own store) | consumes `delivery.*` |
| POD photo / signature | Evidence storage (S3) | `proof_of_delivery.proof_reference` | — |
| Shipper confirmation and billing | Shipper integration, billing | billing records | consumes `delivery.completed`, `delivery.attempt-failed` |

## Architecture

```mermaid
flowchart LR
    driverApp["Driver app (offline-first)"]
    web["Dispatcher console (React)"]
    track["Public tracking page"]
    subgraph aws["AWS / Amazon EKS"]
        gw["API gateway / ALB"]
        lmd["Delivery service (Spring Boot)"]
        route["Route planning service"]
        notify["Notification service"]
        trackSvc["Tracking service"]
        billing["Billing service"]
        outbox["Outbox relay"]
    end
    pg[("PostgreSQL (RDS)")]
    s3[("S3: POD photos and signatures")]
    kafka{{"Apache Kafka (MSK)"}}
    sms["SMS / e-mail provider"]
    shipper["Shipper systems"]
    driverApp --> gw
    web --> gw
    track --> trackSvc
    gw --> lmd
    lmd --> pg
    driverApp -->|"pre-signed upload"| s3
    route -->|"route.planned"| kafka
    kafka --> lmd
    pg --> outbox
    outbox -->|"delivery.*"| kafka
    kafka --> notify
    kafka --> trackSvc
    kafka --> billing
    kafka --> shipper
    notify --> sms
```

**Service boundaries.** The **Delivery service** owns the stop lifecycle and the POD rules: it is the single writer of delivery status, which keeps the state machine and evidence in one transaction. **Route planning** is separate because optimization is compute-heavy, batch-shaped and changes at a different pace. **Notification**, **tracking** and **billing** are downstream consumers of events, so an SMS outage or a billing deploy never blocks a driver at the door. POD images go straight from the device to S3 with a pre-signed URL; the API only receives the object key, keeping large uploads off the transactional path.

## Data Model

```sql
CREATE TABLE route (
    id            VARCHAR(20) PRIMARY KEY,
    station_id    VARCHAR(20) NOT NULL,
    driver_id     VARCHAR(20) NOT NULL,
    service_date  DATE        NOT NULL,
    status        VARCHAR(20) NOT NULL        -- PLANNED, IN_PROGRESS, CLOSED
);

CREATE TABLE delivery (
    id                  VARCHAR(20) PRIMARY KEY,
    tracking_number     VARCHAR(30) NOT NULL UNIQUE,
    route_id            VARCHAR(20) REFERENCES route(id),
    driver_id           VARCHAR(20) NOT NULL,
    recipient_name      VARCHAR(120) NOT NULL,
    address_line        VARCHAR(200) NOT NULL,
    postcode            VARCHAR(12)  NOT NULL,
    latitude            DOUBLE PRECISION NOT NULL,
    longitude           DOUBLE PRECISION NOT NULL,
    signature_required  BOOLEAN NOT NULL DEFAULT FALSE,
    age_restricted      BOOLEAN NOT NULL DEFAULT FALSE,
    safe_place_allowed  BOOLEAN NOT NULL DEFAULT FALSE,
    status              VARCHAR(20) NOT NULL
        CHECK (status IN ('ASSIGNED','OUT_FOR_DELIVERY','ATTEMPTED','DELIVERED','RETURNED_TO_DEPOT')),
    attempts            INT NOT NULL DEFAULT 0,
    max_attempts        INT NOT NULL DEFAULT 3,
    version             BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE delivery_attempt (
    id             BIGSERIAL PRIMARY KEY,
    delivery_id    VARCHAR(20) NOT NULL REFERENCES delivery(id),
    attempt_number INT NOT NULL,
    outcome        VARCHAR(20) NOT NULL,          -- DELIVERED or FAILED
    failure_reason VARCHAR(30),
    latitude       DOUBLE PRECISION NOT NULL,
    longitude      DOUBLE PRECISION NOT NULL,
    device_time    TIMESTAMPTZ NOT NULL,
    received_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (delivery_id, attempt_number)
);

CREATE TABLE proof_of_delivery (
    delivery_id     VARCHAR(20) PRIMARY KEY REFERENCES delivery(id),
    proof_type      VARCHAR(20) NOT NULL,         -- SIGNATURE, PHOTO, SAFE_PLACE
    proof_reference VARCHAR(300) NOT NULL UNIQUE, -- S3 object key, also the idempotency key
    received_by     VARCHAR(120),
    id_checked      BOOLEAN NOT NULL DEFAULT FALSE,
    distance_m      NUMERIC(8,1) NOT NULL,
    delivered_at    TIMESTAMPTZ NOT NULL
);

CREATE TABLE outbox_event (
    id           UUID PRIMARY KEY,
    aggregate_id VARCHAR(20) NOT NULL,
    topic        VARCHAR(60) NOT NULL,
    payload      JSONB NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);
```

```mermaid
erDiagram
    ROUTE ||--o{ DELIVERY : contains
    DELIVERY ||--o{ DELIVERY_ATTEMPT : has
    DELIVERY ||--o| PROOF_OF_DELIVERY : "closed by"
    DELIVERY ||--o{ OUTBOX_EVENT : emits
    ROUTE {
        string id PK
        string station_id
        string driver_id
        date service_date
    }
    DELIVERY {
        string id PK
        string tracking_number
        string route_id FK
        string status
        int attempts
        int max_attempts
    }
    DELIVERY_ATTEMPT {
        long id PK
        string delivery_id FK
        int attempt_number
        string outcome
        string failure_reason
    }
    PROOF_OF_DELIVERY {
        string delivery_id PK
        string proof_type
        string proof_reference
        boolean id_checked
    }
    OUTBOX_EVENT {
        uuid id PK
        string aggregate_id
        string topic
    }
```

The runnable example keeps everything on the `delivery` row for brevity; the separate `delivery_attempt` and `proof_of_delivery` tables are what you want in production for a full audit trail.

## APIs

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/deliveries?routeId={routeId}` | Stops on a route with their current status |
| GET | `/api/deliveries/{id}` | One delivery |
| POST | `/api/deliveries/{id}/dispatch` | Load-out scan, starts an attempt |
| POST | `/api/deliveries/{id}/proof-of-delivery` | Close the stop as delivered with proof |
| POST | `/api/deliveries/{id}/failed-attempts` | Record a failed attempt and its reason |

Request (`POST /api/deliveries/DLV-1001/proof-of-delivery`):

```json
{
  "driverId": "DRV-17",
  "latitude": 52.95415,
  "longitude": -1.15505,
  "proofType": "PHOTO",
  "proofReference": "pod/DLV-1001/door.jpg",
  "receivedBy": "Priya Raman",
  "idChecked": false
}
```

Response `200 OK`:

```json
{
  "id": "DLV-1001",
  "trackingNumber": "NG4412000187",
  "routeId": "R-0412",
  "driverId": "DRV-17",
  "recipientName": "Priya Raman",
  "addressLine": "14 Alder Close",
  "postcode": "NG1 4AB",
  "status": "DELIVERED",
  "attempts": 0,
  "maxAttempts": 3,
  "lastFailureReason": null,
  "proofType": "PHOTO",
  "deliveredAt": "2026-12-14T15:04:50.483926Z"
}
```

Errors are RFC 7807 problem details: `403` wrong driver, `409` illegal state, `422` proof rejected, `400` malformed input.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `delivery.out-for-delivery` | Delivery service | Notification, Tracking, Shipper integration | `deliveryId`, `trackingNumber`, `routeId`, `attemptNumber`, `at` |
| `delivery.completed` | Delivery service | Notification, Tracking, Billing, Shipper integration | `deliveryId`, `trackingNumber`, `proofType`, `distanceMeters`, `at` |
| `delivery.attempt-failed` | Delivery service | Notification, Tracking, Billing (attempt fees), Route planning (next day) | `deliveryId`, `reason`, `attempts`, `maxAttempts`, `at` |
| `delivery.returned-to-depot` | Delivery service | Returns / reverse logistics, Shipper integration, Notification | `deliveryId`, `trackingNumber`, `lastReason`, `at` |

**Ordering.** Key every message by `deliveryId` so all events for one parcel land on the same partition and are consumed in order. There is no ordering across parcels, and consumers must not assume one.

**Idempotency.** Kafka delivery is at-least-once in practice; the outbox relay can also republish after a crash. Consumers store processed event ids (or use the natural key `deliveryId + attemptNumber + type`) so a duplicate `delivery.completed` does not send two SMS messages or bill twice. The producer side is protected by the POD idempotency key and the `version` column.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3). The Python tab uses FastAPI with SQLAlchemy and the Node.js tab uses Express with TypeScript; both mirror the same names and rules.

Full source: [`examples/logistics/last-mile-delivery`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/last-mile-delivery/src/main/java/com/dke/logistics/last_mile_delivery).

### Proof-of-delivery rule

`ProofOfDeliveryPolicy.check` is the key business rule: it decides whether a proof is good enough to mark the parcel `DELIVERED`.

=== "Java"

    ```java
    public static final double GEOFENCE_METERS = 150.0;

    /** Throws if the proof is not acceptable; returns the scan's distance from the address in meters. */
    public static double check(Delivery delivery, ProofOfDelivery pod) {
        if (!delivery.getDriverId().equals(pod.driverId())) {
            throw new DeliveryRuleException.WrongDriver(
                    "Driver " + pod.driverId() + " is not assigned to delivery " + delivery.getId());
        }
        double distance = distanceMeters(delivery.getLatitude(), delivery.getLongitude(),
                pod.latitude(), pod.longitude());
        if (distance > GEOFENCE_METERS) {
            throw new DeliveryRuleException.ProofRejected(String.format(
                    "Scan is %.0f m from the delivery address, limit is %.0f m", distance, GEOFENCE_METERS));
        }
        if (isBlank(pod.proofReference())) {
            throw new DeliveryRuleException.ProofRejected("A signature or photo reference is required");
        }
        if (pod.proofType() == ProofType.SAFE_PLACE && !delivery.isSafePlaceAllowed()) {
            throw new DeliveryRuleException.ProofRejected("Customer has not authorised a safe place");
        }
        if (delivery.isSignatureRequired()
                && (pod.proofType() != ProofType.SIGNATURE || isBlank(pod.receivedBy()))) {
            throw new DeliveryRuleException.ProofRejected("This parcel needs a signature and the recipient's name");
        }
        if (delivery.isAgeRestricted() && (pod.proofType() == ProofType.SAFE_PLACE || !pod.idChecked())) {
            throw new DeliveryRuleException.ProofRejected(
                    "Age-restricted parcel: hand to a person and check ID, never leave in a safe place");
        }
        return distance;
    }
    ```

=== "Python"

    ```python
    import math

    GEOFENCE_METERS = 150.0
    EARTH_RADIUS_METERS = 6_371_000


    def check(delivery: Delivery, pod: ProofOfDelivery) -> float:
        """Raise if the proof is not acceptable; return the scan's distance from the address in meters."""
        if delivery.driver_id != pod.driver_id:
            raise WrongDriver(f"Driver {pod.driver_id} is not assigned to delivery {delivery.id}")
        distance = distance_meters(delivery.latitude, delivery.longitude, pod.latitude, pod.longitude)
        if distance > GEOFENCE_METERS:
            raise ProofRejected(
                f"Scan is {distance:.0f} m from the delivery address, limit is {GEOFENCE_METERS:.0f} m")
        if not (pod.proof_reference or "").strip():
            raise ProofRejected("A signature or photo reference is required")
        if pod.proof_type == ProofType.SAFE_PLACE and not delivery.safe_place_allowed:
            raise ProofRejected("Customer has not authorised a safe place")
        if delivery.signature_required and (
                pod.proof_type != ProofType.SIGNATURE or not (pod.received_by or "").strip()):
            raise ProofRejected("This parcel needs a signature and the recipient's name")
        if delivery.age_restricted and (pod.proof_type == ProofType.SAFE_PLACE or not pod.id_checked):
            raise ProofRejected(
                "Age-restricted parcel: hand to a person and check ID, never leave in a safe place")
        return distance


    def distance_meters(lat1: float, lon1: float, lat2: float, lon2: float) -> float:
        d_lat, d_lon = math.radians(lat2 - lat1), math.radians(lon2 - lon1)
        a = (math.sin(d_lat / 2) ** 2
             + math.cos(math.radians(lat1)) * math.cos(math.radians(lat2)) * math.sin(d_lon / 2) ** 2)
        return 2 * EARTH_RADIUS_METERS * math.asin(math.sqrt(a))
    ```

=== "Node.js"

    ```typescript
    export const GEOFENCE_METERS = 150;
    const EARTH_RADIUS_METERS = 6_371_000;

    /** Throws if the proof is not acceptable; returns the scan's distance from the address in meters. */
    export function check(delivery: Delivery, pod: ProofOfDelivery): number {
      if (delivery.driverId !== pod.driverId) {
        throw new WrongDriver(`Driver ${pod.driverId} is not assigned to delivery ${delivery.id}`);
      }
      const distance = distanceMeters(delivery.latitude, delivery.longitude, pod.latitude, pod.longitude);
      if (distance > GEOFENCE_METERS) {
        throw new ProofRejected(
          `Scan is ${distance.toFixed(0)} m from the delivery address, limit is ${GEOFENCE_METERS} m`);
      }
      if (!pod.proofReference?.trim()) {
        throw new ProofRejected("A signature or photo reference is required");
      }
      if (pod.proofType === "SAFE_PLACE" && !delivery.safePlaceAllowed) {
        throw new ProofRejected("Customer has not authorised a safe place");
      }
      if (delivery.signatureRequired && (pod.proofType !== "SIGNATURE" || !pod.receivedBy?.trim())) {
        throw new ProofRejected("This parcel needs a signature and the recipient's name");
      }
      if (delivery.ageRestricted && (pod.proofType === "SAFE_PLACE" || !pod.idChecked)) {
        throw new ProofRejected(
          "Age-restricted parcel: hand to a person and check ID, never leave in a safe place");
      }
      return distance;
    }

    function distanceMeters(lat1: number, lon1: number, lat2: number, lon2: number): number {
      const rad = (d: number) => (d * Math.PI) / 180;
      const a = Math.sin(rad(lat2 - lat1) / 2) ** 2
        + Math.cos(rad(lat1)) * Math.cos(rad(lat2)) * Math.sin(rad(lon2 - lon1) / 2) ** 2;
      return 2 * EARTH_RADIUS_METERS * Math.asin(Math.sqrt(a));
    }
    ```

### Service and controller endpoint

`DeliveryService.confirmDelivery` handles retries, checks the lifecycle, applies the policy, updates the entity and publishes `delivery.completed`; the controller only maps HTTP to the service.

=== "Java"

    ```java
    /** Key business rule: a parcel is DELIVERED only with valid proof captured at the door. */
    @Transactional
    public Delivery confirmDelivery(String id, ProofOfDelivery pod) {
        Delivery delivery = get(id);
        if (delivery.getStatus() == DeliveryStatus.DELIVERED
                && pod.proofReference().equals(delivery.getProofReference())) {
            return delivery; // driver app retried after a timeout: same proof, same answer
        }
        if (delivery.getStatus() != DeliveryStatus.OUT_FOR_DELIVERY) {
            throw new DeliveryRuleException.InvalidTransition(
                    "Delivery " + id + " is " + delivery.getStatus() + ", not OUT_FOR_DELIVERY");
        }
        double distance = ProofOfDeliveryPolicy.check(delivery, pod);
        Instant now = Instant.now(clock);
        delivery.markDelivered(pod.proofType(), pod.proofReference(), now);
        events.publishEvent(new DeliveryEvents.Delivered(delivery.getId(), delivery.getTrackingNumber(),
                pod.proofType(), Math.round(distance * 10) / 10.0, now));
        return delivery;
    }

    // DeliveryController
    @PostMapping("/{id}/proof-of-delivery")
    public DeliveryResponse confirmDelivery(@PathVariable String id,
                                            @Valid @RequestBody ProofOfDeliveryRequest request) {
        return DeliveryResponse.from(service.confirmDelivery(id, request.toDomain()));
    }
    ```

=== "Python"

    ```python
    from fastapi import APIRouter, Depends
    from sqlalchemy.orm import Session

    router = APIRouter(prefix="/api/deliveries")


    class DeliveryService:
        def __init__(self, db: Session, events: EventPublisher, clock=utc_now):
            self.db, self.events, self.clock = db, events, clock

        def confirm_delivery(self, id: str, pod: ProofOfDelivery) -> Delivery:
            """Key business rule: a parcel is DELIVERED only with valid proof captured at the door."""
            with self.db.begin():
                delivery = self.get(id)
                if (delivery.status == DeliveryStatus.DELIVERED
                        and pod.proof_reference == delivery.proof_reference):
                    return delivery  # driver app retried after a timeout: same proof, same answer
                if delivery.status != DeliveryStatus.OUT_FOR_DELIVERY:
                    raise InvalidTransition(f"Delivery {id} is {delivery.status}, not OUT_FOR_DELIVERY")
                distance = proof_of_delivery_policy.check(delivery, pod)
                now = self.clock()
                delivery.mark_delivered(pod.proof_type, pod.proof_reference, now)
                self.events.publish(Delivered(delivery.id, delivery.tracking_number,
                                              pod.proof_type, round(distance, 1), now))
                return delivery


    @router.post("/{id}/proof-of-delivery", response_model=DeliveryResponse)
    def confirm_delivery(id: str, request: ProofOfDeliveryRequest,
                         service: DeliveryService = Depends(get_delivery_service)) -> DeliveryResponse:
        return DeliveryResponse.from_entity(service.confirm_delivery(id, request.to_domain()))
    ```

=== "Node.js"

    ```typescript
    import { Router } from "express";

    export class DeliveryService {
      constructor(private readonly repo: DeliveryRepository, private readonly events: EventPublisher,
                  private readonly clock: () => Date = () => new Date()) {}

      /** Key business rule: a parcel is DELIVERED only with valid proof captured at the door. */
      async confirmDelivery(id: string, pod: ProofOfDelivery): Promise<Delivery> {
        return this.repo.transaction(async (tx) => {
          const delivery = await this.get(id, tx);
          if (delivery.status === "DELIVERED" && pod.proofReference === delivery.proofReference) {
            return delivery; // driver app retried after a timeout: same proof, same answer
          }
          if (delivery.status !== "OUT_FOR_DELIVERY") {
            throw new InvalidTransition(`Delivery ${id} is ${delivery.status}, not OUT_FOR_DELIVERY`);
          }
          const distance = check(delivery, pod);
          const now = this.clock();
          delivery.markDelivered(pod.proofType, pod.proofReference, now);
          await tx.save(delivery); // optimistic lock on version
          await this.events.publish(new Delivered(delivery.id, delivery.trackingNumber,
            pod.proofType, Math.round(distance * 10) / 10, now));
          return delivery;
        });
      }
    }

    export const router = Router();
    router.post("/api/deliveries/:id/proof-of-delivery", validate(proofOfDeliveryRequest), async (req, res) => {
      const delivery = await service.confirmDelivery(req.params.id, toDomain(req.body));
      res.json(DeliveryResponse.from(delivery));
    });
    ```

## Frontend Screen

The dispatcher's route board: live stop status for one route, with attempt counts and quick filtering of exceptions.

```tsx
import { useEffect, useMemo, useState } from "react";

type DeliveryStatus = "ASSIGNED" | "OUT_FOR_DELIVERY" | "ATTEMPTED" | "DELIVERED" | "RETURNED_TO_DEPOT";

interface Delivery {
  id: string;
  trackingNumber: string;
  recipientName: string;
  addressLine: string;
  postcode: string;
  status: DeliveryStatus;
  attempts: number;
  maxAttempts: number;
  lastFailureReason: string | null;
  deliveredAt: string | null;
}

const LABEL: Record<DeliveryStatus, string> = {
  ASSIGNED: "Assigned",
  OUT_FOR_DELIVERY: "On van",
  ATTEMPTED: "Attempted",
  DELIVERED: "Delivered",
  RETURNED_TO_DEPOT: "Returned",
};

export function RouteBoard({ routeId }: { routeId: string }) {
  const [stops, setStops] = useState<Delivery[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [exceptionsOnly, setExceptionsOnly] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    const load = () =>
      fetch(`/api/deliveries?routeId=${encodeURIComponent(routeId)}`, { signal: controller.signal })
        .then((r) => (r.ok ? r.json() : Promise.reject(new Error(`HTTP ${r.status}`))))
        .then((data: Delivery[]) => { setStops(data); setError(null); })
        .catch((e: Error) => { if (e.name !== "AbortError") setError(e.message); });
    load();
    const timer = setInterval(load, 30_000);
    return () => { controller.abort(); clearInterval(timer); };
  }, [routeId]);

  const visible = useMemo(
    () => stops.filter((s) => !exceptionsOnly || s.status === "ATTEMPTED" || s.status === "RETURNED_TO_DEPOT"),
    [stops, exceptionsOnly],
  );
  const delivered = stops.filter((s) => s.status === "DELIVERED").length;

  return (
    <section aria-labelledby="route-title">
      <h2 id="route-title">Route {routeId}: {delivered} of {stops.length} delivered</h2>
      <label>
        <input type="checkbox" checked={exceptionsOnly} onChange={(e) => setExceptionsOnly(e.target.checked)} />
        Show exceptions only
      </label>
      {error && <p role="alert">Could not refresh route: {error}</p>}
      <table>
        <thead>
          <tr><th>Stop</th><th>Recipient</th><th>Address</th><th>Status</th><th>Attempts</th></tr>
        </thead>
        <tbody>
          {visible.map((s) => (
            <tr key={s.id}>
              <td>{s.trackingNumber}</td>
              <td>{s.recipientName}</td>
              <td>{s.addressLine}, {s.postcode}</td>
              <td>
                {LABEL[s.status]}
                {s.lastFailureReason && s.status !== "DELIVERED" ? ` (${s.lastFailureReason})` : ""}
              </td>
              <td>{s.attempts} / {s.maxAttempts}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
```

## Cloud Deployment

**Managed services.**

- **Amazon EKS** runs the delivery, notification, tracking and billing services as separate deployments.
- **Amazon RDS for PostgreSQL** (Multi-AZ) holds deliveries, attempts, proof records and the outbox.
- **Amazon MSK** provides the Kafka topics `delivery.*`.
- **Amazon S3** stores POD photos and signatures, uploaded by the driver app through pre-signed URLs, with lifecycle rules for retention.
- **Application Load Balancer** (via the AWS Load Balancer Controller) and **Amazon Cognito** or another OIDC provider for driver and dispatcher identity.
- **AWS Secrets Manager** for database credentials, accessed through IAM Roles for Service Accounts (IRSA).

**Terraform: the POD evidence bucket** (the most sensitive resource here):

```hcl
resource "aws_s3_bucket" "pod_evidence" {
  bucket = "northgate-lmd-pod-evidence-prod"
}

resource "aws_s3_bucket_public_access_block" "pod_evidence" {
  bucket                  = aws_s3_bucket.pod_evidence.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_server_side_encryption_configuration" "pod_evidence" {
  bucket = aws_s3_bucket.pod_evidence.id
  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm     = "aws:kms"
      kms_master_key_id = aws_kms_key.pod.arn
    }
  }
}

resource "aws_s3_bucket_lifecycle_configuration" "pod_evidence" {
  bucket = aws_s3_bucket.pod_evidence.id
  rule {
    id     = "expire-pod-evidence"
    status = "Enabled"
    filter {}
    expiration {
      days = var.pod_retention_days # set from the data-retention policy per market
    }
  }
}
```

**Security.** Driver tokens are scoped to the driver's own route; the service still checks `driverId` against the stop. Pre-signed upload URLs are short-lived and limited to one object key. POD images are encrypted with KMS and readable only by the customer-service and claims roles. Network policies keep the database reachable only from the delivery service.

**Scaling.** Load is spiky: load-out (early morning) and peak season (for example the weeks before major holidays) multiply traffic. Use the Horizontal Pod Autoscaler on CPU and request rate, partition Kafka topics by `deliveryId` with enough partitions for peak consumer parallelism, and keep the delivery service stateless.

**Observability.** Instrument with the OpenTelemetry Java agent; export traces and metrics through the AWS Distro for OpenTelemetry collector to CloudWatch (and X-Ray for traces). Useful custom metrics: POD rejections by rule (a spike in geofence rejections often means a bad geocode batch, not bad drivers), first-attempt delivery rate per station, outbox lag, and consumer lag per topic. Alarm on outbox lag and on routes with no scans for a configurable period.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | Drivers must be able to work through outages | Offline-first driver app queues scans; the API is idempotent so replays are safe; Multi-AZ RDS and multiple EKS nodes across AZs |
| Latency | POD confirmation responds fast enough not to hold a driver at the door (a target such as p95 under a second is common; set it with operations) | One-row transactional update, images uploaded separately to S3, notifications asynchronous |
| Consistency | Status and event never disagree | Optimistic locking (`version`) on the delivery row; transactional outbox for events |
| Ordering | Events per parcel in order | Kafka key = `deliveryId` |
| Audit | Every status change traceable to who, when, where | `delivery_attempt` and `proof_of_delivery` are append-only; raw GPS and device time retained |
| Compliance | Age checks enforced, personal data retained only as long as allowed | Rules driven by parcel flags set from product category; S3 lifecycle expiry and restricted access to POD evidence |
| Scalability | Peak-season volumes several times normal | Stateless services, HPA, partitioned topics, read traffic for tracking served by the separate tracking service |

## Runnable Example

The example implements a single delivery station's route in Spring Boot: drivers dispatch stops, confirm deliveries with proof, or record failed attempts. `ProofOfDeliveryPolicy` enforces the assigned-driver, 150 m geofence, safe-place, signature and age-check rules; `Delivery` enforces the lifecycle and the attempt limit that returns a parcel to the depot. Each step publishes a domain event (named after the Kafka topic) that a listener turns into a customer notification through a stub notifier. It runs on H2 with seeded data and needs no external services.

Source: [`examples/logistics/last-mile-delivery`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/logistics/last-mile-delivery)

```bash
cd examples/logistics/last-mile-delivery
mvn spring-boot:run      # http://localhost:8080
mvn verify               # unit + API tests
```

Deliver `DLV-1001` with a photo at the door:

```bash
curl -s -X POST localhost:8080/api/deliveries/DLV-1001/proof-of-delivery \
  -H 'Content-Type: application/json' \
  -d '{"driverId":"DRV-17","latitude":52.95415,"longitude":-1.15505,"proofType":"PHOTO","proofReference":"pod/DLV-1001/door.jpg","receivedBy":"Priya Raman"}'
```

```json
{"id":"DLV-1001","trackingNumber":"NG4412000187","routeId":"R-0412","driverId":"DRV-17","recipientName":"Priya Raman","addressLine":"14 Alder Close","postcode":"NG1 4AB","status":"DELIVERED","attempts":0,"maxAttempts":3,"lastFailureReason":null,"proofType":"PHOTO","deliveredAt":"2026-12-14T15:04:50.483926Z"}
```

A scan 1.5 km from the address of `DLV-1002` is rejected:

```bash
curl -s -X POST localhost:8080/api/deliveries/DLV-1002/proof-of-delivery \
  -H 'Content-Type: application/json' \
  -d '{"driverId":"DRV-17","latitude":52.9700,"longitude":-1.15120,"proofType":"SIGNATURE","proofReference":"sig/1","receivedBy":"Tom"}'
```

```json
{"type":"about:blank","title":"Proof of delivery rejected","status":422,"detail":"Scan is 1534 m from the delivery address, limit is 150 m","instance":"/api/deliveries/DLV-1002/proof-of-delivery"}
```

| Class | Package | Responsibility |
|---|---|---|
| `Delivery` | `domain` | JPA entity for one stop; lifecycle transitions and attempt limit |
| `DeliveryStatus` | `domain` | Lifecycle enum with allowed next states |
| `ProofType`, `FailureReason` | `domain` | How a parcel was handed over; why an attempt failed |
| `ProofOfDelivery` | `domain` | Proof submitted by the driver app |
| `DeliveryEvents` | `domain` | Event records named after the Kafka topics |
| `DeliveryRuleException` | `domain` | Rule violations mapped to HTTP problems |
| `DeliveryRepository` | `repository` | Spring Data JPA access |
| `ProofOfDeliveryPolicy` | `service` | Pure POD rules: driver, geofence, proof type, signature, age |
| `DeliveryService` | `service` | Transactions: dispatch, confirm delivery, failed attempt, events |
| `DeliveryController` | `api` | REST endpoints under `/api/deliveries` |
| `DeliveryDtos` | `api` | Request/response records with validation |
| `ApiExceptionHandler` | `api` | `ProblemDetail` error responses |
| `CustomerNotifier`, `InMemoryCustomerNotifier` | `integration` | Notification port and its in-memory stub |
| `DeliveryEventListener` | `integration` | Consumes delivery events and notifies recipients |

## UML Diagrams

### Class Diagram

The service orchestrates; the pure `ProofOfDeliveryPolicy` and the `Delivery` entity hold the rules; events flow to the listener through Spring's publisher.

```mermaid
classDiagram
    class DeliveryController {
        +route(routeId) List~DeliveryResponse~
        +get(id) DeliveryResponse
        +dispatch(id) DeliveryResponse
        +confirmDelivery(id, request) DeliveryResponse
        +failAttempt(id, request) DeliveryResponse
    }
    class DeliveryService {
        +get(id) Delivery
        +route(routeId) List~Delivery~
        +dispatch(id) Delivery
        +confirmDelivery(id, pod) Delivery
        +recordFailedAttempt(id, driverId, reason) Delivery
    }
    class ProofOfDeliveryPolicy {
        +double GEOFENCE_METERS
        +check(delivery, pod) double
        ~distanceMeters(lat1, lon1, lat2, lon2) double
    }
    class DeliveryRepository {
        <<interface>>
        +findByRouteIdOrderById(routeId) List~Delivery~
    }
    class Delivery {
        -String id
        -String driverId
        -DeliveryStatus status
        -int attempts
        -int maxAttempts
        -boolean signatureRequired
        -boolean ageRestricted
        -boolean safePlaceAllowed
        +dispatch()
        +markDelivered(type, reference, at)
        +recordFailedAttempt(reason)
    }
    class DeliveryStatus {
        <<enumeration>>
        ASSIGNED
        OUT_FOR_DELIVERY
        ATTEMPTED
        DELIVERED
        RETURNED_TO_DEPOT
        +canMoveTo(next) boolean
    }
    class ProofType {
        <<enumeration>>
        SIGNATURE
        PHOTO
        SAFE_PLACE
    }
    class FailureReason {
        <<enumeration>>
        NO_ONE_HOME
        ACCESS_DENIED
        ADDRESS_NOT_FOUND
        AGE_CHECK_FAILED
        REFUSED_BY_RECIPIENT
    }
    class ProofOfDelivery {
        <<record>>
        driverId
        latitude
        longitude
        proofType
        proofReference
        receivedBy
        idChecked
    }
    class DeliveryEvents {
        OutForDelivery
        Delivered
        AttemptFailed
        ReturnedToDepot
    }
    class DeliveryEventListener {
        +on(OutForDelivery)
        +on(Delivered)
        +on(AttemptFailed)
        +on(ReturnedToDepot)
    }
    class CustomerNotifier {
        <<interface>>
        +notify(trackingNumber, message)
    }
    class InMemoryCustomerNotifier
    DeliveryController --> DeliveryService
    DeliveryService --> DeliveryRepository
    DeliveryService ..> ProofOfDeliveryPolicy
    DeliveryService ..> DeliveryEvents : publishes
    DeliveryRepository --> Delivery
    Delivery --> DeliveryStatus
    Delivery --> ProofType
    Delivery --> FailureReason
    ProofOfDeliveryPolicy ..> ProofOfDelivery
    DeliveryEventListener ..> DeliveryEvents : consumes
    DeliveryEventListener --> CustomerNotifier
    InMemoryCustomerNotifier ..|> CustomerNotifier
```

### Sequence Diagram (control flow)

One `POST /api/deliveries/{id}/proof-of-delivery` request through the code, with the rule-violation branch returning a 422 problem.

```mermaid
sequenceDiagram
    participant Client
    participant C as DeliveryController
    participant S as DeliveryService
    participant R as DeliveryRepository
    participant P as ProofOfDeliveryPolicy
    participant D as Delivery
    participant E as ApplicationEventPublisher
    participant L as DeliveryEventListener
    participant N as CustomerNotifier
    participant H as ApiExceptionHandler
    Client->>C: POST /api/deliveries/DLV-1001/proof-of-delivery
    C->>S: confirmDelivery(id, request.toDomain())
    S->>R: findById(id)
    R-->>S: Delivery (OUT_FOR_DELIVERY)
    S->>P: check(delivery, pod)
    alt proof rejected (outside geofence, wrong proof type, no ID check)
        P-->>S: throw ProofRejected
        S-->>H: exception propagates, transaction rolls back
        H-->>Client: 422 ProblemDetail
    else proof accepted
        P-->>S: distance in meters
        S->>D: markDelivered(proofType, proofReference, now)
        S->>E: publishEvent(Delivered)
        E->>L: on(Delivered)
        L->>N: notify(trackingNumber, "Delivered (PHOTO)")
        S-->>C: Delivery (DELIVERED)
        C-->>Client: 200 DeliveryResponse
    end
```

### State Diagram

The `DeliveryStatus` enum and the transitions `Delivery` allows; `RETURNED_TO_DEPOT` is reached when attempts are exhausted or the reason is `ADDRESS_NOT_FOUND` or `REFUSED_BY_RECIPIENT`.

```mermaid
stateDiagram-v2
    [*] --> ASSIGNED
    ASSIGNED --> OUT_FOR_DELIVERY : dispatch()
    OUT_FOR_DELIVERY --> DELIVERED : markDelivered()
    OUT_FOR_DELIVERY --> ATTEMPTED : recordFailedAttempt() with attempts left
    OUT_FOR_DELIVERY --> RETURNED_TO_DEPOT : recordFailedAttempt() exhausted
    ATTEMPTED --> OUT_FOR_DELIVERY : dispatch()
    DELIVERED --> [*]
    RETURNED_TO_DEPOT --> [*]
```

### Activity Diagram

The decision logic inside `ProofOfDeliveryPolicy.check`, in the order the checks run.

```mermaid
flowchart TD
    A["check(delivery, pod)"] --> B{"pod.driverId equals delivery.driverId?"}
    B -->|No| X1["throw WrongDriver (403)"]
    B -->|Yes| C["distance = distanceMeters(...)"]
    C --> D{"distance > GEOFENCE_METERS?"}
    D -->|Yes| X2["throw ProofRejected: outside geofence (422)"]
    D -->|No| E{"proofReference blank?"}
    E -->|Yes| X3["throw ProofRejected: reference required"]
    E -->|No| F{"SAFE_PLACE and not safePlaceAllowed?"}
    F -->|Yes| X4["throw ProofRejected: no safe place"]
    F -->|No| G{"signatureRequired and (not SIGNATURE or no receivedBy)?"}
    G -->|Yes| X5["throw ProofRejected: signature needed"]
    G -->|No| H{"ageRestricted and (SAFE_PLACE or not idChecked)?"}
    H -->|Yes| X6["throw ProofRejected: age check"]
    H -->|No| OK["return distance"]
```

## AI Opportunities

1. **Delivery-success prediction.** Predict the chance that a stop will fail (no one home) from past attempts at the address, time of day and parcel type, and use it to offer the recipient a pickup point or time window up front. *Data:* attempt history, customer preferences, calendar features. *Risk:* proxies for neighbourhood can encode bias; avoid using predictions to give some areas worse service, and monitor outcomes by area.
2. **POD photo quality and fraud checks.** A vision model checks that the photo shows a parcel at a door, not the inside of a van, and flags reused images. *Data:* labelled POD photos. *Risk:* false positives block genuine deliveries at the door; use it to flag for review rather than to reject in real time, and handle images under data-protection rules.
3. **Address and access-note understanding.** An LLM turns free-text notes ("blue gate, ring flat 2, code 4512") into structured hints and improves geocodes for hard addresses. *Data:* delivery notes, driver corrections, geofence rejections. *Risk:* access codes are sensitive; redact before sending to an external model, and keep humans able to override.
4. **Customer-service agent for "where is my parcel" and "not received" claims.** An LLM agent reads the tracking timeline and POD evidence and drafts a response or rebooking. *Data:* events, POD metadata. *Risk:* it must not promise refunds or disclose another person's data; restrict its tools and keep a human for compensation decisions.
5. **Dynamic ETA.** A model updates the arrival window from live van progress and historical service time per stop. *Data:* GPS traces, stop durations. *Risk:* overconfident windows damage trust more than wide ones; calibrate and measure ETA accuracy.

## Common Pitfalls

- **Treating "delivered" as a simple status flag.** Without location, time, proof type and the actor, you cannot defend a claim. Model the proof as first-class data.
- **Trusting the device clock or the arrival order of requests.** Offline scans arrive late and out of order; store both device and server times and enforce the state machine on the server.
- **No idempotency on mobile endpoints.** Retries over poor networks create duplicate deliveries, events and SMS messages. Use a client-supplied key and return the original result.
- **A single hard-coded geofence.** It produces false rejections at large buildings and rural addresses and trains drivers to work around the app. Make tolerance per address type and watch rejection metrics.
- **Hard-coding regulations.** Age-check, signature and retention rules vary by country, state and shipper contract. Keep them as configuration tied to product category and market.
- **Publishing events outside the transaction.** A crash between the database commit and the Kafka send leaves tracking and billing out of sync. Use an outbox.
- **Letting downstream systems block the driver.** Sending the SMS synchronously inside the POD request turns a provider outage into a delivery outage.
- **Forgetting the reverse flow.** Returns to depot, holding periods and return-to-sender are part of last mile, and they are where parcels go missing.

## Interview Questions

### Junior

1. **What is proof of delivery and why is it stored?**
   Evidence that the parcel was handed over: signature or photo, who received it, time and GPS position. It settles "not received" claims with customers and shippers and supports billing and compliance.
2. **Why does a failed attempt not just set the status back to "assigned"?**
   The attempt count and reason matter: they drive the attempt limit, customer messages, possible attempt fees and analytics. A distinct `ATTEMPTED` state with a counter preserves that history.
3. **Why key Kafka messages by delivery id?**
   So all events for one parcel go to the same partition and are consumed in order, for example `out-for-delivery` before `completed`.

### Mid-Level

1. **The driver app sends the same POD twice because of a timeout. What should happen?**
   The second call returns the same successful result without creating a second delivery, event or notification. Use the proof reference or a client-generated id as an idempotency key, check it before applying rules, and protect the row with optimistic locking.
2. **How do you make sure a status change and its Kafka event never disagree?**
   Write the event into an outbox table in the same database transaction as the status change; a relay (polling or change data capture) publishes it to Kafka and marks it sent. Consumers deduplicate because delivery is at least once.
3. **Drivers in one area suddenly get many geofence rejections. How do you investigate?**
   Check rejection metrics by station and postcode, compare scan coordinates with address points (a bad geocode import is common), look at the device's GPS accuracy, and consider per-address tolerance. Do not just raise the global radius.

### Senior / Architect

1. **Design the last-mile platform for a national carrier with peak-season volume several times normal.**
   Strong answers cover: separate route planning, delivery execution, tracking and notification services; offline-first driver app with an idempotent API; Kafka partitioned by delivery id; transactional outbox; read-optimized tracking store; S3 for evidence; autoscaling for morning load-out peaks; graceful degradation when notifications or tracking lag.
2. **How would you support multiple countries with different handover rules?**
   Rules as data (product category × market × shipper contract), a policy engine or strategy per rule type, versioned rule sets with effective dates, audit of which rule version applied to each delivery, and tests per market. Mention legal sign-off and that rules are not invented by engineering.
3. **Delivery partners (third-party couriers) do some routes. How does the architecture change?**
   Integration adapters per partner (APIs, files or webhooks), mapping partner statuses to your canonical lifecycle, handling late or missing proof, reconciliation of partner-reported deliveries against billing, partner-level SLAs and quality metrics, and keeping your event contract stable regardless of who delivered.

## Further Learning

- GS1 standards for logistics identifiers (SSCC, GLN) and EPCIS for supply-chain visibility events
- Vehicle routing problem with time windows (VRPTW) and its heuristics
- Transactional outbox and change data capture (for example Debezium)
- Event-driven architecture with Apache Kafka: partitioning, consumer groups and delivery semantics
- Offline-first mobile synchronization and conflict resolution
- Geospatial basics: geocoding, the haversine formula and PostGIS
- Data-protection rules for location data and images (for example GDPR in Europe)
- RFC 7807 / RFC 9457 problem details for HTTP APIs

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
