---
title: "Loyalty Program"
domain: "Retail"
generated: '2026-12-11'
author: naveenks720
reviewer: dhulipalla599
example: examples/retail/loyalty-program
---

# Loyalty Program

> **Domain:** Retail · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 11, 2026

> **Runnable code:** [`examples/retail/loyalty-program`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/retail/loyalty-program)

## Explain It Like I'm Five

Imagine your favourite ice-cream shop gives you a sticker card. Every time you buy a cone, you get a sticker. When the card has ten stickers, you can swap them for a free cone. If you are a regular, the shop might give you two stickers per cone instead of one. And the shopkeeper writes every sticker in a little notebook, so nobody can stick on stickers they did not earn.

A retail loyalty program is that sticker card at scale: points are earned on purchases, recorded in a ledger, and spent as discounts, with rules that keep the whole thing fair and financially sound.

## Business Overview

A loyalty program rewards customers for repeat purchases, usually with **points** that can be **redeemed** for discounts, products or partner rewards, and often with **tiers** that give better rates or perks to the most valuable customers. Some retailers run paid programs instead of, or alongside, points (a membership fee in exchange for benefits such as free delivery).

Why the business cares:

- **Revenue and retention.** Members typically visit more often and spend more per year. The program gives the retailer a reason to be chosen over a nearby competitor.
- **Customer data.** A member ID on each basket turns anonymous transactions into a purchase history. That history feeds personalised offers, assortment decisions and retail media.
- **Financial liability.** Unredeemed points are a promise of future value. Under IFRS 15 and ASC 606 the retailer typically defers part of the sale revenue as a contract liability until points are redeemed or expire. Finance cares about the liability and about **breakage**, the points expected never to be redeemed. How this is measured is an accounting judgement each company makes with its auditors.
- **Risk.** Points are a currency, so they attract fraud: account takeover, staff misuse, and return abuse (earn on purchase, return the goods, keep the points).
- **Regulation.** Programs process personal data, so GDPR, CCPA/CPRA and similar laws govern consent, access and deletion. Marketing messages need consent under rules such as PECR (UK) and CAN-SPAM (US). Some jurisdictions regulate expiry of stored value or require clear terms. The rules differ by country, so programs are normally reviewed by local legal teams.

Where it sits in the Retail value chain: loyalty is part of **customer engagement**. It touches the point of sale (POS) and e-commerce checkout (earn and burn), order management (returns reverse points), CRM and marketing (offers and communication), finance (liability) and analytics (segmentation and personalisation).

## Real-World Example

**Harbor & Pine Market**, a fictional regional grocer, runs a points program called **Pine Rewards**: 1 point per whole currency unit spent on eligible items, 100 points = 1.00 off, minimum redemption 500 points in blocks of 100. Gold members earn at 150%.

1. **Asha Verma** is a Gold member with 2,400 points. On Saturday she buys groceries online. Her basket is 92.49, of which 84.99 is eligible (gift cards and tobacco are excluded, and tax does not earn).
2. At checkout she chooses to use 1,500 points. The checkout calls the loyalty service, which checks she is not suspended, that 1,500 is at least 500 and a multiple of 100, and that she has enough points. It **reserves** the points (her available balance drops to 900) and returns a 15.00 discount.
3. The payment provider captures the card payment for the remaining amount. The checkout **confirms** the redemption; the points are now spent for good.
4. When the order is marked complete, the order system tells the loyalty service to **earn** points on the 84.99 eligible spend: 84 whole units at 150% = 126 points. The network times out, so the order system retries; because earning is keyed on the order ID, Asha is only credited once. Her balance becomes 1,026.
5. Asha gets an app notification: "You earned 126 points." The finance team's nightly job reads the day's ledger to update the points liability.
6. If her card had been declined at step 3, the checkout would have **released** the reservation and the 1,500 points would have gone straight back to her balance.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Member (shopper) | Points credited correctly and quickly; easy redemption; clear balance | Missing points, points expiring without warning, a failed redemption at the till |
| Store associate / cashier | A fast lookup and redemption at the till that just works | Long queues while the loyalty call times out; arguing with a customer about points |
| Loyalty program manager | Configurable earn rates, tiers and promotions; engagement metrics | Programme costs running over budget; members not engaging |
| Marketing / CRM team | Purchase history and consent to target offers | Sending messages without consent; poor segmentation |
| Finance | An auditable ledger to value the points liability and breakage | Liability that cannot be reconciled; surprise mass redemptions |
| Fraud and loss prevention | Signals and the power to put an account on hold | Account takeover draining balances, staff abusing manual adjustments |
| Customer service agent | Member history and a controlled way to adjust points | Adjusting the wrong account or without an audit trail |
| POS / e-commerce checkout (system) | Low-latency, idempotent earn and burn APIs | Double credits or double spends when it retries |

## Use Case Diagram

