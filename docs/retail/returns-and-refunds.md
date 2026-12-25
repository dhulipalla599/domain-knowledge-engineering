---
title: "Returns and Refunds"
domain: "Retail"
generated: '2026-12-25'
author: naveenks720
reviewer: dhulipalla599
example: examples/retail/returns-and-refunds
---

# Returns and Refunds

> **Domain:** Retail · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 25, 2026

> **Runnable code:** [`examples/retail/returns-and-refunds`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/retail/returns-and-refunds)

## Explain It Like I'm Five

Imagine you swap three of your stickers for a toy car at a friend's stall. At home you find the car is not the one you wanted. You take it back, and your friend looks at it carefully: is it the same car, and is it still in one piece? If it is, you get your stickers back and the car goes on the stall again. If you took it back after a whole year, or painted it green, your friend might say no.

In retail, the look-over is the **inspection**, the stickers are the **refund**, and the rule about how long you can wait is the **return window**.

## Business Overview

**Returns and refunds** covers everything that happens when a customer wants to give goods back: deciding whether the return is allowed, moving the item, checking it, paying the customer and deciding what to do with the item.

Why the business cares:

- **Revenue.** A refund reverses a sale. Slow handling also hurts, because a coat that returns to stock in March has missed the winter.
- **Cost.** Every return adds shipping, labour, inspection and often a markdown.
- **Customer experience.** Many shoppers read the return policy before buying, and a slow refund creates support calls and card disputes.
- **Fraud and abuse.** Examples are returning worn clothes, sending back an empty box, or claiming a parcel never arrived.
- **Regulation.** Rights differ widely:
    - In the **EU**, consumers can generally withdraw from an online purchase within 14 days of delivery without giving a reason, with exceptions such as custom-made goods. The **UK** has similar rules.
    - In the **US**, there is no general federal right to return goods that are not faulty. Store policy applies, and some states regulate how it must be displayed.
    - Rights for **faulty** goods are separate from store policy almost everywhere, and a policy cannot remove them.

In the value chain, returns come after order fulfillment and feed back into inventory, finance and supplier claims. The flow of goods from customer to retailer is called **reverse logistics**.

## Real-World Example

**Maya Okafor** buys three linen shirts from the fictional online shop **Harbor & Pine**, in a "3 for $100.00" offer. They arrive on December 15.

1. On December 25 Maya decides to keep two. In the app she picks one shirt and the reason "changed my mind".
2. The system checks the policy: 10 days since delivery is inside the 30-day window, the shirts are not final sale, and all three units are still returnable. It issues an **RMA** and a shipping label.
3. Four days later the parcel reaches the warehouse, and a scan marks the return as received.
4. **Tomás**, an inspector, grades the shirt "as new". It goes back to stock.
5. The refund is worked out from what Maya paid, not from the list price: $33.33 for one of three shirts, less the shop's $5.00 return fee, so **$28.33**.
6. The payment provider sends the money to Maya's original card, and she gets a confirmation. Her bank may take several more days to show it.

If Maya later returns the other two shirts, their values are $33.34 and $33.33. The three add up to exactly $100.00.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Customer | A clear answer, an easy label, a fast refund | Hidden fees, silence, an unfair rejection |
| Warehouse inspector | A quick scan and clear grading rules | Unknown parcels with no RMA |
| Customer care agent | The full history and the power to fix mistakes | Contradicting what the app told the customer |
| Finance analyst | Refunds that match sales, tax and provider reports | Double refunds, unexplained differences |
| Inventory planner | Fast, accurate restocking | Damaged goods sold as new |
| Fraud analyst | Patterns across customers and orders | Organized abuse, and blocking honest shoppers |
| Payment provider | Valid refund requests with stable keys | Duplicate or excessive refunds |

## Use Case Diagram

