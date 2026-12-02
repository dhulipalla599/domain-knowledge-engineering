---
title: "Crew Scheduling"
domain: "Airline and Travel"
generated: '2026-12-02'
author: dhulipalla599
reviewer: naveenks720
example: examples/airline/crew-scheduling
---

# Crew Scheduling

> **Domain:** Airline and Travel · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 02, 2026

> **Runnable code:** [`examples/airline/crew-scheduling`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/crew-scheduling)

## Explain It Like I'm Five

Imagine a big family that has to take turns driving the car to lots of football matches and music lessons. Every grown-up can drive, but Grandpa can only drive the small car, and nobody is allowed to drive if they have not slept properly. Mum sits down with a calendar and writes who drives which trip, making sure nobody drives two trips at the same time and everybody gets a good night's sleep in between. Then she pins the calendar on the fridge and each person ticks their name to say "I've seen it". If someone gets sick on the day, she quickly finds another rested driver who can use that car.

Airline crew scheduling is that calendar: it decides which pilots and flight attendants work which flights, while obeying strict rules on qualifications, rest and working hours.

## Business Overview

Crew scheduling turns an airline's flight schedule into named duties for pilots and cabin crew. It usually runs in two big steps:

1. **Crew pairing** builds anonymous trips (pairings) that start and end at a crew base and cover every flight with the right number of crew, while minimising cost (hotel nights, deadheading, paid-but-unflown time).
2. **Crew rostering** assigns those pairings, plus reserve duties, training and days off, to individual crew members for a month or other roster period. Airlines use either **bidlines** (pre-built monthly lines crew bid for by seniority) or a **Preferential Bidding System (PBS)** where crew state preferences and an optimiser builds personal rosters. Many European airlines instead build **personalised rosters** with request systems.

After publication, **crew tracking** (day-of-operations control) keeps the roster legal and flyable through delays, sickness and aircraft swaps.

Why the business cares:

- **Cost:** crew is typically one of an airline's largest operating costs after fuel, so small improvements in pairing and roster efficiency are worth a lot of money.
- **Regulation and safety:** flight and duty time limitations (for example FAA 14 CFR Part 117 for US pilots, EASA ORO.FTL in Europe, and other national rules elsewhere) are legally binding. An illegal roster can ground a flight or lead to enforcement action.
- **Labour relations:** collective bargaining agreements add their own rules (pay guarantees, days off, seniority rights), often stricter than the regulator's. Breaking them triggers grievances and pay penalties.
- **Customer experience and reliability:** a flight without legal crew does not leave. Crew shortages are a common root cause of cancellations.
- **Crew wellbeing and retention:** fair, predictable rosters reduce fatigue and attrition.

In the value chain, crew scheduling sits after **network planning** and **fleet assignment** (which aircraft type flies which flight) and before **operations control** and **crew payroll**. It consumes the flight schedule and crew qualifications and feeds payroll, hotel and transport booking, training planning and the operations control centre.

## Real-World Example

**Skylark Airways** (fictional) operates A320 and B787 aircraft from its Bristol (BRS) base.

1. **Pairing build.** In early November, the pairing optimiser produces pairing `BRS-A320-103`: report 08:00 UTC on 11 December, fly BRS to Malaga and back twice, release 17:00 UTC, about 6h10m block time. It needs one captain and one first officer on the A320.
2. **Roster build.** Roster planner **Priya Nandakumar** runs the monthly optimiser. It proposes Captain **Amara Okafor** (A320-rated, based at BRS) for `BRS-A320-103`.
3. **Legality check.** Before the assignment is saved, the crew scheduling service checks Amara's existing roster. She already flies `BRS-A320-101`, releasing at 14:00 UTC on 10 December. The rest before 103 is 18 hours, above Skylark's 10-hour minimum. Her 28-day block total stays below 100 hours. Her type rating and base match. The assignment is saved as **PROPOSED** and a `crew.assignment.proposed` event is published.
4. **Bad suggestion caught.** Priya also tries to place Amara on `BRS-A320-102` (report 20:00 UTC on 10 December). The service rejects it: only 6 hours after 101 and 5 hours before 103. Priya picks another captain instead.
5. **Publication.** On 20 November the December roster is published. Amara's crew app shows the new duty and a `crew.assignment.published` event triggers hotel and transport booking for any night stops.
6. **Acknowledgement.** Amara opens the app and acknowledges the duty. The record changes to **ACKNOWLEDGED**, which the airline keeps as evidence she was informed.
7. **Day of operations.** On 11 December a 3-hour delay on the first sector would push Amara's flight duty period past her limit. Crew controller **Jonas Weber** removes her from the last two sectors (`crew.assignment.removed` with reason "FDP exceedance") and calls out a reserve captain who passes the same legality check.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Crew planner / roster planner | Fast, optimised, legal rosters that cover every flight | Uncovered flights, late roster publication, hidden illegalities |
| Crew controller (day of operations) | Instant legality checks and reserve options during disruption | Cancelling a flight because no legal crew can be found |
| Pilots and cabin crew | Predictable, fair rosters that respect preferences and rest | Fatigue, last-minute changes, unfair seniority handling |
| Crew union / labour representatives | Contract rules applied exactly and transparently | Silent rule breaches, pay losses, unfair distribution of trips |
| Safety and compliance office | Provable compliance with flight and duty time limits | Regulator findings, fatigue-related incidents |
| Aviation regulator | Records showing limits were respected | Fatigued crew operating flights |
| Finance and crew payroll | Accurate duty and block hours for pay and cost | Overpayment, underpayment, unbudgeted overtime |
| Crew hotel and transport team | Early, accurate night-stop and positioning info | Crew stranded without a room or ride |

## Use Case Diagram