```mermaid
flowchart LR
    member["👤 Member"]
    cashier["👤 Store associate"]
    checkout["👤 Checkout system"]
    agent["👤 Customer service agent"]
    fraud["👤 Fraud analyst"]
    manager["👤 Loyalty program manager"]
    subgraph Loyalty["Loyalty Platform"]
        uc1(["Enroll member"])
        uc2(["Earn points on purchase"])
        uc3(["Redeem points at checkout"])
        uc4(["Check balance and history"])
        uc5(["Validate redemption rules"])
        uc6(["Release held points"])
        uc7(["Adjust points manually"])
        uc8(["Suspend member account"])
        uc9(["Configure earn rates and tiers"])
    end
    member --> uc1
    member --> uc4
    member --> uc3
    cashier --> uc3
    checkout --> uc2
    checkout --> uc3
    agent --> uc7
    agent --> uc4
    fraud --> uc8
    manager --> uc9
    uc3 -.->|include| uc5
    uc6 -.->|extend| uc3
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Enroll member | Member | Join the program | Member record created with BASE tier and zero balance |
| Earn points on purchase | Checkout system | Reward a completed purchase | Points credited once per order and recorded in the ledger |
| Redeem points at checkout | Member / Store associate | Use points as a discount | Points reserved, discount applied, later confirmed |
| Check balance and history | Member | See points and how they were earned | Current balance and ledger entries returned |
| Validate redemption rules | Loyalty Platform | Stop invalid redemptions | Minimum, block size, balance and account status checked |
| Release held points | Checkout system | Return points when checkout fails | Reservation released and points back on the balance |
| Adjust points manually | Customer service agent | Fix a missing or wrong credit | Adjustment recorded with reason and agent ID |
| Suspend member account | Fraud analyst | Stop suspected fraud | Account cannot redeem until reviewed |
| Configure earn rates and tiers | Loyalty program manager | Change program economics | New rules effective from a given date |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Earn / accrual | Points credited to a member, usually for a purchase |
| Burn / redemption | Points spent for a discount, product or reward |
| Points ledger | The append-only list of every points movement; the balance is derived from it |
| Tier | A status level (for example Silver, Gold) with better earn rates or perks, normally based on spend in a qualifying period |
| Earn rate / multiplier | How many points a unit of spend earns, often varied by tier or promotion |
| Eligible spend | The part of the basket that earns points; commonly excludes tax, gift cards and regulated products |
| Reservation / hold | Points set aside during checkout so they cannot be spent twice before payment completes |
| Breakage | Points expected never to be redeemed; important for finance |
| Points liability | The accounting obligation for points issued but not yet redeemed or expired |
| Expiry | Rule that removes points after a period, often of inactivity; varies by program and local law |
| Reversal / clawback | Removing points earned on a purchase that was later returned or cancelled |
| Coalition program | A program shared by several brands where points are earned and burned across partners |

## Process Flow

A shopper identifies as a member (card, app or phone number). If they want to use points, the checkout asks the loyalty service to reserve them; invalid or unaffordable requests are rejected and the shopper pays in full. Payment is attempted; on success the reservation is confirmed, on failure it is released. When the order completes, the order or POS system sends an earn request for the eligible spend. Duplicates are ignored, the tier rate is applied, the ledger is written, and events notify CRM and finance. Returns later reverse the earned points.

```mermaid
flowchart TD
    A["Shopper identifies as member"] --> B{"Wants to redeem?"}
    B -- No --> P["Take payment"]
    B -- Yes --> C{"Member suspended?"}
    C -- Yes --> X1["Reject: account on hold"]
    X1 --> P
    C -- No --> D{"At least 500 and whole blocks of 100?"}
    D -- No --> X2["Reject: invalid amount"]
    X2 --> P
    D -- Yes --> E{"Enough points?"}
    E -- No --> X3["Reject: insufficient points"]
    X3 --> P
    E -- Yes --> F["Reserve points and apply discount"]
    F --> P
    P --> G{"Payment captured?"}
    G -- No --> R["Release reservation"]
    G -- Yes --> H["Confirm redemption"]
    H --> I["Order completed"]
    I --> J{"Earn already recorded for this order?"}
    J -- Yes --> K["Return original entry"]
    J -- No --> L["Credit eligible spend x tier rate"]
    L --> M["Write ledger entry and publish event"]
    M --> N{"Order later returned?"}
    N -- Yes --> O["Reverse earned points"]
    N -- No --> Z["Done"]
```

```mermaid
sequenceDiagram
    actor Shopper
    participant Checkout
    participant Loyalty as Loyalty Service
    participant Payments as Payment Provider
    participant Kafka
    participant CRM
    Shopper->>Checkout: Pay with 1500 points
    Checkout->>Loyalty: Reserve 1500 points for ORD-60002
    Loyalty-->>Checkout: RESERVED, discount 15.00
    Checkout->>Payments: Capture remaining amount
    Payments-->>Checkout: Captured
    Checkout->>Loyalty: Confirm redemption
    Loyalty->>Kafka: loyalty.redemption-confirmed
    Checkout->>Loyalty: Earn on eligible spend 84.99
    Loyalty->>Kafka: loyalty.points-earned
    Kafka->>CRM: Points earned
    CRM-->>Shopper: You earned 126 points
