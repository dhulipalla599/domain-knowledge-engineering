# Network Provisioning (runnable example)

Part of **Telecom** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/telecom/network-provisioning.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/telecom/network-provisioning.md)

## What this example shows

A small provisioning service for a fictional fibre operator, **Northwind Fibre**. An order from the CRM asks for a
broadband line at a given bandwidth in a given exchange. The service:

1. **Deduplicates** by `externalOrderId`: a replay with the same details returns the existing order (200); a replay with
   different details is rejected (409).
2. **Checks the footprint**: an exchange with no access ports is rejected (422).
3. **Reserves resources**: picks the first free access port (with its VLAN) that supports the requested bandwidth, under a
   row lock; if none is free the order is rejected (409).
4. **Activates** the port through a `NetworkActivator` interface (a deterministic in-memory stub here).
5. On success moves the order to `ACTIVE` and publishes `provisioning.service-activated`; on failure moves it to `FAILED`,
   **releases the port** (compensation) and publishes `provisioning.order-failed`.
6. Enforces the order lifecycle (`RECEIVED → RESOURCES_RESERVED → ACTIVATING → ACTIVE | FAILED`, `CANCELLED` only before
   activation) in the domain class; illegal moves return 409.

Seed data (`src/main/resources/data.sql`): exchanges `LDS` (two free ports), `BRS` (one port the stub always fails) and
`YRK` (full), plus two live orders `PO-SEED0001` and `PO-SEED0002`.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/telecom/network-provisioning
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it

Happy path (the order id is generated, so yours will differ):

```bash
curl -s -X POST localhost:8080/api/provisioning-orders -H 'Content-Type: application/json' \
  -d '{"externalOrderId":"CRM-60010","accountId":"ACC-8123","exchangeCode":"LDS","bandwidthMbps":500}'
```

```json
HTTP 201
{"orderId":"PO-4A960E9E","externalOrderId":"CRM-60010","accountId":"ACC-8123","exchangeCode":"LDS","bandwidthMbps":500,"status":"ACTIVE","portId":"LDS-OLT1-P02","vlanId":102,"failureReason":null}
```

Sending the same request again returns HTTP 200 with the same `orderId`.

Business-rule failure: no free capacity in York:

```bash
curl -s -X POST localhost:8080/api/provisioning-orders -H 'Content-Type: application/json' \
  -d '{"externalOrderId":"CRM-60011","accountId":"ACC-8124","exchangeCode":"YRK","bandwidthMbps":100}'
```

```json
HTTP 409
{"type":"about:blank","title":"Conflict","status":409,"detail":"No free port in exchange YRK supports 100 Mbps","instance":"/api/provisioning-orders"}
```

Other calls:

```bash
curl -s localhost:8080/api/provisioning-orders/PO-SEED0001                 # 200, status ACTIVE
curl -s -X POST localhost:8080/api/provisioning-orders/PO-SEED0001/cancel  # 409, cannot move from ACTIVE to CANCELLED
curl -s -X POST localhost:8080/api/provisioning-orders -H 'Content-Type: application/json' \
  -d '{"externalOrderId":"CRM-60012","accountId":"ACC-8125","exchangeCode":"BRS","bandwidthMbps":300}'  # 201, status FAILED, port released
```

## Project structure

| Class | Package | Responsibility |
|---|---|---|
| `NetworkProvisioningApplication` | (root) | Spring Boot entry point and `Clock` bean |
| `ProvisioningOrder` | `domain` | Order entity; enforces legal lifecycle transitions |
| `OrderStatus` | `domain` | Lifecycle enum with the allowed next states |
| `AccessPort` | `domain` | Access-node port with VLAN and capacity; assign/release |
| `ServiceActivated`, `ProvisioningFailed` | `domain` | Domain events, named after their Kafka topics |
| `ProvisioningOrderRepository`, `AccessPortRepository` | `repository` | Spring Data JPA; locked free-port lookup |
| `ProvisioningService` | `service` | Idempotency, footprint and capacity rules, activation, compensation |
| `ProvisioningRuleException` | `service` | Business-rule rejection carrying an HTTP status |
| `ProvisioningController` | `api` | REST endpoints (submit, get, cancel) |
| `ProvisioningOrderRequest`, `ProvisioningOrderView` | `api` | Request/response records |
| `ApiExceptionHandler` | `api` | Maps rule violations to `ProblemDetail` |
| `NetworkActivator`, `InMemoryNetworkActivator` | `integration` | Port to the network and its deterministic stub |
| `ProvisioningEventListener` | `integration` | Stand-in for Kafka consumers (billing, order management) |

## From example to production

| In this example | In production (PostgreSQL, Apache Kafka, AWS) |
|---|---|
| H2 in memory | Amazon RDS / Aurora PostgreSQL; free-port lookup as `SELECT ... FOR UPDATE SKIP LOCKED`; Flyway migrations |
| `ApplicationEventPublisher` + `@EventListener` | Transactional outbox table relayed to Apache Kafka (Amazon MSK) topics `provisioning.service-activated` and `provisioning.order-failed`, keyed by `orderId` |
| Synchronous activation inside the HTTP call | Asynchronous: the API returns 202 with `ACTIVATING`, a worker drives activation with retries, timeouts and a fallout queue for manual handling |
| `InMemoryNetworkActivator` | Adapter to an SDN / domain controller or vendor element manager (for example NETCONF/YANG to the OLT, RADIUS/AAA profile, IP address management), idempotent per `orderId` |
| Seeded `access_port` table | Network inventory system (resource inventory) synchronised from the network, often via TM Forum style resource APIs |
| Logs | OpenTelemetry traces and metrics exported to Amazon CloudWatch; service runs on Amazon EKS |

Run against a local PostgreSQL with `docker compose up -d` and `mvn spring-boot:run -Dspring-boot.run.profiles=postgres`.