```mermaid
flowchart LR
  customer["👤 Customer"]
  inspector["👤 Warehouse inspector"]
  care["👤 Customer care agent"]
  finance["👤 Finance analyst"]
  planner["👤 Inventory planner"]
  fraud["👤 Fraud analyst"]
  psp["👤 Payment provider"]
  subgraph returns["Returns system"]
    uc1(["Request return"])
    uc2(["Check eligibility"])
    uc3(["Track return"])
    uc4(["Cancel return"])
    uc5(["Receive parcel"])
    uc6(["Inspect item"])
    uc7(["Issue refund"])
    uc8(["Reconcile refunds"])
    uc9(["Review return patterns"])
  end
  customer --> uc1
  customer --> uc3
  customer --> uc4
  care --> uc3
  care --> uc4
  inspector --> uc5
  inspector --> uc6
  planner --> uc6
  psp --> uc7
  finance --> uc8
  fraud --> uc9
  uc1 -.->|include| uc2
  uc4 -.->|extend| uc3
  uc7 -.->|extend| uc6
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Request return | Customer | Send an item back | RMA and label issued |
| Check eligibility | (included) | Apply window, final-sale and quantity rules | A yes, or a clear reason for no |
| Track return | Customer | Know what happens next | Current status shown |
| Cancel return | Customer | Keep the item after all | Units become returnable again |
| Receive parcel | Warehouse inspector | Confirm arrival | Return marked received |
| Inspect item | Warehouse inspector | Grade the item | Approved or rejected; inventory planner sees the disposition |
| Issue refund | Payment provider | Pay the customer once | Money sent, reference stored |
| Reconcile refunds | Finance analyst | Match refunds to provider reports | No unexplained differences |
| Review return patterns | Fraud analyst | Spot abuse | Suspicious cases flagged for a person |

The runnable example covers the first seven. Reconciliation and pattern review are described here only.

## Key Terms

| Term | Plain-English meaning |
|---|---|
| RMA | Return Merchandise Authorization: the permission to send something back, and its number |
| Return window | How long after delivery a return may be requested |
| Reverse logistics | Moving goods from the customer back to the retailer |
| Disposition | What happens to the item next: restock, quarantine, send back, recycle |
| Grading | Judging the condition of a returned item |
| Final sale | An item sold on the condition that a change of mind is not accepted |
| Seller fault | The item was wrong or defective, so the retailer bears the cost |
| Original tender | The payment method used for the purchase, and the usual target of the refund |
| Proration | Splitting a discounted total fairly across units |
| Instant or advance refund | Paying before inspection, usually for trusted customers |
| Returnless refund | Refunding without asking for the item back, when shipping costs more than it is worth |
| Chargeback | A customer disputes the charge with their bank instead of asking the store |

## Process Flow

The customer asks to return some units of an order line. The system checks the policy, reserves those units and issues an RMA. The warehouse scans the parcel in, and an inspector grades the item. An accepted item creates a refund for a fixed amount, and a rejected one is sent back. The payment provider moves the money, and if it is unavailable the refund stays pending and is retried.

```mermaid
flowchart TD
  A["Customer requests return"] --> B{"Eligible?"}
  B -- "No" --> C["Explain why, offer care contact"]
  B -- "Yes" --> D["Reserve units, issue RMA and label"]
  D --> E{"Customer changes mind?"}
  E -- "Yes" --> F["Cancel and release units"]
  E -- "No" --> G["Warehouse receives parcel"]
  G --> H["Inspector grades item"]
  H --> I{"Condition accepted?"}
  I -- "No" --> J["Reject and send item back"]
  I -- "Yes" --> K["Fix refund amount and disposition"]
  K --> L["Ask provider to refund"]
  L --> M{"Provider confirmed?"}
  M -- "No or unknown" --> N["Stay pending, retry with same key"]
  N --> L
  M -- "Yes" --> O["Refunded, customer notified"]
```

```mermaid
sequenceDiagram
  actor Customer
  participant Returns as Returns service
  actor Inspector as Warehouse inspector
  participant Inventory
  participant PSP as Payment provider
  Customer->>Returns: Request return (1 shirt)
  Returns->>Returns: Check eligibility
  Returns-->>Customer: RMA and label
  Inspector->>Returns: Parcel received
  Inspector->>Returns: Grade "as new"
  Returns->>Inventory: Inspected, restock 1 shirt
  Returns->>PSP: Refund 28.33 with key = RMA
  PSP-->>Returns: Refund reference
  Returns-->>Customer: Refund confirmation
```

## Business Rules and Edge Cases

Policy numbers below are Harbor & Pine's own. Keep yours configurable by country, brand and category.

1. **The window starts at delivery, not at purchase.** The last day counts. Measure when the return is *requested*, so a slow courier does not cost the customer their refund.
2. **The reason changes the rule.** Change of mind: 30 days, item as new, $5.00 fee. Seller fault: 90 days, any condition, no fee, and final sale does not apply. Where the law gives longer rights, the law wins.
3. **A unit can be returned only once.** Track quantities per order line across all returns, including open ones and concurrent requests.
4. **Refund what was paid, not the price tag.** Use the line total after discounts, including tax. Prorate on the running total, because rounding a unit price (3 × 33.33 = 99.99) loses a cent.
5. **A fee never makes a refund negative.** Check too that a fee is legal in the customer's country.
6. **Nothing is refunded before inspection,** unless policy offers advance refunds. Then you need a way to charge again if the item never arrives.
7. **Creating and refunding are idempotent.** A double tap must not create two returns, and a retry must not pay twice.
8. **A timeout is not a failure.** The provider may have paid. Stay pending and retry with the same key.
9. **Rejection is a customer event.** Tell the customer why, keep evidence, and offer a route to appeal. In the EU, a worn item returned within the withdrawal period generally justifies a *reduced* refund rather than none, so the simple reject rule here would not suit EU withdrawals.
10. **The original tender may be gone.** Cards expire and gift cards are thrown away. Split payments need an agreed refund order.

## From Business to System

| Business concept or step | Component | Data entity | Event |
|---|---|---|---|
| Request return | Returns service, `ReturnService.authorize` | `return_request` | `retail.return.authorized.v1` |
| Check eligibility | `ReturnPolicy.checkEligible` | `order_line` (read) | None, a refusal is an HTTP error |
| Units taken once | `OrderLine.commit` | `order_line.committed_quantity` | None |
| Receive parcel | `ReturnService.receive` | `return_request.status` | `retail.return.received.v1` |
| Inspect item | `ReturnService.inspect` | `item_condition`, `disposition`, `refund_amount` | `retail.return.inspected.v1` |
| Restock | Inventory service | Stock record (its own database) | Consumes `retail.return.inspected.v1` |
| Issue refund | `ReturnService.refund`, `RefundGateway` | `refund_reference` | `retail.refund.issued.v1` |
| Cancel return | `ReturnService.cancel` | `return_request.status` | `retail.return.cancelled.v1` |

## Architecture

```mermaid
flowchart LR
  web["Web and mobile app"] --> gw["API gateway"]
  wms["Warehouse scanner app"] --> gw
  gw --> ret["Returns service"]
  ret --> db[("PostgreSQL: returns")]
  db --> relay["Outbox relay"]
  relay --> kafka{{"Apache Kafka"}}
  orders["Order service"] --> kafka
  kafka --> ret
  kafka --> inv["Inventory service"]
  kafka --> notif["Notification service"]
  kafka --> fin["Finance and ledger"]
  kafka --> risk["Fraud analytics"]
  worker["Refund worker"] --> db
  worker --> psp["Payment provider"]
  notif --> carrier["Carrier label API"]
