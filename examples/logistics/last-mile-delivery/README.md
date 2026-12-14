# Last-Mile Delivery (runnable example)

Part of **Logistics** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/logistics/last-mile-delivery.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/logistics/last-mile-delivery.md)

## What this example shows
The doorstep end of a parcel's journey: a driver on route `R-0412` dispatches stops, closes them with a
**proof of delivery** (signature, photo or authorised safe place), or records a **failed attempt**.

Rules enforced (each returns an RFC 7807 `ProblemDetail`):

- Only the driver assigned to the stop may close it (403).
- The proof must be captured within **150 m** of the delivery address (422).
- A proof reference (signature or photo) is always required; `SAFE_PLACE` only if the customer authorised it (422).
- Signature-required parcels need `SIGNATURE` plus the recipient's name; age-restricted parcels need an ID check and never a safe place (422).
- Lifecycle `ASSIGNED -> OUT_FOR_DELIVERY -> DELIVERED | ATTEMPTED | RETURNED_TO_DEPOT` is enforced in the entity (409).
- After `maxAttempts` failed attempts (or `ADDRESS_NOT_FOUND` / `REFUSED_BY_RECIPIENT`) the parcel goes back to the depot.
- Re-sending the same proof for an already delivered parcel returns 200 with the same result (driver-app retries are safe).

Domain events (`delivery.out-for-delivery`, `delivery.completed`, `delivery.attempt-failed`,
`delivery.returned-to-depot`) are published with `ApplicationEventPublisher` and consumed by an `@EventListener`
that sends customer notifications through a stub `CustomerNotifier`.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/logistics/last-mile-delivery
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Five seeded stops are on route `R-0412` (see `src/main/resources/data.sql`).

```bash
curl -s "localhost:8080/api/deliveries?routeId=R-0412"
```

Deliver `DLV-1001` with a photo taken at the door:

```bash
curl -s -X POST localhost:8080/api/deliveries/DLV-1001/proof-of-delivery \
  -H 'Content-Type: application/json' \
  -d '{"driverId":"DRV-17","latitude":52.95415,"longitude":-1.15505,"proofType":"PHOTO","proofReference":"pod/DLV-1001/door.jpg","receivedBy":"Priya Raman"}'
```

```json
{"id":"DLV-1001","trackingNumber":"NG4412000187","routeId":"R-0412","driverId":"DRV-17","recipientName":"Priya Raman","addressLine":"14 Alder Close","postcode":"NG1 4AB","status":"DELIVERED","attempts":0,"maxAttempts":3,"lastFailureReason":null,"proofType":"PHOTO","deliveredAt":"2026-12-14T15:04:50.483926Z"}
```

Rule violation: the scan is 1.5 km away from the address of `DLV-1002`:

```bash
curl -s -X POST localhost:8080/api/deliveries/DLV-1002/proof-of-delivery \
  -H 'Content-Type: application/json' \
  -d '{"driverId":"DRV-17","latitude":52.9700,"longitude":-1.15120,"proofType":"SIGNATURE","proofReference":"sig/1","receivedBy":"Tom"}'
```

```json
{"type":"about:blank","title":"Proof of delivery rejected","status":422,"detail":"Scan is 1534 m from the delivery address, limit is 150 m","instance":"/api/deliveries/DLV-1002/proof-of-delivery"}
```

Failed attempt that exhausts the attempts on `DLV-1004` (already attempted twice):

```bash
curl -s -X POST localhost:8080/api/deliveries/DLV-1004/dispatch
curl -s -X POST localhost:8080/api/deliveries/DLV-1004/failed-attempts \
  -H 'Content-Type: application/json' -d '{"driverId":"DRV-17","reason":"NO_ONE_HOME"}'
# -> "status":"RETURNED_TO_DEPOT","attempts":3
```

## Project structure

| Class | Package | Responsibility |
|---|---|---|
| `Delivery` | `domain` | JPA entity for one stop; enforces lifecycle transitions and the attempt limit |
| `DeliveryStatus` | `domain` | Lifecycle enum with the allowed next states |
| `ProofType`, `FailureReason` | `domain` | Enums for how a parcel was handed over and why an attempt failed |
| `ProofOfDelivery` | `domain` | Value object submitted by the driver app |
| `DeliveryEvents` | `domain` | Event records, one per Kafka topic |
| `DeliveryRuleException` | `domain` | Rule violations (not found, invalid transition, wrong driver, proof rejected) |
| `DeliveryRepository` | `repository` | Spring Data JPA repository |
| `ProofOfDeliveryPolicy` | `service` | Pure proof-of-delivery rules: driver, geofence, proof type, signature, age check |
| `DeliveryService` | `service` | Transactions: dispatch, confirm delivery, record failed attempt, publish events |
| `DeliveryController` | `api` | REST endpoints under `/api/deliveries` |
| `DeliveryDtos` | `api` | Request/response records with Bean Validation |
| `ApiExceptionHandler` | `api` | Maps rule exceptions to `ProblemDetail` responses |
| `CustomerNotifier` / `InMemoryCustomerNotifier` | `integration` | Port to SMS/e-mail/push and its in-memory stub |
| `DeliveryEventListener` | `integration` | Consumes delivery events and notifies the recipient |

## From example to production

| Here | In production |
|---|---|
| H2 in memory, `data.sql` seed | PostgreSQL (Amazon RDS / Aurora), schema managed by Flyway or Liquibase; run locally with the `postgres` profile and `docker compose up -d` |
| `ApplicationEventPublisher` + `@EventListener` | Apache Kafka (Amazon MSK) topics `delivery.out-for-delivery`, `delivery.completed`, `delivery.attempt-failed`, `delivery.returned-to-depot`, written through a transactional outbox and keyed by delivery id |
| `InMemoryCustomerNotifier` | An adapter for an SMS / e-mail / push provider (for example Amazon SNS, Amazon Pinpoint or a third-party CPaaS), with opt-out and quiet-hours handling |
| `proofReference` is a plain string | Photo/signature uploaded to Amazon S3 with a pre-signed URL; the reference is the object key, retained per the carrier's evidence policy |
| Fixed 150 m geofence, straight-line distance | Per-address geofence (rural, apartment blocks), GPS accuracy from the device, and a routing/geocoding provider for the address point |
| Single service on `localhost` | Containers on Amazon EKS behind an ALB, OAuth2 driver identity, OpenTelemetry traces and metrics exported to CloudWatch |