```

## Business Rules and Edge Cases

- **Idempotent earn.** POS and order systems retry. Key every earn on the source transaction (order ID, or store + till + transaction number) with a unique constraint. A replay must return the original result, not credit again.
- **Reserve, then confirm or release.** Deducting points only after payment allows the same points to be spent twice in parallel checkouts. Deducting them permanently before payment loses them when the card is declined. Use a hold with a timeout, and a sweeper that releases stale holds.
- **Concurrent spend.** Two devices can redeem at the same moment. Guard the balance with optimistic locking or a row lock, and never let it go negative unless the program explicitly allows it (some allow negative balances after a return clawback).
- **Money rounding.** Decide and document how spend converts to points: whole units rounded down, per line or per basket, before or after discounts. Per-line rounding and per-basket rounding give different totals. Use decimal types, never floating point.
- **Eligible spend.** Tax, gift cards, lottery, tobacco, alcohol or pharmacy items are commonly excluded, and what is allowed varies by country and state. Points paid for with points should usually not earn again.
- **Returns and partial returns.** Reverse points in proportion to the returned eligible amount. If the points were already spent, the program must decide: take the balance negative, deduct from the refund, or absorb the cost. Write it down.
- **Expiry and time zones.** Expiry dates should be computed in a defined time zone and communicated in advance. Some jurisdictions restrict expiry of stored value; check local law.
- **Tier qualification.** Qualification usually uses a rolling or calendar period of spend; returns should reduce qualifying spend; downgrades are often delayed to a grace period.
- **Suspended accounts.** Fraud holds normally block redemption but may still allow earning, so the member is not penalised if cleared.
- **Personal data.** Deleting a member under GDPR or CCPA must not break the financial ledger. Pseudonymise the member, keep the anonymous ledger for accounting.
- **Partial failure.** The ledger write and the event must not diverge. Use a transactional outbox so an event is only published for a committed ledger entry, and make consumers idempotent.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Member and tier | Member service | `member` | `loyalty.member-enrolled` (production) |
| Earn points on purchase | Loyalty ledger service | `ledger_entry` (EARN) | `loyalty.points-earned` |
| Reserve points at checkout | Loyalty ledger service | `redemption` (RESERVED), `ledger_entry` (REDEEM) | `loyalty.points-reserved` |
| Confirm after payment | Loyalty ledger service | `redemption` (CONFIRMED) | `loyalty.redemption-confirmed` |
| Release on failed payment | Loyalty ledger service | `redemption` (RELEASED), `ledger_entry` (RELEASE) | `loyalty.redemption-released` |
| Reverse on return | Loyalty ledger service, order system consumer | `ledger_entry` (REVERSAL, production) | `loyalty.points-reversed` (production) |
| Notify member | Notification consumer, CRM adapter | none | consumes `loyalty.points-earned` |
| Value the liability | Finance consumer, data warehouse | ledger snapshot | consumes all `loyalty.*` topics |
| Fraud hold | Member service, admin API | `member.suspended` | `loyalty.member-suspended` (production) |

## Architecture

```mermaid
flowchart LR
    POS["Store POS"] --> GW["API Gateway"]
    WEB["E-commerce checkout"] --> GW
    APP["Member app"] --> GW
    GW --> LS["Loyalty Service"]
    LS --> DB[("PostgreSQL: members, ledger, redemptions")]
    LS --> OB[("Outbox table")]
    OB --> RELAY["Outbox relay"]
    RELAY --> K{{"Apache Kafka: loyalty.* topics"}}
    OMS["Order Management"] -->|"order.completed / order.returned"| K
    K --> LS
    K --> NOTIF["Notification Consumer"]
    NOTIF --> CRM["CRM / messaging platform"]
    K --> FIN["Finance and analytics consumer"]
    FIN --> DWH[("Data warehouse")]
    K --> FRAUD["Fraud scoring"]
    FRAUD -->|"suspend"| LS
