---
title: "Network Provisioning"
domain: "Telecom"
generated: '2026-12-01'
author: naveenks720
reviewer: dhulipalla599
example: examples/telecom/network-provisioning
---

# Network Provisioning

> **Domain:** Telecom · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 01, 2026

> **Runnable code:** [`examples/telecom/network-provisioning`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/telecom/network-provisioning)

## Explain It Like I'm Five

Imagine a big apartment building with one water pipe coming in from the street and a little tap for every flat. When a new family moves in, the caretaker has to find a tap that is not being used, write the family's name on it in the big notebook, and then go down to the basement and actually turn the valve. If the valve is stuck, the caretaker rubs the family's name out again so the tap can be given to someone else. And if the family's mum phones twice to ask for water, the caretaker should not open two taps.

Network provisioning is that caretaker for a telecom operator: it picks a free piece of the network for a new customer, records it in the inventory, configures the real equipment, and cleans up properly when something goes wrong.

## Business Overview

**Network provisioning** is the set of processes and systems that turn a commercial order ("Ana bought 500 Mbps fibre broadband") into working configuration on network equipment. It sits in the operator's **OSS** (Operations Support Systems), between the **BSS** (Business Support Systems: CRM, product catalogue, ordering, billing) and the physical and logical network.

A typical chain, using TM Forum vocabulary that many operators follow loosely:

- **Product order** (BSS) is decomposed into a **customer-facing service** (for example "Internet access 500 Mbps").
- **Service order management** turns that into **resource-facing services** and resource requirements (a port on an access node, a VLAN, an IP address or pool, an authentication profile, sometimes a field engineer visit).
- **Resource inventory** reserves the specific resources.
- **Activation** (also called service activation and configuration) pushes the configuration to network elements or to an SDN/domain controller.
- On success, **billing** starts and the customer is told the service is live; on failure the order goes to **fallout** handling.

Why the business cares:

- **Revenue:** billing usually starts at activation. Every day an order sits in fallout is revenue not collected, and slow installs drive cancellations before go-live.
- **Customer experience:** "the engineer came but nothing works" and missed install dates are among the most common complaints in fixed broadband. Automated, reliable provisioning ("zero-touch" or "flow-through") is a headline goal for most operators.
- **Cost:** manual fallout handling and repeat engineer visits are expensive. Orders that flow through without human touch are much cheaper to fulfil.
- **Risk:** misconfiguration can affect other customers (for example a wrong VLAN or a port given to two people), and stale inventory leads to "phantom capacity" that sells services the network cannot deliver.
- **Regulation:** depends heavily on country. Examples include wholesale access obligations where an incumbent must provision services for competing retailers within regulated timescales, automatic compensation schemes for late installs in some markets, number-portability timelines for voice, and lawful-interception or emergency-call obligations for voice services. The exact rules, deadlines and penalties vary by regulator and by product.

Where it sits in the value chain: **sell (BSS) → design and provision (OSS) → assure (monitoring, fault, performance) → bill**. Provisioning also handles the reverse and sideways flows: **modify** (speed upgrade), **move** (home move), **suspend/resume** and **cease** (disconnect and recover resources).

## Real-World Example

**Northwind Fibre**, a fictional fibre-to-the-home operator, sells to **Ana Kowalski** in Leeds. Her account is `ACC-8123`.

1. **Order captured.** Ana orders "Fibre 500" on the website. The CRM creates product order `CRM-60010` and checks serviceability: her address is served by the Leeds exchange (`LDS`), and her building is already cabled.
2. **Provisioning request.** The order management system sends a service order to the provisioning service: account `ACC-8123`, exchange `LDS`, 500 Mbps, external id `CRM-60010`. The message is delivered twice because the order system's HTTP client retried after a timeout. Provisioning creates **one** order `PO-4A960E9E` and returns the same order for the replay.
3. **Resource reservation.** Inventory shows ports `LDS-OLT1-P02` (1 Gbps) and `LDS-OLT1-P03` (300 Mbps) free. 300 Mbps is too small, so `LDS-OLT1-P02` with customer VLAN `102` is reserved. The reservation and the order are committed together, so no other order can take the same port.
4. **Activation.** The activation adapter tells the access-network controller to configure the port: service VLAN, bandwidth profile, and the authentication record for Ana's router. The controller confirms.
5. **Service live.** The order moves to `ACTIVE`, a `provisioning.service-activated` event is published, billing starts charging from the activation timestamp, and Ana gets "Your broadband is ready" by SMS.
6. **Contrast case.** The same day, a customer in Bristol is assigned port `BRS-OLT1-P01`, but the access node never confirms the configuration. The order goes to `FAILED`, the port is **released** back to the pool, and a `provisioning.order-failed` event lets order management raise a fallout ticket and warn the customer about a possible delay.
7. **Capacity case.** A third customer in York cannot be provisioned at all: every port in the `YRK` exchange is in use. The request is rejected up front, so the sales team can offer an install date after the planned capacity expansion instead of promising one that will be missed.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Residential or business customer | Service working on the promised date, first time | Missed install, engineer visit with nothing working, being billed before the line works |
| Order management / BSS team | A clear, idempotent API and timely status events | Duplicate services, orders stuck "in progress" with no signal |
| Network engineering / planning | Accurate inventory and capacity forecasts | Ports double-booked, configuration drift between inventory and the network |
| Network operations centre (NOC) | Safe, auditable changes to network elements | A provisioning bug that misconfigures a shared device and takes others down |
| Fallout / provisioning operations team | A queue of failed orders with clear reasons and a way to retry | Opaque errors, having to fix the same order in three systems by hand |
| Field engineers | The right job details and a confirmed configuration before arriving | Arriving to a line that was never configured |
| Billing and finance | An accurate activation (and cease) timestamp | Revenue leakage from services live but not billed, or billed but not live |
| Wholesale partner (in markets with regulated access) | Fair, on-time provisioning and status visibility | Missed regulated timescales and disputes |
| Regulator (indirectly) | Compliance with wholesale and consumer-protection rules | Systematic delays or discrimination between retail and wholesale customers |

## Use Case Diagram

