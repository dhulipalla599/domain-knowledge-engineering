---
title: "Loyalty and Frequent Flyer Programs"
domain: "Airline and Travel"
generated: '2026-12-29'
author: naveenks720
reviewer: dhulipalla599
example: examples/airline/loyalty-and-frequent-flyer-programs
---

# Loyalty and Frequent Flyer Programs

> **Domain:** Airline and Travel · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 29, 2026

> **Runnable code:** [`examples/airline/loyalty-and-frequent-flyer-programs`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/loyalty-and-frequent-flyer-programs)

## Explain It Like I'm Five

Imagine an ice cream shop that gives you a sticker every time you buy a cone. When you have ten stickers, you can swap them for a free cone. If you come very often, the shop also gives you a gold badge, and people with a gold badge get to skip the queue. The stickers have a date on them, so if you leave them in a drawer too long they stop working. And if the shop runs out of ice cream just as you hand over your stickers, it gives them back to you.

An airline loyalty program works the same way: the stickers are **miles**, the badge is **elite tier status**, and the free cone is an **award ticket**.

## Business Overview

A frequent flyer program (FFP) records what a member does with the airline and its partners, rewards it with miles or points, and lets the member spend those miles on flights, upgrades and other rewards. It has two separate counters, and mixing them up is the classic beginner mistake:

- **Award miles** are a currency. They are earned, spent and, in many programs, they expire.
- **Tier credits** measure loyalty over a qualification period. They decide status such as Silver or Gold and cannot be spent.

Why the business cares:

- **Revenue:** members choose the airline more often. Programs also sell miles to partners, above all to banks that issue co-branded credit cards. At some airlines this is a major source of cash.
- **Financial liability:** an unspent mile is a promise. Under IFRS 15 and US GAAP ASC 606, miles granted with a ticket are generally treated as a separate performance obligation, so part of the ticket revenue is deferred until the miles are used or expected never to be used (**breakage**).
- **Seat yield:** award seats use capacity that could be sold. Revenue management decides how many to release, or prices awards dynamically.
- **Fraud:** miles have real value, and members check them less often than a bank account. Account takeover and mileage brokering are constant threats.
- **Customer experience:** a missing mile or a rejected award feels personal to the best customers.

In the value chain, loyalty sits beside booking and after flying. It reads member numbers from the booking, receives flown coupons from departure control or revenue accounting, and calls award pricing and ticketing when miles are spent. It feeds finance, customer service, marketing and airport systems that apply tier benefits.

Programs differ widely. Some earn on distance and fare class, others on money spent. Some expire miles a fixed time after earning, some after a period of account inactivity, and some not at all. Treat every rule here as configuration.

## Real-World Example

**Meridian Air** (fictional) runs **Meridian Miles**. Its rules: miles equal eligible spend times the tier's earn rate, and each lot of miles expires 24 months after the flight.

1. **Balance.** **Priya Nair** is a Gold member, number `MM1001`. Her account holds 28,000 usable miles in two lots: 8,000 that expire in 30 days and 20,000 that expire in 400 days.
2. **Choosing an award.** Priya finds flight `MA101` a month from now. The app shows a price of 12,500 miles and she taps **Redeem**.
3. **Hold.** The loyalty service checks the price again, locks her account and takes 12,500 miles: all 8,000 from the lot that expires first, then 4,500 from the other. The redemption is **HELD**.
4. **Ticketing.** The service asks the ticketing system for an award ticket. It returns a ticket number and the redemption becomes **TICKETED**. Her balance is 15,500.
5. **A lost response.** Her train enters a tunnel and the app retries with the same `Idempotency-Key`. She gets the same ticket back, and no more miles are taken.
6. **Change of plans.** A week later she cancels. The ticket is voided and the miles return to the lots they came from, with their original expiry dates. The redemption is **REDEPOSITED** and her balance is 28,000 again.

Meanwhile **Tomas Berg**, `MM1002`, has just flown on a ticket with 240.50 of eligible spend. As a base member he earns 5 miles per unit, so 1,202 miles are posted. His tier credits go from 2,900 to 3,140, which passes the 3,000 threshold and makes him **Silver**. When the same coupon arrives again in a nightly file, nothing changes.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Member | Correct miles, usable awards, clear expiry dates | Lost miles, surprise expiry, a hacked account |
| Loyalty program manager | Flexible rules, engaged members, profitable partners | Slow rule changes, devaluation backlash, loopholes |
| Customer service agent | A full history that explains the balance | Guessing why a balance is wrong |
| Finance and revenue accounting | A complete ledger and reliable liability figures | A ledger that does not match the balances |
| Revenue management | Control over award seats and prices | Awards displacing high-fare passengers |
| Partners (banks, hotels, airlines) | Fast, accurate posting and settlement | Disputed invoices, duplicate postings |
| Fraud and security team | Early signals and the power to suspend | Account takeover, mileage brokers, insider abuse |

## Use Case Diagram

