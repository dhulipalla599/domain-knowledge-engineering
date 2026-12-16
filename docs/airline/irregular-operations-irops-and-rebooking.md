---
title: "Irregular Operations (IROPS) and Rebooking"
domain: "Airline and Travel"
generated: '2026-12-16'
author: dhulipalla599
reviewer: naveenks720
example: examples/airline/irregular-operations-irops-and-rebooking
---

# Irregular Operations (IROPS) and Rebooking

> **Domain:** Airline and Travel · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 16, 2026

> **Runnable code:** [`examples/airline/irregular-operations-irops-and-rebooking`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/irregular-operations-irops-and-rebooking)

## Explain It Like I'm Five

Imagine your class is going to the zoo on a big yellow bus, but on the morning of the trip the bus has a flat tyre. The teacher does not send everyone home. She quickly looks at the other buses going to the zoo later that day and counts the empty seats. Children who need extra help get a seat first, then everyone else in the order they signed up, and anyone who still has no seat can choose to go another day or get their trip money back. Then she phones every parent to tell them which bus their child is on now.

Irregular operations (IROPS) and rebooking is that teacher's job at an airline: when a flight is delayed or cancelled, the airline finds every affected passenger a new seat (or a refund), in a fair order, and tells them quickly.

## Business Overview

**Irregular operations (IROPS)** is the airline term for anything that stops the schedule running as planned: weather, air traffic control restrictions, aircraft technical faults, crew shortages, airport closures, strikes or IT outages. The commercial side of IROPS is **re-accommodation** (also called **reprotection** or **rebooking**): moving every passenger whose journey is broken onto a new itinerary, or refunding them, and looking after them while they wait.

A typical airline IROPS capability does four things:

1. **Detect and declare** the disruption. The operations control centre (OCC) decides to delay, cancel or divert a flight. That decision flows from the operations systems into the passenger service system (PSS).
2. **Re-accommodate automatically.** A re-accommodation engine finds affected passengers (on the flight itself and those who will now miss connections), ranks them by priority, and **protects** them on alternative flights by holding seats before they are gone.
3. **Communicate and offer choice.** Passengers are notified by app, SMS and email with their new itinerary and options: accept, pick a different flight, or take a refund. Agents at airports and contact centres handle the cases automation could not solve.
4. **Fulfil.** Tickets are reissued under an involuntary-change waiver, refunds are processed, and duty of care (meal vouchers, hotels, ground transport) and any legally required compensation are handled.

Why the business cares:

- **Customer experience and loyalty.** Disruption is where many customers form their opinion of an airline. Fast, fair, self-service rebooking protects premium and frequent-flyer revenue.
- **Cost.** Hotels, meals, compensation, refunds and seats bought on other airlines add up quickly during a large disruption. Good protection reduces all of them.
- **Regulation.** Passenger-rights rules differ by country. Examples: EU Regulation 261/2004 (and the UK's retained version) gives rights to re-routing or reimbursement, care and, in some cases, fixed compensation; the US Department of Transportation requires refunds when a flight is cancelled or significantly changed and the passenger does not accept the alternative; Canada has its Air Passenger Protection Regulations. Each airline's conditions of carriage add its own commitments. Rules apply based on route, carrier and the cause of disruption, so systems must not hard-code one universal rule.
- **Operational recovery.** Passengers in the wrong place at the wrong time delay the next day's operation too.

In the value chain, IROPS rebooking sits between **operations control** (which decides what flies) and the **passenger service system** (reservations, inventory, ticketing, departure control). It consumes schedule changes and passenger bookings and feeds ticketing, revenue accounting, customer messaging, airport operations and loyalty.

## Real-World Example

**Bluefin Air** (fictional) operates flight **BF210** from London Heathrow (LHR) to New York JFK, departing at 18:00.

1. **Disruption.** At 12:00 engineers find a hydraulic fault on the aircraft and no spare is available. OCC duty manager **Rhys Morgan** cancels BF210. The operations system sends a cancellation to the re-accommodation service with reason "Aircraft technical fault".
2. **Affected passengers.** Four passengers are booked on BF210 in this simplified case: **Priya Nair** (Platinum), **Amara Okafor** (Gold), **Tomas Reyes** and **Lena Fischer** (no status).
3. **Alternatives.** The engine finds Bluefin's other LHR-JFK flights: BF212 departing at 22:00 the same evening with 2 seats left, BF214 the next afternoon with 1 seat, and BF216 two and a half days later with 9 seats. Bluefin's re-accommodation policy only auto-protects within 48 hours of the original departure.
4. **Auto-protection in priority order.** Priya and Amara are protected on BF212, Tomas on BF214. No valid seat is left for Lena, so her case stays **OPEN** in the agent queue.
5. **Notification.** Within seconds Priya, Amara and Tomas get a push message: "BF210 is cancelled. We are holding a seat for you on BF212. Accept it or choose a refund."
6. **Accept.** Priya taps **Accept** in the app. Her ticket is reissued onto BF212 with a waiver, so she pays no change fee or fare difference. Her case is **CONFIRMED**.
7. **Agent handling.** Contact-centre agent **Sofia Lindqvist** looks at Lena's case. She tries BF216, but the system rejects it as outside the 48-hour window. Lena says she no longer needs to travel, so Sofia selects **Refund**. Lena's case becomes **REFUNDED** and a refund request goes to revenue accounting.
8. **Aftercare.** Separate processes issue meal vouchers to passengers waiting at the airport and assess whether compensation is due under the rules that apply to this flight.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Passenger | A quick, clear new itinerary or a refund, with care while they wait | Being stranded, silence, long queues, losing a premium seat |
| OCC / duty manager | Disruption decisions flow to customers immediately and correctly | Passenger chaos making operational recovery slower |
| Contact-centre and airport agents | A queue of unsolved cases with valid options and one-click actions | Overbooking an alternative, tools that disagree with each other |
| Revenue management | Protection that does not destroy high-yield inventory on other flights | Giving away seats that would have sold, uncontrolled interline spend |
| Customer experience / loyalty team | Fair priority handling for top-tier customers | Losing high-value customers after a bad disruption |
| Legal and compliance | Correct application of passenger-rights rules and audit evidence | Regulator fines, missed refund deadlines, class actions |
| Revenue accounting / finance | Correct ticket reissues, refunds and compensation records | Duplicate refunds, unreconciled tickets |
| Partner airlines (interline) | Valid transfer documents and settlement | Passengers arriving without valid tickets |

## Use Case Diagram

```mermaid
flowchart LR
    occ["👤 OCC duty manager"]
    pax["👤 Passenger"]
    agent["👤 Contact-centre or airport agent"]
    finance["👤 Revenue accounting"]
    partner["👤 Partner airline"]
    subgraph IROPS["IROPS Rebooking System"]
        uc1(["Declare disruption"])
        uc2(["Auto-protect affected passengers"])
        uc3(["Validate alternative flight"])
        uc4(["Notify passenger"])
        uc5(["Accept new itinerary"])
        uc6(["Protect case manually"])
        uc7(["Request refund"])
        uc8(["Reissue ticket"])
        uc9(["Rebook on partner airline"])
    end
    occ --> uc1
    pax --> uc5
    pax --> uc7
    agent --> uc6
    agent --> uc7
    finance --> uc7
    partner --> uc9
    uc1 -.->|include| uc2
    uc2 -.->|include| uc3
    uc6 -.->|include| uc3
    uc2 -.->|include| uc4
    uc5 -.->|include| uc8
    uc9 -.->|extend| uc6
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Declare disruption | OCC duty manager | Record a delay or cancellation | Flight status changed and `irops.flight-disrupted` published |
| Auto-protect affected passengers | System (triggered by declaration) | Hold seats for passengers in priority order | Cases created; most are PROTECTED |
| Validate alternative flight | System | Make sure a proposed flight is acceptable | Empty list of rule violations |
| Notify passenger | System | Tell the passenger what happened and what to do | Message delivered by app, SMS or email |
| Accept new itinerary | Passenger | Keep travelling on the protected flight | Ticket reissued, case CONFIRMED |
| Protect case manually | Agent | Solve a case automation could not | Case moves OPEN to PROTECTED on a valid flight |
| Request refund | Passenger or agent | Stop travelling and get money back | Held seat released, case REFUNDED, refund sent to accounting |
| Reissue ticket | System | Make the ticket valid for the new flight | New ticket number under an involuntary waiver |
| Rebook on partner airline | Agent | Use another carrier when own flights cannot help | Transfer document issued to the partner |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| IROPS | Irregular operations: any disruption to the planned schedule (delay, cancellation, diversion). |
| Re-accommodation / reprotection | Moving a disrupted passenger to a new itinerary. |
| Protect / protected | A seat is held for the passenger on an alternative flight before they confirm it. |
| Involuntary change | A change caused by the airline, not the passenger, so normal change fees and fare rules are waived. |
| Waiver | A code or policy that authorises an agent or system to reissue without fees or fare difference. |
| PNR / record locator | The passenger name record and its six-character reference (for example `Z9LM4C`). |
| Reissue | Exchanging an e-ticket for a new one that matches the new flights. |
| Misconnect | A passenger who will miss a connecting flight because an earlier flight is late. |
| MCT | Minimum connecting time: the shortest legal time between two flights at an airport. |
| Interline / FIM | Rebooking onto another airline; a Flight Interruption Manifest is an IATA document used to transfer passengers to another carrier during disruption. |
| Duty of care | Meals, refreshments, hotel and transport the airline must or chooses to provide while passengers wait. |
| OCC | Operations control centre: the team that decides delays, cancellations and aircraft swaps. |

## Process Flow

OCC declares a disruption. If it is a cancellation, or a delay long enough to trigger the airline's re-accommodation policy, the system finds all affected passengers, sorts them by priority, and for each one searches alternative flights. The first valid alternative gets a held seat and the passenger is notified. Passengers without a valid option go to an agent queue. The passenger then accepts (ticket reissued), asks for another option, or requests a refund. Duty of care and compensation run alongside.

```mermaid
flowchart TD
    A["OCC declares disruption"] --> B{"Cancellation or significant delay?"}
    B -- No --> C["Update flight status and notify passengers of new time"]
    B -- Yes --> D["Load affected bookings"]
    D --> E["Sort by priority: tier, then booking order"]
    E --> F{"Valid alternative with seats?"}
    F -- Yes --> G["Hold seat and mark case PROTECTED"]
    F -- No --> H["Case OPEN in agent queue"]
    G --> I["Notify passenger"]
    I --> J{"Passenger decision"}
    J -- Accept --> K["Reissue ticket"]
    K --> L{"Reissue succeeded?"}
    L -- Yes --> M["Case CONFIRMED"]
    L -- No --> N["Keep seat held, retry or escalate to agent"]
    J -- Refund --> O["Release seat and case REFUNDED"]
    H --> P{"Agent finds valid flight?"}
    P -- Yes --> G
    P -- No --> Q["Offer refund or partner airline"]
    Q --> O
```

```mermaid
sequenceDiagram
    actor OCC as OCC duty manager
    participant OPS as Operations system
    participant RA as Re-accommodation service
    participant INV as Inventory
    participant K as Kafka
    participant MSG as Notification service
    actor PAX as Passenger
    participant TKT as Ticketing
    OCC->>OPS: Cancel BF210
    OPS->>RA: Disruption declared
    RA->>INV: Find alternatives LHR-JFK
    INV-->>RA: BF212 2 seats, BF214 1 seat
    RA->>INV: Hold seat on BF212
    RA->>K: irops.passenger-protected
    K->>MSG: Event
    MSG->>PAX: Seat held on BF212
    PAX->>RA: Accept
    RA->>TKT: Reissue with waiver
    TKT-->>RA: New ticket number
    RA->>K: irops.rebooking-confirmed
    K->>MSG: Event
    MSG->>PAX: Confirmed on BF212
```

## Business Rules and Edge Cases

- **Priority order is policy, not an accident.** Airlines usually rank by factors such as cabin, loyalty tier, passengers with special needs or unaccompanied minors, connections and fare paid. The order must be deterministic, documented and auditable, because the first passengers processed take the scarce seats.
- **Hold seats atomically.** Hundreds of passengers (and normal sales) compete for the same last seats. A seat check and decrement must be one atomic operation (optimistic lock or a single conditional update), or two passengers get the same seat.
- **Only valid alternatives.** Same origin and destination (or an accepted nearby airport), an operating flight, seats in an acceptable cabin, departing in the future, within the policy window, and respecting minimum connecting time for multi-leg journeys.
- **Use estimated, not scheduled, times.** An alternative that is itself delayed may no longer make a connection or may now sit outside the window.
- **Idempotency.** Operations systems may send the same cancellation twice, or a delay followed by a cancellation. Re-declaring must not create duplicate cases or hold two seats for one passenger.
- **State machine.** A refunded case cannot be confirmed; a confirmed case cannot be refunded through the IROPS flow (it becomes a normal voluntary change or refund). Accepting twice must not reissue twice.
- **Partial failure.** The seat is held but ticket reissue fails: keep the hold, retry, and escalate. Never leave a passenger confirmed in the app with an unusable ticket.
- **Money.** Refunds of involuntary changes are typically to the original form of payment and may have legal deadlines. Taxes and fees are refunded according to their own rules. Compensation, care and refunds are different things with different rules.
- **Jurisdiction.** EU261/UK261, US DOT, Canada's APPR and other regimes apply based on route and carrier, and some depend on the cause (for example extraordinary circumstances). Keep the rule engine configurable per market.
- **Group and linked bookings.** Families and groups on one PNR should be kept together; splitting them is usually worse than waiting for a later flight.
- **Time zones.** Store instants in UTC; display local airport time. A 48-hour window measured in local time across a daylight-saving change is a classic bug.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| OCC cancels or delays a flight | Disruption API in IROPS service (fed by operations system) | `flight` | `irops.flight-disrupted` |
| Find and rank affected passengers | `IropsService.declareDisruption` | `booking` | none |
| Decide if an alternative is acceptable | `RebookingPolicy.violations` | `flight` | none |
| Hold seat for passenger | `IropsService.holdAndProtect` + inventory | `flight.seats_available`, `rebooking_case` | `irops.passenger-protected` |
| Agent protects an open case | `POST /api/rebookings/{id}/protect` | `rebooking_case` | `irops.passenger-protected` |
| Passenger accepts | `POST /api/rebookings/{id}/accept` + ticketing adapter | `rebooking_case.ticket_number` | `irops.rebooking-confirmed` |
| Passenger takes a refund | `POST /api/rebookings/{id}/refund` | `rebooking_case` | `irops.refund-requested` |
| Notify passenger | Notification consumer | `notification` (outbox / log) | consumes all `irops.*` |
| Audit trail | Event log + `rebooking_case` history | `rebooking_case_history` | all of the above |

## Architecture

```mermaid
flowchart LR
    OPS["Operations control system"] -->|schedule changes| K[("Apache Kafka on Amazon MSK")]
    PSS["PSS: reservations and inventory"] -->|booking changes| K
    K --> IROPS["IROPS re-accommodation service"]
    IROPS --> DB[("PostgreSQL: cases, flights read model")]
    IROPS -->|hold seat| PSS
    IROPS -->|reissue| TKT["Ticketing / e-ticket server"]
    IROPS -->|irops events| K
    K --> NOTIF["Notification service"]
    NOTIF --> CH["SMS, email, app push"]
    K --> REFUND["Refund and compensation service"]
    REFUND --> PAY["Payment gateway"]
    K --> CARE["Duty-of-care voucher service"]
    WEB["Passenger app and agent workbench"] -->|REST| GW["API gateway"]
    GW --> IROPS
```

Service boundaries:

- **IROPS re-accommodation service** owns rebooking cases and the protection rules. It does not own inventory or tickets; it calls the PSS and ticketing systems through adapters, because those are usually large vendor systems shared with sales.
- **Notification, refund and care services** are downstream consumers. They change at different speeds (templates, payment providers, voucher partners) and must not slow down seat protection, which is time-critical during a large disruption.
- **Kafka** decouples the burst: a hub closure can create tens of thousands of cases in minutes. Consumers scale independently and can replay from the log.
- The **flights read model** inside the IROPS database is a local copy of schedule and availability, kept fresh by events, so candidate searches do not hammer the PSS. The final hold is still made against the real inventory.

## Data Model

```sql
CREATE TABLE flight (
    id                   BIGINT PRIMARY KEY,
    flight_number        VARCHAR(8)  NOT NULL,
    origin               CHAR(3)     NOT NULL,
    destination          CHAR(3)     NOT NULL,
    scheduled_departure  TIMESTAMPTZ NOT NULL,
    delay_minutes        INT         NOT NULL DEFAULT 0,
    seats_available      INT         NOT NULL CHECK (seats_available >= 0),
    status               VARCHAR(12) NOT NULL CHECK (status IN ('SCHEDULED','DELAYED','CANCELLED')),
    version              BIGINT      NOT NULL DEFAULT 0,
    UNIQUE (flight_number, scheduled_departure)
);
CREATE INDEX ix_flight_route ON flight (origin, destination, scheduled_departure);

CREATE TABLE booking (
    id               BIGINT PRIMARY KEY,
    record_locator   CHAR(6)     NOT NULL,
    passenger_name   VARCHAR(120) NOT NULL,
    flight_number    VARCHAR(8)  NOT NULL,
    tier             VARCHAR(10) NOT NULL,
    ticket_number    CHAR(13)    NOT NULL
);
CREATE INDEX ix_booking_flight ON booking (flight_number);

CREATE TABLE rebooking_case (
    id                       BIGSERIAL PRIMARY KEY,
    record_locator           CHAR(6)     NOT NULL,
    passenger_name           VARCHAR(120) NOT NULL,
    tier                     VARCHAR(10) NOT NULL,
    original_flight_number   VARCHAR(8)  NOT NULL,
    protected_flight_number  VARCHAR(8),
    ticket_number            CHAR(13)    NOT NULL,
    status                   VARCHAR(10) NOT NULL CHECK (status IN ('OPEN','PROTECTED','CONFIRMED','REFUNDED')),
    created_at               TIMESTAMPTZ NOT NULL,
    version                  BIGINT      NOT NULL DEFAULT 0,
    UNIQUE (record_locator, original_flight_number)
);

CREATE TABLE rebooking_case_history (
    id           BIGSERIAL PRIMARY KEY,
    case_id      BIGINT      NOT NULL REFERENCES rebooking_case (id),
    from_status  VARCHAR(10),
    to_status    VARCHAR(10) NOT NULL,
    actor        VARCHAR(60) NOT NULL,
    detail       TEXT,
    occurred_at  TIMESTAMPTZ NOT NULL
);

CREATE TABLE outbox_event (
    id           UUID PRIMARY KEY,
    topic        VARCHAR(60) NOT NULL,
    event_key    VARCHAR(40) NOT NULL,
    payload      JSONB       NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL,
    published_at TIMESTAMPTZ
);
```

The `UNIQUE (record_locator, original_flight_number)` constraint makes duplicate disruption messages harmless. The history and outbox tables are production additions not present in the runnable example.

```mermaid
erDiagram
    FLIGHT ||--o{ BOOKING : "carries"
    BOOKING ||--o| REBOOKING_CASE : "disrupted into"
    FLIGHT ||--o{ REBOOKING_CASE : "protects"
    REBOOKING_CASE ||--o{ REBOOKING_CASE_HISTORY : "records"
    FLIGHT {
        bigint id PK
        varchar flight_number
        char origin
        char destination
        timestamptz scheduled_departure
        int delay_minutes
        int seats_available
        varchar status
    }
    BOOKING {
        bigint id PK
        char record_locator
        varchar passenger_name
        varchar flight_number
        varchar tier
        char ticket_number
    }
    REBOOKING_CASE {
        bigint id PK
        char record_locator
        varchar original_flight_number
        varchar protected_flight_number
        varchar status
        char ticket_number
    }
    REBOOKING_CASE_HISTORY {
        bigint id PK
        bigint case_id FK
        varchar from_status
        varchar to_status
        varchar actor
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/disruptions` | Declare a delay or cancellation; auto-protects affected passengers |
| GET | `/api/flights/{flightNumber}/rebookings` | List rebooking cases for a disrupted flight |
| POST | `/api/rebookings/{id}/protect` | Agent puts an OPEN case on a specific alternative flight |
| POST | `/api/rebookings/{id}/accept` | Passenger accepts the protected flight; ticket is reissued |
| POST | `/api/rebookings/{id}/refund` | Passenger or agent requests a refund; held seat released |

Most important endpoint, `POST /api/disruptions`:

```json
{
  "flightNumber": "BF210",
  "type": "CANCELLATION",
  "reason": "Aircraft technical fault"
}
```

Response `200 OK`:

```json
{
  "flightNumber": "BF210",
  "flightStatus": "CANCELLED",
  "delayMinutes": 0,
  "protectedCount": 3,
  "openCount": 1,
  "cases": [
    {"id": 1, "recordLocator": "Z9LM4C", "passengerName": "Priya Nair", "tier": "PLATINUM",
     "originalFlight": "BF210", "protectedFlight": "BF212", "ticketNumber": "9991000000003", "status": "PROTECTED"},
    {"id": 4, "recordLocator": "H2VB6N", "passengerName": "Lena Fischer", "tier": "NONE",
     "originalFlight": "BF210", "protectedFlight": null, "ticketNumber": "9991000000004", "status": "OPEN"}
  ]
}
```

(Two of the four cases shown.) Errors use RFC 9457 `ProblemDetail`: 404 unknown flight or case, 409 illegal state change or concurrent seat update, 422 rebooking rule violated, 400 invalid request.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `irops.flight-disrupted` | IROPS service (from OCC decision) | Notification, care vouchers, airport displays, analytics | `flightNumber`, `type`, `delayMinutes`, `reason`, `occurredAt` |
| `irops.passenger-protected` | IROPS service | Notification, departure control, analytics | `caseId`, `recordLocator`, `originalFlight`, `protectedFlight` |
| `irops.rebooking-confirmed` | IROPS service | Notification, revenue accounting, loyalty | `caseId`, `recordLocator`, `newFlight`, `ticketNumber` |
| `irops.refund-requested` | IROPS service | Refund service, revenue accounting, notification | `caseId`, `recordLocator`, `ticketNumber` |

Ordering and idempotency:

- Key `irops.flight-disrupted` by flight number so a delay followed by a cancellation for the same flight is consumed in order. Key the passenger events by record locator so one passenger's protected, confirmed and refunded events stay ordered.
- Publish through a **transactional outbox** so an event is only sent if the case change committed, and vice versa.
- Kafka delivers at least once. Consumers must deduplicate (for example by `caseId` + event type); the refund service in particular must never pay twice.

## Backend Implementation

> The Java tab is the runnable example's code; the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS + TypeORM to show the same logic.

The key business rule: whether a candidate flight is a valid alternative ([`RebookingPolicy.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/irregular-operations-irops-and-rebooking/src/main/java/com/dke/airline/irregular_operations_irops_and_rebooking/service/RebookingPolicy.java)).

=== "Java"

    ```java
    /** Returns every reason the candidate is not a valid alternative; empty means it is valid. */
    public static List<String> violations(Flight original, Flight candidate, Instant now) {
        List<String> problems = new ArrayList<>();
        if (candidate.getFlightNumber().equals(original.getFlightNumber())) {
            problems.add("SAME_FLIGHT: " + candidate.getFlightNumber() + " is the disrupted flight");
        }
        if (!candidate.sameRouteAs(original)) {
            problems.add("ROUTE_MISMATCH: " + candidate.getFlightNumber() + " flies " + candidate.route()
                    + ", passenger is booked " + original.route());
        }
        if (!candidate.isOperating()) {
            problems.add("NOT_OPERATING: " + candidate.getFlightNumber() + " is cancelled");
        }
        if (candidate.getSeatsAvailable() <= 0) {
            problems.add("NO_SEATS: " + candidate.getFlightNumber() + " has no seats left");
        }
        Instant departs = candidate.estimatedDeparture();
        if (!departs.isAfter(now)) {
            problems.add("ALREADY_DEPARTED: " + candidate.getFlightNumber() + " has left or is leaving now");
        }
        Instant latest = original.getScheduledDeparture().plus(PROTECTION_WINDOW);
        if (departs.isAfter(latest)) {
            problems.add("OUTSIDE_WINDOW: " + candidate.getFlightNumber() + " departs more than "
                    + PROTECTION_WINDOW.toHours() + "h after the original departure");
        }
        return problems;
    }
    ```

=== "Python"

    ```python
    PROTECTION_WINDOW = timedelta(hours=48)

    def violations(original: Flight, candidate: Flight, now: datetime) -> list[str]:
        """Returns every reason the candidate is not a valid alternative; empty means it is valid."""
        problems: list[str] = []
        if candidate.flight_number == original.flight_number:
            problems.append(f"SAME_FLIGHT: {candidate.flight_number} is the disrupted flight")
        if not candidate.same_route_as(original):
            problems.append(f"ROUTE_MISMATCH: {candidate.flight_number} flies {candidate.route}, "
                            f"passenger is booked {original.route}")
        if not candidate.is_operating:
            problems.append(f"NOT_OPERATING: {candidate.flight_number} is cancelled")
        if candidate.seats_available <= 0:
            problems.append(f"NO_SEATS: {candidate.flight_number} has no seats left")
        departs = candidate.estimated_departure
        if departs <= now:
            problems.append(f"ALREADY_DEPARTED: {candidate.flight_number} has left or is leaving now")
        if departs > original.scheduled_departure + PROTECTION_WINDOW:
            hours = int(PROTECTION_WINDOW.total_seconds() // 3600)
            problems.append(f"OUTSIDE_WINDOW: {candidate.flight_number} departs more than "
                            f"{hours}h after the original departure")
        return problems
    ```

=== "Node.js"

    ```typescript
    export const PROTECTION_WINDOW_MS = 48 * 60 * 60 * 1000;

    /** Returns every reason the candidate is not a valid alternative; empty means it is valid. */
    export function violations(original: Flight, candidate: Flight, now: Date): string[] {
      const problems: string[] = [];
      if (candidate.flightNumber === original.flightNumber) {
        problems.push(`SAME_FLIGHT: ${candidate.flightNumber} is the disrupted flight`);
      }
      if (!candidate.sameRouteAs(original)) {
        problems.push(`ROUTE_MISMATCH: ${candidate.flightNumber} flies ${candidate.route()}, passenger is booked ${original.route()}`);
      }
      if (!candidate.isOperating()) {
        problems.push(`NOT_OPERATING: ${candidate.flightNumber} is cancelled`);
      }
      if (candidate.seatsAvailable <= 0) {
        problems.push(`NO_SEATS: ${candidate.flightNumber} has no seats left`);
      }
      const departs = candidate.estimatedDeparture().getTime();
      if (departs <= now.getTime()) {
        problems.push(`ALREADY_DEPARTED: ${candidate.flightNumber} has left or is leaving now`);
      }
      if (departs > original.scheduledDeparture.getTime() + PROTECTION_WINDOW_MS) {
        problems.push(`OUTSIDE_WINDOW: ${candidate.flightNumber} departs more than 48h after the original departure`);
      }
      return problems;
    }
    ```

The service method that applies the rule when an agent protects a case, then holds the seat and publishes the event ([`IropsService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/irregular-operations-irops-and-rebooking/src/main/java/com/dke/airline/irregular_operations_irops_and_rebooking/service/IropsService.java)).

=== "Java"

    ```java
    /** Agent moves an OPEN case onto a specific flight. The key business rule is enforced here. */
    @Transactional
    public RebookingCase protect(long caseId, String targetFlightNumber) {
        RebookingCase rebooking = rebookingCase(caseId);
        rebooking.ensureCanMoveTo(RebookingStatus.PROTECTED);
        Flight original = flight(rebooking.getOriginalFlightNumber());
        Flight target = flight(targetFlightNumber);
        List<String> problems = RebookingPolicy.violations(original, target, clock.instant());
        if (!problems.isEmpty()) {
            throw new RuleViolationException(RuleViolationException.Kind.RULE, problems);
        }
        holdAndProtect(rebooking, target);
        return rebooking;
    }

    private void holdAndProtect(RebookingCase rebooking, Flight target) {
        target.holdSeat();
        rebooking.protect(target.getFlightNumber());
        events.publishEvent(new PassengerProtected(rebooking.getId(), rebooking.getRecordLocator(),
                rebooking.getOriginalFlightNumber(), target.getFlightNumber(), clock.instant()));
    }
    ```

=== "Python"

    ```python
    def protect(session: Session, case_id: int, target_flight_number: str, now: datetime) -> RebookingCase:
        """Agent moves an OPEN case onto a specific flight. The key business rule is enforced here."""
        with session.begin():
            rebooking = get_case(session, case_id)
            rebooking.ensure_can_move_to(RebookingStatus.PROTECTED)
            original = get_flight(session, rebooking.original_flight_number)
            target = get_flight(session, target_flight_number)  # mapped with version_id_col for optimistic locking
            problems = violations(original, target, now)
            if problems:
                raise RuleViolation(Kind.RULE, problems)
            hold_and_protect(session, rebooking, target, now)
        return rebooking

    def hold_and_protect(session: Session, rebooking: RebookingCase, target: Flight, now: datetime) -> None:
        target.hold_seat()
        rebooking.protect(target.flight_number)
        session.add(OutboxEvent.of("irops.passenger-protected", PassengerProtected(
            rebooking.id, rebooking.record_locator, rebooking.original_flight_number, target.flight_number, now)))
    ```

=== "Node.js"

    ```typescript
    @Injectable()
    export class IropsService {
      constructor(private readonly dataSource: DataSource, private readonly events: EventEmitter2) {}

      /** Agent moves an OPEN case onto a specific flight. The key business rule is enforced here. */
      async protect(caseId: number, targetFlightNumber: string): Promise<RebookingCase> {
        const rebooking = await this.dataSource.transaction(async (em) => {
          const rebooking = await this.rebookingCase(em, caseId);
          rebooking.ensureCanMoveTo(RebookingStatus.PROTECTED);
          const original = await this.flight(em, rebooking.originalFlightNumber);
          const target = await this.flight(em, targetFlightNumber); // @VersionColumn gives optimistic locking
          const problems = violations(original, target, new Date());
          if (problems.length > 0) {
            throw new RuleViolationException('RULE', problems);
          }
          target.holdSeat();
          rebooking.protect(target.flightNumber);
          await em.save([target, rebooking]);
          return rebooking;
        });
        this.events.emit('irops.passenger-protected', {
          caseId: rebooking.id, recordLocator: rebooking.recordLocator,
          originalFlight: rebooking.originalFlightNumber, protectedFlight: rebooking.protectedFlightNumber,
          occurredAt: new Date(),
        });
        return rebooking;
      }
    }
    ```

The controller endpoint that calls it ([`IropsController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/irregular-operations-irops-and-rebooking/src/main/java/com/dke/airline/irregular_operations_irops_and_rebooking/api/IropsController.java)). `ApiExceptionHandler` turns a `RuleViolationException` into 422 (rule) or 409 (state).

=== "Java"

    ```java
    @PostMapping("/rebookings/{id}/protect")
    public RebookingResponse protect(@PathVariable long id, @Valid @RequestBody ProtectRequest request) {
        return RebookingResponse.from(service.protect(id, request.flightNumber()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/rebookings/{case_id}/protect", response_model=RebookingResponse)
    def protect_case(case_id: int, request: ProtectRequest, session: Session = Depends(get_session)):
        return RebookingResponse.from_case(protect(session, case_id, request.flight_number, utc_now()))
    ```

=== "Node.js"

    ```typescript
    @Post('rebookings/:id/protect')
    async protect(@Param('id', ParseIntPipe) id: number, @Body() request: ProtectRequest): Promise<RebookingResponse> {
      return RebookingResponse.from(await this.service.protect(id, request.flightNumber));
    }
    ```

## Frontend Screen

The passenger's "your flight is disrupted" screen: shows the protected flight and lets the passenger accept or take a refund.

```tsx
import { useState } from "react";

type RebookingStatus = "OPEN" | "PROTECTED" | "CONFIRMED" | "REFUNDED";

interface Rebooking {
  id: number;
  recordLocator: string;
  passengerName: string;
  originalFlight: string;
  protectedFlight: string | null;
  ticketNumber: string;
  status: RebookingStatus;
}

interface Problem {
  title: string;
  detail: string;
}

export function DisruptedTripCard({ initial }: { initial: Rebooking }) {
  const [rebooking, setRebooking] = useState(initial);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function act(action: "accept" | "refund") {
    setBusy(true);
    setError(null);
    try {
      const res = await fetch(`/api/rebookings/${rebooking.id}/${action}`, { method: "POST" });
      if (!res.ok) {
        const problem: Problem = await res.json();
        setError(problem.detail);
        return;
      }
      setRebooking(await res.json());
    } catch {
      setError("We could not reach Bluefin Air. Your seat is still held; please try again.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <section aria-live="polite">
      <h2>Flight {rebooking.originalFlight} has been disrupted</h2>
      <p>Booking reference {rebooking.recordLocator}</p>

      {rebooking.status === "PROTECTED" && (
        <>
          <p>We are holding a seat for you on <strong>{rebooking.protectedFlight}</strong>.</p>
          <button disabled={busy} onClick={() => act("accept")}>Accept new flight</button>
          <button disabled={busy} onClick={() => act("refund")}>I no longer want to travel: refund me</button>
        </>
      )}
      {rebooking.status === "OPEN" && (
        <>
          <p>We are still looking for a new flight for you. An agent will contact you.</p>
          <button disabled={busy} onClick={() => act("refund")}>Request a refund instead</button>
        </>
      )}
      {rebooking.status === "CONFIRMED" && (
        <p>You are confirmed on {rebooking.protectedFlight}. New ticket {rebooking.ticketNumber}.</p>
      )}
      {rebooking.status === "REFUNDED" && <p>Your refund has been requested.</p>}
      {error && <p role="alert">{error}</p>}
    </section>
  );
}
```

## Cloud Deployment

Main AWS services:

- **Amazon EKS** runs the IROPS service, notification consumers and refund service as separate deployments.
- **Amazon MSK** (managed Apache Kafka) carries the `irops.*` topics and inbound schedule and booking changes.
- **Amazon Aurora PostgreSQL** (or RDS for PostgreSQL) with Multi-AZ stores cases, read models and the outbox.
- **Amazon API Gateway** or an ALB ingress fronts the passenger app and agent workbench; **Amazon Cognito** or the airline's identity provider authenticates them.
- **AWS Secrets Manager** holds PSS and ticketing credentials; **AWS KMS** encrypts data at rest.

Terraform for the Kafka cluster, the backbone of the burst handling:

```hcl
resource "aws_msk_cluster" "irops" {
  cluster_name           = "irops-events"
  kafka_version          = "3.6.0"
  number_of_broker_nodes = 3

  broker_node_group_info {
    instance_type   = "kafka.m5.large"
    client_subnets  = var.private_subnet_ids
    security_groups = [aws_security_group.msk.id]

    storage_info {
      ebs_storage_info {
        volume_size = 500
      }
    }
  }

  encryption_info {
    encryption_at_rest_kms_key_arn = aws_kms_key.irops.arn
    encryption_in_transit {
      client_broker = "TLS"
      in_cluster    = true
    }
  }

  client_authentication {
    sasl {
      iam = true
    }
  }

  tags = {
    domain = "irops"
  }
}
```

Notes:

- **Security.** Pods use IAM Roles for Service Accounts (IRSA) to reach MSK with IAM auth and to read secrets. Passenger names and contact details are personal data: encrypt, minimise in logs, and restrict agent access by role.
- **Scaling.** Disruption load is spiky (a storm can cancel hundreds of flights at once). Use the Horizontal Pod Autoscaler on CPU and, better, on Kafka consumer lag (for example with KEDA). Partition topics enough for that peak parallelism and pre-scale when weather forecasts are bad.
- **Observability.** Instrument with the OpenTelemetry Java agent; export traces and metrics through the AWS Distro for OpenTelemetry collector to Amazon CloudWatch. Key metrics: time from disruption to first notification, percentage of passengers auto-protected, OPEN queue size, reissue failure rate, consumer lag. Alarm on all of them.

## Non-Functional Requirements

| Requirement | Expectation | How the design meets it |
|---|---|---|
| Availability | Highest during the worst days (storms, IT incidents); target multi-AZ, no single point of failure | EKS across three AZs, Multi-AZ Aurora, MSK with three brokers; consumers can replay after recovery |
| Latency | Seats protected and passengers notified within minutes of the decision, before passengers queue at desks | Asynchronous fan-out on Kafka, local read model for candidate search, parallel consumers per partition |
| Consistency | No seat sold twice; one case per passenger per disruption | Optimistic locking on inventory, unique constraint on cases, state machine in the domain |
| Idempotency | Duplicate or replayed disruption messages are harmless | Existence check plus unique key; consumers deduplicate by event id |
| Audit | Who changed what and why, for regulators and customer complaints | Case history table, immutable event log, reason codes on every change |
| Compliance | Passenger-rights rules per jurisdiction; refund deadlines; data protection | Configurable rule sets per market, refund events tracked to completion, PII encryption and retention policies |
| Degraded mode | If ticketing is down, protection still works | Seats are held and cases stay PROTECTED; reissue is retried from the outbox |

## Runnable Example

The example implements the core IROPS flow for the fictional Bluefin Air: declaring a cancellation or delay, automatically protecting affected passengers in priority order (loyalty tier, then booking order) on the earliest valid alternative, letting an agent protect an open case manually, and letting a passenger accept (ticket reissued through a stub) or take a refund (held seat released). The rules in `RebookingPolicy` reject alternatives on a different route, cancelled or departed flights, full flights and flights outside a 48-hour window; a delay under 180 minutes does not trigger re-accommodation. `RebookingCase` enforces `OPEN -> PROTECTED -> CONFIRMED` or `REFUNDED`, and each step publishes an event named after its Kafka topic.

Source: [`examples/airline/irregular-operations-irops-and-rebooking`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/irregular-operations-irops-and-rebooking)

```bash
cd examples/airline/irregular-operations-irops-and-rebooking
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit + API tests
```

Cancel BF210 (four passengers; seed flights are relative to start-up time):

```bash
curl -s -X POST localhost:8080/api/disruptions -H 'Content-Type: application/json' \
  -d '{"flightNumber":"BF210","type":"CANCELLATION","reason":"Aircraft technical fault"}'
```

```json
{"flightNumber":"BF210","flightStatus":"CANCELLED","delayMinutes":0,"protectedCount":3,"openCount":1,"cases":[
 {"id":1,"recordLocator":"Z9LM4C","passengerName":"Priya Nair","tier":"PLATINUM","originalFlight":"BF210","protectedFlight":"BF212","ticketNumber":"9991000000003","status":"PROTECTED"},
 {"id":2,"recordLocator":"K7QW2M","passengerName":"Amara Okafor","tier":"GOLD","originalFlight":"BF210","protectedFlight":"BF212","ticketNumber":"9991000000001","status":"PROTECTED"},
 {"id":3,"recordLocator":"P3RT8X","passengerName":"Tomas Reyes","tier":"NONE","originalFlight":"BF210","protectedFlight":"BF214","ticketNumber":"9991000000002","status":"PROTECTED"},
 {"id":4,"recordLocator":"H2VB6N","passengerName":"Lena Fischer","tier":"NONE","originalFlight":"BF210","protectedFlight":null,"ticketNumber":"9991000000004","status":"OPEN"}]}
```

An agent tries to protect Lena on BF216, which leaves 60 hours later:

```bash
curl -s -X POST localhost:8080/api/rebookings/4/protect -H 'Content-Type: application/json' \
  -d '{"flightNumber":"BF216"}'
```

```json
{"type":"about:blank","title":"Rebooking rule violated","status":422,
 "detail":"OUTSIDE_WINDOW: BF216 departs more than 48h after the original departure",
 "instance":"/api/rebookings/4/protect",
 "violations":["OUTSIDE_WINDOW: BF216 departs more than 48h after the original departure"]}
```

| Class | Package | Responsibility |
|---|---|---|
| `Flight` | `domain` | Flight leg with status, delay and seat inventory; optimistic lock |
| `Booking` | `domain` | Passenger's ticketed segment with loyalty tier |
| `RebookingCase` | `domain` | One passenger's re-accommodation; enforces lifecycle |
| `RebookingStatus` | `domain` | Lifecycle states and allowed transitions |
| `FlightStatus`, `DisruptionType`, `LoyaltyTier` | `domain` | Supporting enums; tier order is priority |
| `IropsEvents` | `domain` | Event records named after Kafka topics |
| `RuleViolationException` | `domain` | Rule (422) or state (409) violation |
| `FlightRepository`, `BookingRepository`, `RebookingCaseRepository` | `repository` | Spring Data JPA access |
| `RebookingPolicy` | `service` | Pure re-accommodation rules |
| `IropsService` | `service` | Declare, auto-protect, protect, accept, refund |
| `NotFoundException` | `service` | Unknown flight or case (404) |
| `IropsController` | `api` | REST endpoints |
| `DisruptionRequest`, `ProtectRequest`, `DisruptionResponse`, `RebookingResponse` | `api` | Request and response records |
| `ApiExceptionHandler` | `api` | Maps exceptions to `ProblemDetail` |
| `TicketingGateway`, `StubTicketingGateway` | `integration` | Ticket reissue port and stub |
| `NotificationGateway`, `InMemoryNotificationGateway` | `integration` | Passenger messaging port and stub |
| `IropsEventListener` | `integration` | Consumes events, notifies passengers |
| `ClockConfig` | `integration` | Injectable clock |

## UML Diagrams

### Class Diagram

The controller delegates to `IropsService`, which uses the pure `RebookingPolicy`, three repositories and the ticketing port, and publishes event records that `IropsEventListener` turns into notifications.

```mermaid
classDiagram
    class IropsController {
        +declare(DisruptionRequest) DisruptionResponse
        +rebookings(String) List~RebookingResponse~
        +protect(long, ProtectRequest) RebookingResponse
        +accept(long) RebookingResponse
        +refund(long) RebookingResponse
    }
    class IropsService {
        +declareDisruption(String, DisruptionType, int, String) DisruptionOutcome
        +protect(long, String) RebookingCase
        +accept(long) RebookingCase
        +refund(long) RebookingCase
        +casesFor(String) List~RebookingCase~
        -autoProtect(RebookingCase, Flight, List~Flight~, Instant)
        -holdAndProtect(RebookingCase, Flight)
    }
    class RebookingPolicy {
        +SIGNIFICANT_DELAY_MINUTES int
        +PROTECTION_WINDOW Duration
        +requiresReaccommodation(DisruptionType, int)$ boolean
        +violations(Flight, Flight, Instant)$ List~String~
    }
    class Flight {
        -String flightNumber
        -String origin
        -String destination
        -Instant scheduledDeparture
        -int delayMinutes
        -int seatsAvailable
        -FlightStatus status
        -long version
        +cancel()
        +delay(int)
        +holdSeat()
        +releaseSeat()
        +isOperating() boolean
        +sameRouteAs(Flight) boolean
        +estimatedDeparture() Instant
    }
    class Booking {
        -String recordLocator
        -String passengerName
        -String flightNumber
        -LoyaltyTier tier
        -String ticketNumber
    }
    class RebookingCase {
        -Long id
        -String recordLocator
        -String originalFlightNumber
        -String protectedFlightNumber
        -String ticketNumber
        -RebookingStatus status
        +ensureCanMoveTo(RebookingStatus)
        +protect(String)
        +confirm(String)
        +refund()
    }
    class RebookingStatus {
        <<enumeration>>
        OPEN
        PROTECTED
        CONFIRMED
        REFUNDED
        +canMoveTo(RebookingStatus) boolean
    }
    class FlightStatus {
        <<enumeration>>
        SCHEDULED
        DELAYED
        CANCELLED
    }
    class LoyaltyTier {
        <<enumeration>>
        PLATINUM
        GOLD
        SILVER
        NONE
    }
    class FlightRepository {
        <<interface>>
        +findByFlightNumber(String) Optional~Flight~
        +findByOriginAndDestinationOrderByScheduledDepartureAsc(String, String) List~Flight~
    }
    class BookingRepository {
        <<interface>>
        +findByFlightNumber(String) List~Booking~
    }
    class RebookingCaseRepository {
        <<interface>>
        +findByOriginalFlightNumberOrderByIdAsc(String) List~RebookingCase~
        +existsByRecordLocatorAndOriginalFlightNumber(String, String) boolean
    }
    class TicketingGateway {
        <<interface>>
        +reissue(String, String) String
    }
    class FlightDisrupted {
        <<record>>
    }
    class PassengerProtected {
        <<record>>
    }
    class RebookingConfirmed {
        <<record>>
    }
    class RefundRequested {
        <<record>>
    }
    class IropsEventListener {
        +onFlightDisrupted(FlightDisrupted)
        +onPassengerProtected(PassengerProtected)
        +onRebookingConfirmed(RebookingConfirmed)
        +onRefundRequested(RefundRequested)
    }
    class NotificationGateway {
        <<interface>>
        +send(String, String)
    }
    IropsController --> IropsService
    IropsService ..> RebookingPolicy
    IropsService --> FlightRepository
    IropsService --> BookingRepository
    IropsService --> RebookingCaseRepository
    IropsService --> TicketingGateway
    IropsService ..> FlightDisrupted : publishes
    IropsService ..> PassengerProtected : publishes
    IropsService ..> RebookingConfirmed : publishes
    IropsService ..> RefundRequested : publishes
    FlightRepository ..> Flight
    BookingRepository ..> Booking
    RebookingCaseRepository ..> RebookingCase
    Flight --> FlightStatus
    Booking --> LoyaltyTier
    RebookingCase --> RebookingStatus
    RebookingCase --> LoyaltyTier
    IropsEventListener --> NotificationGateway
    IropsEventListener ..> PassengerProtected : consumes
```

### Sequence Diagram (control flow)

An agent's `POST /api/rebookings/4/protect` through the code. The `alt` branch is the rule violation that returns 422.

```mermaid
sequenceDiagram
    participant Client
    participant C as IropsController
    participant S as IropsService
    participant CR as RebookingCaseRepository
    participant FR as FlightRepository
    participant P as RebookingPolicy
    participant E as ApplicationEventPublisher
    participant L as IropsEventListener
    participant N as NotificationGateway
    participant H as ApiExceptionHandler
    Client->>C: POST /api/rebookings/4/protect
    C->>S: protect(4, "BF216")
    S->>CR: findById(4)
    CR-->>S: RebookingCase OPEN
    S->>S: ensureCanMoveTo(PROTECTED)
    S->>FR: findByFlightNumber(original and target)
    FR-->>S: Flight BF210, Flight BF216
    S->>P: violations(original, target, now)
    alt violations not empty
        P-->>S: OUTSIDE_WINDOW
        S-->>H: RuleViolationException RULE
        H-->>Client: 422 ProblemDetail
    else valid alternative
        P-->>S: empty list
        S->>S: holdAndProtect: target.holdSeat(), rebooking.protect()
        S->>E: publishEvent(PassengerProtected)
        E->>L: onPassengerProtected
        L->>N: send(recordLocator, message)
        S-->>C: RebookingCase PROTECTED
        C-->>Client: 200 RebookingResponse
    end
```

### State Diagram

`RebookingStatus.allowedNext()` defines these transitions; `RebookingCase.ensureCanMoveTo` throws a 409 for anything else.

```mermaid
stateDiagram-v2
    [*] --> OPEN : new RebookingCase
    OPEN --> PROTECTED : protect()
    OPEN --> REFUNDED : refund()
    PROTECTED --> CONFIRMED : confirm()
    PROTECTED --> REFUNDED : refund() releases seat
    CONFIRMED --> [*]
    REFUNDED --> [*]
```

### Activity Diagram

The decision logic inside `RebookingPolicy.violations`. Every check runs, so the caller gets all reasons at once rather than one at a time.

```mermaid
flowchart TD
    S(["violations(original, candidate, now)"]) --> A{"Same flight number?"}
    A -- Yes --> A1["add SAME_FLIGHT"]
    A -- No --> B
    A1 --> B{"Same origin and destination?"}
    B -- No --> B1["add ROUTE_MISMATCH"]
    B -- Yes --> C
    B1 --> C{"Candidate operating?"}
    C -- No --> C1["add NOT_OPERATING"]
    C -- Yes --> D
    C1 --> D{"seatsAvailable > 0?"}
    D -- No --> D1["add NO_SEATS"]
    D -- Yes --> E
    D1 --> E{"estimatedDeparture after now?"}
    E -- No --> E1["add ALREADY_DEPARTED"]
    E -- Yes --> F
    E1 --> F{"Departs within 48h of original?"}
    F -- No --> F1["add OUTSIDE_WINDOW"]
    F -- Yes --> R
    F1 --> R(["return problems"])
```

## AI Opportunities

1. **Disruption prediction.** Predict likely delays and cancellations hours ahead (weather, ATC flow programmes, aircraft health, crew legality) so the airline can pre-protect passengers and pre-position agents. Data: historical operations, weather forecasts, maintenance logs. Risk: false positives cause needless rebooking; use predictions to prepare, while humans in OCC still make the cancel decision.
2. **Re-accommodation optimisation.** Replace greedy first-fit with optimisation or learned models that balance passenger delay, connections, revenue displacement and partner costs across the whole disruption. Data: inventory, fares, passenger itineraries, customer value. Risk: fairness and explainability; priority rules must remain transparent and auditable, and protected characteristics must never influence ranking.
3. **Passenger preference prediction.** Predict whether a passenger prefers the earliest flight, a different airport, or a refund, and offer that first. Data: past choices, trip purpose signals, booking channel. Risk: privacy and consent under data protection law; always show all legal options, not just the predicted one.
4. **LLM agent assistant for contact centres.** Summarise the passenger's situation, propose valid options (validated by `RebookingPolicy`, never invented by the model) and draft messages. Data: PNR, case history, policy documents. Risk: hallucinated entitlements or compensation promises; the model only proposes, deterministic rules validate, and agents approve.
5. **Compensation eligibility triage.** Classify disruption causes and pre-assess eligibility claims. Risk: regulatory exposure if wrongly denied; keep a human review path and record the reasoning.

## Common Pitfalls

- **Treating rebooking as a simple update of the flight number.** It is a ticket exchange, an inventory transaction and often a multi-segment itinerary change. Model reissue and seat holds explicitly.
- **Check-then-act on seats.** Reading availability and decrementing later causes oversold alternatives during bursts. Use atomic holds with optimistic locking or conditional updates.
- **Ignoring connections.** The disrupted flight is not the only problem: passengers misconnecting downstream also need re-accommodation, with MCT respected.
- **Hard-coding one passenger-rights rule.** EU261, US DOT, APPR and airline policy differ. Make rules configurable per market and reviewed by legal.
- **No idempotency.** Duplicate disruption messages or retries double-protect passengers or double-refund. Use natural keys and deduplicating consumers.
- **Synchronous notification in the protection path.** A slow SMS provider must not block seat holds. Publish events and notify asynchronously.
- **Using local or scheduled times in comparisons.** Compare UTC instants and use estimated departure times.
- **Splitting families or groups.** Process linked passengers together.
- **No agent queue.** Automation never solves 100% of cases; design the workbench and OPEN queue from day one.
- **Testing only with one flight.** Load-test with a hub-wide disruption: thousands of cases, contended inventory and consumer lag.

## Interview Questions

### Junior

1. **What does "protected" mean in airline rebooking?**
   A seat has been held for a disrupted passenger on an alternative flight before they confirm it, so others cannot take it. The passenger can still accept, change or refund.
2. **Why do we return 409 for accepting a case twice but 422 for protecting onto a flight in the wrong city?**
   409 means the request conflicts with the current state of the resource (the case is already CONFIRMED). 422 means the request is well-formed but breaks a business rule (wrong route).
3. **Why store departure times in UTC?**
   Flights cross time zones and daylight-saving changes. Comparing local times gives wrong windows and ordering; UTC instants are unambiguous, and local time is only for display.

### Mid-Level

1. **How do you stop two passengers being given the last seat on an alternative flight?**
   Make the hold atomic: optimistic locking with a version column (retry on conflict), or a conditional update such as `UPDATE ... SET seats = seats - 1 WHERE id = ? AND seats > 0` and check the row count. In production, the hold goes to the real inventory system, which has the same requirement.
2. **The operations system sends the same cancellation twice. What happens in your design?**
   The flight is already CANCELLED, so the second declaration is a 409 at the API; via Kafka the consumer should treat it as a no-op. Cases have a unique key on record locator plus original flight, so no duplicates or extra seat holds are created.
3. **Ticket reissue fails after the seat is held. What should the system do?**
   Keep the case PROTECTED with the seat held, retry the reissue (from an outbox or retry queue with backoff), alert if it keeps failing, and escalate to an agent. Do not tell the passenger they are confirmed until the ticket is valid.

### Senior / Architect

1. **Design re-accommodation for a hub closure that cancels 300 flights in an hour.**
   Key points: event-driven fan-out with Kafka partitioned by flight or passenger; priority ordering across the whole disruption, not per flight; local read model for candidates with authoritative holds in inventory; consumer-lag-based autoscaling; protecting downstream connections; partner (interline) capacity; agent queue sizing; degraded modes when PSS or ticketing are slow; metrics for time-to-protect.
2. **Greedy first-fit versus global optimisation for rebooking: trade-offs?**
   Greedy is simple, fast, explainable and works incrementally as disruptions arrive, but gives poor global outcomes (early passengers take seats later ones needed more). Optimisation (integer programming or heuristics) produces better total delay and cost but is harder to explain, slower, and must be re-run as the situation changes. Many airlines combine both: fast greedy protection first, then optimisation and re-protection in waves, with fairness rules as constraints.
3. **How would you make passenger-rights compliance configurable and auditable across EU, UK, US and Canadian markets?**
   Key points: a rules engine or versioned policy configuration keyed by jurisdiction, route and carrier; inputs such as cause code and delay at arrival; immutable decision records with rule version and inputs; legal sign-off on rule changes; tests with known scenarios; separating refund, care and compensation flows; reporting for regulators and complaint handling.

## Further Learning

- EU Regulation (EC) No 261/2004 and the UK's retained version (UK261)
- US Department of Transportation rules on refunds for cancelled and significantly changed flights
- Canada's Air Passenger Protection Regulations (APPR)
- IATA Resolutions and Recommended Practices on involuntary rerouting and Flight Interruption Manifests
- IATA Passenger Services Conference Resolutions Manual (PSCRM) and electronic ticketing standards
- Airline operations recovery and disruption management (operations research literature)
- Transactional outbox and idempotent consumer patterns
- Optimistic concurrency control in relational databases

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