```mermaid
flowchart LR
    oms["👤 Order management system"]
    fallout["👤 Fallout operations team"]
    noc["👤 Network operations centre"]
    controller["👤 Network controller"]
    billing["👤 Billing system"]
    subgraph Provisioning["Northwind Fibre Provisioning Platform"]
        uc1(["Submit provisioning order"])
        uc2(["Check serviceability and footprint"])
        uc3(["Reserve network resources"])
        uc4(["Activate service on network"])
        uc5(["Release resources"])
        uc6(["Cancel order"])
        uc7(["Track order status"])
        uc8(["Resolve fallout order"])
        uc9(["Notify service activated"])
    end
    oms --> uc1
    oms --> uc6
    oms --> uc7
    fallout --> uc8
    fallout --> uc7
    noc --> uc8
    uc4 --> controller
    uc9 --> billing
    uc1 -.->|include| uc2
    uc1 -.->|include| uc3
    uc1 -.->|include| uc4
    uc5 -.->|extend| uc4
    uc6 -.->|include| uc5
    uc9 -.->|extend| uc4
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Submit provisioning order | Order management system | Turn a sold product into a working service | Order created once, resources reserved, service active |
| Check serviceability and footprint | Order management system | Confirm the network can serve this location | Exchange is in footprint, or a clear rejection |
| Reserve network resources | Order management system | Hold a specific port and VLAN for the order | Resources assigned to exactly one order |
| Activate service on network | Network controller | Configure the network elements | Controller confirms configuration |
| Release resources | Fallout operations team | Return resources after failure or cancel | Port is free again in inventory |
| Cancel order | Order management system | Stop an order the customer withdrew | Order `CANCELLED`, resources released |
| Track order status | Order management system | Know where an order is | Current status and failure reason visible |
| Resolve fallout order | Fallout operations team | Fix and re-drive a failed order | Order re-submitted or closed with a reason |
| Notify service activated | Billing system | Start charging from the right moment | Billing receives activation event once |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| OSS / BSS | Operations Support Systems run the network (inventory, provisioning, assurance); Business Support Systems run the customer relationship (CRM, ordering, billing). |
| Service order | A request to create, change or remove a service. Usually decomposed from a commercial product order. |
| CFS / RFS | Customer-facing service (what the customer bought) versus resource-facing service (what the network has to do to deliver it). |
| Resource inventory | The system of record for network resources: ports, VLANs, IP addresses, fibres, and who uses them. |
| OLT / ONT | Optical line terminal in the exchange and optical network terminal at the customer premises, the two ends of a passive optical network (PON). |
| VLAN (S-VLAN / C-VLAN) | Virtual LAN tags that separate traffic; operators commonly use a service VLAN and a customer VLAN (often called Q-in-Q). |
| Activation | Pushing configuration to network elements so the service actually works. |
| Fallout | An order that could not complete automatically and needs a human to investigate. |
| Flow-through / zero-touch | Orders that complete end to end without manual intervention. |
| Serviceability / footprint | Whether the network can serve a given address or exchange with a given product. |
| Cease | Disconnecting a service and recovering its resources. |
| Jeopardy | An order that is at risk of missing its committed date. |

## Process Flow

The order management system submits a service order with its own external id. Provisioning first deduplicates by that id, then checks the exchange is in the network footprint and that a suitable resource is free. It reserves the resource and the order in one transaction, then calls the network (through a controller) to configure it. Success makes the service live and starts billing; failure releases resources and raises fallout. In real networks activation is asynchronous and can take seconds to days (if a field visit is needed), so the order exposes its status for polling and emits events.

```mermaid
flowchart TD
    A["Service order received"] --> B{"External order id seen before?"}
    B -- "Yes, same details" --> B1["Return existing order"]
    B -- "Yes, different details" --> B2["Reject: 409 conflict"]
    B -- No --> C{"Exchange in footprint?"}
    C -- No --> C1["Reject: 422 not serviceable"]
    C -- Yes --> D{"Free port with enough bandwidth?"}
    D -- No --> D1["Reject: 409 no capacity"]
    D -- Yes --> E["Reserve port and VLAN, order RESOURCES_RESERVED"]
    E --> F["Order ACTIVATING, call network controller"]
    F --> G{"Controller confirms?"}
    G -- Yes --> H["Order ACTIVE"]
    H --> I["Publish service-activated, billing starts"]
    G -- "No or timeout" --> J["Release port"]
    J --> K["Order FAILED"]
    K --> L["Publish order-failed, fallout queue"]
```

```mermaid
sequenceDiagram
    actor Customer
    participant CRM as CRM and Order Management
    participant PROV as Provisioning Service
    participant INV as Resource Inventory
    participant CTRL as Network Controller
    participant BUS as Kafka
    participant BILL as Billing
    Customer->>CRM: Order Fibre 500
    CRM->>PROV: POST service order CRM-60010
    PROV->>INV: Reserve free port in LDS
    INV-->>PROV: LDS-OLT1-P02, VLAN 102
    PROV->>CTRL: Configure port, VLAN, profile
    CTRL-->>PROV: Configuration confirmed
    PROV->>BUS: provisioning.service-activated
    PROV-->>CRM: Order ACTIVE
    BUS->>BILL: Start charging from activatedAt
    BUS->>CRM: Mark product order complete
    CRM->>Customer: Your broadband is ready