```mermaid
flowchart LR
    planner["👤 Crew planner"]
    controller["👤 Crew controller"]
    crew["👤 Pilot or cabin crew"]
    compliance["👤 Compliance officer"]
    payroll["👤 Crew payroll"]
    subgraph CSS["Crew Scheduling System"]
        uc1(["Build crew pairings"])
        uc2(["Assign crew to pairing"])
        uc3(["Check crew legality"])
        uc4(["Publish roster"])
        uc5(["Acknowledge duty"])
        uc6(["Reassign during disruption"])
        uc7(["Call out reserve crew"])
        uc8(["Audit duty and rest history"])
        uc9(["Export duty hours for pay"])
    end
    planner --> uc1
    planner --> uc2
    planner --> uc4
    crew --> uc5
    controller --> uc6
    compliance --> uc8
    payroll --> uc9
    uc2 -.->|include| uc3
    uc6 -.->|include| uc3
    uc7 -.->|extend| uc6
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Build crew pairings | Crew planner | Cover every flight with base-to-base trips | Pairings stored for the roster period |
| Assign crew to pairing | Crew planner | Put a named crew member on a pairing | Legal assignment saved as PROPOSED |
| Check crew legality | System (included) | Prove the assignment obeys rules | Empty list of violations |
| Publish roster | Crew planner | Make the roster official and visible | Assignments PUBLISHED, crew notified |
| Acknowledge duty | Pilot or cabin crew | Confirm they have seen the duty | Assignment ACKNOWLEDGED |
| Reassign during disruption | Crew controller | Keep flights crewed when plans break | Illegal or unavailable crew replaced |
| Call out reserve crew | Crew controller | Use standby crew for an open position | Reserve assigned and notified |
| Audit duty and rest history | Compliance officer | Show the regulator limits were respected | Report of duties, rest and changes |
| Export duty hours for pay | Crew payroll | Pay crew correctly | Duty and block hours delivered to payroll |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Pairing (trip) | A sequence of flights for one crew position that starts and ends at the same crew base, possibly over several days |
| Roster / line | A crew member's schedule for a roster period: pairings, reserve, training and days off |
| Crew base (domicile) | The airport where a crew member lives and starts and ends duties |
| Report / release time | When the crew member must report for duty and when duty ends |
| Block time | Time from the aircraft moving off the gate to arriving at the gate; the usual measure of flight time |
| Flight Duty Period (FDP) | Duty from report until the last flight's arrival, limited by regulation depending on start time and sectors |
| Rest period | Required time off between duties, set by regulation and labour contract |
| Legality | Whether an assignment obeys all regulatory and contractual rules |
| Deadhead (positioning) | Crew travelling as passengers to start or finish a duty somewhere else |
| Reserve (standby) | Crew on call to replace others during disruption |
| Type rating | The pilot qualification to fly a specific aircraft type |
| PBS / bidlines | Two ways to assign rosters by seniority: preference-based optimisation or bidding on pre-built lines |

## Process Flow

The schedule arrives from network planning. Pairings are optimised to cover every flight. Rostering assigns pairings, reserve and days off to people, running a legality check for every assignment. The roster is published, crew acknowledge their duties, and then day-of-operations crew control repairs the roster as disruption happens, always re-running legality before a change is accepted. Finally actual duty times flow to payroll and compliance records.

```mermaid
flowchart TD
    A["Flight schedule and fleet assignment"] --> B["Build pairings"]
    B --> C{"All flights covered?"}
    C -- No --> B
    C -- Yes --> D["Assign crew to pairings"]
    D --> E{"Legality check passes?"}
    E -- No --> F["Reject and pick other crew"]
    F --> D
    E -- Yes --> G["Assignment PROPOSED"]
    G --> H["Publish roster"]
    H --> I["Crew notified"]
    I --> J{"Acknowledged in time?"}
    J -- No --> K["Escalate to crew control"]
    K --> J
    J -- Yes --> L["Assignment ACKNOWLEDGED"]
    L --> M{"Disruption on day of ops?"}
    M -- No --> N["Duty flown, hours to payroll"]
    M -- Yes --> O["Remove crew from pairing"]
    O --> P["Find reserve crew"]
    P --> E
```

```mermaid
sequenceDiagram
    actor Planner as Crew planner
    participant UI as Planner UI
    participant CSS as Crew Scheduling Service
    participant DB as Roster DB
    participant Bus as Kafka
    participant App as Crew App
    actor Crew as Pilot
    Planner->>UI: Assign Amara to BRS-A320-103
    UI->>CSS: POST /api/assignments
    CSS->>DB: Lock crew row, load roster
    CSS->>CSS: Check legality
    CSS->>DB: Save PROPOSED assignment
    CSS->>Bus: crew.assignment.proposed
    CSS-->>UI: 201 Created
    Planner->>UI: Publish roster
    UI->>CSS: POST /api/assignments/id/publish
    CSS->>Bus: crew.assignment.published
    Bus->>App: Notify crew
    App->>Crew: New duty BRS-A320-103
    Crew->>App: Acknowledge
    App->>CSS: POST /api/assignments/id/acknowledge
    CSS->>Bus: crew.assignment.acknowledged
```

## Business Rules and Edge Cases

- **Limits differ by country, crew type and contract.** FAA Part 117 applies to pilots in US Part 121 passenger operations, while cabin crew and cargo operations have different rules. EASA ORO.FTL limits apply in Europe and allow approved airline-specific schemes. Labour agreements add stricter rules on top. Never hard-code one universal rule. Version rule sets and record which version approved each assignment.
- **Minimum rest is not a single number.** Rest can depend on the length of the previous duty, whether the crew member is at home base, time-zone changes and night duties. The example uses a flat 10 hours only for teaching.
- **Rolling windows, not calendar months.** Flight-time and duty limits are usually counted over rolling periods (for example 28 days, 672 hours or 365 days). Calendar-month sums let illegal rosters slip through at month boundaries.
- **Time zones and UTC.** Store every time in UTC. Local times drive some rules (for example window of circadian low and duty start times), so keep the airport's time zone too and convert carefully across daylight-saving changes.
- **Planned versus actual.** Legality is checked on planned times at rostering and re-checked on actual and forecast times on the day. A delay can turn a legal duty illegal mid-trip. Some regimes allow a commander's discretion extension with reporting.
- **Concurrency.** Two planners or an optimiser and a controller can assign the same crew member at the same moment. Each check passes alone but together they break rest rules. Serialise per crew member (row lock or per-crew queue) or re-check inside the transaction.
- **Idempotency.** Retried assignment calls must not create duplicate assignments. Treat crew + pairing as a natural key.
- **Partial failure.** An assignment saved in the database but whose event never reached Kafka leaves hotels unbooked and crew uninformed. Use a transactional outbox.
- **Qualification expiry.** Type ratings, recurrent training, medical certificates and passports expire. An assignment legal today can become illegal before the flight date, so re-check when qualifications change.
- **Pay effects.** Removing or changing a published duty can trigger pay protection under the labour contract. Changes must carry a reason code.
- **Acknowledgement.** Some airlines and contracts require crew to acknowledge changes within a time limit or before a duty can be changed again. Track acknowledgement explicitly.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Crew member and qualifications | Crew Profile Service | `crew_member`, `crew_qualification` | `crew.qualification.changed` |
| Pairing build | Pairing Optimiser (batch) | `pairing`, `pairing_leg` | `crew.pairing.published` |
| Assign crew to pairing | Crew Scheduling Service | `crew_assignment` | `crew.assignment.proposed` |
| Legality check | Legality Engine (in Crew Scheduling Service) | `rule_set` version, roster snapshot | none (synchronous) |
| Publish roster | Crew Scheduling Service | `crew_assignment` (PUBLISHED) | `crew.assignment.published` |
| Crew acknowledgement | Crew App backend | `crew_assignment` (ACKNOWLEDGED) | `crew.assignment.acknowledged` |
| Disruption reassignment | Crew Control UI + Crew Scheduling Service | `crew_assignment` (REMOVED + new) | `crew.assignment.removed`, `crew.assignment.proposed` |
| Hotel and transport booking | Crew Logistics Service | `hotel_booking` | consumes `crew.assignment.published` |
| Pay and compliance records | Payroll Export, Compliance Reporting | `duty_record` | consumes all `crew.assignment.*` |

## Architecture

```mermaid
flowchart LR
    plannerUI["Planner and Crew Control UI (React)"]
    crewApp["Crew Mobile App"]
    gw["API Gateway / ALB"]
    sched["Crew Scheduling Service"]
    profile["Crew Profile Service"]
    optim["Pairing and Roster Optimiser"]
    logistics["Crew Logistics Service"]
    notify["Crew Notification Service"]
    db[("PostgreSQL roster DB")]
    kafka{{"Kafka topics crew.assignment.*"}}
    ops["Flight Ops System (external)"]
    hr["HR and Training System (external)"]
    payroll["Payroll (external)"]
    plannerUI --> gw
    crewApp --> gw
    gw --> sched
    gw --> profile
    optim -->|"proposed assignments"| sched
    sched --> db
    sched -->|"qualifications"| profile
    hr --> profile
    ops -->|"schedule and actual times"| sched
    sched --> kafka
    kafka --> logistics
    kafka --> notify
    kafka --> payroll
    notify --> crewApp
