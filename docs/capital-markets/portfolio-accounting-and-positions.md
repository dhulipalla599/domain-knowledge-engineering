---
title: "Portfolio Accounting and Positions"
domain: "Capital Markets and Brokerage"
generated: '2026-12-10'
author: dhulipalla599
reviewer: naveenks720
example: examples/capital-markets/portfolio-accounting-and-positions
---

# Portfolio Accounting and Positions

> **Domain:** Capital Markets and Brokerage · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 10, 2026

> **Runnable code:** [`examples/capital-markets/portfolio-accounting-and-positions`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/capital-markets/portfolio-accounting-and-positions)

## Explain It Like I'm Five

Imagine you collect marbles and keep them in little bags. Each time you buy marbles, you put them in a new bag and write on it the day you bought them and how much each marble cost. When you give some marbles away for money, you always take them from the oldest bag first, and you write down whether you got more or less than you paid for them. At any moment you can count all your bags to know how many marbles you have, and a grown-up can check that the notebook and the bags always agree. Once a month the grown-up signs the notebook, and after that nobody is allowed to rub anything out.

In a brokerage or asset manager, the bags are **tax lots**, the count of all bags is the **position**, the notebook is the **portfolio accounting book of record**, and the monthly signature is the **period close**.

## Business Overview

**Portfolio accounting** turns every economic event that touches a portfolio (trades, cash movements, dividends, interest, fees, corporate actions) into an auditable record of **what the portfolio holds, what it cost, what it is worth and how much it has earned**. A **position** is the net quantity of one instrument held in one account or portfolio; behind each position sit **tax lots** that carry the acquisition date and cost used to compute realized and unrealized profit and loss (P&L).

Why the business cares:

- **Customer experience and trust.** Statements, online holdings screens, performance reports and tax documents are all read from this book. A wrong cost basis or a missing position is visible to clients immediately.
- **Regulation and tax.** Requirements differ by jurisdiction and firm type. In the US, brokers must report adjusted cost basis for covered securities on Form 1099-B, and the customer's lot-selection election (for example FIFO by default, or specific identification) changes the result. The UK uses share pooling (a "section 104" holding with same-day and 30-day matching rules) rather than lot-by-lot relief for individual capital gains. Many countries use average cost. Broker-dealers and fund administrators also have books-and-records, customer statement and client-asset reconciliation obligations that this book supports.
- **Risk.** Trading limits, margin, exposure and compliance checks all depend on correct, timely positions. A stale position can let a trader oversell or breach a concentration limit.
- **Revenue.** Asset-based fees (advisory, management and custody fees) are charged on market value, and fund NAVs are struck from these valuations, so valuation errors become fee and pricing errors.

**Where it sits in the value chain:** account opening → order management → execution → clearing and settlement → **portfolio accounting and positions** → statements, performance, tax reporting, fees, general ledger and regulatory reporting. Many firms run two views: an **IBOR** (investment book of record) updated intraday on trade date for front office decisions, and an **ABOR** (accounting book of record) that is reconciled, closed and used for official reporting. Some firms merge them; some outsource the ABOR to a fund administrator or custodian.

## Real-World Example

**Harborview Wealth** is a fictional US wealth manager. Its client **Priya Raman** has a taxable growth portfolio, `HV-1001`. Operations analyst **Daniel Ofori** closed the November books on 30 November 2026, so trade dates up to that day are locked.