```

## Business Rules and Edge Cases

- **Idempotency on the upstream order id.** Order systems retry. Key every provisioning order on the external order id and return the existing order on a replay. If the same id arrives with different content, reject it rather than silently overwriting: it usually signals a bug upstream.
- **A resource belongs to one order at a time.** Two concurrent orders must not get the same port, VLAN or IP. Use row locks (`SELECT ... FOR UPDATE SKIP LOCKED`), unique constraints or optimistic versions, not "check then update" in application memory.
- **Partial failure needs compensation.** Provisioning touches several systems (inventory, controller, AAA, IP management). If step three fails, steps one and two must be undone or the resources leak into "reserved forever". Design every step with an explicit undo and make both idempotent.
- **Do not trust "no response" as failure.** A timeout from the network controller may mean the configuration was applied. Before releasing a resource after a timeout, query the device or controller state, or retry with the same idempotency key. Releasing and then reusing a port that is actually configured causes cross-connected customers.
- **Lifecycle is strict.** You cannot activate without reserved resources, and you cannot "cancel" a live service: that is a **cease** order with its own flow (disconnect, recover resources, stop billing, sometimes equipment return).
- **Billing timestamps come from activation, not from order creation.** Charging before the service works is a common complaint and, in some markets, a regulatory issue. Use the activation confirmation time and publish it in the event.
- **Inventory drift.** Engineers sometimes change the network by hand. Periodic reconciliation between inventory and the live network is needed, otherwise "free" ports are actually in use.
- **Capacity versus serviceability.** "Not in footprint" (we do not serve this area) and "no free capacity right now" (we do, but need to expand) lead to different customer messages and sales actions. Return different errors.
- **Field work.** Some orders need an engineer visit (new drop cable, ONT install). The order then waits for an appointment; activation may happen before, during or after the visit depending on the operator's process.
- **Regulated timescales differ by market.** Wholesale provisioning deadlines, compensation for late installs and porting windows are set per country; never hard-code one universal SLA.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Service order from BSS | `ProvisioningController` (REST) | `provisioning_order` | (none; synchronous API) |
| Duplicate order detection | `ProvisioningService.submit` | `provisioning_order.external_order_id` (unique) | (none) |
| Serviceability / footprint check | `ProvisioningService` + `AccessPortRepository.existsByExchangeCode` | `access_port.exchange_code` | (none) |
| Resource reservation | `AccessPortRepository` (locked lookup), `AccessPort.assignTo` | `access_port.assigned_order_id` | (in production also `provisioning.resources-reserved`) |
| Activation on the network | `NetworkActivator` adapter | `provisioning_order.status = ACTIVATING` | (none) |
| Service live, start billing | `ProvisioningService` | `provisioning_order.status = ACTIVE` | `provisioning.service-activated` |
| Fallout and compensation | `ProvisioningService`, `AccessPort.release` | `provisioning_order.failure_reason` | `provisioning.order-failed` |
| Customer cancels before activation | `ProvisioningService.cancel` | `provisioning_order.status = CANCELLED` | (in production `provisioning.order-cancelled`) |
| Audit of every change | Outbox and audit tables | `outbox_event`, `order_status_history` | All of the above |

## Architecture

```mermaid
flowchart LR
    CRM["CRM and Order Management (BSS)"] -->|"REST service order"| PROV["Provisioning Service"]
    UI["Fallout Console (React)"] -->|REST| PROV
    PROV --> PDB[("PostgreSQL: orders, inventory, outbox")]
    PROV -->|"activate (idempotent)"| CTRL["Access Network Controller"]
    CTRL -->|"NETCONF or vendor API"| OLT["OLTs and access nodes"]
    PROV -->|"IP and AAA profile"| AAA["AAA and IP Address Management"]
    PDB -->|"outbox relay"| KAFKA[["Apache Kafka (Amazon MSK)"]]
    KAFKA --> BILL["Billing"]
    KAFKA --> OMS["Order Management status"]
    KAFKA --> NOTIF["Customer Notifications"]
    KAFKA --> ASSUR["Service Assurance"]
    RECON["Inventory Reconciler"] --> PDB
    RECON --> CTRL
```

Service boundaries:

- **Provisioning Service** owns the order lifecycle and resource assignment together, because the key invariant ("a port belongs to one order") must be enforced in the same transaction as the order state change. Large operators often split inventory into its own system; then reservation becomes a remote call with its own idempotency and compensation.
- **Network controller adapters** are separate because each vendor and technology (GPON, XGS-PON, DSL, mobile core) has different protocols and failure modes. The provisioning core only knows the `NetworkActivator` interface.
- **Downstream consumers** (billing, notifications, assurance) react to events instead of being called synchronously, so a slow billing system cannot block activations.
- **Inventory reconciler** runs separately to detect drift between inventory and the live network.

## Data Model

```sql
CREATE TABLE access_port (
    port_id              VARCHAR(40) PRIMARY KEY,
    exchange_code        VARCHAR(10) NOT NULL,
    max_bandwidth_mbps   INT         NOT NULL CHECK (max_bandwidth_mbps > 0),
    vlan_id              INT         NOT NULL CHECK (vlan_id BETWEEN 1 AND 4094),
    assigned_order_id    VARCHAR(20) UNIQUE,
    version              BIGINT      NOT NULL DEFAULT 0
);
CREATE INDEX ix_port_free ON access_port (exchange_code, max_bandwidth_mbps)
    WHERE assigned_order_id IS NULL;