```mermaid
flowchart LR
    member["👤 Member"]
    agent["👤 Customer service agent"]
    manager["👤 Loyalty program manager"]
    finance["👤 Finance and revenue accounting"]
    revman["👤 Revenue management"]
    partner["👤 Partner"]
    fraud["👤 Fraud and security team"]
    subgraph loyalty["Loyalty Platform"]
        uc1(["View balance and tier"])
        uc2(["Redeem miles for award"])
        uc3(["Cancel award"])
        uc4(["Post miles for activity"])
        uc5(["Claim missing miles"])
        uc6(["Configure earn rules and award prices"])
        uc7(["Report miles liability"])
        uc8(["Suspend account"])
        uc9(["Check available miles"])
    end
    member --> uc1
    member --> uc2
    member --> uc3
    member --> uc5
    agent --> uc3
    agent --> uc5
    partner --> uc4
    manager --> uc6
    revman --> uc6
    finance --> uc7
    fraud --> uc8
    uc2 -.->|include| uc9
    uc5 -.->|include| uc4
    uc3 -.->|extend| uc2
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| View balance and tier | Member | Know what can be spent | Unexpired miles and tier shown |
| Redeem miles for award | Member | Fly using miles | Miles taken and award ticket issued |
| Cancel award | Member | Get miles back | Ticket voided and miles redeposited |
| Post miles for activity | Partner | Reward a purchase or flight | Miles posted once per activity |
| Claim missing miles | Member | Fix a flight that never posted | Flight validated and credited |
| Configure earn rules and award prices | Loyalty program manager | Change the program safely | New rules apply from their effective date |
| Report miles liability | Finance and revenue accounting | Value unspent miles | Figures reconcile to the ledger |
| Suspend account | Fraud and security team | Stop abuse | Earning and redeeming blocked |
| Check available miles | Included by redemption | Prevent overspending | Only unexpired miles counted |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Accrual | Posting miles to an account; "earning" |
| Redemption | Spending miles, also called "burn" |
| Award miles | The spendable currency |
| Tier credits | Points that count towards status and cannot be spent; names vary by program |
| Elite tier | Status level with benefits such as lounge access or priority boarding |
| Mile lot | Miles earned together that expire together |
| Coupon | One flight segment of a ticket; a return trip often has two or more |
| Eligible spend | The part of the ticket price that earns, commonly the fare and carrier charges but not taxes |
| Breakage | Miles expected never to be redeemed |
| Redeposit | Returning miles after an award is cancelled |
| Retro claim | A request to credit a past flight that never posted |
| Co-brand card | A bank card that earns the airline's miles, which the bank buys |

## Process Flow

**Earning** starts after travel, not at booking, because fares get refunded and passengers miss flights. A flown coupon arrives with the member number and passenger name. The platform checks that the coupon is new and the name matches, calculates miles and tier credits, stores a lot with its expiry date and re-evaluates the tier.

**Redeeming** spans two systems that cannot share a transaction: the miles ledger and ticketing. The platform therefore holds the miles first, then asks for the ticket, then confirms. A clear refusal returns the miles. An unclear result, such as a timeout, stays on hold until reconciliation finds out what happened.

```mermaid
flowchart TD
    A["Member requests award"] --> B{"Same Idempotency-Key seen before?"}
    B -->|"Yes, same request"| C["Return the original redemption"]
    B -->|"Yes, other request"| X1["Reject: key reused"]
    B -->|No| D{"Account active?"}
    D -->|No| X2["Reject: member suspended"]
    D -->|Yes| E{"Quoted price still valid?"}
    E -->|No| X3["Reject: price changed"]
    E -->|Yes| F{"Enough unexpired miles?"}
    F -->|No| X4["Reject: insufficient miles"]
    F -->|Yes| G["Take miles, soonest expiry first: HELD"]
    G --> H{"Ticketing result?"}
    H -->|Issued| I["TICKETED"]
    H -->|Refused| J["Return miles: RELEASED"]
    H -->|Timeout| K["Stay HELD and reconcile"]
    K --> H
    I --> L{"Member cancels in time?"}
    L -->|Yes| M["Void ticket and return miles: REDEPOSITED"]
    L -->|No| N["Member travels"]
```

```mermaid
sequenceDiagram
    actor M as Member
    participant A as Mobile App
    participant L as Loyalty Service
    participant P as Award Pricing
    participant T as Ticketing
    participant K as Kafka
    M->>A: Redeem 12,500 miles for MA101
    A->>L: Redemption request with Idempotency-Key
    L->>P: Current price?
    P-->>L: 12,500 miles
    L->>L: Lock account and hold miles
    L->>T: Issue award ticket
    T-->>L: Ticket number
    L->>L: Mark TICKETED
    L->>K: loyalty.redemption-ticketed
    L-->>A: Ticketed redemption
    A-->>M: Show e-ticket and new balance
```

## Business Rules and Edge Cases

- **Post after flying.** Miles are credited for flown coupons, not bookings. Voluntary refunds and no-shows normally earn nothing.
- **One coupon earns once.** The same coupon can arrive from departure control, a partner file and a retro claim. The natural key is ticket number plus coupon number, enforced by a unique constraint. The same coupon must not be credited to a second member either.
- **The flyer earns, not the payer.** Most programs credit the passenger, so the name on the ticket must match the member. Real matching also needs to handle accents, name order and name changes.
- **Claim window.** Late claims are accepted only for a limited time. The example uses 180 days.
- **Which tier sets the earn rate?** The example uses the tier held just before posting. A flight that triggers an upgrade therefore earns at the old rate. Other programs use the tier on the travel date, so agree on this explicitly.
- **Expiry belongs to the lot.** A single balance column cannot tell which miles expire next month. Spend the soonest to expire first, and agree on the time zone in which a day ends.
- **Never go negative by accident.** Two devices redeeming at once must not both pass the balance check. Lock the account or use a conditional update.
- **The server sets the price.** The quote from the client is only there to detect a change, never to charge from.
- **Retries are normal.** A redemption needs an idempotency key, and the key must be tied to the request content.
- **Refused is not the same as unknown.** Return miles only when ticketing clearly said no. Doing it on a timeout can give the member both the ticket and the miles.
- **Redeposit keeps the original expiry.** In the example, cancelling cannot extend the life of old miles, so miles that expired in the meantime stay expired. Programs differ, and many charge a redeposit fee or waive the rule when the airline cancels the flight.
- **Taxes are still money.** Award tickets usually carry taxes and fees in cash. A real redemption also needs a card authorization, and must undo it on failure.
- **Clawback.** If a refunded or fraudulent purchase already earned miles, reversing it may push the balance below zero. Decide whether that is allowed.

## From Business to System

| Business concept or step | Component | Data entity | Event |
|---|---|---|---|
| Member and tier | Loyalty Service | `member` | `loyalty.tier-upgraded` |
| Post miles for a flown coupon | `AccrualService` | `mile_lot`, `ledger_entry` | `loyalty.miles-earned` |
| Check and spend miles | `MileAllocator` | `mile_lot` | none; internal step |
| Redeem miles for an award | `RedemptionService` | `redemption`, `redemption_allocations` | `loyalty.redemption-ticketed` |
| Ticket refused or award cancelled | `RedemptionService` | `redemption`, `ledger_entry` | `loyalty.miles-returned` |
| Award price and ticket | `AwardTicketingClient` | owned by the ticketing system | none |
| Miles liability | Finance consumer | finance read model | consumes all miles events |

## Architecture

```mermaid
flowchart LR
    app["Web and Mobile App"] --> gw["API Gateway"]
    gw --> loyalty["Loyalty Service"]
    loyalty --> db[("PostgreSQL: accounts, lots, ledger, outbox")]
    db --> relay["Outbox Relay"]
    relay --> kafka{{"Apache Kafka"}}
    dcs["Departure Control and Revenue Accounting"] --> kafka
    partners["Partner Files and APIs"] --> ingest["Partner Ingestion"]
    ingest --> kafka
    kafka --> loyalty
    loyalty --> tkt["Award Pricing and Ticketing"]
    kafka --> notify["Notification Service"]
    kafka --> finance["Finance and Liability"]
    kafka --> fraud["Fraud Detection"]