```

- **The returns service owns the decision and the lifecycle.** Eligibility, quantities and the refund amount change together, so they share one database transaction.
- **It keeps its own snapshot of order lines,** fed by delivery events. Returns still work when the order service is down, and later catalog changes cannot alter what was paid.
- **The refund worker is separate from the API.** A slow provider then delays refunds but not customer requests. It is the same codebase, deployed separately.
- **Inventory, notifications and finance only react to events.** None of them can block a return.

The example is one process. The refund worker is replaced by an endpoint you call, and Kafka by in-process events.

## Data Model

```sql
CREATE TABLE order_line (
    id                 TEXT PRIMARY KEY,
    order_id           TEXT          NOT NULL,
    sku                TEXT          NOT NULL,
    description        TEXT          NOT NULL,
    quantity           INT           NOT NULL CHECK (quantity > 0),
    paid_total         NUMERIC(12,2) NOT NULL CHECK (paid_total >= 0),
    currency           CHAR(3)       NOT NULL,
    delivered_on       DATE          NOT NULL,
    final_sale         BOOLEAN       NOT NULL DEFAULT FALSE,
    payment_ref        TEXT          NOT NULL,
    committed_quantity INT           NOT NULL DEFAULT 0,
    approved_quantity  INT           NOT NULL DEFAULT 0,
    approved_amount    NUMERIC(12,2) NOT NULL DEFAULT 0,
    version            BIGINT        NOT NULL DEFAULT 0,
    CHECK (committed_quantity BETWEEN 0 AND quantity),
    CHECK (approved_quantity BETWEEN 0 AND committed_quantity),
    CHECK (approved_amount <= paid_total)
);

CREATE TABLE return_request (
    rma              TEXT PRIMARY KEY,
    order_line_id    TEXT          NOT NULL REFERENCES order_line (id),
    quantity         INT           NOT NULL CHECK (quantity > 0),
    reason           TEXT          NOT NULL,
    status           TEXT          NOT NULL,
    item_condition   TEXT,
    disposition      TEXT,
    refund_amount    NUMERIC(12,2) CHECK (refund_amount >= 0),
    refund_reference TEXT,
    idempotency_key  TEXT          NOT NULL UNIQUE,
    created_at       TIMESTAMPTZ   NOT NULL,
    version          BIGINT        NOT NULL DEFAULT 0
);
CREATE INDEX return_request_open_idx ON return_request (status, created_at);

-- Production only: events are stored in the same transaction as the change.
CREATE TABLE outbox (
    id           UUID PRIMARY KEY,
    topic        TEXT        NOT NULL,
    message_key  TEXT        NOT NULL,  -- the RMA
    payload      JSONB       NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);
