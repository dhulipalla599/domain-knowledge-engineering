# Crew Scheduling (runnable example)

Part of **Airline and Travel** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/airline/crew-scheduling.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/airline/crew-scheduling.md)

## What this example shows
A crew scheduler for the fictional **Skylark Airways** assigns pilots to **pairings** (multi-flight trips that
start and end at a crew base). Every assignment passes a **legality check** before it is saved:

- `NOT_QUALIFIED` - crew rank and aircraft type rating must match the pairing.
- `BASE_MISMATCH` - the pairing must start at the crew member's home base.
- `OVERLAP` / `MIN_REST` - no overlapping duties and at least 10 hours of rest between duties.
- `FLIGHT_TIME_LIMIT` - no more than 100 block hours in a rolling 28-day window.

The limits are illustrative; real values come from the regulator (for example FAA Part 117 or EASA ORO.FTL)
and the airline's labour agreement. An assignment then moves through
`PROPOSED -> PUBLISHED -> ACKNOWLEDGED` (or `REMOVED`), and every change raises a domain event named after its Kafka topic
(`crew.assignment.proposed`, `.published`, `.acknowledged`, `.removed`). The crew member row is locked during
assignment so two schedulers cannot both pass the legality check for the same person.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/airline/crew-scheduling
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seed data: captain `CPT-1001` (A320, base BRS) is already published on pairing `BRS-A320-101`
(10 Dec 05:00-14:00 UTC).

```bash
# 1. Happy path: BRS-A320-103 reports 18h after 101 releases -> legal
curl -s -X POST localhost:8080/api/assignments -H 'Content-Type: application/json' \
  -d '{"crewId":"CPT-1001","pairingCode":"BRS-A320-103"}'
```

```json
{"id":"5cedf891-...","crewId":"CPT-1001","pairingCode":"BRS-A320-103","aircraftType":"A320",
 "reportTime":"2026-12-11T08:00:00Z","releaseTime":"2026-12-11T17:00:00Z","status":"PROPOSED"}
```
HTTP 201. The id is random on each run. Then `POST /api/assignments/{id}/publish` and `/acknowledge` move it forward.

```bash
# 2. Rule violation: BRS-A320-102 sits between 101 and 103 with too little rest
curl -s -X POST localhost:8080/api/assignments -H 'Content-Type: application/json' \
  -d '{"crewId":"CPT-1001","pairingCode":"BRS-A320-102"}'
```

```json
{"type":"about:blank","title":"Assignment is not legal","status":422,
 "detail":"MIN_REST: only 6h rest next to BRS-A320-101, minimum is 10h; MIN_REST: only 5h rest next to BRS-A320-103, minimum is 10h",
 "instance":"/api/assignments",
 "violations":["MIN_REST: only 6h rest next to BRS-A320-101, minimum is 10h","MIN_REST: only 5h rest next to BRS-A320-103, minimum is 10h"]}
```
HTTP 422. (Run before step 1, only the first violation appears.)

```bash
# 3. Type rating: an A320 captain cannot take a B787 pairing -> 422 NOT_QUALIFIED
curl -s -X POST localhost:8080/api/assignments -H 'Content-Type: application/json' \
  -d '{"crewId":"CPT-1001","pairingCode":"BRS-B787-201"}'

# 4. Roster for a crew member
curl -s localhost:8080/api/crew/CPT-1001/roster

# 5. Illegal transition: acknowledging twice -> 409 ILLEGAL_TRANSITION on the second call
curl -s -X POST localhost:8080/api/assignments/7f1c2a10-0000-4000-8000-000000000001/acknowledge
```

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `CrewMember` | `domain` | Pilot or cabin crew: rank, base, aircraft type rating |
| `Pairing` | `domain` | Trip with report/release times and block minutes |
| `CrewAssignment` | `domain` | Crew member on a pairing; enforces lifecycle transitions |
| `AssignmentStatus`, `CrewRank` | `domain` | Lifecycle states with allowed transitions; seat ranks |
| `CrewEvents` | `domain` | Event records named after the Kafka topics |
| `RuleViolationException` | `domain` | Legality (422) or state (409) rule broken |
| `CrewMemberRepository`, `PairingRepository`, `CrewAssignmentRepository` | `repository` | Spring Data JPA access; row lock on crew member; roster query |
| `LegalityRules` | `service` | Qualification, base, rest, overlap and rolling flight-time checks |
| `CrewScheduleService` | `service` | Assign / publish / acknowledge / remove; publishes events |
| `CrewScheduleController` | `api` | REST endpoints |
| `AssignRequest`, `AssignmentResponse` | `api` | Request/response records |
| `ApiExceptionHandler` | `api` | Maps errors to `ProblemDetail` (400/404/409/422) |
| `CrewEventListener` | `integration` | Stand-in for Kafka consumers; notifies crew |
| `CrewNotificationGateway`, `InMemoryCrewNotificationGateway` | `integration` | Crew notification port and in-memory stub |
| `ClockConfig` | `integration` | Injectable UTC clock |

## From example to production
| Here | Production (PostgreSQL, Apache Kafka, AWS) |
|---|---|
| H2 in memory, `ddl-auto: create-drop` | Amazon RDS / Aurora PostgreSQL with Flyway migrations (`postgres` profile shows the connection) |
| `ApplicationEventPublisher` + `@EventListener` | Transactional outbox table relayed to Amazon MSK (Kafka) topics `crew.assignment.*`, keyed by crew id so one crew member's events stay ordered |
| `InMemoryCrewNotificationGateway` | Adapter to the crew mobile app / crew portal push service (for example via Amazon SNS), with acknowledgement tracked for regulatory records |
| Hard-coded limits in `LegalityRules` | A versioned rules engine per regulator, crew type and labour agreement, including cumulative limits (duty, flight time, days off) and fatigue-risk inputs |
| Single `POST /assignments` | Plus a batch roster optimiser (pairing and rostering solvers) that proposes assignments, with this service as the final legality gate |
| Runs as one JVM | Container on Amazon EKS behind an ALB, OpenTelemetry traces and metrics exported to CloudWatch |