```

- **Loyalty Service** owns members, lots, ledger and redemptions together. Earning and redeeming change the same balance, so splitting them would replace one local transaction with a distributed one.
- **Partner Ingestion** is separate because every partner has its own format, schedule and errors. It turns them into one internal activity event.
- **Award Pricing and Ticketing** belongs to the passenger service system and stays behind a port, so its slowness and failures are handled in one place.
- **Finance, notifications and fraud** only react to events. They can be down without stopping redemptions.
- The **outbox** is a table written in the same transaction as the business change. A relay publishes from it, so an event is neither lost nor sent for a change that rolled back.

The runnable example contains the Loyalty Service only. Coupons arrive over REST, ticketing is a stub, and in-process events replace the outbox and Kafka.

## Data Model

```sql
CREATE TABLE member (
    id            varchar(20)  PRIMARY KEY,
    first_name    varchar(100) NOT NULL,
    last_name     varchar(100) NOT NULL,
    tier          varchar(20)  NOT NULL,
    tier_credits  integer      NOT NULL DEFAULT 0,
    suspended     boolean      NOT NULL DEFAULT false
);

CREATE TABLE mile_lot (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id       varchar(20) NOT NULL REFERENCES member (id),
    source_ref      varchar(60) NOT NULL UNIQUE,          -- one coupon earns once
    original_miles  integer     NOT NULL CHECK (original_miles >= 0),
    remaining_miles integer     NOT NULL,
    expires_on      date        NOT NULL,
    CHECK (remaining_miles BETWEEN 0 AND original_miles)
);
CREATE INDEX mile_lot_spendable ON mile_lot (member_id, expires_on) WHERE remaining_miles > 0;

CREATE TABLE redemption (
    id              uuid PRIMARY KEY,
    member_id       varchar(20)  NOT NULL REFERENCES member (id),
    idempotency_key varchar(100) NOT NULL,
    flight_number   varchar(8)   NOT NULL,
    travel_date     date         NOT NULL,
    miles           integer      NOT NULL CHECK (miles > 0),
    status          varchar(20)  NOT NULL,
    ticket_number   varchar(20),
    UNIQUE (member_id, idempotency_key)
);

CREATE TABLE redemption_allocations (
    redemption_id uuid    NOT NULL REFERENCES redemption (id),
    lot_id        bigint  NOT NULL REFERENCES mile_lot (id),
    miles         integer NOT NULL CHECK (miles > 0),
    PRIMARY KEY (redemption_id, lot_id)
);

CREATE TABLE ledger_entry (                               -- insert only
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id  varchar(20) NOT NULL REFERENCES member (id),
    type       varchar(20) NOT NULL,
    miles      integer     NOT NULL,                      -- signed
    reference  varchar(60) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);