```

The check constraints are a safety net: even a bug in the service cannot refund more than was paid for a line. In production, scope the idempotency key to the customer.

```mermaid
erDiagram
  ORDER_LINE ||--o{ RETURN_REQUEST : "is returned by"
  RETURN_REQUEST ||--o{ OUTBOX : "announces changes in"
  ORDER_LINE {
    text id PK
    int quantity
    numeric paid_total
    date delivered_on
    int committed_quantity
    int approved_quantity
    numeric approved_amount
  }
  RETURN_REQUEST {
    text rma PK
    text order_line_id FK
    int quantity
    text reason
    text status
    numeric refund_amount
    text idempotency_key UK
  }
  OUTBOX {
    uuid id PK
    text topic
    text message_key
    jsonb payload
  }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/returns` | Request a return; needs an `Idempotency-Key` header |
| GET | `/api/returns?status=AUTHORIZED` | List returns in one status |
| GET | `/api/returns/{rma}` | Track one return |
| POST | `/api/returns/{rma}/receipt` | Warehouse scan |
| POST | `/api/returns/{rma}/inspection` | Record the grade; approves or rejects |
| POST | `/api/returns/{rma}/refund` | Pay a pending refund; safe to repeat |
| POST | `/api/returns/{rma}/cancellation` | Cancel before the parcel is received |

Request:

```http
POST /api/returns
Idempotency-Key: demo-1
Content-Type: application/json
```

```json
{ "orderLineId": "OL-1001-1", "quantity": 1, "reason": "CHANGED_MIND" }
```

Response, `201 Created`:

```json
{
  "rma": "RMA-C0EA8116-AA1B",
  "orderLineId": "OL-1001-1",
  "quantity": 1,
  "reason": "CHANGED_MIND",
  "status": "AUTHORIZED",
  "condition": null,
  "disposition": null,
  "refundAmount": null,
  "currency": "USD",
  "refundReference": null
}
```

The client never sends an amount; the server works it out. Refusals use the problem format of RFC 9457 with a stable `code`, such as `RETURN_WINDOW_CLOSED`, `FINAL_SALE` or `QUANTITY_EXCEEDED`, so the screen can show the right help.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `retail.return.authorized.v1` | Returns service | Notifications (label), fraud analytics | `rma`, `orderLineId`, `quantity`, `reason` |
| `retail.return.received.v1` | Returns service | Notifications | `rma` |
| `retail.return.inspected.v1` | Returns service | Inventory, notifications, fraud analytics | `rma`, `sku`, `quantity`, `outcome`, `disposition` |
| `retail.return.cancelled.v1` | Returns service | Notifications, fraud analytics | `rma` |
| `retail.refund.issued.v1` | Returns service | Finance, notifications | `rma`, `amount`, `currency`, `refundReference` |

- **Ordering.** Key every message by RMA. Kafka keeps order only within a partition of one topic, so a consumer that reads several of these topics may see "refunded" before "inspected". If that matters, use one topic for the whole lifecycle or carry a version number.
- **Idempotency.** Delivery is usually at least once. Inventory must remember which RMAs it has restocked, or a redelivery adds stock that does not exist.
- **Reliability.** Write events to the outbox in the same transaction as the state change. Publishing straight to Kafka can announce a return that was rolled back.

In the example, plain `@EventListener` methods run synchronously inside the transaction. Real consumers run later and separately.

## Backend Implementation

> The Java tab is the exact code from the runnable example (Spring Boot 3). The Python tab uses FastAPI with SQLAlchemy, and the Node.js tab uses NestJS with TypeORM.

Full source: [`examples/retail/returns-and-refunds`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/retail/returns-and-refunds/src/main/java/com/dke/retail/returns_and_refunds)

### The key rule: `ReturnService.authorize`

A retry gets the original answer. A new request must pass the policy and then reserve its units.

=== "Java"

    ```java
    public ReturnRequest authorize(String idempotencyKey, String orderLineId, int quantity, ReturnReason reason) {
        Optional<ReturnRequest> earlier = returns.findByIdempotencyKey(idempotencyKey);
        if (earlier.isPresent()) {
            return replay(earlier.get(), orderLineId, quantity, reason);
        }
        OrderLine line = orderLines.findById(orderLineId)
                .orElseThrow(() -> notFound("Order line " + orderLineId));
        policy.checkEligible(line, reason, LocalDate.now(clock));
        line.commit(quantity);

        ReturnRequest created = returns.save(
                new ReturnRequest(newRma(), line, quantity, reason, idempotencyKey, clock.instant()));
        events.publishEvent(new ReturnAuthorized(created.getRma(), orderLineId, quantity, reason));
        return created;
    }
    ```

=== "Python"

    ```python
    def authorize(self, idempotency_key: str, order_line_id: str, quantity: int,
                  reason: ReturnReason) -> ReturnRequest:
        # The caller wraps this in `with session.begin():`
        earlier = self.session.scalar(
            select(ReturnRequest).where(ReturnRequest.idempotency_key == idempotency_key))
        if earlier:
            return self._replay(earlier, order_line_id, quantity, reason)

        line = self.session.get(OrderLine, order_line_id)
        if line is None:
            raise not_found(f"Order line {order_line_id}")
        self.policy.check_eligible(line, reason, self.clock.today())
        line.commit(quantity)  # version_id_col on the mapper detects concurrent updates

        created = ReturnRequest(rma=new_rma(), order_line=line, quantity=quantity, reason=reason,
                                idempotency_key=idempotency_key, created_at=self.clock.now(),
                                status=ReturnStatus.AUTHORIZED)
        self.session.add(created)
        self.events.publish(ReturnAuthorized(created.rma, order_line_id, quantity, reason))
        return created
    ```

=== "Node.js"

    ```typescript
    async authorize(idempotencyKey: string, orderLineId: string, quantity: number,
                    reason: ReturnReason): Promise<ReturnRequest> {
      return this.dataSource.transaction(async (tx) => {
        const earlier = await tx.findOne(ReturnRequest, {
          where: { idempotencyKey }, relations: { orderLine: true },
        });
        if (earlier) return this.replay(earlier, orderLineId, quantity, reason);

        // TypeORM does not check versions on save, so lock the row instead.
        const line = await tx.findOne(OrderLine, {
          where: { id: orderLineId }, lock: { mode: 'pessimistic_write' },
        });
        if (!line) throw notFound(`Order line ${orderLineId}`);
        this.policy.checkEligible(line, reason, this.clock.today());
        line.commit(quantity);
        await tx.save(line);

        const created = await tx.save(
          ReturnRequest.authorized(newRma(), line, quantity, reason, idempotencyKey, this.clock.now()));
        await this.events.publish(tx, new ReturnAuthorized(created.rma, orderLineId, quantity, reason));
        return created;
      });
    }
    ```

### Refund arithmetic: `OrderLine.approveRefund`

=== "Java"

    ```java
    /**
     * Value of the next units. Works on the running total rather than a rounded unit price,
     * so refunding every unit always adds up to exactly what was paid.
     */
    public BigDecimal approveRefund(int units) {
        BigDecimal cumulative = paidTotal
                .multiply(BigDecimal.valueOf(approvedQuantity + units))
                .divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
        BigDecimal value = cumulative.subtract(approvedAmount);
        approvedQuantity += units;
        approvedAmount = cumulative;
        return value;
    }
    ```

=== "Python"

    ```python
    def approve_refund(self, units: int) -> Decimal:
        """Value of the next units, from the running total, so all units add up to what was paid."""
        cumulative = (self.paid_total * (self.approved_quantity + units) / self.quantity).quantize(
            Decimal("0.01"), rounding=ROUND_HALF_UP)
        value = cumulative - self.approved_amount
        self.approved_quantity += units
        self.approved_amount = cumulative
        return value
    ```

=== "Node.js"

    ```typescript
    /** Value of the next units, from the running total, so all units add up to what was paid. */
    approveRefund(units: number): Decimal { // decimal.js, never a JavaScript number
      const cumulative = this.paidTotal
        .times(this.approvedQuantity + units)
        .dividedBy(this.quantity)
        .toDecimalPlaces(2, Decimal.ROUND_HALF_UP);
      const value = cumulative.minus(this.approvedAmount);
      this.approvedQuantity += units;
      this.approvedAmount = cumulative;
      return value;
    }
    ```

### The endpoint: `ReturnController.create`

=== "Java"

    ```java
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReturnView create(@RequestHeader("Idempotency-Key") String idempotencyKey,
                             @Valid @RequestBody CreateReturn body) {
        return ReturnView.of(
                service.authorize(idempotencyKey, body.orderLineId(), body.quantity(), body.reason()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/returns", status_code=201, response_model=ReturnView)
    def create(body: CreateReturn,
               idempotency_key: Annotated[str, Header()],
               service: Annotated[ReturnService, Depends(get_return_service)]) -> ReturnView:
        return ReturnView.of(
            service.authorize(idempotency_key, body.order_line_id, body.quantity, body.reason))
    ```

=== "Node.js"

    ```typescript
    @Post() // NestJS answers 201 to POST by default
    async create(@Headers('idempotency-key') idempotencyKey: string,
                 @Body() body: CreateReturnDto): Promise<ReturnView> {
      if (!idempotencyKey) throw new BadRequestException('Idempotency-Key header is required');
      return ReturnView.of(
        await this.service.authorize(idempotencyKey, body.orderLineId, body.quantity, body.reason));
    }
    ```

Two details matter:

- `OrderLine` has a `@Version` field. If two requests take the last unit together, one commits and the other gets `409 CONCURRENT_UPDATE`.
- If two requests with the same new key arrive together, the unique constraint or the version check stops the second. It also gets a 409, and its retry returns the first result.

## Frontend Screen

The request form keeps one idempotency key per attempt, so a double click or network retry is harmless. Changing the form makes it a different request, so it gets a new key.

```tsx
import { useState, type FormEvent } from "react";

type Reason = "CHANGED_MIND" | "WRONG_ITEM" | "DEFECTIVE";
type Props = { orderLineId: string; description: string; maxQuantity: number };

const reasons: Record<Reason, string> = {
  CHANGED_MIND: "I changed my mind",
  WRONG_ITEM: "I received the wrong item",
  DEFECTIVE: "It is faulty",
};

export function ReturnForm({ orderLineId, description, maxQuantity }: Props) {
  const [quantity, setQuantity] = useState(1);
  const [reason, setReason] = useState<Reason>("CHANGED_MIND");
  const [key, setKey] = useState(() => crypto.randomUUID());
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string>();
  const [rma, setRma] = useState<string>();

  async function submit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(undefined);
    try {
      const res = await fetch("/api/returns", {
        method: "POST",
        headers: { "Content-Type": "application/json", "Idempotency-Key": key },
        body: JSON.stringify({ orderLineId, quantity, reason }),
      });
      const body = await res.json();
      if (res.ok) setRma(body.rma);
      else setError(body.detail ?? "We could not create this return.");
    } catch {
      setError("Connection problem. You can safely try again.");
    } finally {
      setBusy(false);
    }
  }

  if (rma) return <p role="status">Return {rma} is approved. We are sending your label.</p>;

  return (
    <form onSubmit={submit}>
      <h2>Return {description}</h2>
      <label>
        Quantity
        <input type="number" min={1} max={maxQuantity} required value={quantity}
          onChange={(e) => { setQuantity(e.target.valueAsNumber || 1); setKey(crypto.randomUUID()); }} />
      </label>
      <label>
        Reason
        <select value={reason}
          onChange={(e) => { setReason(e.target.value as Reason); setKey(crypto.randomUUID()); }}>
          {Object.entries(reasons).map(([value, label]) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>
      </label>
      {reason === "CHANGED_MIND" && <p>A $5.00 return fee will be taken from your refund.</p>}
      {error && <p role="alert">{error}</p>}
      <button disabled={busy}>{busy ? "Sending…" : "Request return"}</button>
    </form>
  );
}
```

Show the fee before the customer submits. In production, read it from the server rather than hard-coding it.

## Cloud Deployment

**Main AWS services**

- **Amazon EKS** runs the returns API, the refund worker and the outbox relay as separate Deployments across Availability Zones.
- **Amazon RDS for PostgreSQL**, Multi-AZ, holds returns and the outbox.
- **Amazon MSK** carries the `retail.return.*` and `retail.refund.*` topics.
- **Amazon S3** stores inspection photos, with a lifecycle rule that deletes them when they are no longer needed.
- **AWS Secrets Manager** and **AWS KMS** hold provider credentials and encryption keys.

The database is the most important resource, because it records who is owed money:

```hcl
resource "aws_db_instance" "returns" {
  identifier                  = "returns-prod"
  engine                      = "postgres"
  engine_version              = "16"
  instance_class              = var.db_instance_class
  allocated_storage           = 100
  max_allocated_storage       = 500
  db_name                     = "returns"
  username                    = "returns_admin"
  manage_master_user_password = true # kept in Secrets Manager, not in state

  multi_az                = true
  storage_encrypted       = true
  kms_key_id              = aws_kms_key.returns.arn
  backup_retention_period = 14
  deletion_protection     = true

  db_subnet_group_name      = aws_db_subnet_group.private.name
  vpc_security_group_ids    = [aws_security_group.returns_db.id]
  final_snapshot_identifier = "returns-prod-final"
}
```

**Security.** Check that the order line belongs to the signed-in customer; without this, anyone can guess IDs and return other people's orders. Only warehouse roles may record an inspection, and only the refund worker's IAM role, through EKS Pod Identity or IRSA, can read the provider credentials. Store provider payment references, never card numbers, which keeps this service out of most PCI DSS scope.

**Scaling.** Returns peak after the holidays, some weeks behind sales. Scale the API on CPU or request rate, and the worker on the number of pending refunds while respecting the provider's rate limits.

**Observability.** Send OpenTelemetry traces and metrics through a collector to CloudWatch. Alongside error rates, watch business signals: age of the oldest `REFUND_PENDING` return, time from receipt to refund, rejection rate per warehouse, and refund value per hour. Alarm on refund age first, because customers notice it first.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | Customers can request returns even if payments or orders are down | Local order-line snapshot; refunds run separately |
| Latency | An eligibility answer feels immediate; a refund may take days | One database transaction for authorization, asynchronous work after it |
| Consistency | Units and amounts are never over-returned | One transaction, optimistic locking and check constraints |
| Correct payment | Each approved return is paid once | RMA as provider key, `REFUNDED` as a final state, daily reconciliation |
| Audit | Every decision can be explained later | Reason, condition, amount and reference stored; an append-only history from events |
| Compliance | Refund deadlines and rights per country are respected | Policy by country, deadline alerts on pending refunds |
| Privacy | Personal data is limited and deleted on time | Events carry IDs, not names or addresses; retention rules for photos |

Agree on latency and refund-time targets with the business, and check refund deadlines with legal for each country.

Provider idempotency keys often expire after a limited time. For an old pending refund, look it up at the provider before trying again.

## Runnable Example

The example is a Spring Boot 3 service that takes a return from authorization to refund. It enforces the return window, final sale, quantity, condition and state rules, prorates discounted lines exactly, and treats creation and refund as safe to retry. Data lives in in-memory H2 with five seeded order lines, the payment provider is a deterministic stub, and Spring events stand in for Kafka.

Source: [`examples/retail/returns-and-refunds`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/retail/returns-and-refunds)

```bash
cd examples/retail/returns-and-refunds
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit + API tests
```

```bash
# 1. Happy path, first step: authorize the return of one shirt -> 201
curl -s -X POST localhost:8080/api/returns -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: demo-1' \
  -d '{"orderLineId":"OL-1001-1","quantity":1,"reason":"CHANGED_MIND"}'
```

```json
{"rma":"RMA-C0EA8116-AA1B","orderLineId":"OL-1001-1","quantity":1,"reason":"CHANGED_MIND",
 "status":"AUTHORIZED","condition":null,"disposition":null,"refundAmount":null,
 "currency":"USD","refundReference":null}
```

```bash
# 2. Rule violation: the jacket was delivered 45 days ago -> 422
curl -s -X POST localhost:8080/api/returns -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: demo-2' \
  -d '{"orderLineId":"OL-1002-1","quantity":1,"reason":"CHANGED_MIND"}'
```

```json
{"type":"about:blank","title":"Unprocessable Entity","status":422,
 "detail":"The return window closed on 2026-12-10","instance":"/api/returns",
 "code":"RETURN_WINDOW_CLOSED"}
```

The RMA is random and the date depends on the day you run it. To finish the happy path, use the RMA you received:

```bash
RMA=RMA-C0EA8116-AA1B   # replace with yours
curl -s -X POST localhost:8080/api/returns/$RMA/receipt
curl -s -X POST localhost:8080/api/returns/$RMA/inspection \
  -H 'Content-Type: application/json' -d '{"condition":"AS_NEW"}'
curl -s -X POST localhost:8080/api/returns/$RMA/refund
```

The last call answers with `"status":"REFUNDED"`, `"refundAmount":28.33` (33.33 for one of three shirts, less the 5.00 return fee) and `"disposition":"RESTOCK"`. Repeat it and you get the same answer, with no second refund.

| Class | Package | Responsibility |
|---|---|---|
| `ReturnController` | `api` | REST endpoints under `/api/returns` |
| `ApiModels` | `api` | Request and response records |
| `ApiExceptionHandler` | `api` | Maps rule violations, races and gateway outages to `ProblemDetail` |
| `ReturnService` | `service` | Runs authorize, receive, inspect, refund and cancel in transactions |
| `ReturnPolicy` | `service` | Window, final sale, condition, disposition and fee rules, with no I/O |
| `ReturnRequest`, `ReturnStatus` | `domain` | The return and its legal state changes |
| `OrderLine` | `domain` | What was paid, which units are taken, refund arithmetic |
| `ReturnReason`, `ItemCondition`, `Disposition` | `domain` | The vocabulary of the policy |
| `ReturnEvent` | `domain` | Sealed interface with one record per topic |
| `RuleViolationException` | `domain` | A refused rule, with a stable code and HTTP status |
| `OrderLineRepository`, `ReturnRequestRepository` | `repository` | Spring Data JPA access |
| `RefundGateway`, `InMemoryRefundGateway` | `integration` | Payment provider port and its stub |
| `ReturnEventListeners` | `integration` | Stand-ins for the inventory and notification consumers |

## UML Diagrams

### Class Diagram

The controller only translates HTTP. `ReturnService` coordinates, while `ReturnPolicy`, `ReturnRequest` and `OrderLine` hold the rules.

```mermaid
classDiagram
  class ReturnController {
    +create(idempotencyKey, body) ReturnView
    +list(status) List~ReturnView~
    +get(rma) ReturnView
    +receive(rma) ReturnView
    +inspect(rma, body) ReturnView
    +refund(rma) ReturnView
    +cancel(rma) ReturnView
  }
  class ReturnService {
    +authorize(idempotencyKey, orderLineId, quantity, reason) ReturnRequest
    +receive(rma) ReturnRequest
    +cancel(rma) ReturnRequest
    +inspect(rma, condition) ReturnRequest
    +refund(rma) ReturnRequest
  }
  class ReturnPolicy {
    +checkEligible(line, reason, today)
    +accepts(reason, condition) boolean
    +dispositionFor(reason, condition) Disposition
    +afterFee(value, reason) BigDecimal
  }
  class ReturnRequest {
    -String rma
    -int quantity
    -BigDecimal refundAmount
    -String idempotencyKey
    +receive()
    +cancel()
    +approve(condition, disposition, refundAmount)
    +reject(condition)
    +markRefunded(reference)
    +requireCanMoveTo(next)
  }
  class OrderLine {
    -String id
    -int quantity
    -BigDecimal paidTotal
    -int committedQuantity
    -BigDecimal approvedAmount
    +commit(units)
    +release(units)
    +approveRefund(units) BigDecimal
  }
  class ReturnStatus {
    <<enumeration>>
    AUTHORIZED
    RECEIVED
    REFUND_PENDING
    REFUNDED
    REJECTED
    CANCELLED
    +canMoveTo(next) boolean
  }
  class ReturnReason {
    <<enumeration>>
    CHANGED_MIND
    WRONG_ITEM
    DEFECTIVE
    +isSellerFault() boolean
  }
  class ItemCondition {
    <<enumeration>>
    AS_NEW
    WORN
    DAMAGED
  }
  class Disposition {
    <<enumeration>>
    RESTOCK
    QUARANTINE
    RETURN_TO_CUSTOMER
  }
  class OrderLineRepository {
    <<interface>>
  }
  class ReturnRequestRepository {
    <<interface>>
    +findByIdempotencyKey(idempotencyKey) Optional
    +findByStatusOrderByCreatedAt(status) List
  }
  class RefundGateway {
    <<interface>>
    +refund(idempotencyKey, paymentRef, amount, currency) String
  }
  class InMemoryRefundGateway
  class ReturnEvent {
    <<interface>>
    +rma() String
  }
  class ReturnAuthorized
  class ReturnReceived
  class ReturnInspected
  class ReturnCancelled
  class RefundIssued
  class ReturnEventListeners {
    +sendLabel(event)
    +restock(event)
    +confirmRefund(event)
    +restocked(sku) int
  }
  ReturnController --> ReturnService
  ReturnService --> ReturnPolicy
  ReturnService --> OrderLineRepository
  ReturnService --> ReturnRequestRepository
  ReturnService --> RefundGateway
  ReturnService ..> ReturnEvent : publishes
  RefundGateway <|.. InMemoryRefundGateway
  ReturnRequest "many" --> "1" OrderLine
  ReturnRequest --> ReturnStatus
  ReturnRequest --> ReturnReason
  ReturnRequest --> ItemCondition
  ReturnRequest --> Disposition
  ReturnEvent <|.. ReturnAuthorized
  ReturnEvent <|.. ReturnReceived
  ReturnEvent <|.. ReturnInspected
  ReturnEvent <|.. ReturnCancelled
  ReturnEvent <|.. RefundIssued
  ReturnEventListeners ..> ReturnEvent : listens
```

### Sequence Diagram (control flow)

This follows `POST /api/returns` with a new idempotency key. When a rule refuses the request, the transaction rolls back and no event is published.

```mermaid
sequenceDiagram
  participant Client
  participant Controller as ReturnController
  participant Service as ReturnService
  participant Policy as ReturnPolicy
  participant Line as OrderLine
  participant Lines as OrderLineRepository
  participant Returns as ReturnRequestRepository
  participant Events as ApplicationEventPublisher
  participant Listener as ReturnEventListeners
  participant Handler as ApiExceptionHandler
  Client->>Controller: POST /api/returns
  Controller->>Service: authorize(key, orderLineId, quantity, reason)
  Service->>Returns: findByIdempotencyKey(key)
  Returns-->>Service: empty
  Service->>Lines: findById(orderLineId)
  Lines-->>Service: OrderLine
  Service->>Policy: checkEligible(line, reason, today)
  alt window closed or final sale
    Policy-->>Handler: RuleViolationException
    Handler-->>Client: 422 ProblemDetail with code
  else eligible
    Policy-->>Service: ok
    Service->>Line: commit(quantity)
    Service->>Returns: save(ReturnRequest)
    Service->>Events: publishEvent(ReturnAuthorized)
    Events->>Listener: sendLabel(event)
    Service-->>Controller: ReturnRequest
    Controller-->>Client: 201 ReturnView
  end
```

### State Diagram

These are the transitions in `ReturnStatus.canMoveTo`. Any other move gives `409 ILLEGAL_TRANSITION`.

```mermaid
stateDiagram-v2
  [*] --> AUTHORIZED : authorize
  AUTHORIZED --> RECEIVED : receive
  AUTHORIZED --> CANCELLED : cancel
  RECEIVED --> REFUND_PENDING : inspect, accepted
  RECEIVED --> REJECTED : inspect, refused
  REFUND_PENDING --> REFUNDED : refund
  REFUNDED --> [*]
  REJECTED --> [*]
  CANCELLED --> [*]
```

A gateway outage causes no transition: the return stays in `REFUND_PENDING`.

### Activity Diagram

This is the decision logic of `ReturnService.authorize`, including the checks inside `ReturnPolicy.checkEligible` and `OrderLine.commit`.

```mermaid
flowchart TD
  S(["authorize"]) --> K{"Idempotency key seen before?"}
  K -- "Yes" --> SAME{"Same line, quantity and reason?"}
  SAME -- "Yes" --> R1["Return the earlier request"]
  SAME -- "No" --> X1["409 IDEMPOTENCY_KEY_REUSED"]
  K -- "No" --> L{"Order line exists?"}
  L -- "No" --> X2["404 NOT_FOUND"]
  L -- "Yes" --> F{"Final sale and not seller fault?"}
  F -- "Yes" --> X3["422 FINAL_SALE"]
  F -- "No" --> W{"Today after last day of window?"}
  W -- "Yes" --> X4["422 RETURN_WINDOW_CLOSED"]
  W -- "No" --> Q{"Enough returnable units?"}
  Q -- "No" --> X5["422 QUANTITY_EXCEEDED"]
  Q -- "Yes" --> C["Commit units and save as AUTHORIZED"]
  C --> E["Publish ReturnAuthorized"]
  E --> D(["Return the new request"])
```

## AI Opportunities

1. **Return abuse scoring.** Flag unusual patterns, such as many high-value returns or empty-box claims.
    - *Data:* return history, inspection results, order and delivery data.
    - *Control:* a person reviews before anyone is refused. Test for bias, since frequent returners may simply have trouble finding their size.
2. **Photo-assisted grading.** A vision model suggests a condition from inspection photos.
    - *Data:* labelled photos by product type.
    - *Control:* the inspector decides, and disagreements are sampled to catch drift.
3. **Preventing returns.** Predict likely size or fit problems and improve the product page.
    - *Data:* return reasons, free-text comments, size charts, reviews.
    - *Control:* measure with an A/B test, and do not hide problems or discourage lawful returns.
4. **Customer service agent.** An LLM answers "where is my refund?" and starts returns through the same API.
    - *Data:* return status and the policy for the customer's country.
    - *Control:* the API enforces every rule and the agent cannot set amounts. Treat customer text as untrusted input, because it may try to instruct the agent.
5. **Disposition choice.** Recommend restock, outlet, repair or recycling for the best recovery.
    - *Data:* resale prices, seasonality, handling costs.
    - *Control:* safety rules come first, so recalled or unhygienic goods are never resold.

## Common Pitfalls

- **Refunding the list price.** Snapshot what was paid, after discounts and with tax, when the order ships.
- **Rounding a unit price.** Prorate from the running total, and use `BigDecimal` or integer minor units. Some currencies, such as the Japanese yen, have no minor unit, so the example's fixed two decimals would need to change.
- **Treating a timeout as a failure.** Paying again with a new key is the classic double refund. Retry with the same key.
- **Calling the provider inside a long transaction.** The example does this for brevity. If the commit fails after the money moved, only the idempotent retry saves you, and slow calls hold database connections. In production, claim the row, commit, call, then record the result in a second transaction.
- **Counting only finished returns.** Open returns must reserve units too.
- **One global policy.** Put country, category and holiday extensions in versioned configuration, and store which version applied.
- **Restocking on arrival.** Stock becomes sellable after inspection, not at the dock.
- **Merging "return" and "refund".** They are separate: there are returns without refunds (exchanges, rejections) and refunds without returns (lost parcels, goodwill).
- **Forgetting the rest of the order.** A return can affect loyalty points, promotion thresholds, tax records and marketplace seller payouts.

## Interview Questions

### Junior

**1. What is the difference between a return and a refund?**
A return is the item coming back. A refund is money going back. They often happen together, but a rejected return has no refund, and a lost parcel may be refunded with nothing returned.

**2. Why use `BigDecimal` rather than `double` for refund amounts?**
A `double` cannot represent most decimal fractions exactly, so small errors appear and build up. `BigDecimal` stores exact decimals and makes you choose the rounding.

**3. Why model the return's status as an enum with allowed transitions?**
It keeps the rules in one place and blocks impossible moves, such as refunding a return that has not been inspected. Scattered `if` checks are easy to miss.

### Mid-Level

**1. A customer paid $100.00 for three items and returns them one at a time. How do you calculate each refund?**
Calculate the rounded cumulative refund after each return and subtract what was already approved: 33.33, then 66.67 − 33.33 = 33.34, then 100.00 − 66.67 = 33.33. The sum is exactly 100.00.

**2. Two requests try to return the last unit at the same moment. What stops both from succeeding?**
Both read the same version of the order line. Optimistic locking lets one update through, and the other fails because the version has changed, so it gets a 409. A row lock with `SELECT ... FOR UPDATE` also works. A check constraint is a good last defence.

**3. The refund call timed out. What do you do?**
The outcome is unknown, so keep the return pending. Retry with the same idempotency key and backoff, or query the provider. Alert when a refund stays pending too long, and use reconciliation to find anything missed.

### Senior / Architect

**1. Design advance refunds, where trusted customers are paid as soon as the carrier scans the parcel.**
A strong answer covers:

- a trigger from carrier events, which may be late, duplicated or false;
- who qualifies, a limit on exposure, and how the decision is explained;
- extra states, because inspection now happens after payment;
- recovering money when the item is missing or wrong, including consent and legal limits;
- measuring loss against customer value.

**2. How would you support ten countries with different return laws?**
A strong answer covers:

- policy as versioned data, with the version stored on each return;
- statutory rights as a floor that store policy can only improve;
- time zones, currencies, tax and refund deadlines;
- legal review and tests with examples per country;
- avoiding a rules engine until simple configuration is not enough.

**3. Finance says refunds in our system do not match the provider's report. How do you investigate, and how do you prevent it?**
A strong answer covers:

- matching line by line on the provider reference and RMA;
- common causes: timing cut-offs, unknown outcomes, manual refunds in the provider's dashboard, currency conversion;
- daily automated reconciliation with owned exception queues;
- the outbox pattern, so finance events are not lost;
- corrections as new entries, never as edits to history.

## Further Learning

- EU Consumer Rights Directive (2011/83/EU)
- UK Consumer Rights Act 2015 and Consumer Contracts Regulations 2013
- PCI DSS (Payment Card Industry Data Security Standard)
- RFC 9457, Problem Details for HTTP APIs
- Transactional outbox and saga patterns
- GS1 standards for identifying products and shipments
- Chargeback and dispute handling in card networks
- Revenue recognition with a right of return (IFRS 15 and ASC 606)

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