```

The **Loyalty Service** owns members, the points ledger and redemptions, because the balance and the rules that change it must sit in one transaction boundary: splitting "balance" and "ledger" into separate services would make every earn a distributed transaction. Everything else integrates through events. Order management publishes purchase and return facts that the loyalty service consumes; CRM, finance and fraud consume loyalty events without the checkout waiting on them. The checkout path (reserve, confirm, release) is synchronous because the shopper is waiting for a discount. Earn is asynchronous in production because nobody waits for it.

## Data Model

```sql
CREATE TABLE member (
    id              VARCHAR(20)  PRIMARY KEY,
    name            VARCHAR(200) NOT NULL,
    tier            VARCHAR(10)  NOT NULL CHECK (tier IN ('BASE', 'SILVER', 'GOLD')),
    points_balance  INTEGER      NOT NULL CHECK (points_balance >= 0),
    suspended       BOOLEAN      NOT NULL DEFAULT FALSE,
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE ledger_entry (
    id               VARCHAR(36)  PRIMARY KEY,
    member_id        VARCHAR(20)  NOT NULL REFERENCES member (id),
    type             VARCHAR(10)  NOT NULL CHECK (type IN ('EARN', 'REDEEM', 'RELEASE')),
    points           INTEGER      NOT NULL,          -- signed: + adds, - removes
    order_id         VARCHAR(40)  NOT NULL,
    idempotency_key  VARCHAR(80)  NOT NULL UNIQUE,   -- EARN:<order>, REDEEM:<redemption>, RELEASE:<redemption>
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_ledger_member_time ON ledger_entry (member_id, created_at);

CREATE TABLE redemption (
    id          VARCHAR(36) PRIMARY KEY,
    member_id   VARCHAR(20) NOT NULL REFERENCES member (id),
    order_id    VARCHAR(40) NOT NULL UNIQUE,
    points      INTEGER     NOT NULL CHECK (points > 0),
    status      VARCHAR(10) NOT NULL CHECK (status IN ('RESERVED', 'CONFIRMED', 'RELEASED')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE outbox_event (
    id           UUID         PRIMARY KEY,
    topic        VARCHAR(100) NOT NULL,
    event_key    VARCHAR(40)  NOT NULL,              -- member_id, for per-member ordering
    payload      JSONB        NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);
```

```mermaid
erDiagram
    MEMBER ||--o{ LEDGER_ENTRY : has
    MEMBER ||--o{ REDEMPTION : makes
    REDEMPTION ||--|{ LEDGER_ENTRY : "is recorded by"
    MEMBER {
        string id PK
        string name
        string tier
        int points_balance
        boolean suspended
        bigint version
    }
    LEDGER_ENTRY {
        string id PK
        string member_id FK
        string type
        int points
        string order_id
        string idempotency_key UK
        timestamp created_at
    }
    REDEMPTION {
        string id PK
        string member_id FK
        string order_id UK
        int points
        string status
        timestamp created_at
    }
    OUTBOX_EVENT {
        uuid id PK
        string topic
        string event_key
        json payload
        timestamp published_at
    }
```

The `points_balance` column is a cached projection of `SUM(ledger_entry.points)`; a nightly reconciliation job should prove they agree.

## APIs

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/members/{memberId}` | Member, tier, available balance and status |
| GET | `/api/members/{memberId}/ledger` | Points history |
| POST | `/api/members/{memberId}/earn` | Credit points for a completed order (idempotent per order) |
| POST | `/api/members/{memberId}/redemptions` | Reserve points against an order at checkout |
| POST | `/api/redemptions/{redemptionId}/confirm` | Make a reservation final after payment |
| POST | `/api/redemptions/{redemptionId}/release` | Return held points after a failed or abandoned checkout |

Most important endpoint, reserve points:

```json
POST /api/members/M-1001/redemptions
{
  "orderId": "ORD-60002",
  "points": 1500
}
```

```json
HTTP/1.1 201 Created
{
  "redemption": {
    "id": "6f1c2a5e-8d0b-4c41-9d7e-2b8f1e0a9c13",
    "memberId": "M-1001",
    "orderId": "ORD-60002",
    "points": 1500,
    "discountValue": 15.00,
    "status": "RESERVED"
  },
  "balanceAfter": 1026
}
```

Repeating the same request returns `200 OK` with the same redemption. A different member or point amount for the same order returns `409 Conflict`.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `loyalty.points-earned` | Loyalty Service | Notification, finance, analytics, tier evaluation | `memberId`, `orderId`, `points`, `balanceAfter` |
| `loyalty.points-reserved` | Loyalty Service | Fraud scoring, analytics | `memberId`, `redemptionId`, `orderId`, `points` |
| `loyalty.redemption-confirmed` | Loyalty Service | Notification, finance (liability release) | `memberId`, `redemptionId`, `orderId`, `points` |
| `loyalty.redemption-released` | Loyalty Service | Analytics, fraud scoring | `memberId`, `redemptionId`, `orderId`, `points` |
| `order.completed` / `order.returned` | Order Management | Loyalty Service (earn / reverse) | `orderId`, `memberId`, `eligibleAmount`, lines |

Ordering and idempotency:

- Key every `loyalty.*` event by `memberId` so one member's events land on one partition in order; finance can then replay a member's balance.
- Kafka delivers at least once. Consumers dedupe on an event ID (or the ledger idempotency key) and must tolerate a replay.
- An `order.returned` can arrive before `order.completed` has been processed if they come from different partitions. Key order events by `orderId`, and park or retry a reversal whose earn has not yet been recorded.
- Publish via a transactional outbox so an event never exists without its committed ledger entry, and vice versa.

## Backend Implementation

> The Java tab is the runnable example's code; the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses Express with TypeScript.

The redemption rules live on the `Member` entity, so they apply no matter which service method calls them. Full source: [`Member.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/retail/loyalty-program/src/main/java/com/dke/retail/loyalty_program/domain/Member.java).

=== "Java"

    ```java
    /** Places a hold on points for a checkout. The core redemption rules live here. */
    public void reserve(int points) {
        if (suspended) {
            throw new LoyaltyException.MemberSuspended(id);
        }
        if (points < MIN_REDEMPTION || points % REDEMPTION_BLOCK != 0) {
            throw new LoyaltyException.InvalidRedemption("Redemptions must be at least " + MIN_REDEMPTION
                    + " points in blocks of " + REDEMPTION_BLOCK + ", was " + points);
        }
        if (points > pointsBalance) {
            throw new LoyaltyException.InsufficientPoints(id, pointsBalance, points);
        }
        pointsBalance -= points;
    }
    ```

=== "Python"

    ```python
    MIN_REDEMPTION = 500
    REDEMPTION_BLOCK = 100

    class Member(Base):
        __tablename__ = "member"
        id: Mapped[str] = mapped_column(primary_key=True)
        points_balance: Mapped[int]
        suspended: Mapped[bool] = mapped_column(default=False)
        version: Mapped[int] = mapped_column(default=0)
        __mapper_args__ = {"version_id_col": version}

        def reserve(self, points: int) -> None:
            """Places a hold on points for a checkout. The core redemption rules live here."""
            if self.suspended:
                raise MemberSuspended(self.id)
            if points < MIN_REDEMPTION or points % REDEMPTION_BLOCK != 0:
                raise InvalidRedemption(
                    f"Redemptions must be at least {MIN_REDEMPTION} points "
                    f"in blocks of {REDEMPTION_BLOCK}, was {points}")
            if points > self.points_balance:
                raise InsufficientPoints(self.id, self.points_balance, points)
            self.points_balance -= points
    ```

=== "Node.js"

    ```typescript
    export const MIN_REDEMPTION = 500;
    export const REDEMPTION_BLOCK = 100;

    export class Member {
      constructor(
        readonly id: string,
        public pointsBalance: number,
        public suspended = false,
        public version = 0,
      ) {}

      /** Places a hold on points for a checkout. The core redemption rules live here. */
      reserve(points: number): void {
        if (this.suspended) throw new MemberSuspended(this.id);
        if (points < MIN_REDEMPTION || points % REDEMPTION_BLOCK !== 0) {
          throw new InvalidRedemption(
            `Redemptions must be at least ${MIN_REDEMPTION} points in blocks of ${REDEMPTION_BLOCK}, was ${points}`);
        }
        if (points > this.pointsBalance) {
          throw new InsufficientPoints(this.id, this.pointsBalance, points);
        }
        this.pointsBalance -= points;
      }
    }
    ```

The controller endpoint returns `201` for a new reservation and `200` for an idempotent replay. `LoyaltyService.reserve` loads the member, returns the existing redemption for a repeated order, otherwise calls `member.reserve(points)`, saves the redemption and ledger entry, and publishes `loyalty.points-reserved`. Full source: [`LoyaltyController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/retail/loyalty-program/src/main/java/com/dke/retail/loyalty_program/api/LoyaltyController.java).

=== "Java"

    ```java
    @PostMapping("/members/{memberId}/redemptions")
    public ResponseEntity<ReserveResponse> redeem(@PathVariable String memberId,
                                                  @Valid @RequestBody RedeemRequest request) {
        var result = service.reserve(memberId, request.orderId(), request.points());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ReserveResponse.from(result));
    }
    ```

=== "Python"

    ```python
    class RedeemRequest(BaseModel):
        orderId: str = Field(min_length=1)
        points: int = Field(gt=0)

    @router.post("/members/{member_id}/redemptions")
    def redeem(member_id: str, request: RedeemRequest, response: Response,
               service: LoyaltyService = Depends(get_loyalty_service)) -> ReserveResponse:
        result = service.reserve(member_id, request.orderId, request.points)
        response.status_code = 201 if result.created else 200
        return ReserveResponse.from_result(result)
    ```

=== "Node.js"

    ```typescript
    const RedeemRequest = z.object({ orderId: z.string().min(1), points: z.number().int().positive() });

    router.post("/members/:memberId/redemptions", async (req, res, next) => {
      try {
        const request = RedeemRequest.parse(req.body);
        const result = await service.reserve(req.params.memberId, request.orderId, request.points);
        res.status(result.created ? 201 : 200).json(ReserveResponse.from(result));
      } catch (err) {
        next(err); // error middleware maps rule violations to RFC 9457 problem details
      }
    });
    ```

## Frontend Screen

The most important screen is the checkout "Use your points" panel: show the balance, let the shopper choose a valid amount, and reserve it.

```tsx
import { useEffect, useState } from "react";

type Member = { id: string; name: string; tier: string; pointsBalance: number; suspended: boolean };
type ReserveResponse = {
  redemption: { id: string; points: number; discountValue: number; status: string };
  balanceAfter: number;
};

const MIN = 500;
const BLOCK = 100;

export function RedeemPointsPanel({ memberId, orderId, onApplied }: {
  memberId: string;
  orderId: string;
  onApplied: (redemptionId: string, discount: number) => void;
}) {
  const [member, setMember] = useState<Member | null>(null);
  const [points, setPoints] = useState(MIN);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    fetch(`/api/members/${memberId}`).then((r) => r.json()).then(setMember);
  }, [memberId]);

  if (!member) return <p>Loading points…</p>;
  const max = Math.floor(member.pointsBalance / BLOCK) * BLOCK;
  if (member.suspended || max < MIN) {
    return <p>You have {member.pointsBalance} points. Redemptions start at {MIN}.</p>;
  }

  async function apply() {
    setBusy(true);
    setError(null);
    const res = await fetch(`/api/members/${memberId}/redemptions`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ orderId, points }),
    });
    setBusy(false);
    if (!res.ok) {
      setError((await res.json()).detail ?? "Could not apply points");
      return;
    }
    const body: ReserveResponse = await res.json();
    onApplied(body.redemption.id, body.redemption.discountValue);
  }

  return (
    <section aria-labelledby="points-heading">
      <h2 id="points-heading">Use your Pine Rewards points</h2>
      <p>{member.tier} member · {member.pointsBalance} points available</p>
      <label>
        Points to use: <strong>{points}</strong> (saves {(points / 100).toFixed(2)})
        <input type="range" min={MIN} max={max} step={BLOCK} value={points}
               onChange={(e) => setPoints(Number(e.target.value))} />
      </label>
      <button onClick={apply} disabled={busy}>{busy ? "Applying…" : "Apply points"}</button>
      {error && <p role="alert">{error}</p>}
    </section>
  );
}
```

The server enforces the same rules; the slider only prevents obviously invalid choices.

## Cloud Deployment

Main AWS services:

- **Amazon EKS** runs the loyalty service, outbox relay and consumers as separate Deployments.
- **Amazon RDS for PostgreSQL** or **Aurora PostgreSQL** (Multi-AZ) holds members, ledger and redemptions.
- **Amazon MSK** provides Apache Kafka for the `loyalty.*` and `order.*` topics.
- **API Gateway** or an **Application Load Balancer** with AWS WAF fronts the APIs; POS traffic often comes over a private connection.
- **AWS Secrets Manager** holds DB credentials; **AWS KMS** encrypts data at rest.
- **Amazon CloudWatch** and **AWS X-Ray** (or another OpenTelemetry backend) receive telemetry.

The most important resource is the ledger database:

```hcl
resource "aws_db_instance" "loyalty" {
  identifier                   = "loyalty-ledger"
  engine                       = "postgres"
  engine_version               = "16"
  instance_class               = "db.r6g.large"
  allocated_storage            = 200
  multi_az                     = true
  storage_encrypted            = true
  kms_key_id                   = aws_kms_key.loyalty.arn
  db_subnet_group_name         = aws_db_subnet_group.private.name
  vpc_security_group_ids       = [aws_security_group.loyalty_db.id]
  username                     = "loyalty_app"
  manage_master_user_password  = true
  backup_retention_period      = 35
  deletion_protection          = true
  performance_insights_enabled = true
}
```

- **Security:** pods use IAM Roles for Service Accounts (IRSA); the database sits in private subnets; PII (name, email, phone) is encrypted and access-logged; admin adjustment endpoints need a separate role and four-eyes approval above a threshold.
- **Scaling:** the service is stateless and scales with a Horizontal Pod Autoscaler on CPU and request rate. Expect peaks on promotion days and holiday weekends; load test double-points campaigns. Kafka partitions keyed by `memberId` bound consumer parallelism, so size partitions for peak.
- **Observability:** the OpenTelemetry Java agent traces checkout → loyalty → PostgreSQL → outbox; the OpenTelemetry Collector exports metrics and traces to CloudWatch. Useful metrics: reserve latency p99, reserve rejection rate by reason, stale reservations, outbox lag, and the daily balance-vs-ledger reconciliation result. Alarm on any reconciliation mismatch.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | Checkout must not fail because loyalty is down | Multi-AZ RDS and multiple pods; the checkout treats loyalty as optional and lets the shopper pay without points; earn is asynchronous and catches up from Kafka |
| Latency | Reserve and balance calls fast enough for a till queue (teams commonly target a few hundred ms p99) | Single-row updates with an index on member ID; no synchronous calls to CRM or finance on the checkout path |
| Consistency | No double credit, no double spend, balance never drifts from ledger | Unique idempotency keys, unique `order_id` on redemption, optimistic locking on `member`, ledger and balance in one transaction, nightly reconciliation |
| Audit | Every point traceable to a source transaction or an authorised person | Append-only ledger with order ID and timestamps; manual adjustments carry agent ID and reason; ledger rows are never updated or deleted |
| Compliance | Personal data rights, marketing consent, accounting | PII separated from the ledger so it can be erased or pseudonymised; consent checked before notifications; ledger exports for revenue-deferral reporting |
| Durability | Points are a financial liability | Automated backups with point-in-time recovery, deletion protection, outbox to avoid lost events |

## Runnable Example

The example is a small Spring Boot service for Harbor & Pine Market's Pine Rewards program. It credits points on purchases using tier rates and is idempotent per order. It reserves points at checkout under three rules: the member is not suspended, the amount is at least 500 in blocks of 100, and the balance covers it. Reservations are then confirmed or released, every movement is written to an append-only ledger, and the four `loyalty.*` domain events are published to in-process listeners that stand in for Kafka consumers. It runs on H2 with seeded members and needs no external services.

Source: [`examples/retail/loyalty-program`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/retail/loyalty-program)

```bash
cd examples/retail/loyalty-program
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the unit and API tests
```

Earn points for Asha (GOLD) on an 84.99 basket:

```bash
curl -s -X POST localhost:8080/api/members/M-1001/earn \
  -H 'Content-Type: application/json' \
  -d '{"orderId":"ORD-60001","eligibleAmount":84.99}'
```

```json
{"entryId":"<uuid>","memberId":"M-1001","orderId":"ORD-60001","pointsEarned":126,"balanceAfter":2526}
```

Try to redeem 500 points for Tom, who only has 300:

```bash
curl -s -X POST localhost:8080/api/members/M-1002/redemptions \
  -H 'Content-Type: application/json' \
  -d '{"orderId":"ORD-60010","points":500}'
```

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Member M-1002 has 300 points, cannot redeem 500","instance":"/api/members/M-1002/redemptions"}
```

| Class | Package | Responsibility |
|---|---|---|
| `Member` | `domain` | Member, tier and available balance; `reserve()` enforces the redemption rules |
| `Tier` | `domain` | `BASE`, `SILVER`, `GOLD`; `pointsFor()` converts eligible spend into points |
| `LedgerEntry` | `domain` | Append-only points movement (`EARN`, `REDEEM`, `RELEASE`) with a unique idempotency key |
| `Redemption` | `domain` | Points held against one order; enforces lifecycle transitions |
| `RedemptionStatus` | `domain` | `RESERVED`, `CONFIRMED`, `RELEASED` and the legal moves |
| `LoyaltyEvent` | `domain` | Sealed interface of event records, one per Kafka topic |
| `LoyaltyException` | `domain` | Sealed hierarchy of business-rule violations |
| `MemberRepository`, `LedgerEntryRepository`, `RedemptionRepository` | `repository` | Spring Data JPA access |
| `LoyaltyService` | `service` | Earn, reserve, confirm, release; writes the ledger and publishes events |
| `LoyaltyController` | `api` | REST endpoints |
| `LoyaltyDtos` | `api` | Request and response records |
| `ApiExceptionHandler` | `api` | Maps violations to `ProblemDetail` (400, 403, 404, 409, 422) |
| `MemberNotifier`, `StubMemberNotifier` | `integration` | Port to the CRM / messaging platform and its in-memory stub |
| `LoyaltyEventListeners` | `integration` | `@EventListener` stand-ins for Kafka consumers |

## UML Diagrams

### Class Diagram

The controller delegates to `LoyaltyService`, which loads entities through the repositories, lets `Member` and `Redemption` enforce their own rules, and publishes `LoyaltyEvent` records that `LoyaltyEventListeners` consume.

```mermaid
classDiagram
    class LoyaltyController {
        +member(memberId) MemberResponse
        +ledger(memberId) List
        +earn(memberId, EarnRequest) ResponseEntity
        +redeem(memberId, RedeemRequest) ResponseEntity
        +confirm(redemptionId) RedemptionResponse
        +release(redemptionId) RedemptionResponse
    }
    class LoyaltyService {
        +earn(memberId, orderId, eligibleAmount) EarnResult
        +reserve(memberId, orderId, points) ReserveResult
        +confirm(redemptionId) Redemption
        +release(redemptionId) Redemption
        +member(memberId) Member
        +ledger(memberId) List
    }
    class Member {
        -String id
        -String name
        -Tier tier
        -int pointsBalance
        -boolean suspended
        -long version
        +credit(points)
        +reserve(points)
        +suspend()
    }
    class Tier {
        <<enumeration>>
        BASE
        SILVER
        GOLD
        +pointsFor(eligibleAmount) int
    }
    class LedgerEntry {
        -String id
        -String memberId
        -Type type
        -int points
        -String orderId
        -String idempotencyKey
    }
    class Redemption {
        -String id
        -String memberId
        -String orderId
        -int points
        -RedemptionStatus status
        +confirm()
        +release()
        +discountValue() BigDecimal
    }
    class RedemptionStatus {
        <<enumeration>>
        RESERVED
        CONFIRMED
        RELEASED
        +canMoveTo(next) boolean
    }
    class LoyaltyEvent {
        <<interface>>
        +topic() String
        +memberId() String
    }
    class MemberRepository {
        <<interface>>
    }
    class LedgerEntryRepository {
        <<interface>>
        +findByIdempotencyKey(key) Optional
        +findByMemberIdOrderByCreatedAtAsc(memberId) List
    }
    class RedemptionRepository {
        <<interface>>
        +findByOrderId(orderId) Optional
    }
    class LoyaltyEventListeners {
        +onAnyEvent(LoyaltyEvent)
        +onPointsEarned(PointsEarned)
        +onRedemptionConfirmed(RedemptionConfirmed)
    }
    class MemberNotifier {
        <<interface>>
        +notify(memberId, message)
    }
    class StubMemberNotifier
    LoyaltyController --> LoyaltyService
    LoyaltyService --> MemberRepository
    LoyaltyService --> LedgerEntryRepository
    LoyaltyService --> RedemptionRepository
    LoyaltyService ..> LoyaltyEvent : publishes
    MemberRepository --> Member
    LedgerEntryRepository --> LedgerEntry
    RedemptionRepository --> Redemption
    Member --> Tier
    Redemption --> RedemptionStatus
    LoyaltyEventListeners ..> LoyaltyEvent : consumes
    LoyaltyEventListeners --> MemberNotifier
    StubMemberNotifier ..|> MemberNotifier
```

### Sequence Diagram (control flow)

A `POST /api/members/{memberId}/redemptions` request through the code. Rule violations throw from `Member.reserve` and are turned into a `ProblemDetail` by `ApiExceptionHandler`; nothing is saved or published.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as LoyaltyController
    participant Service as LoyaltyService
    participant Members as MemberRepository
    participant Redemptions as RedemptionRepository
    participant M as Member
    participant Ledger as LedgerEntryRepository
    participant Publisher as ApplicationEventPublisher
    participant Listener as LoyaltyEventListeners
    participant Handler as ApiExceptionHandler
    Client->>Controller: POST /api/members/M-1001/redemptions
    Controller->>Service: reserve(memberId, orderId, points)
    Service->>Members: findById(memberId)
    Members-->>Service: Member
    Service->>Redemptions: findByOrderId(orderId)
    Redemptions-->>Service: empty
    Service->>M: reserve(points)
    alt suspended, invalid amount or insufficient points
        M-->>Service: throws LoyaltyException
        Service-->>Controller: exception, transaction rolled back
        Controller->>Handler: LoyaltyException
        Handler-->>Client: 403, 422 or 409 ProblemDetail
    else rules pass
        M-->>Service: balance reduced
        Service->>Redemptions: save(Redemption RESERVED)
        Service->>Ledger: save(LedgerEntry REDEEM)
        Service->>Publisher: publishEvent(PointsReserved)
        Publisher->>Listener: onAnyEvent(PointsReserved)
        Service-->>Controller: ReserveResult created
        Controller-->>Client: 201 ReserveResponse
    end
```

### State Diagram

A `Redemption` starts `RESERVED` and can leave that state exactly once, matching `RedemptionStatus.canMoveTo`. Any other move throws `InvalidTransition` (HTTP 409).

```mermaid
stateDiagram-v2
    [*] --> RESERVED : reserve()
    RESERVED --> CONFIRMED : confirm()
    RESERVED --> RELEASED : release()
    CONFIRMED --> [*]
    RELEASED --> [*]
```

### Activity Diagram

The decision logic inside `Member.reserve(points)`; the checks run in this order, so a suspended member gets 403 even if the amount is also invalid.

```mermaid
flowchart TD
    A["reserve(points)"] --> B{"suspended?"}
    B -- Yes --> E1["throw MemberSuspended"]
    B -- No --> C{"points < MIN_REDEMPTION or points % REDEMPTION_BLOCK != 0?"}
    C -- Yes --> E2["throw InvalidRedemption"]
    C -- No --> D{"points > pointsBalance?"}
    D -- Yes --> E3["throw InsufficientPoints"]
    D -- No --> F["pointsBalance -= points"]
```

## AI Opportunities

| Use case | Data it needs | Main risk or control |
|---|---|---|
| **Personalised offers** (next-best offer, targeted bonus points) | Member purchase history, offer response history, product catalog, margins | Over-discounting loyal customers who would buy anyway; measure with holdout groups. Respect marketing consent and avoid using sensitive attributes that could lead to unfair or unlawful targeting |
| **Churn and lapse prediction** to trigger win-back campaigns | Visit frequency, basket trends, redemption behaviour, app engagement | Accuracy drift after seasonal changes; explain the drivers to marketers; monitor model performance |
| **Fraud detection** on redemptions and manual adjustments | Login and device signals, redemption velocity, staff adjustment logs, returns | False positives block genuine members; route to human review, keep a clear appeal path, log decisions for audit |
| **Breakage and liability forecasting** | Historical earn, burn and expiry per cohort | Finance relies on it for accounting estimates; models must be documented, back-tested and approved by finance and auditors |
| **LLM assistant for members and service agents** ("why didn't I get points for order X?") | Ledger, order lines, program terms | Must answer from the ledger and terms, not invent; read-only tools by default; any points adjustment needs agent approval and an audit entry |

## Common Pitfalls

- **Storing only a balance.** Without an append-only ledger you cannot explain, audit or reconcile a balance. Keep both, and reconcile them.
- **Not making earn idempotent.** POS and order systems retry, and Kafka redelivers. Use the source transaction as a unique key.
- **Deducting points before payment without a hold.** You either lose points on declines or allow double spends. Model reserve, confirm, release explicitly, with a timeout.
- **Floating point for money.** Use `BigDecimal` / `NUMERIC` and define rounding once.
- **Forgetting returns.** Points earned on returned goods are a common abuse path. Reverse proportionally and decide the negative-balance policy up front.
- **Hard-coding rates.** Earn rates, tiers and promotions change constantly. Make them configuration with effective dates, and record which rule produced each ledger entry.
- **Putting loyalty on the critical checkout path.** If loyalty is down, the shopper should still be able to pay. Use timeouts and graceful degradation.
- **Treating points as a marketing toy.** Points are a liability on the balance sheet. Involve finance in the data model early.
- **Deleting members for privacy requests in a way that breaks the ledger.** Separate PII from financial records and pseudonymise.

## Interview Questions

### Junior

1. **What is the difference between earning and redeeming points?**
   Earning (accrual) credits points to a member, usually for a purchase. Redeeming (burn) spends points for a discount or reward. Both are recorded as ledger entries, earn positive and redeem negative.

2. **Why keep a ledger if you already store a balance?**
   The ledger is the audit trail. It explains how the balance was reached, lets you reverse a specific transaction, supports finance reporting and lets you detect bugs by reconciling `SUM(points)` against the stored balance.

3. **What HTTP status would you return if a member tries to redeem more points than they have?**
   A 4xx client error with a clear message. The example uses `409 Conflict` with a `ProblemDetail` body, because the request is valid in form but conflicts with the current state of the account.

### Mid-Level

1. **How do you stop a member being credited twice for the same order?**
   Use an idempotency key derived from the source transaction (for example `EARN:<orderId>`) with a unique constraint in the same transaction as the credit. On a replay, return the original result. Handle the race where two requests insert at once by catching the unique-key violation.

2. **Two tills try to redeem the same member's last 1,000 points at the same moment. What happens in your design?**
   Both read the member row; the first commit wins, and the second fails on the `@Version` check (optimistic locking) and gets a 409 to retry, at which point the balance check rejects it. Alternatives are `SELECT ... FOR UPDATE` or an atomic conditional `UPDATE ... WHERE points_balance >= :points`.

3. **How should points be handled when a customer returns part of an order?**
   Reverse the points earned on the returned eligible amount, using the same rate that applied at earn time, recorded as a separate ledger entry keyed on the return ID. Also adjust tier-qualifying spend. If the balance is too low, apply the program's documented policy (negative balance, deduct from refund, or absorb).

### Senior / Architect

1. **Design the loyalty platform for a retailer with thousands of stores and a busy online channel.**
   Key points: one service owns balance and ledger for transactional consistency; synchronous reserve/confirm/release on the checkout path with tight timeouts and graceful degradation; asynchronous earn from order events; outbox to Kafka keyed by member; idempotent consumers; reconciliation jobs; partitioning or sharding by member ID if a single PostgreSQL primary is not enough; offline POS behaviour (queue earns locally and replay).

2. **Finance asks for a trustworthy points liability every month. What changes?**
   Key points: an immutable ledger with source references; points valued consistently (rate per point and breakage assumptions owned by finance); expiry recorded as ledger entries, not silent deletes; snapshots or event streams into the data warehouse; reconciliation reports; controls on manual adjustments; alignment with the company's revenue-recognition policy under IFRS 15 or ASC 606.

3. **How would you introduce a coalition partner where members earn at a fuel brand and redeem at your stores?**
   Key points: partner earn arrives via a partner API or files with its own idempotency keys; settlement between companies (who pays for points issued and redeemed); separate ledger entry types and partner IDs; contractual data-sharing and consent; fraud controls on partner feeds; currency and tax differences if cross-border; reporting per partner.

## Further Learning

- IFRS 15 and ASC 606 treatment of customer loyalty programmes (material rights and contract liabilities)
- Double-entry bookkeeping and ledger design patterns
- Idempotency keys and the transactional outbox pattern
- Apache Kafka partitioning, ordering and exactly-once semantics
- GDPR and CCPA/CPRA rules on consent, access and erasure for customer data
- RFC 9457 Problem Details for HTTP APIs
- Customer lifetime value (CLV) and RFM segmentation
- Uplift modelling and holdout testing for marketing offers

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