```

- **Crew Scheduling Service** owns assignments and the legality check. Legality must run in the same transaction as the write, otherwise two writers can both pass it, so they live together.
- **Crew Profile Service** owns people and qualifications because HR and training systems update them on a different rhythm. The scheduler reads a snapshot and reacts to `crew.qualification.changed`.
- **Optimiser** is a batch, CPU-heavy workload (often a commercial solver). It only *proposes*; the scheduling service is the single legality gate, so optimiser bugs cannot publish illegal rosters.
- **Logistics, notification and payroll** are downstream consumers. Kafka decouples them so a slow hotel system cannot block roster publication.

## Data Model

```sql
CREATE TABLE crew_member (
    id              VARCHAR(20) PRIMARY KEY,           -- employee number
    full_name       VARCHAR(200) NOT NULL,
    crew_rank       VARCHAR(20)  NOT NULL CHECK (crew_rank IN ('CAPTAIN','FIRST_OFFICER','CABIN_CREW')),
    base            CHAR(3)      NOT NULL,
    seniority_no    INTEGER
);

CREATE TABLE crew_qualification (
    crew_member_id  VARCHAR(20) NOT NULL REFERENCES crew_member(id),
    qualification   VARCHAR(40) NOT NULL,              -- e.g. TYPE_A320, MEDICAL_CLASS1
    valid_from      DATE        NOT NULL,
    valid_to        DATE        NOT NULL,
    PRIMARY KEY (crew_member_id, qualification, valid_from)
);

CREATE TABLE pairing (
    code            VARCHAR(30) PRIMARY KEY,
    base            CHAR(3)     NOT NULL,
    aircraft_type   VARCHAR(10) NOT NULL,
    required_rank   VARCHAR(20) NOT NULL,
    report_time     TIMESTAMPTZ NOT NULL,
    release_time    TIMESTAMPTZ NOT NULL,
    block_minutes   INTEGER     NOT NULL CHECK (block_minutes >= 0),
    CHECK (release_time > report_time)
);

CREATE TABLE crew_assignment (
    id              UUID PRIMARY KEY,
    crew_member_id  VARCHAR(20) NOT NULL REFERENCES crew_member(id),
    pairing_code    VARCHAR(30) NOT NULL REFERENCES pairing(code),
    status          VARCHAR(20) NOT NULL CHECK (status IN ('PROPOSED','PUBLISHED','ACKNOWLEDGED','REMOVED')),
    rule_set_version VARCHAR(20) NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    version         BIGINT      NOT NULL DEFAULT 0
);
-- one active assignment per crew member and pairing (idempotency)
CREATE UNIQUE INDEX ux_assignment_active
    ON crew_assignment (crew_member_id, pairing_code) WHERE status <> 'REMOVED';

