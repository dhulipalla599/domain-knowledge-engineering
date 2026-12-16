# Irregular Operations (IROPS) and Rebooking (runnable example)

Part of **Airline and Travel** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/airline/irregular-operations-irops-and-rebooking.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/airline/irregular-operations-irops-and-rebooking.md)

## What this example shows
Operations control at the fictional **Bluefin Air** (BF) declares a **disruption** (cancellation or delay) on a flight.
For a cancellation, or a delay of at least 180 minutes, the service **auto-protects** every affected passenger:
bookings are processed in priority order (loyalty tier, then booking order) and each passenger gets a seat **held**
on the earliest valid alternative flight. Passengers nobody could protect stay `OPEN` for an agent.

An alternative flight is valid only if `RebookingPolicy.violations(...)` is empty:

- `SAME_FLIGHT` / `ROUTE_MISMATCH` - it must be another flight on the same origin and destination.
- `NOT_OPERATING` - it must not be cancelled itself.
- `NO_SEATS` - it must have seat inventory left (the seat is decremented under an optimistic lock).
- `ALREADY_DEPARTED` - it must depart after now (estimated departure, including any delay).
- `OUTSIDE_WINDOW` - it must depart within 48 hours of the original scheduled departure.

The 180-minute and 48-hour values are illustrative; real airlines set them in waiver and re-accommodation
policies and must also respect passenger-rights rules (for example EU261/UK261 or the US DOT refund rule).

A `RebookingCase` moves `OPEN -> PROTECTED -> CONFIRMED` (ticket reissued) or to `REFUNDED` from `OPEN` or
`PROTECTED` (held seat released). Illegal transitions return 409. Every step raises a domain event named after its
Kafka topic: `irops.flight-disrupted`, `irops.passenger-protected`, `irops.rebooking-confirmed`, `irops.refund-requested`.
A listener turns them into passenger notifications.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/airline/irregular-operations-irops-and-rebooking
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seed data (times are relative to start-up): `BF210` LHR-JFK in 6h carries four passengers. Alternatives on LHR-JFK:
`BF212` (+10h, 2 seats), `BF214` (+30h, 1 seat), `BF216` (+60h, 9 seats). `BF300` flies LHR-BOS. `BF120` LHR-DUB has one passenger.

```bash
# 1. Happy path: cancel BF210 -> passengers are protected in priority order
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

```bash
# 2. Priya accepts -> ticket reissued
curl -s -X POST localhost:8080/api/rebookings/1/accept
```

```json
{"id":1,"recordLocator":"Z9LM4C","passengerName":"Priya Nair","tier":"PLATINUM","originalFlight":"BF210","protectedFlight":"BF212","ticketNumber":"9999000000001","status":"CONFIRMED"}
```

```bash
# 3. Rule violation: an agent tries to put Lena on BF216, 60h later -> 422
curl -s -X POST localhost:8080/api/rebookings/4/protect -H 'Content-Type: application/json' \
  -d '{"flightNumber":"BF216"}'
```

```json
{"type":"about:blank","title":"Rebooking rule violated","status":422,
 "detail":"OUTSIDE_WINDOW: BF216 departs more than 48h after the original departure",
 "instance":"/api/rebookings/4/protect",
 "violations":["OUTSIDE_WINDOW: BF216 departs more than 48h after the original departure"]}
```

```bash
# 4. Other rules and states
curl -s -X POST localhost:8080/api/rebookings/4/protect -H 'Content-Type: application/json' \
  -d '{"flightNumber":"BF300"}'                                  # 422 ROUTE_MISMATCH
curl -s -X POST localhost:8080/api/rebookings/4/refund          # 200, status REFUNDED
curl -s -X POST localhost:8080/api/rebookings/1/accept          # 409 ILLEGAL_TRANSITION (already CONFIRMED)
curl -s -X POST localhost:8080/api/disruptions -H 'Content-Type: application/json' \
  -d '{"flightNumber":"BF120","type":"DELAY","delayMinutes":90,"reason":"ATC slot"}'   # DELAYED, no cases
curl -s localhost:8080/api/flights/BF210/rebookings             # all cases for the flight
```

Passenger notifications appear in the application log as `notify <record locator>: ...`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `Flight` | `domain` | Dated flight leg with status, delay and seat inventory (optimistic lock) |
| `Booking` | `domain` | Passenger's ticketed segment (simplified PNR) with loyalty tier |
| `RebookingCase` | `domain` | One passenger's re-accommodation; enforces lifecycle transitions |
| `RebookingStatus`, `FlightStatus`, `DisruptionType`, `LoyaltyTier` | `domain` | Enums; `RebookingStatus` holds allowed transitions, `LoyaltyTier` order is priority |
| `IropsEvents` | `domain` | Event records named after the Kafka topics |
| `RuleViolationException` | `domain` | Business rule (422) or state rule (409) broken |
| `FlightRepository`, `BookingRepository`, `RebookingCaseRepository` | `repository` | Spring Data JPA repositories |
| `RebookingPolicy` | `service` | Pure rules: when to re-accommodate and whether an alternative flight is valid |
| `IropsService` | `service` | Declares disruptions, auto-protects, protect / accept / refund |
| `IropsController` | `api` | REST endpoints |
| `DisruptionRequest`, `ProtectRequest`, `DisruptionResponse`, `RebookingResponse` | `api` | Request and response records |
| `ApiExceptionHandler` | `api` | Maps errors to `ProblemDetail` (400, 404, 409, 422) |
| `TicketingGateway` / `StubTicketingGateway` | `integration` | Ticket reissue port and deterministic stub |
| `NotificationGateway` / `InMemoryNotificationGateway` | `integration` | Passenger messaging port and in-memory stub |
| `IropsEventListener` | `integration` | Consumes events and notifies passengers |
| `ClockConfig` | `integration` | Injectable `Clock` so tests control time |

## From example to production
| Here | Production on the target stack |
|---|---|
| H2 in memory, `data.sql` seed | PostgreSQL (Amazon RDS or Aurora). Run `mvn spring-boot:run -Dspring-boot.run.profiles=postgres` with `docker compose up -d` to try it locally |
| `Flight` and `Booking` tables owned by this service | Read models fed from the schedule / operations control system and the PSS (reservations, inventory) via Apache Kafka; seat holds go through the inventory system, not a local counter |
| Spring `ApplicationEventPublisher` + `@EventListener` | Apache Kafka (Amazon MSK) topics `irops.*`, keyed by flight number or record locator, written through a transactional outbox |
| `StubTicketingGateway` | The airline's PSS / e-ticket server reissue or exchange API, using an involuntary-change waiver code |
| `InMemoryNotificationGateway` | SMS, email and app push through a messaging provider, with templates per language |
| Simple greedy auto-protect | Re-accommodation optimiser that also considers connections, partner (interline) flights, cabin, special service requests and group bookings |
| Fixed 180 min / 48 h thresholds | Configurable waiver policies per market, plus passenger-rights rules (EU261/UK261, US DOT and others) |
| Single pod, logs | Amazon EKS deployment with horizontal scaling, OpenTelemetry traces and metrics exported to Amazon CloudWatch |