CREATE TABLE provisioning_order (
    order_id           VARCHAR(20)  PRIMARY KEY,
    external_order_id  VARCHAR(64)  NOT NULL UNIQUE,
    account_id         VARCHAR(32)  NOT NULL,
    exchange_code      VARCHAR(10)  NOT NULL,
    bandwidth_mbps     INT          NOT NULL,
    status             VARCHAR(20)  NOT NULL
        CHECK (status IN ('RECEIVED','RESOURCES_RESERVED','ACTIVATING','ACTIVE','FAILED','CANCELLED')),
    port_id            VARCHAR(40)  REFERENCES access_port (port_id),
    vlan_id            INT,
    failure_reason     TEXT,
    created_at         TIMESTAMPTZ  NOT NULL,
    updated_at         TIMESTAMPTZ  NOT NULL,
    version            BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE order_status_history (
    id           BIGSERIAL PRIMARY KEY,
    order_id     VARCHAR(20) NOT NULL REFERENCES provisioning_order (order_id),
    from_status  VARCHAR(20),
    to_status    VARCHAR(20) NOT NULL,
    reason       TEXT,
    changed_at   TIMESTAMPTZ NOT NULL,
    changed_by   VARCHAR(64) NOT NULL
);

CREATE TABLE outbox_event (
    event_id      UUID PRIMARY KEY,
    topic         VARCHAR(100) NOT NULL,
    message_key   VARCHAR(64)  NOT NULL,
    payload       JSONB        NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL,
    published_at  TIMESTAMPTZ
);
```

The runnable example implements `access_port` and `provisioning_order`; the history and outbox tables are the production additions.

```mermaid
erDiagram
    ACCESS_PORT ||--o| PROVISIONING_ORDER : "assigned to"
    PROVISIONING_ORDER ||--o{ ORDER_STATUS_HISTORY : "records"
    PROVISIONING_ORDER ||--o{ OUTBOX_EVENT : "emits"
    ACCESS_PORT {
        string port_id PK
        string exchange_code
        int max_bandwidth_mbps
        int vlan_id
        string assigned_order_id
    }
    PROVISIONING_ORDER {
        string order_id PK
        string external_order_id UK
        string account_id
        string exchange_code
        int bandwidth_mbps
        string status
        string port_id FK
        int vlan_id
    }
    ORDER_STATUS_HISTORY {
        bigint id PK
        string order_id FK
        string from_status
        string to_status
        timestamp changed_at
    }
    OUTBOX_EVENT {
        uuid event_id PK
        string topic
        string message_key
        json payload
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/provisioning-orders` | Submit a service order (idempotent on `externalOrderId`): 201 new, 200 replay |
| GET | `/api/provisioning-orders/{orderId}` | Current status, assigned resources and failure reason |
| POST | `/api/provisioning-orders/{orderId}/cancel` | Cancel an order that has not reached the network |
| GET | `/api/access-ports?exchange=LDS&free=true` | Capacity view for planning and sales (production) |
| POST | `/api/provisioning-orders/{orderId}/retry` | Re-drive a fallout order after a fix (production) |

Submit a service order:

```json
POST /api/provisioning-orders
{
  "externalOrderId": "CRM-60010",
  "accountId": "ACC-8123",
  "exchangeCode": "LDS",
  "bandwidthMbps": 500
}
```

```json
HTTP/1.1 201 Created
{
  "orderId": "PO-4A960E9E",
  "externalOrderId": "CRM-60010",
  "accountId": "ACC-8123",
  "exchangeCode": "LDS",
  "bandwidthMbps": 500,
  "status": "ACTIVE",
  "portId": "LDS-OLT1-P02",
  "vlanId": 102,
  "failureReason": null
}
```

Rule violations return `application/problem+json` (RFC 9457), for example `409` with `"detail": "No free port in exchange YRK supports 100 Mbps"`.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `provisioning.service-activated` | Provisioning Service | Billing, Order Management, Customer Notifications, Service Assurance | `orderId`, `externalOrderId`, `accountId`, `portId`, `vlanId`, `bandwidthMbps`, `activatedAt` |
| `provisioning.order-failed` | Provisioning Service | Order Management, Fallout Console, Customer Notifications | `orderId`, `externalOrderId`, `reason`, `failedAt` |
| `provisioning.resources-reserved` (production) | Provisioning Service | Inventory analytics, Field Scheduling | `orderId`, `portId`, `vlanId`, `reservedAt` |
| `provisioning.order-cancelled` (production) | Provisioning Service | Order Management, Billing | `orderId`, `externalOrderId`, `cancelledAt` |

Ordering and idempotency:

- Key messages by `orderId` so all events for one order land on the same partition and are consumed in order.
- Publish through a **transactional outbox**: the event row is written in the same database transaction as the status change, and a relay publishes it. This avoids "order is ACTIVE but billing never heard".
- Kafka delivery is at-least-once in practice. Consumers must deduplicate (billing on `orderId` + event type), and the activation timestamp in the payload, not the consume time, is what billing uses.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3); the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS + TypeORM to show the same logic.

The core business rule: idempotent submission, footprint and capacity checks, reservation, activation and compensation ([full source](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/telecom/network-provisioning/src/main/java/com/dke/telecom/network_provisioning/service/ProvisioningService.java)).

=== "Java"

    ```java
    /** Idempotent per externalOrderId: reserve a port, configure the network, compensate on failure. */
    @Transactional
    public Submission submit(String externalOrderId, String accountId, String exchangeCode, int bandwidthMbps) {
        Optional<ProvisioningOrder> existing = orders.findByExternalOrderId(externalOrderId);
        if (existing.isPresent()) {
            if (!existing.get().sameRequestAs(accountId, exchangeCode, bandwidthMbps)) {
                throw new ProvisioningRuleException(HttpStatus.CONFLICT,
                        "External order %s was already used with different details".formatted(externalOrderId));
            }
            return new Submission(existing.get(), false);
        }
        if (!ports.existsByExchangeCode(exchangeCode)) {
            throw new ProvisioningRuleException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Exchange %s is not in the network footprint".formatted(exchangeCode));
        }
        AccessPort port = ports
                .findFirstByExchangeCodeAndAssignedOrderIdIsNullAndMaxBandwidthMbpsGreaterThanEqualOrderByPortIdAsc(
                        exchangeCode, bandwidthMbps)
                .orElseThrow(() -> new ProvisioningRuleException(HttpStatus.CONFLICT,
                        "No free port in exchange %s supports %d Mbps".formatted(exchangeCode, bandwidthMbps)));

        Instant now = clock.instant();
        String orderId = "PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        ProvisioningOrder order = new ProvisioningOrder(orderId, externalOrderId, accountId,
                exchangeCode, bandwidthMbps, now);
        port.assignTo(orderId);
        order.reserve(port.getPortId(), port.getVlanId(), now);
        order.startActivation(now);
        order = orders.save(order);

        ActivationResult result = activator.activate(orderId, port.getPortId(), port.getVlanId(), bandwidthMbps);
        Instant done = clock.instant();
        if (result.success()) {
            order.activate(done);
            publisher.publishEvent(new ServiceActivated(orderId, externalOrderId, accountId,
                    port.getPortId(), port.getVlanId(), bandwidthMbps, done));
        } else {
            port.release();
            order.fail(result.message(), done);
            publisher.publishEvent(new ProvisioningFailed(orderId, externalOrderId, result.message(), done));
        }
        return new Submission(order, true);
    }
    ```

=== "Python"

    ```python
    def submit(db: Session, activator: NetworkActivator, bus: EventBus,
               external_order_id: str, account_id: str, exchange_code: str, bandwidth_mbps: int) -> tuple[ProvisioningOrder, bool]:
        """Idempotent per external_order_id: reserve a port, configure the network, compensate on failure."""
        existing = db.scalar(select(ProvisioningOrder).where(ProvisioningOrder.external_order_id == external_order_id))
        if existing:
            if not existing.same_request_as(account_id, exchange_code, bandwidth_mbps):
                raise ProvisioningRuleError(409, f"External order {external_order_id} was already used with different details")
            return existing, False
        if not db.scalar(select(exists().where(AccessPort.exchange_code == exchange_code))):
            raise ProvisioningRuleError(422, f"Exchange {exchange_code} is not in the network footprint")
        port = db.scalar(
            select(AccessPort)
            .where(AccessPort.exchange_code == exchange_code,
                   AccessPort.assigned_order_id.is_(None),
                   AccessPort.max_bandwidth_mbps >= bandwidth_mbps)
            .order_by(AccessPort.port_id).limit(1)
            .with_for_update(skip_locked=True))
        if port is None:
            raise ProvisioningRuleError(409, f"No free port in exchange {exchange_code} supports {bandwidth_mbps} Mbps")

        now = datetime.now(timezone.utc)
        order_id = "PO-" + uuid4().hex[:8].upper()
        order = ProvisioningOrder(order_id, external_order_id, account_id, exchange_code, bandwidth_mbps, now)
        port.assign_to(order_id)
        order.reserve(port.port_id, port.vlan_id, now)
        order.start_activation(now)
        db.add(order)
        db.flush()

        result = activator.activate(order_id, port.port_id, port.vlan_id, bandwidth_mbps)
        done = datetime.now(timezone.utc)
        if result.success:
            order.activate(done)
            bus.publish(ServiceActivated(order_id, external_order_id, account_id,
                                         port.port_id, port.vlan_id, bandwidth_mbps, done))
        else:
            port.release()
            order.fail(result.message, done)
            bus.publish(ProvisioningFailed(order_id, external_order_id, result.message, done))
        return order, True
    ```

=== "Node.js"

    ```typescript
    /** Idempotent per externalOrderId: reserve a port, configure the network, compensate on failure. */
    async submit(externalOrderId: string, accountId: string, exchangeCode: string,
                 bandwidthMbps: number): Promise<Submission> {
      return this.dataSource.transaction(async (tx) => {
        const existing = await tx.findOneBy(ProvisioningOrder, { externalOrderId });
        if (existing) {
          if (!existing.sameRequestAs(accountId, exchangeCode, bandwidthMbps)) {
            throw new ConflictException(`External order ${externalOrderId} was already used with different details`);
          }
          return { order: existing, created: false };
        }
        if (!(await tx.existsBy(AccessPort, { exchangeCode }))) {
          throw new UnprocessableEntityException(`Exchange ${exchangeCode} is not in the network footprint`);
        }
        const port = await tx.getRepository(AccessPort).createQueryBuilder('p')
          .where('p.exchangeCode = :exchangeCode AND p.assignedOrderId IS NULL', { exchangeCode })
          .andWhere('p.maxBandwidthMbps >= :bandwidthMbps', { bandwidthMbps })
          .orderBy('p.portId').setLock('pessimistic_write').setOnLocked('skip_locked').getOne();
        if (!port) {
          throw new ConflictException(`No free port in exchange ${exchangeCode} supports ${bandwidthMbps} Mbps`);
        }

        const now = new Date();
        const orderId = 'PO-' + randomUUID().slice(0, 8).toUpperCase();
        const order = new ProvisioningOrder(orderId, externalOrderId, accountId, exchangeCode, bandwidthMbps, now);
        port.assignTo(orderId);
        order.reserve(port.portId, port.vlanId, now);
        order.startActivation(now);
        await tx.save([port, order]);

        const result = await this.activator.activate(orderId, port.portId, port.vlanId, bandwidthMbps);
        const done = new Date();
        if (result.success) {
          order.activate(done);
          this.events.emit(SERVICE_ACTIVATED, { orderId, externalOrderId, accountId,
            portId: port.portId, vlanId: port.vlanId, bandwidthMbps, activatedAt: done });
        } else {
          port.release();
          order.fail(result.message, done);
          this.events.emit(PROVISIONING_FAILED, { orderId, externalOrderId, reason: result.message, failedAt: done });
        }
        await tx.save([port, order]);
        return { order, created: true };
      });
    }
    ```

The controller endpoint that calls it ([full source](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/telecom/network-provisioning/src/main/java/com/dke/telecom/network_provisioning/api/ProvisioningController.java)):

=== "Java"

    ```java
    /** 201 for a new order, 200 when the same externalOrderId is replayed. */
    @PostMapping
    public ResponseEntity<ProvisioningOrderView> submit(@Valid @RequestBody ProvisioningOrderRequest req) {
        Submission s = service.submit(req.externalOrderId(), req.accountId(), req.exchangeCode(), req.bandwidthMbps());
        return ResponseEntity.status(s.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ProvisioningOrderView.of(s.order()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/provisioning-orders", response_model=ProvisioningOrderView)
    def submit_order(req: ProvisioningOrderRequest, response: Response, db: Session = Depends(get_db)):
        """201 for a new order, 200 when the same externalOrderId is replayed."""
        order, created = service.submit(db, activator, bus, req.externalOrderId, req.accountId,
                                        req.exchangeCode, req.bandwidthMbps)
        response.status_code = 201 if created else 200
        return ProvisioningOrderView.of(order)
    ```

=== "Node.js"

    ```typescript
    /** 201 for a new order, 200 when the same externalOrderId is replayed. */
    @Post()
    async submit(@Body() req: ProvisioningOrderRequest, @Res({ passthrough: true }) res: Response) {
      const s = await this.service.submit(req.externalOrderId, req.accountId, req.exchangeCode, req.bandwidthMbps);
      res.status(s.created ? HttpStatus.CREATED : HttpStatus.OK);
      return ProvisioningOrderView.of(s.order);
    }
    ```

## Frontend Screen

The most important internal screen is the **order status and fallout view** used by provisioning operations.

```tsx
import { useEffect, useState } from "react";

type OrderStatus = "RECEIVED" | "RESOURCES_RESERVED" | "ACTIVATING" | "ACTIVE" | "FAILED" | "CANCELLED";

interface ProvisioningOrderView {
  orderId: string;
  externalOrderId: string;
  accountId: string;
  exchangeCode: string;
  bandwidthMbps: number;
  status: OrderStatus;
  portId: string | null;
  vlanId: number | null;
  failureReason: string | null;
}

const STEPS: OrderStatus[] = ["RECEIVED", "RESOURCES_RESERVED", "ACTIVATING", "ACTIVE"];

export function ProvisioningOrderPanel({ orderId }: { orderId: string }) {
  const [order, setOrder] = useState<ProvisioningOrderView | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function load() {
    const res = await fetch(`/api/provisioning-orders/${encodeURIComponent(orderId)}`);
    const body = await res.json();
    if (res.ok) { setOrder(body); setError(null); } else { setError(body.detail ?? "Could not load order"); }
  }

  async function cancel() {
    const res = await fetch(`/api/provisioning-orders/${encodeURIComponent(orderId)}/cancel`, { method: "POST" });
    const body = await res.json();
    if (res.ok) setOrder(body); else setError(body.detail);
  }

  useEffect(() => {
    load();
    const timer = setInterval(() => {
      if (order?.status === "ACTIVATING" || order?.status === "RECEIVED") load();
    }, 5000);
    return () => clearInterval(timer);
  }, [orderId, order?.status]);

  if (error && !order) return <p role="alert">{error}</p>;
  if (!order) return <p>Loading…</p>;
  const cancellable = order.status === "RECEIVED" || order.status === "RESOURCES_RESERVED";

  return (
    <section aria-labelledby="order-title">
      <h2 id="order-title">Order {order.orderId} <small>({order.externalOrderId})</small></h2>
      <ol className="steps">
        {STEPS.map((s) => (
          <li key={s} aria-current={order.status === s ? "step" : undefined}>{s.replace("_", " ")}</li>
        ))}
      </ol>
      <dl>
        <dt>Account</dt><dd>{order.accountId}</dd>
        <dt>Exchange</dt><dd>{order.exchangeCode}</dd>
        <dt>Bandwidth</dt><dd>{order.bandwidthMbps} Mbps</dd>
        <dt>Port / VLAN</dt><dd>{order.portId ?? "not assigned"} / {order.vlanId ?? "-"}</dd>
      </dl>
      {order.status === "FAILED" && (
        <p role="alert" className="fallout">Fallout: {order.failureReason}</p>
      )}
      {error && <p role="alert">{error}</p>}
      <button onClick={cancel} disabled={!cancellable}>Cancel order</button>
    </section>
  );
}
```

## Cloud Deployment

Main AWS services:

- **Amazon EKS** runs the provisioning service, the controller adapters, the outbox relay and the reconciler as separate deployments.
- **Amazon RDS for PostgreSQL** (or Aurora PostgreSQL) holds orders, inventory and the outbox, Multi-AZ.
- **Amazon MSK** provides Apache Kafka for the provisioning topics.
- **AWS Secrets Manager** stores controller and database credentials, injected through IRSA (IAM roles for service accounts).
- **Connectivity to the network**: network controllers usually live in the operator's own data centres. Reach them over AWS Direct Connect or site-to-site VPN, never over the public internet. Some operators keep activation adapters on premises and connect them to the cloud core via Kafka.
- **Amazon CloudWatch** receives metrics, logs and traces through the AWS Distro for OpenTelemetry collector.

The most important resource is the Kafka cluster carrying provisioning events:

```hcl
resource "aws_msk_cluster" "provisioning" {
  cluster_name           = "provisioning-events"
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
}
```

Notes:

- **Security:** private subnets only; IAM authentication for MSK; network-controller credentials are high-value (they can reconfigure the network), so scope them per adapter, rotate them and log every configuration change with the order id.
- **Scaling:** the API scales on CPU and request rate with the Horizontal Pod Autoscaler. Activation workers scale on Kafka consumer lag, but also respect per-controller rate limits: many element managers accept only a limited number of concurrent configuration sessions.
- **Observability:** trace each order across API, database, controller call and Kafka publish with OpenTelemetry, using `orderId` as a span attribute. Key CloudWatch metrics: orders per status, flow-through rate, activation latency (p50/p95), fallout count by reason, free ports per exchange, and outbox lag. Alarm on fallout spikes per controller, which usually signal a network or adapter problem rather than bad orders.

## Non-Functional Requirements

| Requirement | Expectation | How the design meets it |
|---|---|---|
| Availability | Order intake highly available (for example 99.9% or better); activation can degrade to "queued" | Stateless pods across AZs, Multi-AZ PostgreSQL; orders accepted even if a controller is down, then retried |
| Latency | Order acceptance in well under a second; activation in seconds to minutes when no field work is needed | Synchronous validation and reservation; asynchronous activation in production with status polling and events |
| Consistency | A resource is never assigned to two orders; no reserved-forever leaks | Row locks or `SKIP LOCKED`, unique constraint on `assigned_order_id`, compensation on failure, periodic reconciliation |
| Idempotency | Retries never create duplicate services or duplicate billing | Unique `external_order_id`, idempotent controller calls keyed by `orderId`, consumers deduplicate on `orderId` + event type |
| Audit | Who changed what on the network and when, for every order | Status history table, outbox events, controller change logs correlated by `orderId` |
| Compliance | Meet the market's wholesale and consumer-protection rules; protect customer data | Timestamps for every state change to evidence timescales; minimal personal data in provisioning (account id, not name/address); retention policies per jurisdiction |
| Safety | A bad order must not affect other customers | Validation before any network change, per-port configuration scope, rate limits per controller, and feature flags to pause automation per exchange |

## Runnable Example

The example implements the core of the flow above for a single fibre broadband product: an idempotent `POST` that checks the exchange is in the footprint, reserves the first free access port (and its VLAN) with enough bandwidth under a row lock, activates it through a stubbed `NetworkActivator`, then either marks the order `ACTIVE` and publishes `provisioning.service-activated`, or marks it `FAILED`, releases the port and publishes `provisioning.order-failed`. The order lifecycle is enforced in the `ProvisioningOrder` entity, and an active service cannot be cancelled. It runs on H2 with seeded exchanges in Leeds, Bristol and York, and needs no external services.

Source: [`examples/telecom/network-provisioning`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/telecom/network-provisioning)

```bash
cd examples/telecom/network-provisioning
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit and API tests
```

Happy path (the generated order id will differ):

```bash
curl -s -X POST localhost:8080/api/provisioning-orders -H 'Content-Type: application/json' \
  -d '{"externalOrderId":"CRM-60010","accountId":"ACC-8123","exchangeCode":"LDS","bandwidthMbps":500}'
```

```json
HTTP 201
{"orderId":"PO-4A960E9E","externalOrderId":"CRM-60010","accountId":"ACC-8123","exchangeCode":"LDS","bandwidthMbps":500,"status":"ACTIVE","portId":"LDS-OLT1-P02","vlanId":102,"failureReason":null}
```

No capacity in York:

```bash
curl -s -X POST localhost:8080/api/provisioning-orders -H 'Content-Type: application/json' \
  -d '{"externalOrderId":"CRM-60011","accountId":"ACC-8124","exchangeCode":"YRK","bandwidthMbps":100}'
```

```json
HTTP 409
{"type":"about:blank","title":"Conflict","status":409,"detail":"No free port in exchange YRK supports 100 Mbps","instance":"/api/provisioning-orders"}
```

| Class | Package | Responsibility |
|---|---|---|
| `NetworkProvisioningApplication` | (root) | Spring Boot entry point and `Clock` bean |
| `ProvisioningOrder` | `domain` | Order entity; enforces legal lifecycle transitions |
| `OrderStatus` | `domain` | Lifecycle enum with the allowed next states |
| `AccessPort` | `domain` | Access-node port with VLAN and capacity; `assignTo` / `release` |
| `ServiceActivated` | `domain` | Event for topic `provisioning.service-activated` |
| `ProvisioningFailed` | `domain` | Event for topic `provisioning.order-failed` |
| `ProvisioningOrderRepository` | `repository` | Orders, lookup by external order id |
| `AccessPortRepository` | `repository` | Footprint check and locked free-port lookup |
| `ProvisioningService` | `service` | Idempotency, footprint and capacity rules, activation, compensation, cancel |
| `ProvisioningRuleException` | `service` | Business-rule rejection carrying an HTTP status |
| `ProvisioningController` | `api` | `POST`, `GET` and `cancel` endpoints |
| `ProvisioningOrderRequest` / `ProvisioningOrderView` | `api` | Request and response records |
| `ApiExceptionHandler` | `api` | Maps rule violations and illegal transitions to `ProblemDetail` |
| `NetworkActivator` / `InMemoryNetworkActivator` | `integration` | Port to the network controller and its deterministic stub |
| `ProvisioningEventListener` | `integration` | Stand-in for the Kafka consumers |

## UML Diagrams

### Class Diagram

The controller delegates to `ProvisioningService`, which coordinates the two repositories, the `NetworkActivator` port and the event publisher. Lifecycle rules live in `ProvisioningOrder` and `OrderStatus`; port ownership rules live in `AccessPort`.

```mermaid
classDiagram
    class ProvisioningController {
        +submit(ProvisioningOrderRequest) ResponseEntity
        +get(String orderId) ProvisioningOrderView
        +cancel(String orderId) ProvisioningOrderView
    }
    class ProvisioningService {
        +submit(String externalOrderId, String accountId, String exchangeCode, int bandwidthMbps) Submission
        +cancel(String orderId) ProvisioningOrder
        +get(String orderId) ProvisioningOrder
    }
    class Submission {
        <<record>>
        ProvisioningOrder order
        boolean created
    }
    class ProvisioningOrderRepository {
        <<interface>>
        +findByExternalOrderId(String) Optional
    }
    class AccessPortRepository {
        <<interface>>
        +existsByExchangeCode(String) boolean
        +findFirstByExchangeCodeAndAssignedOrderIdIsNullAndMaxBandwidthMbpsGreaterThanEqualOrderByPortIdAsc(String, int) Optional
    }
    class ProvisioningOrder {
        -String orderId
        -String externalOrderId
        -String accountId
        -String exchangeCode
        -int bandwidthMbps
        -OrderStatus status
        -String portId
        -Integer vlanId
        -String failureReason
        +reserve(String portId, int vlanId, Instant now)
        +startActivation(Instant now)
        +activate(Instant now)
        +fail(String reason, Instant now)
        +cancel(Instant now)
        +sameRequestAs(String, String, int) boolean
    }
    class OrderStatus {
        <<enumeration>>
        RECEIVED
        RESOURCES_RESERVED
        ACTIVATING
        ACTIVE
        FAILED
        CANCELLED
        +allowedNext() Set
        +canMoveTo(OrderStatus) boolean
    }
    class AccessPort {
        -String portId
        -String exchangeCode
        -int maxBandwidthMbps
        -int vlanId
        -String assignedOrderId
        +isFree() boolean
        +assignTo(String orderId)
        +release()
    }
    class NetworkActivator {
        <<interface>>
        +activate(String orderId, String portId, int vlanId, int bandwidthMbps) ActivationResult
    }
    class InMemoryNetworkActivator
    class ServiceActivated {
        <<record>>
        String orderId
        String portId
        Instant activatedAt
    }
    class ProvisioningFailed {
        <<record>>
        String orderId
        String reason
        Instant failedAt
    }
    class ProvisioningEventListener {
        +on(ServiceActivated)
        +on(ProvisioningFailed)
        +received() List
    }
    class ApiExceptionHandler
    class ProvisioningRuleException {
        +status() HttpStatus
    }
    ProvisioningController --> ProvisioningService
    ProvisioningService ..> Submission
    ProvisioningService --> ProvisioningOrderRepository
    ProvisioningService --> AccessPortRepository
    ProvisioningService --> NetworkActivator
    ProvisioningService ..> ServiceActivated : publishes
    ProvisioningService ..> ProvisioningFailed : publishes
    ProvisioningService ..> ProvisioningRuleException : throws
    InMemoryNetworkActivator ..|> NetworkActivator
    ProvisioningOrder --> OrderStatus
    ProvisioningOrderRepository ..> ProvisioningOrder
    AccessPortRepository ..> AccessPort
    ProvisioningEventListener ..> ServiceActivated : listens
    ProvisioningEventListener ..> ProvisioningFailed : listens
    ApiExceptionHandler ..> ProvisioningRuleException : handles
```

### Sequence Diagram (control flow)

One `POST /api/provisioning-orders` through the code. The capacity check is the main rule-violation branch; activation success or failure decides which event is published.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as ProvisioningController
    participant Service as ProvisioningService
    participant Orders as ProvisioningOrderRepository
    participant Ports as AccessPortRepository
    participant Activator as NetworkActivator
    participant Publisher as ApplicationEventPublisher
    participant Listener as ProvisioningEventListener
    Client->>Controller: POST /api/provisioning-orders
    Controller->>Service: submit(externalOrderId, accountId, exchangeCode, bandwidthMbps)
    Service->>Orders: findByExternalOrderId(externalOrderId)
    Orders-->>Service: empty
    Service->>Ports: existsByExchangeCode(exchangeCode)
    Ports-->>Service: true
    Service->>Ports: findFirst...OrderByPortIdAsc(exchangeCode, bandwidthMbps)
    alt no free port
        Ports-->>Service: empty
        Service-->>Controller: throw ProvisioningRuleException(409)
        Controller-->>Client: 409 ProblemDetail
    else port found
        Ports-->>Service: AccessPort
        Service->>Service: assignTo, reserve, startActivation
        Service->>Orders: save(order)
        Service->>Activator: activate(orderId, portId, vlanId, bandwidthMbps)
        alt activation succeeded
            Activator-->>Service: ActivationResult(true)
            Service->>Service: order.activate(done)
            Service->>Publisher: publishEvent(ServiceActivated)
            Publisher->>Listener: on(ServiceActivated)
        else activation failed
            Activator-->>Service: ActivationResult(false)
            Service->>Service: port.release(), order.fail(reason, done)
            Service->>Publisher: publishEvent(ProvisioningFailed)
            Publisher->>Listener: on(ProvisioningFailed)
        end
        Service-->>Controller: Submission(order, true)
        Controller-->>Client: 201 ProvisioningOrderView
    end
```

### State Diagram

The `OrderStatus` lifecycle, exactly as `allowedNext()` defines it. `ACTIVE`, `FAILED` and `CANCELLED` are terminal; changing a live service needs a separate modify or cease order.

```mermaid
stateDiagram-v2
    [*] --> RECEIVED
    RECEIVED --> RESOURCES_RESERVED : reserve
    RECEIVED --> FAILED : fail
    RECEIVED --> CANCELLED : cancel
    RESOURCES_RESERVED --> ACTIVATING : startActivation
    RESOURCES_RESERVED --> CANCELLED : cancel
    ACTIVATING --> ACTIVE : activate
    ACTIVATING --> FAILED : fail
    ACTIVE --> [*]
    FAILED --> [*]
    CANCELLED --> [*]
```

### Activity Diagram

The decision logic inside `ProvisioningService.submit`.

```mermaid
flowchart TD
    S(["submit called"]) --> A{"findByExternalOrderId present?"}
    A -- Yes --> B{"sameRequestAs?"}
    B -- Yes --> B1["return Submission(existing, false)"]
    B -- No --> B2["throw 409 already used with different details"]
    A -- No --> C{"existsByExchangeCode?"}
    C -- No --> C1["throw 422 not in the network footprint"]
    C -- Yes --> D{"free port with maxBandwidthMbps >= bandwidthMbps?"}
    D -- No --> D1["throw 409 no free port"]
    D -- Yes --> E["port.assignTo, order.reserve, order.startActivation, save"]
    E --> F["activator.activate"]
    F --> G{"result.success?"}
    G -- Yes --> H["order.activate, publish ServiceActivated"]
    G -- No --> I["port.release, order.fail, publish ProvisioningFailed"]
    H --> R(["return Submission(order, true)"])
    I --> R
```

## AI Opportunities

| Use case | Data it needs | Main risk or control |
|---|---|---|
| **Fallout triage and root-cause suggestion**: an LLM agent reads the failure reason, controller logs and recent changes and proposes the likely cause and fix to the fallout team | Order history, controller responses, device alarms, past resolved tickets | Hallucinated causes; keep it advisory, show the evidence it used, and require a human to approve any network change |
| **Activation failure prediction**: score orders before activation for likely fallout (old firmware, congested OLT, known-bad port) and route them to pre-checks | Historical orders and outcomes, inventory attributes, device health metrics | Bias towards areas with older equipment leading to slower service for those customers; monitor outcomes by region |
| **Capacity forecasting per exchange**: predict when free ports will run out so planning can expand before sales are blocked | Order intake trends, churn, marketing campaigns, inventory | Forecast error leads to wasted capex or blocked sales; use prediction intervals and review with planners |
| **Inventory reconciliation anomaly detection**: flag mismatches between inventory and live network configuration that look like manual changes or leaks | Inventory snapshots, device configuration dumps, change logs | False positives that trigger wrong clean-ups; never auto-release a resource without confirming it is unused on the device |
| **Natural-language order status for agents**: contact-centre agents ask "why is Ana's line not live?" and get a grounded summary | Order status, events, appointment data | Exposure of personal or network-sensitive data; restrict to the agent's authorised accounts and log every query |

## Common Pitfalls

- **Treating provisioning as one synchronous call.** Real activation involves several systems and can take minutes or days. Model it as a state machine with persisted states, timeouts and retries, not a single HTTP request that either works or throws.
- **Check-then-act on resources.** "Find a free port, then assign it" without a lock or unique constraint double-books under load. Lock the row or use an atomic update with a condition.
- **No compensation.** Failing after reservation without releasing resources slowly drains capacity until sales stop. Every step needs an undo, and a reconciler should catch what the undo misses.
- **Releasing after an ambiguous timeout.** The configuration may have been applied. Confirm device state before reusing the resource.
- **Publishing events outside the transaction.** Sending to Kafka before commit (or after, without an outbox) leads to billing for orders that rolled back, or never billing ones that committed.
- **Using "cancel" for live services.** Disconnecting a working service is a cease order with its own business rules (billing end date, equipment return, notice periods). Keep the flows separate.
- **Assuming inventory is the truth.** Networks drift. Build reconciliation and drift alarms from day one.
- **Hard-coding one market's rules.** Install timescales, compensation rules and wholesale obligations vary by country and product. Keep them in configuration and confirm with the regulatory team.
- **Ignoring controller limits.** Hammering an element manager with parallel requests during a migration can cause timeouts and partial configurations. Respect concurrency limits and back off.

## Interview Questions

### Junior

1. **What is the difference between OSS and BSS?**
   BSS handles customer-facing business functions such as CRM, product catalogue, ordering and billing. OSS handles running the network: inventory, provisioning, activation, fault and performance management. Provisioning sits in OSS and receives orders from BSS.
2. **Why do we store an external order id and make it unique?**
   Upstream systems retry requests. The unique external id lets the service recognise a replay and return the existing order instead of provisioning a second service.
3. **What should happen to a reserved port if activation fails?**
   It must be released back to the free pool (compensation), the order marked as failed with a reason, and a failure event published so fallout handling can act.

### Mid-Level

1. **How do you stop two concurrent orders from getting the same port?**
   Do the lookup and assignment in one transaction with a row lock (`SELECT ... FOR UPDATE SKIP LOCKED` in PostgreSQL), and back it with a unique constraint on the assigned order column and an optimistic version. Never rely on an in-memory check.
2. **The network controller times out. What do you do?**
   Treat it as unknown, not failed. Retry with the same idempotency key or query the controller or device for the actual configuration. Only release resources once you know the configuration is absent; otherwise move to `ACTIVE` or raise fallout for manual confirmation.
3. **How do you make sure billing starts exactly once and at the right time?**
   Publish `service-activated` through a transactional outbox, keyed by `orderId`, with the activation timestamp in the payload. Billing deduplicates on `orderId` and event type and uses the payload timestamp, not the time it consumed the message.

### Senior / Architect

1. **Design provisioning for an operator migrating from a legacy monolithic OSS to microservices without stopping sales.**
   Key points: strangler pattern by product or region; a canonical order model (often aligned to TM Forum Open APIs); dual-running with reconciliation; inventory as a single source of truth during migration; feature flags to route orders; rollback plans; clear ownership of in-flight orders that started in the old system.
2. **Should inventory live inside the provisioning service or as a separate system?**
   Key points: co-locating gives a simple transactional invariant ("one resource, one order"); separating supports many consumers (planning, assurance, multiple provisioning flows) but needs reservations with expiry, idempotent APIs and sagas; scale and organisational boundaries; reconciliation requirements either way.
3. **How would you achieve high flow-through while keeping the network safe?**
   Key points: validation and pre-checks before touching devices; idempotent, small-scope configuration changes; per-controller rate limiting and circuit breakers; automatic rollback where devices support it (for example candidate configurations and commit/confirm in NETCONF); canary rollout of new adapter versions per exchange; a kill switch to pause automation; observability of fallout by cause; and human-in-the-loop for ambiguous cases.

## Further Learning

- TM Forum Open APIs: TMF641 Service Ordering, TMF640 Service Activation and Configuration, TMF652 Resource Ordering and TMF639 Resource Inventory
- TM Forum Business Process Framework (eTOM) and Information Framework (SID)
- NETCONF (RFC 6241) and YANG (RFC 7950) for network configuration
- ITU-T G.984 (GPON) and G.9807.1 (XGS-PON) passive optical network standards
- Broadband Forum TR-069 (CWMP) and TR-369 (USP) for customer premises device management
- MEF Lifecycle Service Orchestration (LSO) for carrier Ethernet and wholesale ordering
- Saga pattern and transactional outbox for distributed workflows

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