CREATE TABLE outbox_event (
    id              UUID PRIMARY KEY,
    topic           VARCHAR(100) NOT NULL,
    event_key       VARCHAR(100) NOT NULL,             -- crew_member_id, keeps per-crew ordering
    payload         JSONB        NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at    TIMESTAMPTZ
);
```

```mermaid
erDiagram
    CREW_MEMBER ||--o{ CREW_QUALIFICATION : holds
    CREW_MEMBER ||--o{ CREW_ASSIGNMENT : "is assigned"
    PAIRING ||--o{ CREW_ASSIGNMENT : "is staffed by"
    CREW_ASSIGNMENT ||--o{ OUTBOX_EVENT : emits
    CREW_MEMBER {
        string id PK
        string full_name
        string crew_rank
        string base
    }
    CREW_QUALIFICATION {
        string crew_member_id FK
        string qualification
        date valid_to
    }
    PAIRING {
        string code PK
        string aircraft_type
        string required_rank
        timestamp report_time
        timestamp release_time
        int block_minutes
    }
    CREW_ASSIGNMENT {
        uuid id PK
        string crew_member_id FK
        string pairing_code FK
        string status
        bigint version
    }
    OUTBOX_EVENT {
        uuid id PK
        string topic
        string event_key
        jsonb payload
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/assignments` | Assign a crew member to a pairing after a legality check |
| POST | `/api/assignments/{id}/publish` | Publish a proposed assignment to the crew member |
| POST | `/api/assignments/{id}/acknowledge` | Crew member acknowledges a published duty |
| DELETE | `/api/assignments/{id}?reason=...` | Remove a crew member from a pairing with a reason |
| GET | `/api/crew/{crewId}/roster` | Active roster for one crew member |

Example: `POST /api/assignments`

```json
{ "crewId": "CPT-1001", "pairingCode": "BRS-A320-103" }
```

Response `201 Created`:

```json
{
  "id": "5cedf891-39c1-48c4-848a-615cdca4cb7b",
  "crewId": "CPT-1001",
  "pairingCode": "BRS-A320-103",
  "aircraftType": "A320",
  "reportTime": "2026-12-11T08:00:00Z",
  "releaseTime": "2026-12-11T17:00:00Z",
  "status": "PROPOSED"
}
```

An illegal assignment returns `422 Unprocessable Entity` as `application/problem+json` with a `violations` array, so the UI can show every reason at once.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `crew.assignment.proposed` | Crew Scheduling Service | Planner UI (live updates), audit | assignmentId, crewId, pairingCode, occurredAt |
| `crew.assignment.published` | Crew Scheduling Service | Notification, Crew Logistics, Payroll | assignmentId, crewId, pairingCode, occurredAt |
| `crew.assignment.acknowledged` | Crew Scheduling Service | Compliance reporting, Crew Control | assignmentId, crewId, pairingCode, occurredAt |
| `crew.assignment.removed` | Crew Scheduling Service | Notification, Logistics (cancel hotel), Payroll (pay protection) | assignmentId, crewId, pairingCode, reason, occurredAt |
| `crew.qualification.changed` | Crew Profile Service | Crew Scheduling Service (re-check legality) | crewId, qualification, validTo |

- **Ordering:** key every `crew.assignment.*` message by `crewId` so one crew member's changes arrive in order on one partition. A `removed` overtaking a `published` would leave a hotel booked for a duty that no longer exists.
- **Idempotency:** consumers deduplicate on `assignmentId` + event type (or an event id) because the outbox relay delivers at least once.
- **Outbox:** write the event row in the same database transaction as the assignment, then relay to Kafka. Never publish to Kafka directly inside the request transaction.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3). The Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses Express with TypeScript, showing the same logic, names and rules.

The legality rule, from [`LegalityRules.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/crew-scheduling/src/main/java/com/dke/airline/crew_scheduling/service/LegalityRules.java):

=== "Java"

    ```java
    /** Returns every violation found; an empty list means the assignment is legal. */
    public List<String> check(CrewMember crew, Pairing candidate, List<Pairing> rostered) {
        List<String> violations = new ArrayList<>();

        if (crew.getCrewRank() != candidate.getRequiredRank()
                || !crew.getQualifiedType().equals(candidate.getAircraftType())) {
            violations.add("NOT_QUALIFIED: " + crew.getCrewRank() + " on " + crew.getQualifiedType()
                    + " cannot fly " + candidate.getRequiredRank() + " on " + candidate.getAircraftType());
        }
        if (!crew.getBase().equals(candidate.getBase())) {
            violations.add("BASE_MISMATCH: crew based at " + crew.getBase()
                    + ", pairing starts at " + candidate.getBase());
        }

        for (Pairing other : rostered) {
            Duration gap = gapBetween(other, candidate);
            if (gap.isNegative()) {
                violations.add("OVERLAP: pairing overlaps " + other.getCode());
            } else if (gap.compareTo(MIN_REST) < 0) {
                violations.add("MIN_REST: only " + gap.toHours() + "h rest next to " + other.getCode()
                        + ", minimum is " + MIN_REST.toHours() + "h");
            }
        }

        Instant windowStart = candidate.getReleaseTime().minus(ROLLING_WINDOW);
        long blockInWindow = candidate.getBlockMinutes() + rostered.stream()
                .filter(p -> p.getReportTime().isAfter(windowStart)
                        && p.getReportTime().isBefore(candidate.getReleaseTime()))
                .mapToLong(Pairing::getBlockMinutes)
                .sum();
        if (blockInWindow > MAX_BLOCK_IN_WINDOW.toMinutes()) {
            violations.add("FLIGHT_TIME_LIMIT: " + blockInWindow / 60 + "h block in 28 days exceeds "
                    + MAX_BLOCK_IN_WINDOW.toHours() + "h");
        }
        return violations;
    }

    /** Rest between two duties; negative when they overlap. */
    private static Duration gapBetween(Pairing a, Pairing b) {
        return a.getReleaseTime().isAfter(b.getReportTime())
                ? Duration.between(b.getReleaseTime(), a.getReportTime())
                : Duration.between(a.getReleaseTime(), b.getReportTime());
    }
    ```

=== "Python"

    ```python
    from dataclasses import dataclass
    from datetime import datetime, timedelta

    MIN_REST = timedelta(hours=10)
    MAX_BLOCK_IN_WINDOW = timedelta(hours=100)
    ROLLING_WINDOW = timedelta(days=28)


    class LegalityRules:
        """Returns every violation found; an empty list means the assignment is legal."""

        def check(self, crew: "CrewMember", candidate: "Pairing", rostered: list["Pairing"]) -> list[str]:
            violations: list[str] = []
            if crew.crew_rank != candidate.required_rank or crew.qualified_type != candidate.aircraft_type:
                violations.append(f"NOT_QUALIFIED: {crew.crew_rank} on {crew.qualified_type} "
                                  f"cannot fly {candidate.required_rank} on {candidate.aircraft_type}")
            if crew.base != candidate.base:
                violations.append(f"BASE_MISMATCH: crew based at {crew.base}, pairing starts at {candidate.base}")

            for other in rostered:
                gap = _gap_between(other, candidate)
                if gap < timedelta(0):
                    violations.append(f"OVERLAP: pairing overlaps {other.code}")
                elif gap < MIN_REST:
                    violations.append(f"MIN_REST: only {int(gap.total_seconds() // 3600)}h rest next to "
                                      f"{other.code}, minimum is 10h")

            window_start = candidate.release_time - ROLLING_WINDOW
            block_in_window = candidate.block_minutes + sum(
                p.block_minutes for p in rostered
                if window_start < p.report_time < candidate.release_time)
            if block_in_window > MAX_BLOCK_IN_WINDOW.total_seconds() // 60:
                violations.append(f"FLIGHT_TIME_LIMIT: {block_in_window // 60}h block in 28 days exceeds 100h")
            return violations


    def _gap_between(a: "Pairing", b: "Pairing") -> timedelta:
        """Rest between two duties; negative when they overlap."""
        if a.release_time > b.report_time:
            return a.report_time - b.release_time
        return b.report_time - a.release_time
    ```

=== "Node.js"

    ```typescript
    const HOUR = 3_600_000;
    const MIN_REST_MS = 10 * HOUR;
    const MAX_BLOCK_IN_WINDOW_MIN = 100 * 60;
    const ROLLING_WINDOW_MS = 28 * 24 * HOUR;

    export class LegalityRules {
      /** Returns every violation found; an empty list means the assignment is legal. */
      check(crew: CrewMember, candidate: Pairing, rostered: Pairing[]): string[] {
        const violations: string[] = [];
        if (crew.crewRank !== candidate.requiredRank || crew.qualifiedType !== candidate.aircraftType) {
          violations.push(`NOT_QUALIFIED: ${crew.crewRank} on ${crew.qualifiedType} ` +
            `cannot fly ${candidate.requiredRank} on ${candidate.aircraftType}`);
        }
        if (crew.base !== candidate.base) {
          violations.push(`BASE_MISMATCH: crew based at ${crew.base}, pairing starts at ${candidate.base}`);
        }

        for (const other of rostered) {
          const gap = gapBetween(other, candidate);
          if (gap < 0) {
            violations.push(`OVERLAP: pairing overlaps ${other.code}`);
          } else if (gap < MIN_REST_MS) {
            violations.push(`MIN_REST: only ${Math.floor(gap / HOUR)}h rest next to ${other.code}, minimum is 10h`);
          }
        }

        const windowStart = candidate.releaseTime.getTime() - ROLLING_WINDOW_MS;
        const blockInWindow = candidate.blockMinutes + rostered
          .filter(p => p.reportTime.getTime() > windowStart && p.reportTime < candidate.releaseTime)
          .reduce((sum, p) => sum + p.blockMinutes, 0);
        if (blockInWindow > MAX_BLOCK_IN_WINDOW_MIN) {
          violations.push(`FLIGHT_TIME_LIMIT: ${Math.floor(blockInWindow / 60)}h block in 28 days exceeds 100h`);
        }
        return violations;
      }
    }

    /** Rest between two duties in ms; negative when they overlap. */
    function gapBetween(a: Pairing, b: Pairing): number {
      return a.releaseTime > b.reportTime
        ? a.reportTime.getTime() - b.releaseTime.getTime()
        : b.reportTime.getTime() - a.releaseTime.getTime();
    }
    ```

The service method and controller endpoint that call it, from [`CrewScheduleService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/crew-scheduling/src/main/java/com/dke/airline/crew_scheduling/service/CrewScheduleService.java) and [`CrewScheduleController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/crew-scheduling/src/main/java/com/dke/airline/crew_scheduling/api/CrewScheduleController.java):

=== "Java"

    ```java
    /** Assigns a crew member to a pairing if, and only if, the result is legal. Idempotent per crew + pairing. */
    @Transactional
    public CrewAssignment assign(String crewId, String pairingCode) {
        CrewMember member = crew.findByIdForUpdate(crewId)
                .orElseThrow(() -> new NotFoundException("Crew member " + crewId + " not found"));
        Pairing pairing = pairings.findById(pairingCode)
                .orElseThrow(() -> new NotFoundException("Pairing " + pairingCode + " not found"));

        List<CrewAssignment> roster = assignments.findRoster(crewId, AssignmentStatus.REMOVED);
        Optional<CrewAssignment> existing = roster.stream()
                .filter(a -> a.getPairing().getCode().equals(pairingCode))
                .findFirst();
        if (existing.isPresent()) {
            return existing.get();
        }

        List<String> violations = legality.check(member, pairing,
                roster.stream().map(CrewAssignment::getPairing).toList());
        if (!violations.isEmpty()) {
            throw new RuleViolationException(RuleViolationException.Kind.LEGALITY, violations);
        }

        Instant now = clock.instant();
        CrewAssignment saved = assignments.save(new CrewAssignment(member, pairing, now));
        events.publishEvent(new CrewEvents.AssignmentProposed(saved.getId(), crewId, pairingCode, now));
        return saved;
    }

    @PostMapping("/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse assign(@Valid @RequestBody AssignRequest request) {
        return AssignmentResponse.from(service.assign(request.crewId(), request.pairingCode()));
    }
    ```

=== "Python"

    ```python
    from datetime import datetime

    from fastapi import APIRouter, Depends, HTTPException
    from pydantic import BaseModel
    from sqlalchemy import select
    from sqlalchemy.orm import Session

    router = APIRouter(prefix="/api")


    class AssignRequest(BaseModel):
        crewId: str
        pairingCode: str


    class CrewScheduleService:
        def __init__(self, db: Session, legality: LegalityRules, events: EventPublisher, clock=datetime.utcnow):
            self.db, self.legality, self.events, self.clock = db, legality, events, clock

        def assign(self, crew_id: str, pairing_code: str) -> CrewAssignment:
            """Assigns a crew member to a pairing if, and only if, the result is legal. Idempotent per crew + pairing."""
            with self.db.begin():
                member = self.db.execute(
                    select(CrewMember).where(CrewMember.id == crew_id).with_for_update()).scalar_one_or_none()
                if member is None:
                    raise NotFoundError(f"Crew member {crew_id} not found")
                pairing = self.db.get(Pairing, pairing_code)
                if pairing is None:
                    raise NotFoundError(f"Pairing {pairing_code} not found")

                roster = self.db.scalars(select(CrewAssignment).where(
                    CrewAssignment.crew_member_id == crew_id,
                    CrewAssignment.status != AssignmentStatus.REMOVED)).all()
                existing = next((a for a in roster if a.pairing_code == pairing_code), None)
                if existing:
                    return existing

                violations = self.legality.check(member, pairing, [a.pairing for a in roster])
                if violations:
                    raise RuleViolation(kind="LEGALITY", violations=violations)

                now = self.clock()
                saved = CrewAssignment(crew_member=member, pairing=pairing,
                                       status=AssignmentStatus.PROPOSED, updated_at=now)
                self.db.add(saved)
                self.db.flush()
                self.events.publish(AssignmentProposed(saved.id, crew_id, pairing_code, now))
                return saved


    @router.post("/assignments", status_code=201, response_model=AssignmentResponse)
    def assign(request: AssignRequest, service: CrewScheduleService = Depends(get_service)):
        try:
            return AssignmentResponse.from_entity(service.assign(request.crewId, request.pairingCode))
        except RuleViolation as e:
            raise HTTPException(status_code=422, detail={"violations": e.violations})
    ```

=== "Node.js"

    ```typescript
    import express, { Request, Response, NextFunction } from "express";

    export class CrewScheduleService {
      constructor(private db: Db, private legality: LegalityRules,
                  private events: EventPublisher, private clock = () => new Date()) {}

      /** Assigns a crew member to a pairing if, and only if, the result is legal. Idempotent per crew + pairing. */
      async assign(crewId: string, pairingCode: string): Promise<CrewAssignment> {
        return this.db.transaction(async tx => {
          const member = await tx.crewMembers.findByIdForUpdate(crewId);
          if (!member) throw new NotFoundError(`Crew member ${crewId} not found`);
          const pairing = await tx.pairings.findById(pairingCode);
          if (!pairing) throw new NotFoundError(`Pairing ${pairingCode} not found`);

          const roster = await tx.assignments.findRoster(crewId, "REMOVED");
          const existing = roster.find(a => a.pairing.code === pairingCode);
          if (existing) return existing;

          const violations = this.legality.check(member, pairing, roster.map(a => a.pairing));
          if (violations.length > 0) throw new RuleViolationError("LEGALITY", violations);

          const now = this.clock();
          const saved = await tx.assignments.insert({ crewMember: member, pairing, status: "PROPOSED", updatedAt: now });
          this.events.publish({ type: "AssignmentProposed", assignmentId: saved.id, crewId, pairingCode, occurredAt: now });
          return saved;
        });
      }
    }

    export const router = express.Router();

    router.post("/api/assignments", async (req: Request, res: Response, next: NextFunction) => {
      try {
        const { crewId, pairingCode } = req.body as { crewId?: string; pairingCode?: string };
        if (!crewId || !pairingCode) return res.status(400).json({ detail: "crewId and pairingCode are required" });
        const saved = await service.assign(crewId, pairingCode);
        res.status(201).json(AssignmentResponse.from(saved));
      } catch (err) {
        next(err); // error middleware maps RuleViolationError to 422/409 problem+json
      }
    });
    ```

Full source: [`examples/airline/crew-scheduling`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/crew-scheduling).

## Frontend Screen

The crew planner's assignment panel: pick a crew member and pairing, see the roster, and get every legality violation explained.

```tsx
import { useEffect, useState } from "react";

type Assignment = {
  id: string; crewId: string; pairingCode: string; aircraftType: string;
  reportTime: string; releaseTime: string;
  status: "PROPOSED" | "PUBLISHED" | "ACKNOWLEDGED" | "REMOVED";
};

const fmt = (iso: string) =>
  new Date(iso).toLocaleString("en-GB", { timeZone: "UTC", dateStyle: "short", timeStyle: "short" }) + "Z";

export function CrewAssignmentPanel({ crewId }: { crewId: string }) {
  const [roster, setRoster] = useState<Assignment[]>([]);
  const [pairingCode, setPairingCode] = useState("");
  const [violations, setViolations] = useState<string[]>([]);
  const [busy, setBusy] = useState(false);

  const load = () =>
    fetch(`/api/crew/${encodeURIComponent(crewId)}/roster`).then(r => r.json()).then(setRoster);

  useEffect(() => { load(); }, [crewId]);

  async function assign() {
    setBusy(true);
    setViolations([]);
    const res = await fetch("/api/assignments", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ crewId, pairingCode }),
    });
    if (res.ok) {
      setPairingCode("");
      await load();
    } else {
      const problem = await res.json();
      setViolations(problem.violations ?? [problem.detail]);
    }
    setBusy(false);
  }

  async function publish(id: string) {
    await fetch(`/api/assignments/${id}/publish`, { method: "POST" });
    await load();
  }

  return (
    <section aria-labelledby="roster-title">
      <h2 id="roster-title">Roster for {crewId}</h2>
      <table>
        <thead><tr><th>Pairing</th><th>Type</th><th>Report (UTC)</th><th>Release (UTC)</th><th>Status</th><th /></tr></thead>
        <tbody>
          {roster.map(a => (
            <tr key={a.id}>
              <td>{a.pairingCode}</td><td>{a.aircraftType}</td>
              <td>{fmt(a.reportTime)}</td><td>{fmt(a.releaseTime)}</td><td>{a.status}</td>
              <td>{a.status === "PROPOSED" && <button onClick={() => publish(a.id)}>Publish</button>}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <label>
        Pairing code
        <input value={pairingCode} onChange={e => setPairingCode(e.target.value.trim())} />
      </label>
      <button disabled={busy || !pairingCode} onClick={assign}>Check and assign</button>

      {violations.length > 0 && (
        <div role="alert">
          <strong>Not legal:</strong>
          <ul>{violations.map(v => <li key={v}>{v}</li>)}</ul>
        </div>
      )}
    </section>
  );
}
```

## Cloud Deployment

Main AWS services:

- **Amazon EKS** runs the Crew Scheduling, Crew Profile, Logistics and Notification services as separate deployments across at least two Availability Zones (three is common for this tier).
- **Amazon Aurora PostgreSQL** (or RDS for PostgreSQL) Multi-AZ stores rosters, with a read replica for reporting and payroll exports.
- **Amazon MSK** hosts the `crew.assignment.*` topics; an outbox relay (for example Debezium on MSK Connect, or a small poller) publishes from the `outbox_event` table.
- **AWS Batch or a separate EKS node group** with compute-optimised instances runs the pairing and roster optimiser, which is bursty and CPU-heavy.
- **Amazon Cognito or the airline's identity provider** via OIDC for planners, controllers and crew; **AWS Secrets Manager** for database credentials; **AWS KMS** for encryption at rest.
- **Amazon CloudWatch** receives OpenTelemetry metrics, traces and logs via the AWS Distro for OpenTelemetry (ADOT) collector.

Terraform for the roster database, the most important stateful resource:

```hcl
resource "aws_rds_cluster" "roster" {
  cluster_identifier              = "crew-roster"
  engine                          = "aurora-postgresql"
  engine_version                  = "16.4"
  database_name                   = "crew"
  master_username                 = "crew_admin"
  manage_master_user_password     = true            # password kept in Secrets Manager
  storage_encrypted               = true
  kms_key_id                      = aws_kms_key.crew.arn
  backup_retention_period         = 35
  deletion_protection             = true
  db_subnet_group_name            = aws_db_subnet_group.private.name
  vpc_security_group_ids          = [aws_security_group.roster_db.id]
  enabled_cloudwatch_logs_exports = ["postgresql"]
}

resource "aws_rds_cluster_instance" "roster" {
  count              = 2                              # writer + reader in different AZs
  identifier         = "crew-roster-${count.index}"
  cluster_identifier = aws_rds_cluster.roster.id
  instance_class     = "db.r6g.large"
  engine             = aws_rds_cluster.roster.engine
}
```

Notes:

- **Security:** crew data is personal data (home base, medical validity, sometimes contact details), so apply least-privilege IAM roles for service accounts (IRSA or EKS Pod Identity), private subnets, TLS everywhere and field-level access rules (planners do not need medical details, only "valid until").
- **Scaling:** the scheduling API scales horizontally with a Horizontal Pod Autoscaler on CPU and request rate. Per-crew row locks keep correctness when replicas scale. Roster publication spikes happen once per period and during disruption; size MSK partitions for those peaks.
- **Observability:** trace each assignment from UI to database to Kafka with OpenTelemetry. Publish business metrics to CloudWatch: legality rejections by rule code, open (uncovered) positions, acknowledgement lag, outbox backlog. Alarm on outbox backlog and on uncovered positions within 24 hours of departure.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | Crew control works 24/7; outage during disruption can cancel flights | Multi-AZ EKS and Aurora, stateless services, read-only roster cache in the crew app so crew still see duties offline |
| Latency | Legality check returns in well under a second so controllers can try alternatives quickly | Check runs in memory on one crew member's roster window; indexes on `(crew_member_id, status)` |
| Consistency | No two concurrent writes may together break a rule | Pessimistic lock per crew member inside the transaction, optimistic `@Version` on assignments, unique active index |
| Audit | Every change traceable: who, when, why, under which rule-set version | Immutable event stream, reason codes on removal, rule-set version stored per assignment, long retention |
| Compliance | Records available for the regulator for the period the local rules require | Retention policies on Aurora snapshots and archived events; retention period configured per jurisdiction |
| Privacy | Personal and medical data protected | Encryption at rest and in transit, role-based field access, data minimisation in events (ids, not health data) |
| Correctness of rules | Rule changes do not silently alter old decisions | Versioned rule sets, regression suite with known legal and illegal rosters, shadow-run new rules before switching |

## Runnable Example

The example is a small Spring Boot 3 service for the fictional Skylark Airways. It assigns crew members to pairings through a legality check (type rating and rank, home base, overlap, 10-hour minimum rest, 100 block hours in a rolling 28 days), models the assignment lifecycle `PROPOSED -> PUBLISHED -> ACKNOWLEDGED` or `REMOVED`, locks the crew member row so concurrent assignments cannot both pass, and publishes domain events named after the Kafka topics to an in-process listener that notifies crew through a stub gateway. For brevity it checks only the 28-day window ending at the new pairing's release; production engines check every window the new duty touches. It runs on H2 with seeded crew and pairings and needs no external services.

Source: [`examples/airline/crew-scheduling`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/crew-scheduling)

```bash
cd examples/airline/crew-scheduling
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit + API tests
```

Happy path: captain `CPT-1001` already flies `BRS-A320-101` (10 Dec 05:00-14:00 UTC); `BRS-A320-103` reports 18 hours later.

```bash
curl -s -X POST localhost:8080/api/assignments -H 'Content-Type: application/json' \
  -d '{"crewId":"CPT-1001","pairingCode":"BRS-A320-103"}'
```

```json
{"id":"5cedf891-39c1-48c4-848a-615cdca4cb7b","crewId":"CPT-1001","pairingCode":"BRS-A320-103","aircraftType":"A320",
 "reportTime":"2026-12-11T08:00:00Z","releaseTime":"2026-12-11T17:00:00Z","status":"PROPOSED"}
```

HTTP 201 (the id differs on each run). Rule violation: an A320 captain on a B787 pairing.

```bash
curl -s -X POST localhost:8080/api/assignments -H 'Content-Type: application/json' \
  -d '{"crewId":"CPT-1001","pairingCode":"BRS-B787-201"}'
```

```json
{"type":"about:blank","title":"Assignment is not legal","status":422,
 "detail":"NOT_QUALIFIED: CAPTAIN on A320 cannot fly CAPTAIN on B787","instance":"/api/assignments",
 "violations":["NOT_QUALIFIED: CAPTAIN on A320 cannot fly CAPTAIN on B787"]}
```

| Class | Package | Responsibility |
|---|---|---|
| `CrewMember` | `domain` | Pilot or cabin crew member with rank, base and type rating |
| `Pairing` | `domain` | Trip with report and release time and block minutes |
| `CrewAssignment` | `domain` | Crew member on a pairing; enforces lifecycle transitions in `moveTo` |
| `AssignmentStatus` | `domain` | Lifecycle enum with `canMoveTo` |
| `CrewRank` | `domain` | CAPTAIN, FIRST_OFFICER, CABIN_CREW |
| `CrewEvents` | `domain` | Event records named after Kafka topics |
| `RuleViolationException` | `domain` | Legality (422) or state (409) rule broken |
| `CrewMemberRepository` | `repository` | Crew lookup with `findByIdForUpdate` row lock |
| `PairingRepository` | `repository` | Pairing lookup |
| `CrewAssignmentRepository` | `repository` | Roster query and assignment lookup with details |
| `LegalityRules` | `service` | All legality checks, returns violations |
| `CrewScheduleService` | `service` | Assign, publish, acknowledge, remove, roster; publishes events |
| `CrewScheduleController` | `api` | REST endpoints |
| `AssignRequest`, `AssignmentResponse` | `api` | Request and response records |
| `ApiExceptionHandler` | `api` | Maps exceptions to `ProblemDetail` |
| `CrewEventListener` | `integration` | Stand-in Kafka consumer; sends crew notifications |
| `CrewNotificationGateway`, `InMemoryCrewNotificationGateway` | `integration` | Notification port and deterministic stub |
| `ClockConfig` | `integration` | Injectable UTC `Clock` |

## UML Diagrams

### Class Diagram

The controller depends only on the service; the service coordinates the repositories, the pure `LegalityRules` component and the event publisher. `CrewAssignment` links a `CrewMember` to a `Pairing` and owns its status transitions.

```mermaid
classDiagram
    class CrewScheduleController {
        +assign(AssignRequest) AssignmentResponse
        +publish(UUID) AssignmentResponse
        +acknowledge(UUID) AssignmentResponse
        +remove(UUID, String) AssignmentResponse
        +roster(String) List~AssignmentResponse~
    }
    class CrewScheduleService {
        +assign(String, String) CrewAssignment
        +publish(UUID) CrewAssignment
        +acknowledge(UUID) CrewAssignment
        +remove(UUID, String) CrewAssignment
        +roster(String) List~CrewAssignment~
    }
    class LegalityRules {
        +check(CrewMember, Pairing, List~Pairing~) List~String~
    }
    class CrewMemberRepository {
        +findByIdForUpdate(String) Optional~CrewMember~
    }
    class PairingRepository
    class CrewAssignmentRepository {
        +findRoster(String, AssignmentStatus) List~CrewAssignment~
        +findWithDetailsById(UUID) Optional~CrewAssignment~
    }
    class CrewMember {
        -String id
        -String fullName
        -CrewRank crewRank
        -String base
        -String qualifiedType
    }
    class Pairing {
        -String code
        -String base
        -String aircraftType
        -CrewRank requiredRank
        -Instant reportTime
        -Instant releaseTime
        -int blockMinutes
    }
    class CrewAssignment {
        -UUID id
        -AssignmentStatus status
        -long version
        +moveTo(AssignmentStatus, Instant)
        +isActive() boolean
    }
    class AssignmentStatus {
        <<enumeration>>
        PROPOSED
        PUBLISHED
        ACKNOWLEDGED
        REMOVED
        +canMoveTo(AssignmentStatus) boolean
    }
    class CrewRank {
        <<enumeration>>
        CAPTAIN
        FIRST_OFFICER
        CABIN_CREW
    }
    class CrewEvents {
        AssignmentProposed
        AssignmentPublished
        AssignmentAcknowledged
        AssignmentRemoved
    }
    class CrewEventListener {
        +on(AssignmentPublished)
        +on(AssignmentRemoved)
    }
    class CrewNotificationGateway {
        <<interface>>
        +notify(String, String)
    }
    class InMemoryCrewNotificationGateway
    CrewScheduleController --> CrewScheduleService
    CrewScheduleService --> CrewMemberRepository
    CrewScheduleService --> PairingRepository
    CrewScheduleService --> CrewAssignmentRepository
    CrewScheduleService --> LegalityRules
    CrewScheduleService ..> CrewEvents : publishes
    CrewAssignment --> CrewMember
    CrewAssignment --> Pairing
    CrewAssignment --> AssignmentStatus
    CrewMember --> CrewRank
    Pairing --> CrewRank
    CrewEventListener ..> CrewEvents : consumes
    CrewEventListener --> CrewNotificationGateway
    InMemoryCrewNotificationGateway ..|> CrewNotificationGateway
```

### Sequence Diagram (control flow)

One `POST /api/assignments` call through the code. The `alt` branch shows the legality failure, which leaves the database untouched and is turned into a 422 by `ApiExceptionHandler`.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as CrewScheduleController
    participant Service as CrewScheduleService
    participant CrewRepo as CrewMemberRepository
    participant PairRepo as PairingRepository
    participant AssignRepo as CrewAssignmentRepository
    participant Rules as LegalityRules
    participant Publisher as ApplicationEventPublisher
    participant Listener as CrewEventListener
    Client->>Controller: POST /api/assignments
    Controller->>Service: assign(crewId, pairingCode)
    Service->>CrewRepo: findByIdForUpdate(crewId)
    Service->>PairRepo: findById(pairingCode)
    Service->>AssignRepo: findRoster(crewId, REMOVED)
    Service->>Rules: check(member, pairing, rostered)
    alt violations not empty
        Rules-->>Service: violations
        Service-->>Controller: throw RuleViolationException
        Controller-->>Client: 422 ProblemDetail with violations
    else legal
        Rules-->>Service: empty list
        Service->>AssignRepo: save(new CrewAssignment)
        Service->>Publisher: publishEvent(AssignmentProposed)
        Publisher->>Listener: on(AssignmentProposed)
        Service-->>Controller: CrewAssignment
        Controller-->>Client: 201 AssignmentResponse PROPOSED
    end
```

### State Diagram

`AssignmentStatus.canMoveTo` allows exactly these transitions; anything else makes `CrewAssignment.moveTo` throw and the API return 409.

```mermaid
stateDiagram-v2
    [*] --> PROPOSED : assign
    PROPOSED --> PUBLISHED : publish
    PROPOSED --> REMOVED : remove
    PUBLISHED --> ACKNOWLEDGED : acknowledge
    PUBLISHED --> REMOVED : remove
    ACKNOWLEDGED --> REMOVED : remove
    REMOVED --> [*]
```

### Activity Diagram

The decision logic inside `LegalityRules.check`. It collects every violation rather than stopping at the first, so the planner sees all reasons at once.

```mermaid
flowchart TD
    S(["check(crew, candidate, rostered)"]) --> Q{"Rank and type rating match?"}
    Q -- No --> Q1["Add NOT_QUALIFIED"]
    Q -- Yes --> B
    Q1 --> B{"Crew base equals pairing base?"}
    B -- No --> B1["Add BASE_MISMATCH"]
    B -- Yes --> L
    B1 --> L{"Next rostered pairing?"}
    L -- Yes --> G{"Gap negative?"}
    G -- Yes --> G1["Add OVERLAP"]
    G -- No --> R{"Gap below 10h?"}
    R -- Yes --> R1["Add MIN_REST"]
    R -- No --> L
    G1 --> L
    R1 --> L
    L -- No --> W["Sum block minutes in 28 days before release"]
    W --> F{"Total above 100h?"}
    F -- Yes --> F1["Add FLIGHT_TIME_LIMIT"]
    F -- No --> E(["Return violations"])
    F1 --> E
```

## AI Opportunities

1. **Optimiser guidance and what-if analysis.** An LLM assistant lets planners ask "what if we add two A320 captains in BRS?" and translates it into optimiser scenarios. Data: pairings, rosters, crew availability, rule sets. Risk: the assistant must never bypass the legality engine; every proposal is validated by the deterministic rules and shown with its violations.
2. **Disruption recovery recommendations.** Machine learning ranks reserve and reassignment options during irregular operations using historical delays, crew legality margins and connection risk. Data: flight actuals, delay forecasts, crew rosters. Risk: explainability for controllers and unions; recommendations must show which rules and costs drove the ranking, and a human approves.
3. **Sickness and reserve demand forecasting.** Forecast short-notice absences by base, season and day of week to size reserve pools. Data: historical absence (aggregated), schedules, seasonality. Risk: privacy and bias; use aggregated data, never individual health predictions, and check that no group is unfairly targeted.
4. **Fatigue risk prediction.** Biomathematical fatigue models (already used in many Fatigue Risk Management Systems) can be enriched with ML on roster patterns and voluntary fatigue reports. Data: rosters, actual duty times, fatigue reports. Risk: regulatory acceptance and safety; models support, not replace, prescriptive limits and the safety review process.
5. **Labour agreement interpretation.** An LLM extracts rule candidates from contract text into a structured rule set for review. Data: agreement documents, existing rule configuration. Risk: accuracy; every extracted rule needs expert and union-side review and regression tests before it is used.

## Common Pitfalls

- **Treating times as local or naive.** Store UTC, keep the station time zone, and test across daylight-saving changes and date lines.
- **One hard-coded rule set.** Regulations, crew types and labour agreements differ and change. Version the rules and record which version approved each assignment.
- **Checking legality outside the write transaction.** Concurrent writers each pass a check and together break rest rules. Lock per crew member or serialise per crew.
- **Calendar sums instead of rolling windows.** Limits on 28 days, 672 hours or 12 months must be checked over rolling periods, including duties just before the roster period starts.
- **Ignoring actual times.** Rosters are planned, but legality on the day depends on actual and forecast times. Feed actuals back and re-check.
- **Stopping at the first violation.** Planners need all reasons at once to pick a good alternative.
- **Publishing events directly from the request.** Use an outbox; otherwise a crash leaves crew uninformed or hotels unbooked.
- **Deleting assignments.** Removals carry pay and compliance consequences. Keep history with reason codes, never hard-delete.
- **Forgetting deadheads and positioning.** Positioning time often counts as duty even though the crew member does not fly.

## Interview Questions

### Junior

1. **What is a pairing and how is it different from a roster?**
   A pairing is an anonymous trip of flights that starts and ends at a crew base. A roster assigns pairings, reserve, training and days off to a named person for a period.
2. **Why store duty times in UTC?**
   Flights cross time zones and daylight-saving changes. UTC gives one unambiguous timeline for rest and overlap calculations; local time is derived for display and for rules that need it.
3. **Why does the API return 422 for an illegal assignment and 409 for acknowledging twice?**
   422 means the request is well formed but breaks a business rule about its content (legality). 409 means it conflicts with the current state of the resource (illegal lifecycle transition).

### Mid-Level

1. **How do you stop two planners from double-booking the same captain?**
   Serialise per crew member: a row lock on the crew member inside the transaction (as in the example), or an optimistic version on a per-crew roster aggregate with retry. Also add a unique index on active crew + pairing for idempotency.
2. **How would you implement a rolling 28-day flight-time limit efficiently?**
   Load only duties that can fall in any window affected by the new duty (28 days before its release and after its report), sum block time per window and check each affected window, not just the one ending at the new duty. Index by crew and report time.
3. **A delay makes a published duty illegal. What should the system do?**
   Consume actual and forecast times, re-run legality, raise an alert to crew control with the violated rule, propose fixes (swap, reserve, discretion if allowed and reported) and record the decision with a reason code.

### Senior / Architect

1. **Design the legality engine for an airline operating under several regulators and labour agreements.**
   Rules as versioned, testable components per jurisdiction and crew group; a common roster timeline model; effective dates; deterministic and explainable outputs with rule codes; regression suites; performance for both batch optimiser use and interactive checks; shared library or service used by both optimiser and scheduler.
2. **Batch optimiser versus interactive scheduler: where do you put the single source of truth?**
   The scheduling service owns committed assignments and runs the final legality check; the optimiser proposes. Discuss stale snapshots, conflict handling when the optimiser's input changes, bulk publication, and how to keep the rules identical in both (same library or engine).
3. **How do you guarantee downstream systems (hotels, payroll, crew app) see every roster change in the right order?**
   Transactional outbox, Kafka keyed by crew id for ordering, at-least-once delivery with idempotent consumers, replay from the event log, reconciliation jobs comparing roster state with downstream state, and monitoring of outbox lag.

## Further Learning

- FAA 14 CFR Part 117 (flight and duty limitations for flightcrew members)
- EASA Air Operations Regulation, ORO.FTL (flight time limitations)
- ICAO Annex 6 and ICAO guidance on Fatigue Risk Management Systems (FRMS)
- Crew pairing and crew rostering as set-partitioning and column-generation problems (operations research)
- Preferential Bidding Systems and seniority-based bidding
- Airline irregular operations (IROPS) and disruption recovery
- Transactional outbox and event-driven architecture with Apache Kafka

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