1. **Starting point.** Priya bought 100 ACME at $40.00 on 15 September and 50 ACME at $46.00 on 20 October. On 10 November she sold 30 ACME at $44.00; the book relieved 30 shares from the oldest lot (FIFO, her account's election), realizing $120.00. She now holds two ACME lots, 70 @ $40.00 and 50 @ $46.00, plus 200 GLOBX @ $12.50.
2. **Valuation.** With ACME closing at $48.00, her ACME position is 120 shares, cost basis $5,100.00 (average $42.50), market value $5,760.00 and unrealized gain $660.00. GLOBX at $11.75 shows a $150.00 unrealized loss.
3. **New trade.** On 9 December the order management system (OMS) sends a fill: SELL 90 ACME @ $50.00, external id `OMS-9001`.
4. **Checks.** The accounting service confirms 9 December is in an open period and that 120 shares are held, so the sale does not create an unintended short.
5. **Lot relief.** FIFO relieves 70 shares from the September lot ($2,800.00 cost) and 20 from the October lot ($920.00). Proceeds are $4,500.00, so realized gain is **$780.00**. The October lot now has 30 shares left.
6. **Downstream.** A `portfolio.transaction-booked` event drives the general ledger posting of the realized gain; `portfolio.position-changed` refreshes the client portal and the risk system, which now see 30 ACME.
7. **Duplicate message.** The OMS resends `OMS-9001` after a network timeout. The book recognises the id and returns the original booking instead of selling another 90 shares.
8. **Late correction attempt.** A colleague tries to book a missed BUY dated 28 November. It is rejected because November is closed; the correction must be booked in the open period with a reference to the original date, following Harborview's prior-period adjustment policy.
9. **Month end.** Daniel reconciles HV-1001's positions against the custodian's statement, signs off December, and Priya's statement and year-end tax report show the $780.00 gain with both relieved lots.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Client / investor | Accurate holdings, cost basis, gains and statements | Wrong tax reporting, missing holdings, surprise losses |
| Portfolio manager / advisor | Real-time positions and cash to make decisions | Trading on stale positions, accidental shorts |
| Operations / portfolio accountant | Correct bookings, clean reconciliation, timely period close | Breaks with the custodian, late corrections in closed periods |
| Order management system | A book that accepts fills reliably and idempotently | Duplicates or rejections that leave trades unbooked |
| Custodian / clearing broker | Matching positions and settlement records | Unexplained breaks they must investigate |
| Finance / general ledger team | Realized P&L, income and fee journals that tie out | Sub-ledger and GL that do not reconcile |
| Compliance and internal audit | Immutable history, who changed what and when | Edited history, untraceable adjustments |
| Tax reporting | Lot-level cost basis under the right relief method | Wrong method, wash-sale or pooling errors, restated forms |

## Use Case Diagram

```mermaid
flowchart LR
    oms["👤 Order Management System"]
    ops["👤 Portfolio Accountant"]
    pm["👤 Portfolio Manager"]
    client["👤 Client"]
    gl["👤 General Ledger"]
    custodian["👤 Custodian"]
    subgraph PAS["Portfolio Accounting System"]
        uc1(["Book transaction"])
        uc2(["Relieve tax lots"])
        uc3(["Reject oversell"])
        uc4(["Reverse transaction"])
        uc5(["View positions"])
        uc6(["Value positions"])
        uc7(["Post realized P&L"])
        uc8(["Reconcile positions"])
        uc9(["Close accounting period"])
    end
    oms --> uc1
    ops --> uc4
    ops --> uc8
    ops --> uc9
    pm --> uc5
    client --> uc5
    uc7 --> gl
    uc8 --> custodian
    uc1 -.->|include| uc2
    uc3 -.->|extend| uc2
    uc5 -.->|include| uc6
    uc1 -.->|include| uc7
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Book transaction | Order Management System | Record a fill in the book of record | Transaction BOOKED once, lots and position updated |
| Relieve tax lots | Order Management System (via booking) | Consume lots for a SELL under the elected method | Lots reduced, realized P&L computed |
| Reject oversell | Order Management System | Stop a SELL larger than the holding | 422 returned, nothing changed |
| Reverse transaction | Portfolio Accountant | Undo a wrong booking without deleting history | Transaction REVERSED, lot closed, position restated |
| View positions | Portfolio Manager, Client | See current holdings | Quantity, cost basis and value per instrument |
| Value positions | Portfolio Manager | Mark holdings to closing prices | Market value and unrealized P&L |
| Post realized P&L | General Ledger | Keep the GL in step with the sub-ledger | Journal posted per realizing transaction |
| Reconcile positions | Portfolio Accountant | Match the book to the custodian | Breaks identified and resolved |
| Close accounting period | Portfolio Accountant | Lock a month for reporting | Trade dates in the period can no longer be booked |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Position | Net quantity of one instrument held in one portfolio or account |
| Tax lot | A specific purchase: date, quantity and unit cost; positions are the sum of open lots |
| Cost basis | What was paid for the shares still held (sometimes adjusted for fees and corporate actions) |
| Lot relief method | Rule for which lots a sale consumes: FIFO, LIFO, specific identification, average cost, highest cost |
| Realized P&L | Gain or loss locked in by a sale: proceeds minus relieved cost |
| Unrealized P&L | Paper gain or loss on holdings: market value minus remaining cost |
| Mark to market | Valuing holdings at current or closing prices |
| Trade-date vs settlement-date accounting | Recognising a trade when it is executed vs when cash and securities actually move |
| IBOR / ABOR | Investment book of record (intraday, front office) vs accounting book of record (reconciled, official) |
| Period close (lock) | Freezing an accounting period so its numbers stop changing |
| Reconciliation break | A difference between your book and an external record, such as the custodian's |
| Corporate action | Issuer event (split, dividend, merger) that changes quantity, cost or cash |

## Process Flow

A fill arrives from the OMS (or a correction from operations). The service checks for a duplicate external id, confirms the trade date is in an open period, and for a SELL locks the open lots and checks the holding. A BUY opens a new lot; a SELL relieves lots under the portfolio's relief method and computes realized P&L. The transaction is marked BOOKED, events are published, downstream systems (GL, risk, client portal) update, and the position is valued at the next price snapshot. At period end the book is reconciled to the custodian and the period is closed.

```mermaid
flowchart TD
    A["Fill or correction received"] --> B{"External id already booked?"}
    B -->|"Yes, same details"| R1["Return original booking"]
    B -->|"Yes, different details"| X1["Reject: IDEMPOTENCY_CONFLICT"]
    B -->|No| C{"Trade date in open period?"}
    C -->|No| X2["Reject: PERIOD_CLOSED"]
    C -->|Yes| D{"Side?"}
    D -->|BUY| E["Open new tax lot"]
    D -->|SELL| F["Lock open lots oldest first"]
    F --> G{"Quantity held enough?"}
    G -->|No| X3["Reject: INSUFFICIENT_POSITION"]
    G -->|Yes| H["Relieve lots and compute realized P&L"]
    E --> I["Mark transaction BOOKED"]
    H --> I
    I --> J["Publish booked and position-changed events"]
    J --> K["GL posts realized P&L"]
    J --> L["Risk and portal refresh holdings"]
    K --> M["Month end: reconcile with custodian"]
    L --> M
    M --> N{"Breaks?"}
    N -->|Yes| O["Investigate and book correction"]
    O --> M
    N -->|No| P["Close period"]
```

```mermaid
sequenceDiagram
    participant OMS as Order Management
    participant PAS as Accounting Service
    participant DB as Book of Record DB
    participant BUS as Kafka
    participant GL as General Ledger
    participant UI as Client Portal
    OMS->>PAS: POST /transactions SELL 90 ACME
    PAS->>DB: Find by external id
    DB-->>PAS: Not found
    PAS->>DB: Lock open ACME lots FIFO
    PAS->>DB: Insert transaction and relieve lots
    PAS->>DB: Mark BOOKED with realized P&L 780.00
    PAS->>BUS: portfolio.transaction-booked
    PAS->>BUS: portfolio.position-changed
    PAS-->>OMS: 201 Created
    BUS->>GL: Realized gain journal
    BUS->>UI: Position now 30 ACME
```

## Business Rules and Edge Cases

- **Idempotency on the source id.** Upstream systems retry. Use the OMS fill or execution id as a unique key; a replay returns the original booking, and the same id with different economics is an error, not an update.
- **No silent shorts.** A SELL greater than the long position either is rejected (typical for long-only client accounts) or must be booked explicitly as a short sale that opens a short lot. Decide per account type; never let a quantity go negative by accident.
- **Lot relief method is a client and jurisdiction setting.** FIFO, specific identification, average cost and pooling give different realized gains. Specific-ID elections generally must be made by the time of the trade; changing the method afterwards is a correction, not a recalculation.
- **Money is decimal.** Use exact decimal types for quantity, price and amounts; round only at defined points (for example cents on realized P&L) with a stated rounding mode. Fractional shares are common in retail brokerage.
- **Closed periods are immutable.** Once a month is closed and reported, back-dated bookings are rejected or routed as prior-period adjustments in the open period, according to firm policy.
- **Reverse, never edit or delete.** Corrections are a reversal plus a rebook, so the audit trail shows both. A reversal of a BUY whose lot has been partly sold must first unwind the later sells (or the firm's system must reinstate lots precisely).
- **Trade date vs settlement date.** Positions may be shown on both bases. A trade that fails to settle is still in the trade-date position; cash availability follows settlement date.
- **Concurrency.** Two sells against the same holding must not relieve the same lot. Serialise per portfolio and instrument (row locks or a single-partition consumer).
- **Corporate actions and income.** Splits change quantity and unit cost without changing total cost; dividends and interest create cash and income, and some events (spin-offs, mergers) allocate cost basis between instruments. These must be applied by effective date and in order relative to trades.
- **Valuation gaps.** Missing or stale prices should be flagged, not treated as zero. Illiquid instruments may need a pricing hierarchy or manual marks with approval.
- **Multi-currency.** Cost is usually held in both local and base currency; realized P&L splits into price and FX components. Rules differ by firm and reporting standard.
- **Partial failure.** Booking, lot relief and the outbox event must commit in one database transaction; consumers must tolerate redelivery.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Fill arrives from OMS | `PositionController` `POST /api/transactions` | `portfolio_transaction` | n/a |
| Duplicate detection | `AccountingService.book` | `portfolio_transaction.external_id` (unique) | n/a |
| Period lock | `Portfolio.isOpenFor` | `portfolio.locked_through` | n/a |
| BUY opens lot | `AccountingService.book` | `tax_lot` | `portfolio.transaction-booked` |
| SELL relieves lots FIFO | `AccountingService.relieveFifo` | `tax_lot`, `lot_relief` | `portfolio.transaction-booked` |
| Position changes | `AccountingService.publishPositionChanged` | derived from open `tax_lot` rows | `portfolio.position-changed` |
| Correction | `AccountingService.reverse` | `portfolio_transaction.status` | `portfolio.transaction-reversed` |
| Valuation | `AccountingService.positions` + `MarketPriceSource` | `position_snapshot` | n/a |
| Realized P&L to GL | `PositionEventListeners` + `GeneralLedgerGateway` | GL journal (external) | consumes `portfolio.transaction-booked` |
| Period close and reconciliation | Reconciliation job (production only) | `position_snapshot`, `portfolio.locked_through` | n/a |

## Architecture

```mermaid
flowchart LR
    OMS["Order Management System"] -->|fills| BUS[("Kafka: trades.executed")]
    BUS --> ACC["Accounting Service"]
    OPS["Operations UI"] -->|"REST corrections"| ACC
    ACC --> DB[("PostgreSQL book of record")]
    ACC -->|outbox relay| PBUS[("Kafka: portfolio.* topics")]
    PRICE["Pricing Service"] --> VAL["Valuation Service"]
    PBUS --> VAL
    VAL --> SNAP[("PostgreSQL position snapshots")]
    PBUS --> GLA["GL Adapter"]
    GLA --> GL["General Ledger / ERP"]
    PBUS --> RISK["Risk and Limits"]
    PBUS --> PORTAL["Client Portal API"]
    CUST["Custodian statements"] --> REC["Reconciliation Service"]
    SNAP --> REC
    REC --> OPS
```

- **Accounting Service** owns transactions and tax lots: the only writer to the book of record, so lot relief and idempotency are enforced in one place and one database transaction.
- **Valuation Service** is separate because pricing runs on its own schedule (intraday ticks, end-of-day closes) and can be recomputed without touching booked history.
- **Reconciliation Service** compares the book to external records; it reads, raises breaks and never writes bookings directly, so every correction goes through the same audited booking path.
- **GL Adapter** isolates the ERP's format and batching from the domain events.
- Consumers (risk, portal) keep their own read models from `portfolio.position-changed` so a slow consumer cannot block booking.

## Data Model

```sql
create table portfolio (
    code            varchar(32) primary key,
    name            varchar(200) not null,
    base_currency   char(3)      not null,
    relief_method   varchar(16)  not null default 'FIFO',
    locked_through  date
);

create table portfolio_transaction (
    id              bigserial primary key,
    external_id     varchar(64)  not null unique,
    portfolio_code  varchar(32)  not null references portfolio(code),
    symbol          varchar(32)  not null,
    side            varchar(8)   not null check (side in ('BUY', 'SELL')),
    quantity        numeric(19,6) not null check (quantity > 0),
    price           numeric(19,6) not null check (price > 0),
    trade_date      date         not null,
    status          varchar(16)  not null check (status in ('PENDING', 'BOOKED', 'REVERSED')),
    realized_pnl    numeric(19,2),
    booked_at       timestamptz
);

create table tax_lot (
    id                  bigserial primary key,
    portfolio_code      varchar(32)  not null references portfolio(code),
    symbol              varchar(32)  not null,
    open_transaction_id bigint       not null references portfolio_transaction(id),
    open_date           date         not null,
    original_quantity   numeric(19,6) not null,
    remaining_quantity  numeric(19,6) not null check (remaining_quantity >= 0),
    unit_cost           numeric(19,6) not null
);
create index tax_lot_open_idx on tax_lot (portfolio_code, symbol, open_date, id) where remaining_quantity > 0;

create table lot_relief (
    id                bigserial primary key,
    sell_transaction_id bigint     not null references portfolio_transaction(id),
    tax_lot_id        bigint       not null references tax_lot(id),
    quantity          numeric(19,6) not null,
    cost_relieved     numeric(19,6) not null
);

create table position_snapshot (
    portfolio_code  varchar(32)  not null references portfolio(code),
    symbol          varchar(32)  not null,
    as_of_date      date         not null,
    quantity        numeric(19,6) not null,
    cost_basis      numeric(19,2) not null,
    market_price    numeric(19,6),
    market_value    numeric(19,2),
    primary key (portfolio_code, symbol, as_of_date)
);
```

`lot_relief` records exactly which lots each SELL consumed, which is what makes SELL reversal and tax reporting possible; the runnable example omits it for brevity.

```mermaid
erDiagram
    PORTFOLIO ||--o{ PORTFOLIO_TRANSACTION : books
    PORTFOLIO ||--o{ TAX_LOT : holds
    PORTFOLIO_TRANSACTION ||--o| TAX_LOT : opens
    PORTFOLIO_TRANSACTION ||--o{ LOT_RELIEF : relieves
    TAX_LOT ||--o{ LOT_RELIEF : "is relieved by"
    PORTFOLIO ||--o{ POSITION_SNAPSHOT : "valued as"
    PORTFOLIO {
        string code PK
        string base_currency
        string relief_method
        date locked_through
    }
    PORTFOLIO_TRANSACTION {
        bigint id PK
        string external_id UK
        string side
        decimal quantity
        decimal price
        date trade_date
        string status
        decimal realized_pnl
    }
    TAX_LOT {
        bigint id PK
        bigint open_transaction_id FK
        date open_date
        decimal remaining_quantity
        decimal unit_cost
    }
    LOT_RELIEF {
        bigint id PK
        bigint sell_transaction_id FK
        bigint tax_lot_id FK
        decimal quantity
    }
    POSITION_SNAPSHOT {
        string portfolio_code PK
        string symbol PK
        date as_of_date PK
        decimal quantity
        decimal market_value
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/transactions` | Book a BUY or SELL (201 new, 200 idempotent replay) |
| POST | `/api/transactions/{id}/reverse` | Reverse a booked transaction |
| GET | `/api/portfolios/{code}/positions` | Positions with cost basis, market value and unrealized P&L |
| GET | `/api/portfolios/{code}/lots` | Open tax lots |
| GET | `/api/portfolios/{code}/transactions` | Transaction history including reversed rows |

Request:

```json
POST /api/transactions
{
  "externalId": "OMS-9001",
  "portfolioCode": "HV-1001",
  "symbol": "ACME",
  "side": "SELL",
  "quantity": 90,
  "price": 50.00,
  "tradeDate": "2026-12-09"
}
```

Response `201 Created`:

```json
{
  "id": 5,
  "externalId": "OMS-9001",
  "portfolioCode": "HV-1001",
  "symbol": "ACME",
  "side": "SELL",
  "quantity": 90,
  "price": 50,
  "tradeDate": "2026-12-09",
  "status": "BOOKED",
  "realizedPnl": 780.00
}
```

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `portfolio.transaction-booked` | Accounting Service | GL adapter, tax reporting, audit | transactionId, externalId, portfolioCode, symbol, side, quantity, realizedPnl |
| `portfolio.transaction-reversed` | Accounting Service | GL adapter, tax reporting, audit | transactionId, externalId, portfolioCode, symbol |
| `portfolio.position-changed` | Accounting Service | Risk and limits, client portal, valuation | portfolioCode, symbol, quantity, costBasis |

- **Ordering:** key every message by `portfolioCode:symbol` so all events for one holding land on one partition in order. A consumer that sees `position-changed` should treat the quantity as the latest state (last write wins by event sequence), not as a delta.
- **Idempotency:** consumers dedupe on `transactionId` (GL journals) or keep the highest applied sequence per key (position caches). Kafka delivers at least once in typical configurations.
- **Atomicity:** write events to an outbox table in the same database transaction as the booking and relay them, so a crash cannot book without publishing or publish without booking.

## Backend Implementation

> The Java tab is the runnable example's code; the Python tab uses FastAPI with SQLAlchemy and the Node.js tab uses NestJS with TypeORM.

The booking method and the FIFO lot relief rule ([full source](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/capital-markets/portfolio-accounting-and-positions/src/main/java/com/dke/capital_markets/portfolio_accounting_and_positions/service/AccountingService.java)):

=== "Java"

    ```java
    @Transactional
    public Booking book(NewTransaction in) {
        var existing = transactions.findByExternalId(in.externalId());
        if (existing.isPresent()) {
            PortfolioTransaction tx = existing.get();
            if (!tx.sameEconomicsAs(in.portfolioCode(), in.symbol(), in.side(), in.quantity(), in.price(), in.tradeDate())) {
                throw new RuleViolationException("IDEMPOTENCY_CONFLICT",
                        "externalId " + in.externalId() + " was already booked with different details");
            }
            return new Booking(tx, true);
        }
        Portfolio portfolio = portfolio(in.portfolioCode());
        if (!portfolio.isOpenFor(in.tradeDate())) {
            throw new RuleViolationException("PERIOD_CLOSED", "books for " + portfolio.getCode()
                    + " are closed through " + portfolio.getLockedThrough() + "; trade date " + in.tradeDate());
        }
        PortfolioTransaction tx = transactions.save(new PortfolioTransaction(in.externalId(), in.portfolioCode(),
                in.symbol(), in.side(), in.quantity(), in.price(), in.tradeDate()));

        BigDecimal realized;
        if (in.side() == Side.BUY) {
            lots.save(new TaxLot(in.portfolioCode(), in.symbol(), tx.getId(), in.tradeDate(), in.quantity(), in.price()));
            realized = BigDecimal.ZERO.setScale(2);
        } else {
            realized = relieveFifo(lots.findOpenLotsForUpdate(in.portfolioCode(), in.symbol()), tx);
        }
        tx.book(realized, clock.instant());

        events.publishEvent(new TransactionBooked(tx.getId(), tx.getExternalId(), tx.getPortfolioCode(),
                tx.getSymbol(), tx.getSide(), tx.getQuantity(), realized));
        publishPositionChanged(in.portfolioCode(), in.symbol());
        return new Booking(tx, false);
    }

    /**
     * Core rule: a SELL relieves the oldest open lots first (FIFO) and may never take the holding below zero.
     * Returns realized P&L = proceeds - cost of the lots relieved, rounded to cents.
     */
    static BigDecimal relieveFifo(List<TaxLot> openLots, PortfolioTransaction sell) {
        BigDecimal held = openLots.stream().map(TaxLot::getRemainingQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (held.compareTo(sell.getQuantity()) < 0) {
            throw new RuleViolationException("INSUFFICIENT_POSITION", "cannot sell "
                    + sell.getQuantity().stripTrailingZeros().toPlainString() + " " + sell.getSymbol()
                    + "; only " + held.stripTrailingZeros().toPlainString() + " held");
        }
        BigDecimal toRelieve = sell.getQuantity();
        BigDecimal relievedCost = BigDecimal.ZERO;
        for (TaxLot lot : openLots) {
            if (toRelieve.signum() == 0) {
                break;
            }
            BigDecimal take = toRelieve.min(lot.getRemainingQuantity());
            relievedCost = relievedCost.add(lot.relieve(take));
            toRelieve = toRelieve.subtract(take);
        }
        return sell.grossAmount().subtract(relievedCost).setScale(2, RoundingMode.HALF_EVEN);
    }
    ```

=== "Python"

    ```python
    from decimal import Decimal, ROUND_HALF_EVEN
    from sqlalchemy import select

    class RuleViolation(Exception):
        def __init__(self, rule: str, message: str):
            super().__init__(message)
            self.rule = rule

    def book(session, events, clock, tx_in) -> tuple[PortfolioTransaction, bool]:
        existing = session.scalar(select(PortfolioTransaction).filter_by(external_id=tx_in.external_id))
        if existing:
            if not existing.same_economics_as(tx_in):
                raise RuleViolation("IDEMPOTENCY_CONFLICT",
                                    f"externalId {tx_in.external_id} was already booked with different details")
            return existing, True
        portfolio = session.get(Portfolio, tx_in.portfolio_code)
        if portfolio is None:
            raise NotFound(f"portfolio {tx_in.portfolio_code}")
        if not portfolio.is_open_for(tx_in.trade_date):
            raise RuleViolation("PERIOD_CLOSED", f"books for {portfolio.code} are closed through "
                                f"{portfolio.locked_through}; trade date {tx_in.trade_date}")
        tx = PortfolioTransaction.pending(tx_in)
        session.add(tx)
        session.flush()  # assigns tx.id
        if tx_in.side == Side.BUY:
            session.add(TaxLot.open(tx, tx_in))
            realized = Decimal("0.00")
        else:
            lots = session.scalars(
                select(TaxLot)
                .filter_by(portfolio_code=tx_in.portfolio_code, symbol=tx_in.symbol)
                .filter(TaxLot.remaining_quantity > 0)
                .order_by(TaxLot.open_date, TaxLot.id)
                .with_for_update()).all()
            realized = relieve_fifo(lots, tx)
        tx.book(realized, clock.now())
        events.publish(TransactionBooked.of(tx, realized))
        events.publish(position_changed(session, tx_in.portfolio_code, tx_in.symbol))
        return tx, False

    def relieve_fifo(open_lots: list[TaxLot], sell: PortfolioTransaction) -> Decimal:
        held = sum((lot.remaining_quantity for lot in open_lots), Decimal(0))
        if held < sell.quantity:
            raise RuleViolation("INSUFFICIENT_POSITION",
                                f"cannot sell {sell.quantity.normalize():f} {sell.symbol}; "
                                f"only {held.normalize():f} held")
        to_relieve, relieved_cost = sell.quantity, Decimal(0)
        for lot in open_lots:
            if to_relieve == 0:
                break
            take = min(to_relieve, lot.remaining_quantity)
            relieved_cost += lot.relieve(take)
            to_relieve -= take
        return (sell.quantity * sell.price - relieved_cost).quantize(Decimal("0.01"), ROUND_HALF_EVEN)
    ```

=== "Node.js"

    ```typescript
    import Decimal from 'decimal.js';
    import { DataSource } from 'typeorm';

    export class RuleViolation extends Error {
      constructor(readonly rule: string, message: string) { super(message); }
    }

    @Injectable()
    export class AccountingService {
      constructor(private readonly db: DataSource, private readonly events: EventEmitter2) {}

      async book(input: NewTransaction): Promise<{ transaction: PortfolioTransaction; replay: boolean }> {
        return this.db.transaction(async (em) => {
          const existing = await em.findOneBy(PortfolioTransaction, { externalId: input.externalId });
          if (existing) {
            if (!existing.sameEconomicsAs(input)) {
              throw new RuleViolation('IDEMPOTENCY_CONFLICT',
                `externalId ${input.externalId} was already booked with different details`);
            }
            return { transaction: existing, replay: true };
          }
          const portfolio = await em.findOneBy(Portfolio, { code: input.portfolioCode });
          if (!portfolio) throw new NotFoundException(`portfolio ${input.portfolioCode}`);
          if (!portfolio.isOpenFor(input.tradeDate)) {
            throw new RuleViolation('PERIOD_CLOSED', `books for ${portfolio.code} are closed through ` +
              `${portfolio.lockedThrough}; trade date ${input.tradeDate}`);
          }
          const tx = await em.save(PortfolioTransaction.pending(input));
          let realized: Decimal;
          if (input.side === 'BUY') {
            await em.save(TaxLot.open(tx, input));
            realized = new Decimal('0.00');
          } else {
            const lots = await em.createQueryBuilder(TaxLot, 'l')
              .where('l.portfolioCode = :p AND l.symbol = :s AND l.remainingQuantity > 0',
                { p: input.portfolioCode, s: input.symbol })
              .orderBy('l.openDate', 'ASC').addOrderBy('l.id', 'ASC')
              .setLock('pessimistic_write').getMany();
            realized = relieveFifo(lots, tx);
            await em.save(lots);
          }
          tx.book(realized, new Date());
          await em.save(tx);
          this.events.emit('portfolio.transaction-booked', TransactionBooked.of(tx, realized));
          this.events.emit('portfolio.position-changed', await positionChanged(em, input.portfolioCode, input.symbol));
          return { transaction: tx, replay: false };
        });
      }
    }

    export function relieveFifo(openLots: TaxLot[], sell: PortfolioTransaction): Decimal {
      const held = openLots.reduce((sum, l) => sum.plus(l.remainingQuantity), new Decimal(0));
      if (held.lt(sell.quantity)) {
        throw new RuleViolation('INSUFFICIENT_POSITION',
          `cannot sell ${sell.quantity.toString()} ${sell.symbol}; only ${held.toString()} held`);
      }
      let toRelieve = new Decimal(sell.quantity);
      let relievedCost = new Decimal(0);
      for (const lot of openLots) {
        if (toRelieve.isZero()) break;
        const take = Decimal.min(toRelieve, lot.remainingQuantity);
        relievedCost = relievedCost.plus(lot.relieve(take));
        toRelieve = toRelieve.minus(take);
      }
      return sell.quantity.times(sell.price).minus(relievedCost).toDecimalPlaces(2, Decimal.ROUND_HALF_EVEN);
    }
    ```

The controller endpoint that calls it ([full source](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/capital-markets/portfolio-accounting-and-positions/src/main/java/com/dke/capital_markets/portfolio_accounting_and_positions/api/PositionController.java)):

=== "Java"

    ```java
    /** 201 when booked, 200 when the same externalId is replayed. */
    @PostMapping("/transactions")
    public ResponseEntity<TransactionResponse> book(@Valid @RequestBody BookTransactionRequest request) {
        Booking booking = accounting.book(request.toCommand());
        return ResponseEntity.status(booking.replay() ? HttpStatus.OK : HttpStatus.CREATED)
                .body(TransactionResponse.of(booking.transaction()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/transactions", response_model=TransactionResponse)
    def book_transaction(request: BookTransactionRequest, response: Response,
                         session: Session = Depends(get_session)):
        """201 when booked, 200 when the same externalId is replayed."""
        with session.begin():
            tx, replay = accounting.book(session, events, clock, request.to_command())
        response.status_code = status.HTTP_200_OK if replay else status.HTTP_201_CREATED
        return TransactionResponse.of(tx)
    ```

=== "Node.js"

    ```typescript
    @Controller('api')
    export class PositionController {
      constructor(private readonly accounting: AccountingService) {}

      /** 201 when booked, 200 when the same externalId is replayed. */
      @Post('transactions')
      async book(@Body() request: BookTransactionRequest, @Res({ passthrough: true }) res: Response) {
        const { transaction, replay } = await this.accounting.book(request.toCommand());
        res.status(replay ? HttpStatus.OK : HttpStatus.CREATED);
        return TransactionResponse.of(transaction);
      }
    }
    ```

## Frontend Screen

The holdings screen an advisor or client sees: positions with cost basis, market value and unrealized P&L.

```tsx
import { useEffect, useState } from 'react';

type Position = {
  symbol: string;
  quantity: number;
  costBasis: number;
  averageCost: number;
  marketPrice: number;
  marketValue: number;
  unrealizedPnl: number;
};

const usd = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });

export function HoldingsTable({ portfolioCode }: { portfolioCode: string }) {
  const [positions, setPositions] = useState<Position[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const ctrl = new AbortController();
    fetch(`/api/portfolios/${encodeURIComponent(portfolioCode)}/positions`, { signal: ctrl.signal })
      .then(async (r) => (r.ok ? r.json() : Promise.reject((await r.json()).detail)))
      .then(setPositions)
      .catch((e) => { if (!ctrl.signal.aborted) setError(String(e)); });
    return () => ctrl.abort();
  }, [portfolioCode]);

  if (error) return <p role="alert">Could not load holdings: {error}</p>;
  const total = positions.reduce((s, p) => s + p.marketValue, 0);

  return (
    <table aria-label={`Holdings for ${portfolioCode}`}>
      <thead>
        <tr><th>Symbol</th><th>Quantity</th><th>Avg cost</th><th>Price</th><th>Market value</th><th>Unrealized P&amp;L</th></tr>
      </thead>
      <tbody>
        {positions.map((p) => (
          <tr key={p.symbol}>
            <td>{p.symbol}</td>
            <td>{p.quantity.toLocaleString()}</td>
            <td>{usd.format(p.averageCost)}</td>
            <td>{usd.format(p.marketPrice)}</td>
            <td>{usd.format(p.marketValue)}</td>
            <td style={{ color: p.unrealizedPnl < 0 ? 'crimson' : 'green' }}>{usd.format(p.unrealizedPnl)}</td>
          </tr>
        ))}
      </tbody>
      <tfoot>
        <tr><td colSpan={4}>Total</td><td>{usd.format(total)}</td><td /></tr>
      </tfoot>
    </table>
  );
}
```

Production screens format amounts from decimal strings rather than JavaScript floats when the numbers feed any further calculation.

## Cloud Deployment

- **Amazon EKS** runs the accounting, valuation, reconciliation and GL adapter services as separate deployments.
- **Amazon Aurora PostgreSQL** (or RDS for PostgreSQL) with Multi-AZ holds the book of record; point-in-time recovery and snapshots support audit and restatement.
- **Amazon MSK** hosts the Kafka topics; the outbox relay publishes `portfolio.*` events.
- **Amazon S3** stores custodian statement files and immutable end-of-day position extracts (optionally with Object Lock for retention).
- **AWS Secrets Manager** and **KMS** hold database credentials and encryption keys; pods get AWS access through IAM Roles for Service Accounts (or EKS Pod Identity).

```hcl
resource "aws_rds_cluster" "book_of_record" {
  cluster_identifier              = "portfolio-accounting"
  engine                          = "aurora-postgresql"
  engine_version                  = "16.4"
  database_name                   = "portfolio"
  master_username                 = "pas_admin"
  manage_master_user_password     = true
  storage_encrypted               = true
  kms_key_id                      = aws_kms_key.pas.arn
  backup_retention_period         = 35
  deletion_protection             = true
  copy_tags_to_snapshot           = true
  db_subnet_group_name            = aws_db_subnet_group.private.name
  vpc_security_group_ids          = [aws_security_group.pas_db.id]
  enabled_cloudwatch_logs_exports = ["postgresql"]
}
```

- **Security:** private subnets only, TLS to the database and MSK, least-privilege IAM per service, and client portfolio data treated as confidential (encryption at rest, access logging).
- **Scaling:** booking is serialised per holding by Kafka partition key and row locks, so scale by partitions and consumer replicas; valuation and reconciliation are batch-heavy and can scale out with a HorizontalPodAutoscaler or run as Kubernetes Jobs at end of day.
- **Observability:** the OpenTelemetry Java agent traces each booking from Kafka consume to database commit and outbox publish; the OpenTelemetry Collector (or the AWS Distro for OpenTelemetry) exports traces and metrics to CloudWatch. Useful metrics: bookings per minute, rule rejections by `rule`, outbox lag, reconciliation breaks per portfolio, and time to period close.

## Non-Functional Requirements

| Requirement | Expectation | How the design meets it |
|---|---|---|
| Availability | Booking available through the trading day and overnight batch; reads available for portals | Multi-AZ Aurora, multiple EKS replicas, Kafka buffering lets booking catch up after a short outage |
| Latency | Intraday positions visible to traders within seconds of a fill (IBOR); ABOR can lag to end of day | Synchronous booking in one transaction; `position-changed` events feed read caches |
| Consistency | Lots, transaction and events always agree; no negative quantity unless shorting is allowed | Single DB transaction with outbox, row locks on open lots, unique `external_id` |
| Accuracy | Exact decimal arithmetic, defined rounding | `numeric` columns, `BigDecimal`, rounding only at P&L and valuation |
| Audit | Every change traceable; history never rewritten | Reverse-and-rebook, `booked_at`, immutable closed periods, event log retained |
| Compliance | Statements, cost basis and books-and-records retention per jurisdiction | Lot-level history, retained snapshots in S3, configurable relief method |
| Recoverability | Rebuild positions after a bug | Positions are derived from transactions and lots, so they can be replayed |

## Runnable Example

The example implements the core of a portfolio book of record for the fictional Harborview Wealth: booking BUY and SELL transactions into tax lots, FIFO lot relief with realized P&L, positions derived from open lots and valued with stub closing prices, idempotent replays on `externalId`, rejection of oversells and closed-period trade dates, reversal of an untouched BUY, and in-process events named after the Kafka topics, with a listener that posts realized P&L to a stub general ledger.

Source: [`examples/capital-markets/portfolio-accounting-and-positions`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/capital-markets/portfolio-accounting-and-positions)

```bash
cd examples/capital-markets/portfolio-accounting-and-positions
mvn spring-boot:run      # http://localhost:8080
mvn verify               # unit and API tests
```

Book the sale:

```bash
curl -s -X POST localhost:8080/api/transactions -H 'Content-Type: application/json' \
  -d '{"externalId":"OMS-9001","portfolioCode":"HV-1001","symbol":"ACME","side":"SELL","quantity":90,"price":50.00,"tradeDate":"2026-12-09"}'
```

```json
{"id":5,"externalId":"OMS-9001","portfolioCode":"HV-1001","symbol":"ACME","side":"SELL","quantity":90,"price":50,"tradeDate":"2026-12-09","status":"BOOKED","realizedPnl":780.00}
```

Try to sell more than is held (on fresh seed data):

```bash
curl -s -X POST localhost:8080/api/transactions -H 'Content-Type: application/json' \
  -d '{"externalId":"OMS-9002","portfolioCode":"HV-1001","symbol":"ACME","side":"SELL","quantity":500,"price":50.00,"tradeDate":"2026-12-09"}'
```

```json
{"type":"about:blank","title":"Accounting rule violated","status":422,"detail":"cannot sell 500 ACME; only 120 held","instance":"/api/transactions","rule":"INSUFFICIENT_POSITION"}
```

| Class | Package | Responsibility |
|---|---|---|
| `Portfolio` | `domain` | Portfolio with `lockedThrough` closed-period date and `isOpenFor` |
| `PortfolioTransaction` | `domain` | Booked trade; enforces `PENDING -> BOOKED -> REVERSED` |
| `TransactionStatus` | `domain` | Lifecycle enum with `canMoveTo` |
| `Side` | `domain` | BUY or SELL |
| `TaxLot` | `domain` | Lot with `relieve`, `isUntouched`, `cancel` |
| `PositionEvents` | `domain` | Event records and topic names |
| `PortfolioRepository`, `TransactionRepository`, `TaxLotRepository` | `repository` | Spring Data JPA; FIFO open-lot query with pessimistic lock |
| `AccountingService` | `service` | `book`, `relieveFifo`, `reverse`, `positions` |
| `RuleViolationException`, `NotFoundException` | `service` | Business errors |
| `PositionController` | `api` | REST endpoints |
| `ApiModels` | `api` | Request and response records |
| `ApiExceptionHandler` | `api` | `ProblemDetail` mapping for 400, 404, 409, 422 |
| `MarketPriceSource`, `StubMarketPriceSource` | `integration` | Closing prices (stub) |
| `GeneralLedgerGateway`, `InMemoryGeneralLedgerGateway` | `integration` | Realized P&L journals (stub) |
| `PositionEventListeners` | `integration` | `@EventListener` stand-ins for Kafka consumers |

## UML Diagrams

### Class Diagram

The controller delegates to `AccountingService`, which owns every rule, reads and writes through three repositories, values positions through `MarketPriceSource`, and publishes event records that `PositionEventListeners` turns into GL journals.

```mermaid
classDiagram
    class PositionController {
        +book(BookTransactionRequest) ResponseEntity
        +reverse(long) TransactionResponse
        +positions(String) List
        +lots(String) List
        +transactions(String) List
    }
    class AccountingService {
        +book(NewTransaction) Booking
        ~relieveFifo(List, PortfolioTransaction) BigDecimal
        +reverse(long) PortfolioTransaction
        +positions(String) List
        +openLots(String) List
        -publishPositionChanged(String, String)
    }
    class Portfolio {
        -String code
        -String baseCurrency
        -LocalDate lockedThrough
        +isOpenFor(LocalDate) boolean
    }
    class PortfolioTransaction {
        -Long id
        -String externalId
        -Side side
        -BigDecimal quantity
        -BigDecimal price
        -TransactionStatus status
        -BigDecimal realizedPnl
        +book(BigDecimal, Instant)
        +reverse()
        +sameEconomicsAs() boolean
        +grossAmount() BigDecimal
    }
    class TaxLot {
        -Long openTransactionId
        -LocalDate openDate
        -BigDecimal remainingQuantity
        -BigDecimal unitCost
        +relieve(BigDecimal) BigDecimal
        +isUntouched() boolean
        +cancel()
    }
    class TransactionStatus {
        <<enumeration>>
        PENDING
        BOOKED
        REVERSED
        +canMoveTo(TransactionStatus) boolean
    }
    class Side {
        <<enumeration>>
        BUY
        SELL
    }
    class PortfolioRepository {
        <<interface>>
    }
    class TransactionRepository {
        <<interface>>
        +findByExternalId(String) Optional
    }
    class TaxLotRepository {
        <<interface>>
        +findOpenLotsForUpdate(String, String) List
        +findOpenLots(String) List
        +findByOpenTransactionId(Long) Optional
    }
    class MarketPriceSource {
        <<interface>>
        +closingPrice(String) BigDecimal
    }
    class GeneralLedgerGateway {
        <<interface>>
        +post(Journal)
    }
    class TransactionBooked {
        <<record>>
    }
    class TransactionReversed {
        <<record>>
    }
    class PositionChanged {
        <<record>>
    }
    class PositionEventListeners {
        +onTransactionBooked(TransactionBooked)
        +onTransactionReversed(TransactionReversed)
        +onPositionChanged(PositionChanged)
    }
    PositionController --> AccountingService
    AccountingService --> PortfolioRepository
    AccountingService --> TransactionRepository
    AccountingService --> TaxLotRepository
    AccountingService --> MarketPriceSource
    AccountingService ..> TransactionBooked : publishes
    AccountingService ..> TransactionReversed : publishes
    AccountingService ..> PositionChanged : publishes
    PortfolioTransaction --> TransactionStatus
    PortfolioTransaction --> Side
    TaxLot ..> PortfolioTransaction : opened by
    PositionEventListeners ..> TransactionBooked : consumes
    PositionEventListeners --> GeneralLedgerGateway
    StubMarketPriceSource ..|> MarketPriceSource
    InMemoryGeneralLedgerGateway ..|> GeneralLedgerGateway
```

### Sequence Diagram (control flow)

One `POST /api/transactions` for a SELL, showing the idempotency lookup, the period check, the FIFO relief and the oversell branch that rolls the transaction back.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as PositionController
    participant Service as AccountingService
    participant TxRepo as TransactionRepository
    participant PfRepo as PortfolioRepository
    participant LotRepo as TaxLotRepository
    participant Publisher as ApplicationEventPublisher
    participant Listener as PositionEventListeners
    participant GL as GeneralLedgerGateway
    Client->>Controller: POST /api/transactions
    Controller->>Service: book(NewTransaction)
    Service->>TxRepo: findByExternalId
    TxRepo-->>Service: empty
    Service->>PfRepo: findById
    PfRepo-->>Service: Portfolio
    Service->>Service: isOpenFor(tradeDate)
    Service->>TxRepo: save PENDING transaction
    Service->>LotRepo: findOpenLotsForUpdate
    LotRepo-->>Service: open lots oldest first
    Service->>Service: relieveFifo(lots, tx)
    alt quantity held less than sell quantity
        Service-->>Controller: RuleViolationException INSUFFICIENT_POSITION
        Controller-->>Client: 422 ProblemDetail and rollback
    else enough held
        Service->>Service: tx.book(realized, now)
        Service->>Publisher: TransactionBooked
        Publisher->>Listener: onTransactionBooked
        Listener->>GL: post REALIZED_GAIN_LOSS journal
        Service->>Publisher: PositionChanged
        Publisher->>Listener: onPositionChanged
        Service-->>Controller: Booking replay false
        Controller-->>Client: 201 TransactionResponse
    end
```

### State Diagram

`TransactionStatus.canMoveTo` allows only these transitions; anything else throws `IllegalStateException`, which the API returns as 409.

```mermaid
stateDiagram-v2
    [*] --> PENDING : new PortfolioTransaction
    PENDING --> BOOKED : book()
    BOOKED --> REVERSED : reverse()
    REVERSED --> [*]
```

### Activity Diagram

The decision logic inside `AccountingService.relieveFifo`.

```mermaid
flowchart TD
    S(["relieveFifo(openLots, sell)"]) --> A["held = sum of remainingQuantity"]
    A --> B{"held less than sell quantity?"}
    B -->|Yes| X["throw RuleViolationException INSUFFICIENT_POSITION"]
    B -->|No| C["toRelieve = sell quantity, relievedCost = 0"]
    C --> D{"Next lot and toRelieve above 0?"}
    D -->|Yes| E["take = min of toRelieve and lot remaining"]
    E --> F["relievedCost += lot.relieve(take)"]
    F --> G["toRelieve -= take"]
    G --> D
    D -->|No| H["realized = grossAmount - relievedCost"]
    H --> I["round to 2 dp HALF_EVEN and return"]
```

## AI Opportunities

1. **Reconciliation break triage.** An ML model or LLM agent classifies breaks between the book and custodian files (timing, corporate action not applied, price source, missing trade) and drafts the likely fix. Data: historical breaks with their resolutions, transaction and lot history, custodian files. Control: suggestions only; a human approves every correcting entry, and the explanation must cite the records it used.
2. **Corporate action interpretation.** LLMs extract terms (ratios, dates, elections, cost allocation) from issuer notices and vendor announcements into a structured event. Data: announcement text, security master. Control: extraction accuracy is critical, so compare multiple vendor sources and require four-eyes approval before the event touches lots.
3. **Price anomaly detection.** Models flag stale, spiking or outlier prices before valuation runs. Data: price history, peer instruments, vendor quality flags. Control: false negatives hurt valuations and fees, so keep hard tolerance checks alongside the model and log overrides.
4. **Client and advisor Q&A.** An assistant explains a statement ("why is my gain $780?") by walking through the relieved lots. Data: the client's own transactions and lots. Control: strict entitlement checks, answers grounded only in book data, and no tax advice beyond what the firm is permitted to give.
5. **Tax-lot selection suggestions.** For accounts using specific identification, a model proposes lots to sell that meet the client's stated objective. Data: open lots, prices, account elections. Control: rules differ by jurisdiction (for example wash-sale rules in the US), so suggestions are checked by a deterministic rules engine and the advisor confirms.

## Common Pitfalls

- **Storing only a position quantity.** Without lots you cannot compute realized P&L, cost basis or support a different relief method. Keep lots (and lot reliefs) as the source of truth and derive positions.
- **Using floating point for money or quantity.** Use decimal types end to end, including JSON handling in the frontend.
- **Updating or deleting booked rows to fix mistakes.** It destroys the audit trail and breaks downstream consumers. Reverse and rebook.
- **Ignoring idempotency.** Retries from the OMS or Kafka double-book trades. Enforce a unique source id in the database, not only in code.
- **Mixing trade-date and settlement-date views.** Show both deliberately and label them; cash available to withdraw is a settlement-date concept.
- **Hard-coding FIFO.** Relief method varies by account, product and country. Make it configuration with tests per method.
- **Locking nothing.** Two concurrent sells can relieve the same lot. Lock open lots or serialise per holding.
- **Treating missing prices as zero.** It silently wipes out market value and fees. Flag and fall back by a defined hierarchy.
- **Allowing back-dated changes into closed periods.** Reported numbers change under auditors' feet. Enforce the lock in the domain.
- **Forgetting corporate actions.** A 2-for-1 split that is not applied makes every position and cost look wrong.

## Interview Questions

### Junior

1. **What is the difference between a position and a tax lot?**
   A position is the total quantity of one instrument in a portfolio. Tax lots are the individual purchases that make up that position, each with its own date and unit cost; summing open lots gives the position.
2. **How is realized P&L on a sale calculated?**
   Proceeds (quantity times price, usually net of fees) minus the cost basis of the lots relieved by the sale, under the account's relief method.
3. **Why should money and quantities not use `double`?**
   Binary floating point cannot represent most decimal fractions exactly, so sums drift by fractions of a cent. Use `BigDecimal` or database `numeric` with explicit rounding.

### Mid-Level

1. **How do you make trade booking idempotent?**
   Use the upstream execution or fill id as a unique key enforced by a database constraint. On replay, return the original booking; if the same id arrives with different details, reject it as a conflict rather than overwriting.
2. **How would you correct a BUY that was booked with the wrong price after part of it has been sold?**
   Reverse the dependent SELLs (reinstating the lots they relieved), reverse the BUY, rebook the BUY with the right price, then rebook the SELLs so relief and realized P&L are recomputed. Keep all reversals for audit and respect any closed period.
3. **What problems arise if two sells for the same holding are processed concurrently, and how do you prevent them?**
   Both can read the same open lots and over-relieve or oversell. Prevent with row-level locks on the open lots (`SELECT ... FOR UPDATE`), optimistic versioning, or by routing all events for a holding to one Kafka partition and single consumer.

### Senior / Architect

1. **Design an IBOR that gives traders real-time positions while the ABOR remains the official book.**
   Key points: event-sourced trade and cash feed; intraday projection updated on trade date; ABOR fed from the same events but reconciled and closed; clear ownership of each view; reconciliation between IBOR and ABOR; latency targets per consumer; how start-of-day positions are seeded; handling of late and amended trades.
2. **How would you support multiple lot relief methods and jurisdictions in one platform?**
   Key points: relief method as account-level configuration with effective dates; strategy pattern for FIFO, specific ID, average cost and pooling; storing lot reliefs so results are reproducible; separating tax-lot accounting from book accounting where they differ; regression test suites per method; legal and tax review of each rule set.
3. **A bug mis-booked a week of corporate actions. How does your design let you recover?**
   Key points: immutable transaction log so positions can be replayed; reversal and rebooking tooling; restating snapshots versus correcting forward in the open period; impact analysis on statements, fees and tax forms already issued; client communication; reconciliation to custodian to confirm the fix.

## Further Learning

- Tax-lot accounting and cost basis reporting rules in your jurisdiction (for example IRS Form 1099-B guidance in the US, HMRC share-pooling guidance in the UK)
- IBOR versus ABOR operating models in investment management
- ISO 15022 and ISO 20022 securities messages (custody statements and corporate action notices)
- Corporate actions processing and cost basis adjustment
- GIPS (Global Investment Performance Standards) for performance measurement
- Event sourcing and the transactional outbox pattern
- Double-entry bookkeeping and sub-ledger to general ledger reconciliation
- Fund accounting and NAV calculation

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
