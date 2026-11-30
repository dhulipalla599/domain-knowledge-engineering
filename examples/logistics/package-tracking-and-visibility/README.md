# Package Tracking and Visibility (runnable example)

Part of **Logistics** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/logistics/package-tracking-and-visibility.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/logistics/package-tracking-and-visibility.md)

## What this example shows

A small tracking service for a fictional parcel carrier, Kestrel Parcel. Scanners and partner carriers push
**scan events** (`POST /api/scans`); the service turns them into a customer-facing **parcel status** and a
**timeline** (`GET /api/parcels/{trackingNumber}`), and tells the recipient about the milestones that matter.

Business rules enforced:

| Rule | Where | HTTP result |
|---|---|---|
| Same carrier `eventId` sent twice is applied once (idempotent ingestion) | `TrackingService.recordScan` | `200` with `outcome: DUPLICATE` |
| A scan older than the newest applied scan joins the history but does not move the status (out-of-order delivery) | `Parcel.isLateArrival` | `201` with `outcome: LATE_ARRIVAL` |
| Illegal lifecycle moves are rejected, e.g. any scan after `DELIVERED` | `ParcelStatus.canMoveTo`, `Parcel.applyScan` | `409 Conflict` |
| The third failed delivery attempt sends the parcel back to the sender | `Parcel.applyScan` | status `RETURN_TO_SENDER` |
| Scans dated more than 5 minutes in the future are rejected (bad device clock) | `TrackingService.recordScan` | `422 Unprocessable Entity` |
| Unknown tracking number | `TrackingService` | `404 Not Found` |

Every applied scan publishes `ScanRecorded`; every status change publishes `ParcelStatusChanged`. These are
Spring application events standing in for the Kafka topics `tracking.scan-recorded` and
`tracking.parcel-status-changed`. `TrackingEventListener` consumes them and sends customer notifications through
the `CustomerNotifier` port (an in-memory stub here).

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/logistics/package-tracking-and-visibility
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

Seed data (`src/main/resources/data.sql`) contains four parcels:
`KP1000000001` (in transit), `KP1000000002` (out for delivery, two failed attempts already),
`KP1000000003` (delivered) and `KP1000000004` (label created, no scans yet).

## Try it

Happy path: the Leeds delivery unit scans `KP1000000001` onto a van.

```bash
curl -s -X POST localhost:8080/api/scans -H 'Content-Type: application/json' \
  -d '{"eventId":"EV-9001","trackingNumber":"KP1000000001","scanType":"OUT_FOR_DELIVERY","location":"Leeds delivery unit","occurredAt":"2026-11-30T07:30:00Z"}'
```

```json
{"eventId":"EV-9001","trackingNumber":"KP1000000001","outcome":"APPLIED","status":"OUT_FOR_DELIVERY"}
```

Send the same command again and you get `200` with `"outcome":"DUPLICATE"`; nothing new is stored or sent.
The log shows `NOTIFY KP1000000001: Your parcel is out for delivery today.` exactly once.

```bash
curl -s localhost:8080/api/parcels/KP1000000001
```

```json
{"trackingNumber":"KP1000000001","shipperName":"Bramble & Oak Home Goods","destinationCity":"Leeds","status":"OUT_FOR_DELIVERY","promisedDate":"2026-12-01","failedAttempts":0,"timeline":[{"scanType":"PICKED_UP","location":"Sheffield depot","occurredAt":"2026-11-28T16:05:00Z"},{"scanType":"ARRIVED_AT_HUB","location":"Midlands hub","occurredAt":"2026-11-28T22:30:00Z"},{"scanType":"DEPARTED_HUB","location":"Midlands hub","occurredAt":"2026-11-29T06:40:00Z"},{"scanType":"OUT_FOR_DELIVERY","location":"Leeds delivery unit","occurredAt":"2026-11-30T07:30:00Z"}]}
```

Rule violation: a scan arrives for a parcel that is already delivered.

```bash
curl -s -X POST localhost:8080/api/scans -H 'Content-Type: application/json' \
  -d '{"eventId":"EV-9002","trackingNumber":"KP1000000003","scanType":"OUT_FOR_DELIVERY","location":"York delivery unit","occurredAt":"2026-11-30T07:30:00Z"}'
```

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Parcel KP1000000003 cannot move from DELIVERED to OUT_FOR_DELIVERY","instance":"/api/scans"}
```

Third failed attempt: `KP1000000002` already has two.

```bash
curl -s -X POST localhost:8080/api/scans -H 'Content-Type: application/json' \
  -d '{"eventId":"EV-9003","trackingNumber":"KP1000000002","scanType":"DELIVERY_FAILED","location":"Bristol","occurredAt":"2026-11-30T12:10:00Z"}'
```

```json
{"eventId":"EV-9003","trackingNumber":"KP1000000002","outcome":"APPLIED","status":"RETURN_TO_SENDER"}
```

## Project structure

| Class | Package | Responsibility |
|---|---|---|
| `Parcel` | `domain` | JPA entity; applies in-order scans, counts failed attempts, detects late arrivals |
| `ParcelStatus` | `domain` | Lifecycle enum and its allowed transitions |
| `ScanType` | `domain` | Carrier scan codes and the status each implies |
| `TrackingEvent` | `domain` | Immutable stored scan, unique by carrier `eventId` |
| `ScanRecorded`, `ParcelStatusChanged` | `domain` | Domain events (Kafka topic stand-ins) |
| `ParcelRepository`, `TrackingEventRepository` | `repository` | Spring Data JPA repositories |
| `TrackingService` | `service` | Scan ingestion rules: clock skew, idempotency, late arrival, publishing |
| `ScanResult`, `TrackingRuleException` | `service` | Outcome of one scan; rule violation with HTTP status |
| `TrackingController` | `api` | `POST /api/scans`, `GET /api/parcels/{trackingNumber}` |
| `ScanRequest`, `ParcelView` | `api` | Request and customer-safe response records |
| `ApiExceptionHandler` | `api` | Maps errors to RFC 9457 `ProblemDetail` |
| `TrackingEventListener` | `integration` | Consumes events, decides which milestones notify the customer |
| `CustomerNotifier`, `InMemoryCustomerNotifier` | `integration` | Notification port and deterministic stub |

## From example to production

| Here | In production |
|---|---|
| H2 in memory | Amazon RDS / Aurora PostgreSQL (run with the `postgres` profile and `docker compose up -d` to try PostgreSQL locally). `tracking_event` partitioned by month on `occurred_at`; unique index on `event_id`. |
| Spring `ApplicationEventPublisher` + `@EventListener` | Apache Kafka (Amazon MSK): `tracking.scan-recorded` and `tracking.parcel-status-changed`, keyed by tracking number so one parcel's events stay ordered in one partition. Published through a transactional outbox so an event is never sent for a rolled-back change. |
| Scans arrive over REST | Scanner devices and partner carriers feed a raw Kafka topic (via API Gateway, EDI/SFTP or carrier webhooks); this service consumes it and normalises each carrier's codes to `ScanType`. |
| `InMemoryCustomerNotifier` | A notification service consuming `tracking.parcel-status-changed` and sending SMS/email/push through Amazon SNS, Amazon SES or a CPaaS provider, honouring customer opt-outs. |
| Customer view read from the same tables | A read model (cache or search index) built from the events, served behind Amazon CloudFront, so public tracking traffic never hits the write database. |
| Single pod | Amazon EKS deployment with horizontal pod autoscaling on consumer lag; OpenTelemetry traces and metrics exported to Amazon CloudWatch. |