```

The lots answer "what can be spent now?" and the ledger answers "how did we get here?". Once a daily job writes `EXPIRE` entries, the sum of the ledger must equal the sum of the remaining miles, which gives finance a simple daily check. The example leaves that job out. It also lets Hibernate create its tables, so its schema has fewer constraints than this one.

```mermaid
erDiagram
    MEMBER ||--o{ MILE_LOT : owns
    MEMBER ||--o{ REDEMPTION : makes
    MEMBER ||--o{ LEDGER_ENTRY : has
    REDEMPTION ||--|{ REDEMPTION_ALLOCATIONS : uses
    MILE_LOT ||--o{ REDEMPTION_ALLOCATIONS : funds
    MEMBER {
        varchar id PK
        varchar tier
        int tier_credits
        boolean suspended
    }
    MILE_LOT {
        bigint id PK
        varchar member_id FK
        varchar source_ref UK
        int original_miles
        int remaining_miles
        date expires_on
    }
    REDEMPTION {
        uuid id PK
        varchar member_id FK
        varchar idempotency_key
        varchar flight_number
        date travel_date
        int miles
        varchar status
        varchar ticket_number
    }
    REDEMPTION_ALLOCATIONS {
        uuid redemption_id PK, FK
        bigint lot_id PK, FK
        int miles
    }
    LEDGER_ENTRY {
        bigint id PK
        varchar member_id FK
        varchar type
        int miles
        varchar reference
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/members/{memberId}` | Tier, tier credits and available miles |
| POST | `/api/accruals` | Credit one flown coupon; internal callers only |
| POST | `/api/members/{memberId}/redemptions` | Redeem miles for an award ticket; needs `Idempotency-Key` |
| GET | `/api/redemptions/{id}` | Read one redemption |
| POST | `/api/redemptions/{id}/cancel` | Cancel the award and return the miles |

Request:

```http
POST /api/members/MM1001/redemptions
Idempotency-Key: 5f0c7d1e-award-ma101
Content-Type: application/json

{"flightNumber": "MA101", "travelDate": "2027-01-28", "quotedMiles": 12500}
```

Response `200 OK`:

```json
{
  "redemptionId": "98085c4e-4797-4693-aaa6-a9ef92579aad",
  "memberId": "MM1001",
  "flightNumber": "MA101",
  "travelDate": "2027-01-28",
  "miles": 12500,
  "status": "TICKETED",
  "ticketNumber": "999-1147480723"
}
```

Errors are problem details (RFC 9457) with a stable `code` such as `INSUFFICIENT_MILES` (422) or `PRICE_CHANGED` (409), so clients never have to parse text.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `loyalty.miles-earned` | Loyalty Service | Finance, notifications, fraud | `memberId`, `sourceRef`, `miles`, `tierCredits` |
| `loyalty.tier-upgraded` | Loyalty Service | Notifications, CRM, airport systems | `memberId`, `from`, `to` |
| `loyalty.redemption-ticketed` | Loyalty Service | Finance, notifications, fraud | `memberId`, `redemptionId`, `miles`, `ticketNumber` |
| `loyalty.miles-returned` | Loyalty Service | Finance, notifications | `memberId`, `redemptionId`, `miles`, `status` |

- **Ordering:** use `memberId` as the message key. Kafka keeps order within one partition of one topic, but not across topics. If a consumer needs the full order of an account, put these events on one topic or add a per-member sequence number.
- **Idempotency:** the outbox relay delivers at least once, so add a unique event id and let each consumer remember the ids it has processed. Finance would otherwise count the same miles twice.
- **Privacy:** events carry the member number, not names or contact details.

## Backend Implementation

> The **Java** tab is the runnable example's code. The **Python** tab uses FastAPI with SQLAlchemy, and the **Node.js** tab uses NestJS with TypeScript.

The core rule spends only unexpired miles, soonest to expire first, and takes nothing when the total is too small. It runs while the member row is locked.

=== "Java"

    ```java
    public List<LotAllocation> allocate(List<MileLot> lots, int milesNeeded, LocalDate today) {
        int available = available(lots, today);
        if (available < milesNeeded) {
            throw new RuleViolationException(RuleViolationException.Code.INSUFFICIENT_MILES,
                    "Needs " + milesNeeded + " miles but only " + available + " are available");
        }
        List<MileLot> usable = lots.stream()
                .filter(lot -> lot.isUsableOn(today))
                .sorted(Comparator.comparing(MileLot::getExpiresOn).thenComparing(MileLot::getId))
                .toList();
        List<LotAllocation> allocations = new ArrayList<>();
        int outstanding = milesNeeded;
        for (MileLot lot : usable) {
            if (outstanding == 0) {
                break;
            }
            int taken = Math.min(outstanding, lot.getRemainingMiles());
            lot.take(taken);
            allocations.add(new LotAllocation(lot.getId(), taken));
            outstanding -= taken;
        }
        return allocations;
    }
    ```

=== "Python"

    ```python
    def allocate(lots: list[MileLot], miles_needed: int, today: date) -> list[LotAllocation]:
        usable = sorted(
            (lot for lot in lots if lot.remaining_miles > 0 and lot.expires_on >= today),
            key=lambda lot: (lot.expires_on, lot.id),
        )
        available = sum(lot.remaining_miles for lot in usable)
        if available < miles_needed:
            raise RuleViolation(
                "INSUFFICIENT_MILES",
                f"Needs {miles_needed} miles but only {available} are available",
            )
        allocations: list[LotAllocation] = []
        outstanding = miles_needed
        for lot in usable:
            if outstanding == 0:
                break
            taken = min(outstanding, lot.remaining_miles)
            lot.remaining_miles -= taken  # SQLAlchemy writes this on commit
            allocations.append(LotAllocation(lot_id=lot.id, miles=taken))
            outstanding -= taken
        return allocations
    ```

=== "Node.js"

    ```typescript
    // Dates are ISO strings (YYYY-MM-DD), which compare correctly as text.
    export function allocate(lots: MileLot[], milesNeeded: number, today: string): LotAllocation[] {
      const usable = lots
        .filter((lot) => lot.remainingMiles > 0 && lot.expiresOn >= today)
        .sort((a, b) => a.expiresOn.localeCompare(b.expiresOn) || a.id - b.id);
      const available = usable.reduce((sum, lot) => sum + lot.remainingMiles, 0);
      if (available < milesNeeded) {
        throw new RuleViolation(
          'INSUFFICIENT_MILES',
          `Needs ${milesNeeded} miles but only ${available} are available`,
        );
      }
      const allocations: LotAllocation[] = [];
      let outstanding = milesNeeded;
      for (const lot of usable) {
        if (outstanding === 0) break;
        const taken = Math.min(outstanding, lot.remainingMiles);
        lot.remainingMiles -= taken; // saved by the caller in the same transaction
        allocations.push({ lotId: lot.id, miles: taken });
        outstanding -= taken;
      }
      return allocations;
    }
    ```

The controller passes the idempotency key and the quoted price to the service and contains no rules of its own.

=== "Java"

    ```java
    @PostMapping("/members/{memberId}/redemptions")
    public RedemptionResponse redeem(@PathVariable String memberId,
                                     @RequestHeader("Idempotency-Key") String idempotencyKey,
                                     @Valid @RequestBody RedemptionRequest request) {
        return RedemptionResponse.from(redemptions.redeem(new RedeemCommand(memberId, idempotencyKey,
                request.flightNumber(), request.travelDate(), request.quotedMiles())));
    }
    ```

=== "Python"

    ```python
    @router.post("/members/{member_id}/redemptions", response_model=RedemptionResponse)
    def redeem(
        member_id: str,
        request: RedemptionRequest,
        idempotency_key: Annotated[str, Header()],
        redemptions: Annotated[RedemptionService, Depends(get_redemption_service)],
    ) -> RedemptionResponse:
        redemption = redemptions.redeem(
            RedeemCommand(member_id, idempotency_key, request.flight_number,
                          request.travel_date, request.quoted_miles)
        )
        return RedemptionResponse.model_validate(redemption)
    ```

=== "Node.js"

    ```typescript
    @Post('members/:memberId/redemptions')
    @HttpCode(200)
    async redeem(
      @Param('memberId') memberId: string,
      @Headers('idempotency-key') idempotencyKey: string | undefined,
      @Body() request: RedemptionRequest,
    ): Promise<RedemptionResponse> {
      if (!idempotencyKey) {
        throw new BadRequestException('Idempotency-Key header is required');
      }
      const redemption = await this.redemptions.redeem({ memberId, idempotencyKey, ...request });
      return RedemptionResponse.from(redemption);
    }
    ```

Full source: [`MileAllocator.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/airline/loyalty-and-frequent-flyer-programs/src/main/java/com/dke/airline/loyalty_and_frequent_flyer_programs/service/MileAllocator.java), [`RedemptionService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/airline/loyalty-and-frequent-flyer-programs/src/main/java/com/dke/airline/loyalty_and_frequent_flyer_programs/service/RedemptionService.java) and [`LoyaltyController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/airline/loyalty-and-frequent-flyer-programs/src/main/java/com/dke/airline/loyalty_and_frequent_flyer_programs/api/LoyaltyController.java).

## Frontend Screen

The confirmation panel keeps one idempotency key for as long as the member is confirming the same award, so a retry after a network error is safe.

```tsx
import { useState } from "react";

type Award = { flightNumber: string; travelDate: string; quotedMiles: number };
type Redemption = { redemptionId: string; status: string; ticketNumber: string | null };
type Problem = { code?: string; detail?: string };

type Props = { memberId: string; availableMiles: number; award: Award; onPriceChanged: () => void };

// Render with key={`${flightNumber}-${travelDate}-${quotedMiles}`} so a new award gets a new idempotency key.
export function RedeemAward({ memberId, availableMiles, award, onPriceChanged }: Props) {
  const [idempotencyKey] = useState(() => crypto.randomUUID());
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<Redemption | null>(null);
  const shortBy = award.quotedMiles - availableMiles;

  async function redeem() {
    setBusy(true);
    setError(null);
    try {
      const response = await fetch(`/api/members/${encodeURIComponent(memberId)}/redemptions`, {
        method: "POST",
        headers: { "Content-Type": "application/json", "Idempotency-Key": idempotencyKey },
        body: JSON.stringify(award),
      });
      if (response.ok) {
        setResult((await response.json()) as Redemption);
        return;
      }
      const problem = (await response.json()) as Problem;
      if (problem.code === "PRICE_CHANGED") onPriceChanged();
      setError(problem.detail ?? "The award could not be booked.");
    } catch {
      setError("We lost the connection. Try again; you will not be charged twice.");
    } finally {
      setBusy(false);
    }
  }

  if (result?.status === "TICKETED") {
    return <p role="status">Booked. Your ticket number is {result.ticketNumber}.</p>;
  }
  if (result?.status === "HELD") {
    return <p role="status">Your miles are on hold while we confirm the ticket.</p>;
  }
  if (result) {
    return <p role="status">This award was not booked and your miles were returned.</p>;
  }
  return (
    <section aria-labelledby="redeem-title">
      <h2 id="redeem-title">{award.flightNumber} on {award.travelDate}</h2>
      <p>Price: {award.quotedMiles.toLocaleString()} miles</p>
      <p>Your balance: {availableMiles.toLocaleString()} miles</p>
      {shortBy > 0 && <p>You need {shortBy.toLocaleString()} more miles.</p>}
      <button onClick={redeem} disabled={busy || shortBy > 0}>
        {busy ? "Booking..." : "Redeem miles"}
      </button>
      {error && <p role="alert">{error}</p>}
    </section>
  );
}
```

## Cloud Deployment

- **Amazon EKS** runs the Loyalty Service, the outbox relay and partner ingestion as separate deployments across Availability Zones.
- **Amazon Aurora PostgreSQL** (or RDS Multi-AZ) holds accounts, lots and the ledger.
- **Amazon MSK** provides Kafka. **Amazon S3** receives partner files and keeps ledger exports.
- **AWS Secrets Manager** and **AWS KMS** hold credentials and encryption keys.

The database matters most, because it holds the members' currency:

```hcl
resource "aws_rds_cluster" "loyalty" {
  cluster_identifier          = "loyalty"
  engine                      = "aurora-postgresql"
  database_name               = "loyalty"
  master_username             = "loyalty_admin"
  manage_master_user_password = true
  storage_encrypted           = true
  kms_key_id                  = aws_kms_key.loyalty.arn
  db_subnet_group_name        = aws_db_subnet_group.private.name
  vpc_security_group_ids      = [aws_security_group.loyalty_db.id]
  backup_retention_period     = 35
  deletion_protection         = true
  skip_final_snapshot         = false
  final_snapshot_identifier   = "loyalty-final"
}

resource "aws_rds_cluster_instance" "loyalty" {
  count              = 2
  identifier         = "loyalty-${count.index}"
  cluster_identifier = aws_rds_cluster.loyalty.id
  engine             = aws_rds_cluster.loyalty.engine
  instance_class     = "db.r6g.large"
}
```

- **Security:** members sign in with OIDC and may reach only their own account. Ask for a second factor before a redemption or a change of contact details. The accrual endpoint accepts only internal service identities. Pods use IAM roles rather than stored keys.
- **Scaling:** scale the API on request rate, and coupon consumers on Kafka lag. Work on one member is serialised by the row lock, while different members run in parallel. Serve balance pages from a read replica only if a slightly old balance is acceptable.
- **Observability:** send OpenTelemetry traces and metrics to CloudWatch through a collector. Watch the number and age of `HELD` redemptions, rejections by `code`, posting delay after flights, outbox lag and the difference between ledger and lots. Keep member numbers out of metric labels.

## Non-Functional Requirements

The targets below are examples to discuss with the business, not industry standards.

| Requirement | Example target | How the design meets it |
|---|---|---|
| Availability | 99.95% for balance and redemption | Several zones, stateless service, database failover |
| Latency | Balance under 200 ms at p95; redemption under 3 s including ticketing | Few lots per member, partial index, short transactions |
| Consistency | No overspending and no double earning | Member row lock, unique constraints, idempotency keys |
| Recovery | No lost ledger entries; stuck holds resolved within an hour | Multi-zone storage, backups, reconciliation job |
| Audit | Every change in miles explained | Append-only ledger with a reference to its cause |
| Privacy | Access and erasure handled under GDPR and similar laws where they apply | Personal data only in `member`; ledger refers to it by id |
| Accounting | Ledger supports deferred revenue reporting | Complete ledger and events, daily check against lots |

## Runnable Example

The example implements the Meridian Miles loyalty engine as one Spring Boot service. It credits flown coupons with miles and tier credits, redeems miles for award tickets through a stub ticketing system, returns the miles when ticketing refuses, and cancels awards. It enforces the rules on expiry, duplicate coupons, name matching, claim window, price changes, idempotency and suspended accounts. It uses an in-memory H2 database and needs no external services.

Source: [`examples/airline/loyalty-and-frequent-flyer-programs`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/airline/loyalty-and-frequent-flyer-programs)

```bash
cd examples/airline/loyalty-and-frequent-flyer-programs
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

Redeem miles for `MM1001`. The commands use GNU `date`; on macOS write the date by hand.

```bash
curl -s -X POST localhost:8080/api/members/MM1001/redemptions \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: demo-1' \
  -d "{\"flightNumber\":\"MA101\",\"travelDate\":\"$(date -d '+30 days' +%F)\",\"quotedMiles\":12500}"
```

```json
{"redemptionId":"98085c4e-4797-4693-aaa6-a9ef92579aad","memberId":"MM1001","flightNumber":"MA101",
 "travelDate":"2027-01-28","miles":12500,"status":"TICKETED","ticketNumber":"999-1147480723"}
```

The id, date and ticket number differ on each run. `MM1002` has 14,000 miles on paper, but 9,000 of them have expired:

```bash
curl -s -X POST localhost:8080/api/members/MM1002/redemptions \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: demo-1' \
  -d "{\"flightNumber\":\"MA101\",\"travelDate\":\"$(date -d '+30 days' +%F)\",\"quotedMiles\":12500}"
```

```json
{"type":"about:blank","title":"Loyalty rule violation","status":422,
 "detail":"Needs 12500 miles but only 5000 are available",
 "instance":"/api/members/MM1002/redemptions","code":"INSUFFICIENT_MILES"}
```

| Class | Package | Responsibility |
|---|---|---|
| `Member`, `Tier` | `domain` | Member, tier credits, earn rate per tier |
| `MileLot`, `LotAllocation` | `domain` | Miles that expire together; how much a redemption took from each lot |
| `LedgerEntry` | `domain` | Append-only record of each change in miles |
| `Redemption`, `RedemptionStatus` | `domain` | Award redemption and its legal transitions |
| `LoyaltyEvents`, `RuleViolationException` | `domain` | Event records; rule failures with a stable code |
| `MemberRepository`, `MileLotRepository`, `LedgerEntryRepository`, `RedemptionRepository` | `repository` | Spring Data JPA access, including the member row lock |
| `MileAllocator` | `service` | Core rule: unexpired miles only, soonest to expire first |
| `AccrualService` | `service` | Coupon to miles and tier credits, once per coupon |
| `RedemptionService` | `service` | Hold, ticket, confirm or release; cancel |
| `MemberQueryService` | `service` | Balance and tier view |
| `LoyaltyController`, `ApiModels`, `ApiExceptionHandler` | `api` | REST endpoints, bodies, `ProblemDetail` errors |
| `AwardTicketingClient`, `StubAwardTicketingClient` | `integration` | Port to award pricing and ticketing, and its stub |
| `LoyaltyEventListeners` | `integration` | Stand-ins for the Kafka consumers |
| `ClockConfig` | `integration` | Injectable clock |

## UML Diagrams

### Class Diagram

`LoyaltyController` delegates to three services. `RedemptionService` coordinates the redemption, `MileAllocator` holds the core rule, and `Redemption` protects its own lifecycle.

```mermaid
classDiagram
    class LoyaltyController {
        +member(memberId) MemberResponse
        +accrue(request) AccrualResponse
        +redeem(memberId, idempotencyKey, request) RedemptionResponse
        +redemption(id) RedemptionResponse
        +cancel(id) RedemptionResponse
    }
    class ApiExceptionHandler {
        ~ruleViolation(ex) ProblemDetail
        ~duplicate(ex) ProblemDetail
    }
    class AccrualService {
        +accrue(coupon) AccrualResult
        -validate(member, coupon)
    }
    class RedemptionService {
        +redeem(command) Redemption
        +cancel(id) Redemption
        +find(id) Redemption
        -holdMiles(command, price) Hold
        -confirm(id, ticketNumber) Redemption
        -release(id)
    }
    class MemberQueryService {
        +view(memberId) MemberView
    }
    class MileAllocator {
        +available(lots, today) int
        +allocate(lots, milesNeeded, today) List~LotAllocation~
    }
    class Member {
        -String id
        -Tier tier
        -int tierCredits
        -boolean suspended
        +addTierCredits(credits) boolean
        +requireActive()
    }
    class Tier {
        <<enumeration>>
        MEMBER
        SILVER
        GOLD
        PLATINUM
        +earnRate() int
        +forCredits(tierCredits) Tier
    }
    class MileLot {
        -String sourceRef
        -int originalMiles
        -int remainingMiles
        -LocalDate expiresOn
        +isUsableOn(date) boolean
        +take(miles)
        +giveBack(miles)
    }
    class LotAllocation {
        <<record>>
        +Long lotId
        +int miles
    }
    class LedgerEntry {
        -Type type
        -int miles
        -String reference
    }
    class Redemption {
        -UUID id
        -String idempotencyKey
        -int miles
        -String ticketNumber
        +ticketed(ticketNumber)
        +released()
        +redeposited()
        +requireCanMoveTo(next)
        +isSameRequest(flightNumber, travelDate, miles) boolean
    }
    class RedemptionStatus {
        <<enumeration>>
        HELD
        TICKETED
        RELEASED
        REDEPOSITED
        +canMoveTo(next) boolean
    }
    class RuleViolationException {
        -Code code
    }
    class MemberRepository {
        <<interface>>
        +findForUpdate(id) Optional~Member~
    }
    class MileLotRepository {
        <<interface>>
        +findByMemberId(memberId) List~MileLot~
        +findBySourceRef(sourceRef) Optional~MileLot~
    }
    class RedemptionRepository {
        <<interface>>
        +findByMemberIdAndIdempotencyKey(memberId, idempotencyKey) Optional~Redemption~
        +findMemberIdById(id) String
    }
    class LedgerEntryRepository {
        <<interface>>
        +findByMemberIdOrderById(memberId) List~LedgerEntry~
    }
    class AwardTicketingClient {
        <<interface>>
        +priceInMiles(flightNumber, travelDate) int
        +issueTicket(redemptionId, flightNumber, travelDate) String
        +voidTicket(ticketNumber)
    }
    class StubAwardTicketingClient
    class MilesEarned {
        <<record>>
    }
    class TierUpgraded {
        <<record>>
    }
    class RedemptionTicketed {
        <<record>>
    }
    class MilesReturned {
        <<record>>
    }
    class LoyaltyEventListeners {
        +onMilesEarned(event)
        +onTierUpgraded(event)
        +onRedemptionTicketed(event)
        +onMilesReturned(event)
    }
    LoyaltyController --> AccrualService
    LoyaltyController --> RedemptionService
    LoyaltyController --> MemberQueryService
    ApiExceptionHandler ..> RuleViolationException
    AccrualService --> MemberRepository
    AccrualService --> MileLotRepository
    AccrualService --> LedgerEntryRepository
    RedemptionService --> MemberRepository
    RedemptionService --> MileLotRepository
    RedemptionService --> RedemptionRepository
    RedemptionService --> LedgerEntryRepository
    RedemptionService --> MileAllocator
    RedemptionService --> AwardTicketingClient
    MemberQueryService --> MemberRepository
    MemberQueryService --> MileLotRepository
    MemberQueryService --> MileAllocator
    AwardTicketingClient <|.. StubAwardTicketingClient
    MemberRepository ..> Member
    MileLotRepository ..> MileLot
    RedemptionRepository ..> Redemption
    LedgerEntryRepository ..> LedgerEntry
    Member --> Tier
    Redemption --> RedemptionStatus
    Redemption *-- LotAllocation
    LotAllocation ..> MileLot
    AccrualService ..> MilesEarned
    AccrualService ..> TierUpgraded
    RedemptionService ..> RedemptionTicketed
    RedemptionService ..> MilesReturned
    LoyaltyEventListeners ..> MilesEarned
    LoyaltyEventListeners ..> TierUpgraded
    LoyaltyEventListeners ..> RedemptionTicketed
    LoyaltyEventListeners ..> MilesReturned
```

### Sequence Diagram (control flow)

One `redeem` call uses two short transactions with the ticketing call between them. The diagram leaves out the replay, suspended and price-changed branches.

```mermaid
sequenceDiagram
    participant C as Client
    participant LC as LoyaltyController
    participant RS as RedemptionService
    participant AT as AwardTicketingClient
    participant MA as MileAllocator
    participant DB as Repositories
    participant EP as ApplicationEventPublisher
    participant EL as LoyaltyEventListeners
    C->>LC: POST /api/members/MM1001/redemptions
    LC->>RS: redeem(command)
    RS->>AT: priceInMiles(flightNumber, travelDate)
    AT-->>RS: 12500
    Note over RS,DB: Transaction 1
    RS->>DB: findForUpdate(memberId)
    RS->>DB: findByMemberIdAndIdempotencyKey(memberId, key)
    RS->>DB: findByMemberId(memberId)
    RS->>MA: allocate(lots, price, today)
    alt Not enough unexpired miles
        MA-->>RS: RuleViolationException INSUFFICIENT_MILES
        RS-->>LC: exception, transaction rolls back
        LC-->>C: 422 ProblemDetail from ApiExceptionHandler
    else Enough miles
        MA-->>RS: allocations
        RS->>DB: save Redemption HELD and LedgerEntry REDEEM
        RS->>AT: issueTicket(id, flightNumber, travelDate)
        AT-->>RS: ticketNumber
        Note over RS,DB: Transaction 2
        RS->>DB: lock member, load redemption
        RS->>RS: redemption.ticketed(ticketNumber)
        RS->>EP: publishEvent(RedemptionTicketed)
        EP->>EL: onRedemptionTicketed(event)
        RS-->>LC: Redemption
        LC-->>C: 200 RedemptionResponse
    end
```

### State Diagram

`RedemptionStatus.canMoveTo` allows exactly these moves. Anything else fails with `ILLEGAL_TRANSITION`, so miles cannot be returned twice.

```mermaid
stateDiagram-v2
    [*] --> HELD : miles taken
    HELD --> TICKETED : ticket issued
    HELD --> RELEASED : ticketing refused
    TICKETED --> REDEPOSITED : member cancels in time
    RELEASED --> [*]
    REDEPOSITED --> [*]
```

A ticket that is flown simply stays `TICKETED` in the example. A production system would add a `FLOWN` state.

### Activity Diagram

This is the logic inside `MileAllocator.allocate`. The total is checked before any lot is touched, so a rejected request changes nothing.

```mermaid
flowchart TD
    A(["allocate(lots, milesNeeded, today)"]) --> B["Sum remaining miles of usable lots"]
    B --> C{"available < milesNeeded?"}
    C -->|Yes| D["Throw INSUFFICIENT_MILES"]
    C -->|No| E["Keep usable lots, sort by expiry then id"]
    E --> F["outstanding = milesNeeded"]
    F --> G{"More lots and outstanding > 0?"}
    G -->|Yes| H["taken = min(outstanding, remainingMiles)"]
    H --> I["lot.take(taken)"]
    I --> J["Add LotAllocation and reduce outstanding"]
    J --> G
    G -->|No| K(["Return allocations"])
```

## AI Opportunities

| Use case | Data needed | Main risk or control |
|---|---|---|
| **Account takeover detection:** score logins and redemptions for unusual behaviour | Device, login, contact change and redemption history; confirmed fraud cases | False positives lock out loyal members. Prefer an extra verification step to an automatic block, and let a person review suspensions |
| **Breakage forecasting:** estimate how many miles will never be used | Ledger history by member segment, expiry rules, program changes | It affects financial statements. Needs documented models, back-testing and finance sign-off |
| **Personal offers:** choose the bonus or award most likely to matter to a member | Travel and redemption history, consent choices, offer results | Privacy law and unfair treatment. Respect consent, use control groups and check results across groups |
| **Missing miles assistant:** an LLM agent that reads a claim, finds the flight and drafts the answer | Member claim, flown coupons, program rules | Invented promises and prompt injection from uploads. The agent may only propose; `AccrualService` applies the rules and posts the miles |
| **Partner file mapping:** suggest mappings and explain rejected rows | Sample files, internal schema, past corrections | Silent wrong mapping. A person approves every mapping and totals are reconciled |

## Common Pitfalls

- **One balance column.** It cannot support expiry, refunds or audit. Use lots and an append-only ledger.
- **Mixing award miles and tier credits.** Spending miles must never lower status. Keep the two counters separate.
- **Checking the balance without a lock.** Two requests both pass and both spend. Lock the member row or use a conditional update.
- **Calling ticketing inside the database transaction.** A slow remote system then holds locks and connections. Hold, call, then confirm.
- **Returning miles on a timeout.** The ticket may exist. Look up the outcome first.
- **Publishing events before the commit.** Consumers may act on a change that rolls back. Use an outbox. The example publishes in-process inside the transaction, which is fine for a demo only.
- **Trusting the price or member number from the client.** Price on the server, and check that the signed-in user owns the account.
- **Hard-coding earn rules.** Rules change often and apply from a date. Store them as versioned data and record which version was used.
- **Calculating miles with floating point.** Use decimals, and write down the rounding rule. The example always rounds down.

## Interview Questions

### Junior

**1. What is the difference between award miles and tier credits?**
Award miles are a currency that members spend and that may expire. Tier credits measure activity in a period and decide elite status. Spending miles does not reduce tier credits.

**2. Why are miles credited after the flight and not at booking?**
A booking can be changed, refunded or missed. Crediting flown coupons means the airline rewards travel that really happened and avoids reversals.

**3. Why does `POST /redemptions` need an idempotency key?**
The client cannot tell whether a lost response means success or failure, so it retries. With the same key the server returns the first result instead of spending miles twice.

### Mid-Level

**1. How would you store miles so that expiry works?**
Store each earning as a lot with its remaining miles and expiry date. Spend the soonest to expire first, and record which lots a redemption used so a cancellation can return miles to them. Keep an append-only ledger for history.

**2. The same flown coupon arrives twice at the same moment. What stops double earning?**
A unique constraint on ticket number plus coupon number. A lookup alone is not enough, because two transactions can both find nothing. Locking the member serialises the usual case, and the constraint also covers two different members claiming one coupon.

**3. Ticketing times out during a redemption. What do you do?**
Keep the redemption `HELD`, tell the member it is being confirmed, and ask ticketing for the result using the redemption id. Confirm if the ticket exists. Release the miles only when it is certain that no ticket exists and none will be issued.

### Senior / Architect

**1. Design the redemption flow across the loyalty ledger, ticketing and card payment for taxes.**
Strong answers cover:

- a saga with a stored state and a compensating action for each step
- the order of steps: hold miles, authorize the card, issue the ticket, then capture the payment
- a stable idempotency key for every remote call
- unknown outcomes, reconciliation, alerts on old holds and manual repair

**2. A bank partner sends millions of accruals once a month. How do you process them without hurting live redemptions?**
Strong answers cover:

- a separate ingestion path through Kafka, keyed by member, with a limited rate
- short transactions per member and small batches, plus separate capacity for live traffic
- duplicate protection by partner reference, and handling of bad rows without stopping the file
- control totals sent back to the partner for settlement

**3. The program moves from distance-based to spend-based earning on a fixed date. How do you roll it out?**
Strong answers cover:

- rules as versioned data with effective dates, and a clear choice between travel date and ticketing date
- late postings and retro claims that still need the old rule
- a shadow run that compares old and new results before launch
- customer communication, legal review of the program terms, and the effect on the liability

## Further Learning

- IFRS 15 and ASC 606, especially customer options, material rights and breakage
- IATA standards for airline retailing and ticketing: NDC, ONE Order and electronic ticketing
- Airline alliances and interline partnerships, including how partners settle earned and redeemed miles
- Revenue management and dynamic award pricing
- The saga and transactional outbox patterns
- Double-entry ledger design for non-cash currencies
- OWASP guidance on credential stuffing and account takeover
- GDPR and similar privacy laws applied to customer profiling

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
