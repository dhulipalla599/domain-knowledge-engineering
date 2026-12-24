---
title: "Market Data Distribution"
domain: "Capital Markets and Brokerage"
generated: '2026-12-24'
author: dhulipalla599
reviewer: naveenks720
example: examples/capital-markets/market-data-distribution
---

# Market Data Distribution

> **Domain:** Capital Markets and Brokerage · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 24, 2026

> **Runnable code:** [`examples/capital-markets/market-data-distribution`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/capital-markets/market-data-distribution)

## Explain It Like I'm Five

Imagine a big fruit market where the price of apples changes all day long. A helper stands inside and shouts every new price, numbering each shout: one, two, three. You stand outside and write the newest price on a board so everyone in your street can see it. If you hear "four" and then "six", you know you missed "five", so you ask the helper to repeat it before you trust your board. Some neighbours pay a little to see the board right away, and the others see what it said fifteen minutes ago.

In a brokerage, the helper is the **exchange feed**, the numbers are **sequence numbers**, the board is the **quote service**, and paying to see it right away is a **real-time entitlement**.

## Business Overview

**Market data distribution** takes prices from exchanges and other venues, checks and normalizes them, and delivers them to every person and system allowed to use them. The data includes quotes (the best bid and ask), trades, order book depth, reference data and trading status.

Why the business cares:

- **Customer experience.** The quote is the first thing a client looks at before placing an order. A frozen or wrong price leads to complaints and bad decisions.
- **Risk.** Order routing, price collars, margin and risk limits all read market data. A stale price that looks current is more dangerous than no price at all.
- **Cost and revenue.** Exchanges license their data. Firms often pay access, redistribution and per-user fees, and may pass some of them on to clients. Fees commonly differ for professional and non-professional users.
- **Contracts and regulation.** Exchange agreements typically require the firm to control access, report usage and accept audits. Regulation differs by market. In the US, Regulation NMS governs the consolidated quote and trade data for listed equities, and its Vendor Display Rule (Rule 603(c)) requires a consolidated display in certain trading and order-routing contexts. In the EU, MiFID II and MiFIR set transparency and market data obligations for venues.

**Where it sits in the value chain:** exchanges and vendors → **market data distribution** → trading screens, order management, smart order routing, risk, portfolio valuation and research. It is upstream of almost everything else in this domain.

## Real-World Example

**Lakeshore Brokerage** is a fictional retail broker. It takes a feed from **NORTHX**, a fictional exchange whose real-time data needs an entitlement and whose delayed data may be shown after 15 minutes. **Marcus Bell** (`CUST-100`) is a non-professional client with real-time access. **Elena Duarte** (`CUST-200`) is a professional client whose entitlement ended on 31 October 2026.

1. **Normal flow.** The feed line for ACME is `LIVE` at sequence 3, quoting 48.10 / 48.13. Tick 4 arrives at 48.20 / 48.22. It is the next number, so it is applied and pushed to Marcus's screen.
2. **Usage.** Marcus's view is recorded as billable. However many quotes he looks at, he counts once for NORTHX in December.
3. **Refusal.** Elena asks for a real-time quote and gets a clear refusal, not an old price dressed up as a new one. She switches to delayed mode and sees the quote from more than 15 minutes ago, labelled as delayed.
4. **Gap.** Tick 7 arrives, but 5 and 6 are missing. The line becomes `GAPPED`. Tick 7 is stored but not shown, and Marcus's screen marks 48.20 / 48.22 as stale.
5. **Recovery.** Market data operator **Tomasz Wren** sees the alert and triggers recovery. NORTHX resends 5 and 6, the line catches up to 7 and returns to `LIVE`. Only the newest quote is pushed, because Marcus does not need the two he missed.
6. **Close.** At the end of the session the line is closed. Had it still been gapped, the close would have been refused, because the closing quote could be wrong.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Client (retail or professional) | Correct prices, clearly marked real-time or delayed | Trading on a price that was already old |
| Exchange or data vendor | Controlled access and accurate usage reports | Unlicensed redistribution and under-reporting |
| Market data operator | Fast detection of gaps and simple recovery | A silent outage noticed first by clients |
| Trader or order router (internal consumer) | Low, predictable latency and correct ordering | Acting on crossed, stale or out-of-order quotes |
| Market data compliance and licensing analyst | Evidence of who saw what, and under which terms | Audit findings and back-dated fees |
| Platform engineer | Handling peak bursts without falling behind | One slow consumer blocking everyone else |

## Use Case Diagram

```mermaid
flowchart LR
  exchange["👤 Exchange or data vendor"]
  client["👤 Client"]
  trader["👤 Trader or order router"]
  operator["👤 Market data operator"]
  analyst["👤 Licensing analyst"]
  engineer["👤 Platform engineer"]
  subgraph MDS["Market Data Distribution System"]
    uc1(["Ingest tick"])
    uc2(["Detect sequence gap"])
    uc3(["Recover feed line"])
    uc4(["View quote"])
    uc5(["Check entitlement"])
    uc6(["Record billable usage"])
    uc7(["Close feed line"])
    uc8(["Report usage"])
    uc9(["Monitor feed lines"])
  end
  exchange --> uc1
  client --> uc4
  trader --> uc4
  operator --> uc3
  operator --> uc7
  operator --> uc9
  engineer --> uc9
  analyst --> uc8
  exchange --> uc8
  uc2 -.->|extend| uc1
  uc5 -.->|extend| uc4
  uc6 -.->|extend| uc4
```

The entitlement check and usage recording extend *View quote* because they apply only to real-time requests.

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Ingest tick | Exchange or data vendor | Deliver a new quote | Tick applied in order and distributed |
| Detect sequence gap | Exchange or data vendor (through a tick) | Notice missing ticks | Line is `GAPPED`, later ticks are buffered |
| Recover feed line | Market data operator | Fill the gap | Missing ticks replayed, line is `LIVE` |
| View quote | Client, trader or order router | See the current or delayed price | Quote returned with its mode and stale flag |
| Check entitlement | Client (through a view) | Confirm real-time rights | Active entitlement found |
| Record billable usage | Client (through a view) | Capture usage for licensing | Client counted once per exchange and month |
| Close feed line | Market data operator | End the session cleanly | Line is `CLOSED`, new ticks refused |
| Report usage | Licensing analyst | Meet the exchange agreement | Complete, accurate usage report (outside the example) |
| Monitor feed lines | Market data operator, platform engineer | See feed health | Status and sequence of every line |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Tick | One market data update, such as a new quote or trade |
| Bid / ask | Highest price a buyer will pay / lowest price a seller will accept |
| Top of book (Level 1) | Only the best bid and ask, with their sizes |
| Depth of book (Level 2) | Several price levels, or every order, beyond the best |
| Sequence number | Counter on each feed message that reveals missing or repeated ones |
| Gap | One or more missing sequence numbers |
| A/B feed | The same data sent on two independent paths, so one can cover the other's losses |
| Conflation | Sending only the latest value and skipping the ones in between |
| Entitlement | A client's right to see a given data product |
| Professional / non-professional | Fee category defined by the exchange agreement, not by how skilled the client is |
| Crossed / locked quote | Bid above ask / bid equal to ask |
| Consolidated feed | One feed combining quotes and trades from several venues, such as the US SIP feeds |

## Process Flow

A tick arrives and is compared with the last sequence number on its feed line. Repeats are ignored. The next number is validated, stored and distributed. A number further ahead is stored, but the line is marked `GAPPED` and nothing more is distributed until the missing ticks arrive late or are replayed. On the reading side, a real-time request needs an active entitlement and creates a usage record, while a delayed request gets the newest quote older than the exchange's delay.

```mermaid
flowchart TD
  A["Tick received"] --> B{"Known symbol?"}
  B -- No --> B1["Reject: UNKNOWN_SYMBOL"]
  B -- Yes --> C{"Already received?"}
  C -- Yes --> C1["Ignore as DUPLICATE"]
  C -- No --> D{"Line closed?"}
  D -- Yes --> D1["Reject: LINE_CLOSED"]
  D -- No --> E{"Bid above ask?"}
  E -- Yes --> E1["Reject: CROSSED_QUOTE"]
  E -- No --> F{"Next in sequence?"}
  F -- No --> G["Buffer tick and mark line GAPPED"]
  G --> H["Alert operator"]
  H --> I["Replay missing ticks from exchange"]
  I --> J{"All gaps filled?"}
  J -- No --> I
  J -- Yes --> K["Line LIVE"]
  F -- Yes --> L["Apply tick and any contiguous buffered ticks"]
  L --> M{"Ticks still missing?"}
  M -- Yes --> H
  M -- No --> K
  K --> N["Distribute newest quote"]
```

```mermaid
sequenceDiagram
  participant X as NORTHX exchange
  participant F as Feed handler
  participant K as Event bus
  participant G as Streaming gateway
  participant Q as Quote service
  actor C as Marcus
  C->>Q: Open ACME screen in real-time mode
  Q->>Q: Check entitlement for NORTHX
  Q-->>C: Snapshot at sequence 3
  Q->>K: marketdata.quote-accessed
  C->>G: Subscribe to ACME
  X->>F: Tick 4 at 48.20 / 48.22
  F->>F: Check sequence and validate
  F->>K: marketdata.quote-updated
  K->>G: Quote at sequence 4
  G-->>C: Push new quote
```

## Business Rules and Edge Cases

- **Order by sequence number, not by time.** Timestamps can tie, and clocks drift. The exchange's sequence is the only reliable order.
- **Never hide a gap.** While ticks are missing, the last good price must be marked stale. In the example this is the `stale` flag. A production system also needs heartbeats, because a completely silent feed creates no gap to detect.
- **Duplicates are normal.** Redundant A/B feeds and replays deliver the same tick more than once. Ignore them quietly.
- **Invalid ticks leave a hole on purpose.** A crossed quote on a single venue's continuous market usually means bad data. The example refuses to store it, so its number stays missing and must be replayed. Across venues, a consolidated best bid and offer can really be crossed for a moment, and some markets show crossed prices during auctions, so do not apply this rule there.
- **Real-time needs an entitlement on that day.** Check the validity dates at request time. For long-lived streams, check again when an entitlement expires.
- **Never downgrade silently.** Returning delayed data to someone who asked for real-time misleads them. Refuse, and say how to get delayed data.
- **Delay is an exchange policy.** Fifteen minutes is common in US equities, but the period differs by exchange and product. Store it as data.
- **Count usage the way the contract says.** The example counts each client once per exchange and month. Others count devices, concurrent sessions or individual quote requests.
- **Conflate quotes, not trades.** Skipping old quotes is safe for a screen. Skipping trades breaks volume, charts and VWAP.
- **Do not close over a gap.** The last quotes of the day may be the missing ones.
- **Prices are decimals.** Never use binary floating point for stored or displayed prices, and support more than two decimals.

## From Business to System

| Business concept or step | System component | Data entity | Event |
|---|---|---|---|
| Exchange sends a quote | Feed handler (`FeedIngestService`) | `market_tick`, `feed_line` | `marketdata.quote-updated` |
| Missing ticks noticed | Feed handler | `feed_line.status = GAPPED` | `marketdata.gap-detected` |
| Exchange resends ticks | `RetransmissionClient` | `market_tick` | `marketdata.line-recovered` |
| Client sees a price | Quote service (`QuoteService`) | `market_tick`, `entitlement` | `marketdata.quote-accessed` |
| Quote pushed to screens | Streaming gateway (`QuoteBroadcaster`) | In-memory latest value | Consumes `marketdata.quote-updated` |
| Billable usage | Usage service (`UsageReporter`) | `usage_record` | Consumes `marketdata.quote-accessed` |
| End of session | Feed handler | `feed_line.status = CLOSED` | None in the example |

## Architecture

```mermaid
flowchart LR
  EX["Exchange feeds A and B"] --> FH["Feed handler"]
  RT["Exchange retransmission service"] --> FH
  FH --> PG[("PostgreSQL")]
  FH --> K{{"Apache Kafka"}}
  K --> GW["Streaming gateway"]
  K --> US["Usage service"]
  K --> AR["Tick archiver"]
  K --> INT["Order routing and risk"]
  AR --> S3[("Amazon S3")]
  US --> PG
  QS["Quote service"] --> PG
  QS --> K
  WEB["React trading screen"] --> QS
  GW --> WEB
```

- **Feed handler** is the only writer of sequence state. It is isolated because it must keep up with the exchange whatever happens downstream.
- **Quote service** owns entitlement decisions and snapshots. It scales with client requests, not with market activity.
- **Streaming gateway** holds client connections and conflates separately for each one, so a slow phone never slows the feed. It must enforce the same entitlements as the quote service.
- **Usage service** is separate because it needs durable, auditable records rather than low latency.

This design suits screens and most brokerage systems, where milliseconds are fine. Latency-critical trading engines usually read the exchange feed directly, without Kafka or a database in the path.

## Data Model

The example creates the first three tables. `usage_record` is the durable form of its in-memory `UsageReporter`.

```sql
create table feed_line (
  symbol        varchar(20) primary key,
  exchange      varchar(10) not null,
  delay_minutes int         not null check (delay_minutes >= 0),
  last_seq_no   bigint      not null default 0,
  status        varchar(10) not null check (status in ('PRE_OPEN','LIVE','GAPPED','CLOSED'))
);

create table market_tick (
  id            bigint generated always as identity primary key,
  symbol        varchar(20)   not null references feed_line(symbol),
  seq_no        bigint        not null,
  bid           numeric(18,6) not null,
  ask           numeric(18,6) not null,
  bid_size      bigint        not null,
  ask_size      bigint        not null,
  exchange_time timestamptz   not null,
  unique (symbol, seq_no),          -- one copy of each tick
  check (bid <= ask)
);

create table entitlement (
  id              bigint generated always as identity primary key,
  client_id       varchar(20) not null,
  exchange        varchar(10) not null,
  subscriber_type varchar(20) not null check (subscriber_type in ('PROFESSIONAL','NON_PROFESSIONAL')),
  valid_from      date        not null,
  valid_to        date
);
create index on entitlement (client_id, exchange);

create table usage_record (
  usage_month     date        not null,   -- first day of the month
  exchange        varchar(10) not null,
  client_id       varchar(20) not null,
  subscriber_type varchar(20) not null,
  primary key (usage_month, exchange, client_id, subscriber_type)
);
```

```mermaid
erDiagram
  FEED_LINE ||--o{ MARKET_TICK : receives
  FEED_LINE }o--o{ ENTITLEMENT : "matched by exchange"
  ENTITLEMENT ||--o{ USAGE_RECORD : "gives rise to"
  FEED_LINE {
    varchar symbol PK
    varchar exchange
    int delay_minutes
    bigint last_seq_no
    varchar status
  }
  MARKET_TICK {
    bigint id PK
    varchar symbol FK
    bigint seq_no
    numeric bid
    numeric ask
    timestamptz exchange_time
  }
  ENTITLEMENT {
    bigint id PK
    varchar client_id
    varchar exchange
    varchar subscriber_type
    date valid_from
    date valid_to
  }
  USAGE_RECORD {
    date usage_month PK
    varchar exchange PK
    varchar client_id PK
    varchar subscriber_type PK
  }
```

Sequences normally restart each session, so a production model adds `trading_date` to `feed_line` and to the unique key on `market_tick`. Exchanges also usually number messages per channel rather than per symbol. The example uses one sequence per symbol to keep the rule easy to see.

## APIs

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/quotes/{symbol}?clientId=&mode=` | Quote in `REAL_TIME` (default) or `DELAYED` mode |
| POST | `/api/ticks` | Accept a tick (stand-in for the exchange feed) |
| GET | `/api/feed-lines` | Status and sequence of every line |
| POST | `/api/feed-lines/{symbol}/recover` | Replay missing ticks |
| POST | `/api/feed-lines/{symbol}/close` | Close the line for the day |
| WebSocket | `/ws/quotes?symbol=` | Live quote stream (production only, not in the example) |

`GET /api/quotes/ACME?clientId=CUST-200&mode=DELAYED` returns:

```json
{
  "symbol": "ACME",
  "exchange": "NORTHX",
  "mode": "DELAYED",
  "bid": "48.00",
  "ask": "48.04",
  "bidSize": 500,
  "askSize": 400,
  "seqNo": 2,
  "exchangeTime": "2026-12-24T14:49:45.222377Z",
  "stale": false
}
```

Prices are strings so that JavaScript clients do not round them. `clientId` is a parameter only in the example. In production it comes from the verified access token.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `marketdata.quote-updated` | Feed handler | Streaming gateway, order routing, risk, archiver | `symbol`, `seqNo`, `bid`, `ask`, `exchangeTime` |
| `marketdata.gap-detected` | Feed handler | Operations alerting, streaming gateway (to mark stale) | `symbol`, `fromSeqNo`, `toSeqNo` |
| `marketdata.line-recovered` | Feed handler | Operations alerting, streaming gateway | `symbol`, `lastSeqNo` |
| `marketdata.quote-accessed` | Quote service | Usage service, audit | `clientId`, `exchange`, `subscriberType`, `symbol`, `accessedAt` |

- **Ordering.** Key the first three topics by `symbol`. Kafka preserves order only within a partition of one topic, so consumers must still compare `seqNo` across topics.
- **Idempotency.** Consumers keep the highest `seqNo` per symbol and drop anything not newer. The usage service relies on its primary key.
- **Conflated stream.** `quote-updated` may skip sequence numbers after a recovery. A consumer that needs every tick, such as the archiver, needs a separate full-tick topic.
- **Retention.** A compacted topic keyed by symbol lets a restarting gateway rebuild the latest quotes.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot). The Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS + TypeORM.

`ingest` enforces the key rule: only the next sequence number may be applied and distributed. `distributeReadyTicks` then walks through any buffered ticks and publishes only the newest one. The full source is in [`FeedIngestService.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/capital-markets/market-data-distribution/src/main/java/com/dke/capital_markets/market_data_distribution/service/FeedIngestService.java) and [`MarketDataController.java`](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/examples/capital-markets/market-data-distribution/src/main/java/com/dke/capital_markets/market_data_distribution/api/MarketDataController.java).

### The sequencing rule

=== "Java"

    ```java
    @Transactional
    public IngestResult ingest(MarketTick tick) {
        FeedLine line = lockLine(tick.getSymbol());
        IngestOutcome outcome = line.classify(tick.getSeqNo());
        if (outcome == IngestOutcome.DUPLICATE
                || ticks.findBySymbolAndSeqNo(tick.getSymbol(), tick.getSeqNo()).isPresent()) {
            return new IngestResult(IngestOutcome.DUPLICATE, line);
        }
        if (line.getStatus() == LineStatus.CLOSED) {
            throw new RuleViolationException("LINE_CLOSED", HttpStatus.CONFLICT,
                    "feed line " + line.getSymbol() + " is closed for the day");
        }
        store(tick);
        if (outcome == IngestOutcome.BUFFERED) {
            if (line.moveTo(LineStatus.GAPPED)) {
                events.publishEvent(new GapDetected(line.getSymbol(), line.getLastSeqNo() + 1, tick.getSeqNo() - 1));
            }
            return new IngestResult(outcome, line);
        }
        distributeReadyTicks(line);
        return new IngestResult(outcome, line);
    }

    /** Applies stored ticks while they are contiguous, then distributes only the newest one (conflation). */
    private void distributeReadyTicks(FeedLine line) {
        MarketTick latest = null;
        Optional<MarketTick> next = ticks.findBySymbolAndSeqNo(line.getSymbol(), line.getLastSeqNo() + 1);
        while (next.isPresent()) {
            latest = next.get();
            line.advanceTo(latest.getSeqNo());
            next = ticks.findBySymbolAndSeqNo(line.getSymbol(), line.getLastSeqNo() + 1);
        }
        if (latest == null) {
            throw new IllegalStateException("retransmission did not fill the gap on " + line.getSymbol());
        }
        if (firstBuffered(line).isPresent()) {
            return;   // another gap further on: stay GAPPED and keep quiet
        }
        boolean recovered = line.getStatus() == LineStatus.GAPPED;
        line.moveTo(LineStatus.LIVE);
        if (recovered) {
            events.publishEvent(new LineRecovered(line.getSymbol(), line.getLastSeqNo()));
        }
        events.publishEvent(new QuoteUpdated(latest.getSymbol(), latest.getSeqNo(), latest.getBid(), latest.getAsk(),
                latest.getExchangeTime()));
    }
    ```

=== "Python"

    ```python
    def ingest(session: Session, events: EventPublisher, tick: MarketTick) -> IngestResult:
        line = lock_line(session, tick.symbol)  # SELECT ... FOR UPDATE, or UNKNOWN_SYMBOL
        outcome = line.classify(tick.seq_no)
        already_stored = session.scalar(
            select(MarketTick.id).filter_by(symbol=tick.symbol, seq_no=tick.seq_no))
        if outcome is IngestOutcome.DUPLICATE or already_stored is not None:
            return IngestResult(IngestOutcome.DUPLICATE, line)
        if line.status is LineStatus.CLOSED:
            raise RuleViolation("LINE_CLOSED", 409, f"feed line {line.symbol} is closed for the day")
        store(session, tick)  # raises CROSSED_QUOTE, then adds and flushes
        if outcome is IngestOutcome.BUFFERED:
            if line.move_to(LineStatus.GAPPED):
                events.publish(GapDetected(line.symbol, line.last_seq_no + 1, tick.seq_no - 1))
            return IngestResult(outcome, line)
        distribute_ready_ticks(session, events, line)
        return IngestResult(outcome, line)


    def distribute_ready_ticks(session: Session, events: EventPublisher, line: FeedLine) -> None:
        """Apply stored ticks while contiguous, then distribute only the newest (conflation)."""
        latest = None
        while (tick := find_tick(session, line.symbol, line.last_seq_no + 1)) is not None:
            latest = tick
            line.advance_to(tick.seq_no)
        if latest is None:
            raise IllegalState(f"retransmission did not fill the gap on {line.symbol}")
        if first_buffered(session, line) is not None:
            return  # another gap further on: stay GAPPED and keep quiet
        recovered = line.status is LineStatus.GAPPED
        line.move_to(LineStatus.LIVE)
        if recovered:
            events.publish(LineRecovered(line.symbol, line.last_seq_no))
        events.publish(QuoteUpdated(latest.symbol, latest.seq_no, latest.bid, latest.ask,
                                    latest.exchange_time))
    ```

=== "Node.js"

    ```typescript
    async ingest(tick: MarketTick): Promise<IngestResult> {
      return this.dataSource.transaction(async (em) => {
        const line = await this.lockLine(em, tick.symbol); // pessimistic_write, or UNKNOWN_SYMBOL
        const outcome = line.classify(tick.seqNo);
        const alreadyStored = await em.existsBy(MarketTick, { symbol: tick.symbol, seqNo: tick.seqNo });
        if (outcome === 'DUPLICATE' || alreadyStored) return { outcome: 'DUPLICATE', line };
        if (line.status === 'CLOSED') {
          throw new RuleViolation('LINE_CLOSED', 409, `feed line ${line.symbol} is closed for the day`);
        }
        await this.store(em, tick); // throws CROSSED_QUOTE, then saves
        if (outcome === 'BUFFERED') {
          if (line.moveTo('GAPPED')) {
            this.events.emit('marketdata.gap-detected',
              { symbol: line.symbol, fromSeqNo: line.lastSeqNo + 1, toSeqNo: tick.seqNo - 1 });
          }
        } else {
          await this.distributeReadyTicks(em, line);
        }
        await em.save(line); // TypeORM has no dirty checking on commit
        return { outcome, line };
      });
    }

    /** Applies stored ticks while contiguous, then distributes only the newest (conflation). */
    private async distributeReadyTicks(em: EntityManager, line: FeedLine): Promise<void> {
      let latest: MarketTick | null = null;
      let next = await this.findTick(em, line.symbol, line.lastSeqNo + 1);
      while (next) {
        latest = next;
        line.advanceTo(next.seqNo);
        next = await this.findTick(em, line.symbol, line.lastSeqNo + 1);
      }
      if (!latest) throw new IllegalState(`retransmission did not fill the gap on ${line.symbol}`);
      if (await this.firstBuffered(em, line)) return; // another gap further on: stay GAPPED
      const recovered = line.status === 'GAPPED';
      line.moveTo('LIVE');
      if (recovered) {
        this.events.emit('marketdata.line-recovered', { symbol: line.symbol, lastSeqNo: line.lastSeqNo });
      }
      this.events.emit('marketdata.quote-updated', {
        symbol: latest.symbol, seqNo: latest.seqNo, bid: latest.bid, ask: latest.ask,
        exchangeTime: latest.exchangeTime,
      });
    }
    ```

### The endpoint

=== "Java"

    ```java
    /** Stand-in for the exchange feed. Duplicates are normal, so they also return 200. */
    @PostMapping("/ticks")
    public IngestResponse ingest(@Valid @RequestBody TickRequest request) {
        return IngestResponse.of(feed.ingest(request.toTick()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/ticks")
    def ingest_tick(request: TickRequest, session: SessionDep, events: EventsDep) -> IngestResponse:
        """Stand-in for the exchange feed. Duplicates are normal, so they also return 200."""
        with session.begin():
            return IngestResponse.of(ingest(session, events, request.to_tick()))
    ```

=== "Node.js"

    ```typescript
    /** Stand-in for the exchange feed. Duplicates are normal, so they also return 200. */
    @Post('ticks')
    @HttpCode(200)
    async ingest(@Body() request: TickRequest): Promise<IngestResponse> {
      return IngestResponse.of(await this.feed.ingest(request.toTick()));
    }
    ```

In all three versions events are published inside the transaction, which is fine in-process. With Kafka, send them only after the state change is durable, for example through an outbox.

## Frontend Screen

The quote panel loads a snapshot, then applies pushed quotes that are newer than the one on screen. It always shows whether the price is delayed, stale or disconnected. The WebSocket belongs to the production gateway.

```tsx
import { useEffect, useState } from "react";

type Mode = "REAL_TIME" | "DELAYED";
interface Quote {
  symbol: string; mode: Mode; bid: string; ask: string;
  seqNo: number; exchangeTime: string; stale: boolean;
}

export function QuotePanel({ symbol, clientId }: { symbol: string; clientId: string }) {
  const [mode, setMode] = useState<Mode>("REAL_TIME");
  const [quote, setQuote] = useState<Quote | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [connected, setConnected] = useState(false);

  useEffect(() => {
    const abort = new AbortController();
    let socket: WebSocket | undefined;
    // Keep whichever quote is newer: a push can arrive before or after the snapshot.
    const accept = (q: Quote) => setQuote((old) => (old && old.seqNo > q.seqNo ? old : q));

    setQuote(null);
    setError(null);
    setConnected(false);

    fetch(`/api/quotes/${encodeURIComponent(symbol)}?${new URLSearchParams({ clientId, mode })}`,
      { signal: abort.signal })
      .then(async (res) => {
        const body = await res.json();
        if (!res.ok) throw new Error(body.detail ?? "Quote unavailable");
        accept(body);
        if (mode === "REAL_TIME" && !abort.signal.aborted) {
          socket = new WebSocket(`wss://${location.host}/ws/quotes?symbol=${encodeURIComponent(symbol)}`);
          // The gateway sends the latest quote on connect, which covers updates since the snapshot.
          socket.onopen = () => setConnected(true);
          socket.onmessage = (m) => accept(JSON.parse(m.data));
          socket.onclose = () => { if (!abort.signal.aborted) setConnected(false); };
        }
      })
      .catch((e) => { if (!abort.signal.aborted) setError(e.message); });

    return () => { abort.abort(); socket?.close(); };
  }, [symbol, clientId, mode]);

  const label = mode === "DELAYED" ? "Delayed"
    : quote?.stale ? "Stale: feed is recovering"
    : connected ? "Real-time" : "Not live: connecting";

  return (
    <section aria-label={`${symbol} quote`}>
      <h2>{symbol}</h2>
      {error && <p role="alert">{error}</p>}
      {error && mode === "REAL_TIME" && (
        <button onClick={() => setMode("DELAYED")}>Show delayed quote</button>
      )}
      {quote && (
        <>
          <p>Bid {quote.bid} / Ask {quote.ask}</p>
          <p role="status">{label}, as of {new Date(quote.exchangeTime).toLocaleTimeString()}</p>
        </>
      )}
    </section>
  );
}
```

## Cloud Deployment

- **Amazon EKS** runs the feed handler, quote service, streaming gateway and usage service as separate deployments.
- **Amazon MSK** hosts Kafka, **Amazon Aurora PostgreSQL** holds line state, entitlements and usage, and **Amazon S3** stores the tick archive.
- **Connectivity.** Exchange or vendor lines usually arrive through AWS Direct Connect or a vendor's cloud service. Standard VPC networking does not carry IP multicast by itself. AWS Transit Gateway supports multicast domains, or an edge handler can convert the feed to TCP.

```hcl
resource "aws_msk_cluster" "market_data" {
  cluster_name           = "market-data"
  kafka_version          = var.kafka_version
  number_of_broker_nodes = 3

  broker_node_group_info {
    instance_type   = var.broker_instance_type
    client_subnets  = var.private_subnet_ids # one per Availability Zone
    security_groups = [aws_security_group.msk.id]
  }

  encryption_info {
    encryption_in_transit {
      client_broker = "TLS"
      in_cluster    = true
    }
  }

  client_authentication {
    sasl {
      iam = true
    }
  }
}
```

- **Security.** Use IAM roles for service accounts or EKS Pod Identity, give each service access only to its own topics, encrypt data at rest with KMS, and take the client identity from a verified token.
- **Scaling.** Give each feed line exactly one active feed handler and split symbols across handlers. Scale gateways on open connections and outbound bytes, and quote service pods on request rate. Add capacity before the open, because autoscaling reacts too slowly to that burst.
- **Observability.** Export OpenTelemetry metrics to CloudWatch: exchange-to-client latency, gaps per line, seconds spent `GAPPED`, seconds since the last message, consumer lag and conflation ratio. Sample traces, because tracing every tick costs more than it tells you.

## Non-Functional Requirements

The targets below are examples to discuss with the business, not industry standards.

| Requirement | Expectation | How the design meets it |
|---|---|---|
| Availability | No single failure stops quotes during market hours | A/B feeds, multiple Availability Zones, standby feed handler that resumes from `last_seq_no` |
| Latency | Fast enough that a screen feels live, for example a few hundred milliseconds at the 99th percentile | In-memory state in the gateway, conflation per client, no shared slow path |
| Peak load | Survive the open, the close and news bursts | Capacity planned on peak messages per second, not the daily average |
| Consistency | Strict order within a line, no order promised across symbols | One writer per line with a row lock, topics keyed by symbol |
| Data quality | Never show a known-bad or stale price as good | Gap detection, crossed-quote rule, `stale` flag |
| Audit | Show who had real-time access, when and on what terms | Dated entitlements and durable usage records |
| Compliance | Follow each exchange agreement and local rules | Delay and entitlements stored as data. Retention periods depend on the contract and jurisdiction |

## Runnable Example

The example implements Lakeshore's feed handler and quote service. It ingests ticks in sequence order, buffers ticks after a gap, recovers through a stub exchange service, serves real-time or delayed quotes according to entitlements, and records billable usage. It needs no database, broker or API key.

Source: [`examples/capital-markets/market-data-distribution`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/capital-markets/market-data-distribution)

```bash
cd examples/capital-markets/market-data-distribution
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

A client without an active real-time entitlement is refused, and told what to do instead:

```bash
curl -s "localhost:8080/api/quotes/ACME?clientId=CUST-200"
```
```json
HTTP 403
{"type":"about:blank","title":"Market data rule violated","status":403,"detail":"client CUST-200 has no active real-time entitlement for NORTHX; request mode=DELAYED instead","instance":"/api/quotes/ACME","rule":"NOT_ENTITLED"}
```

The next tick in sequence is applied and distributed:

```bash
curl -s -X POST localhost:8080/api/ticks -H 'Content-Type: application/json' \
  -d '{"symbol":"ACME","seqNo":4,"bid":48.20,"ask":48.22,"bidSize":300,"askSize":200,"exchangeTime":"2026-12-24T15:30:00Z"}'
```
```json
HTTP 200
{"outcome":"APPLIED","symbol":"ACME","lineStatus":"LIVE","lastSeqNo":4}
```

| Class | Package | Responsibility |
|---|---|---|
| `FeedLine` | `domain` | Sequence position and status of one symbol's feed; `classify()` is the core sequencing rule |
| `LineStatus` | `domain` | Lifecycle enum with the allowed transitions |
| `MarketTick` | `domain` | One immutable top-of-book quote; detects a crossed quote |
| `Entitlement`, `SubscriberType` | `domain` | A client's real-time right for one exchange and period |
| `IngestOutcome` | `domain` | `APPLIED`, `BUFFERED` or `DUPLICATE` |
| `MarketDataEvents` | `domain` | Event records and their Kafka topic names |
| `FeedLineRepository`, `MarketTickRepository`, `EntitlementRepository` | `repository` | Spring Data JPA; the feed line is read with a row lock before writing |
| `FeedIngestService` | `service` | Ordering, de-duplication, gap handling, recovery, conflation, close |
| `QuoteService` | `service` | Entitlement check, real-time or delayed quote selection |
| `RuleViolationException` | `service` | Business error with a rule code and HTTP status |
| `MarketDataController` | `api` | REST endpoints |
| `ApiModels`, `ApiExceptionHandler` | `api` | Request/response records; `ProblemDetail` errors |
| `RetransmissionClient`, `StubRetransmissionClient` | `integration` | Exchange gap-fill service (deterministic stub) |
| `QuoteBroadcaster`, `UsageReporter` | `integration` | Ports for client fan-out and exchange usage reporting, each with a nested `InMemory` stub |
| `MarketDataListeners` | `integration` | `@EventListener` stand-ins for Kafka consumers |
| `ClockConfig` | `integration` | UTC clock bean |

## UML Diagrams

### Class Diagram

The controller calls two services. `FeedIngestService` owns writes to a `FeedLine`, and `QuoteService` only reads. Both publish events that `MarketDataListeners` passes to the outbound ports.

```mermaid
classDiagram
  class MarketDataController {
    +ingest(TickRequest) IngestResponse
    +quote(String, String, DeliveryMode) QuoteResponse
    +lines() List~LineResponse~
    +recover(String) LineResponse
    +close(String) LineResponse
  }
  class FeedIngestService {
    +ingest(MarketTick) IngestResult
    +recover(String) FeedLine
    +close(String) FeedLine
    +lines() List~FeedLine~
    -distributeReadyTicks(FeedLine) void
    -store(MarketTick) void
  }
  class QuoteService {
    +quote(String, String, DeliveryMode) QuoteView
    -requireEntitlement(String, String) Entitlement
  }
  class FeedLine {
    -String symbol
    -String exchange
    -int delayMinutes
    -long lastSeqNo
    -LineStatus status
    +classify(long) IngestOutcome
    +advanceTo(long) void
    +moveTo(LineStatus) boolean
  }
  class MarketTick {
    -String symbol
    -long seqNo
    -BigDecimal bid
    -BigDecimal ask
    -Instant exchangeTime
    +isCrossed() boolean
  }
  class Entitlement {
    -String clientId
    -String exchange
    -SubscriberType subscriberType
    +isActiveOn(LocalDate) boolean
  }
  class LineStatus {
    <<enumeration>>
    PRE_OPEN
    LIVE
    GAPPED
    CLOSED
    +canMoveTo(LineStatus) boolean
  }
  class IngestOutcome {
    <<enumeration>>
    APPLIED
    BUFFERED
    DUPLICATE
  }
  class SubscriberType {
    <<enumeration>>
    PROFESSIONAL
    NON_PROFESSIONAL
  }
  class FeedLineRepository {
    <<interface>>
    +findForUpdate(String) Optional~FeedLine~
  }
  class MarketTickRepository {
    <<interface>>
    +findBySymbolAndSeqNo(String, long) Optional~MarketTick~
  }
  class EntitlementRepository {
    <<interface>>
    +findByClientIdAndExchange(String, String) List~Entitlement~
  }
  class RetransmissionClient {
    <<interface>>
    +replay(String, long, long) List~MarketTick~
  }
  class StubRetransmissionClient
  class QuoteBroadcaster {
    <<interface>>
    +broadcast(QuoteUpdated) void
  }
  class UsageReporter {
    <<interface>>
    +report(BillableUse) void
  }
  class MarketDataListeners {
    +onQuoteUpdated(QuoteUpdated) void
    +onGapDetected(GapDetected) void
    +onLineRecovered(LineRecovered) void
    +onQuoteAccessed(QuoteAccessed) void
  }
  class QuoteUpdated {
    <<event>>
  }
  class GapDetected {
    <<event>>
  }
  class LineRecovered {
    <<event>>
  }
  class QuoteAccessed {
    <<event>>
  }
  MarketDataController --> FeedIngestService
  MarketDataController --> QuoteService
  FeedIngestService --> FeedLineRepository
  FeedIngestService --> MarketTickRepository
  FeedIngestService --> RetransmissionClient
  QuoteService --> FeedLineRepository
  QuoteService --> MarketTickRepository
  QuoteService --> EntitlementRepository
  FeedLineRepository ..> FeedLine
  MarketTickRepository ..> MarketTick
  EntitlementRepository ..> Entitlement
  FeedLine --> LineStatus
  FeedLine ..> IngestOutcome
  Entitlement --> SubscriberType
  RetransmissionClient <|.. StubRetransmissionClient
  FeedIngestService ..> QuoteUpdated : publishes
  FeedIngestService ..> GapDetected : publishes
  FeedIngestService ..> LineRecovered : publishes
  QuoteService ..> QuoteAccessed : publishes
  MarketDataListeners ..> QuoteUpdated : consumes
  MarketDataListeners ..> GapDetected : consumes
  MarketDataListeners ..> LineRecovered : consumes
  MarketDataListeners ..> QuoteAccessed : consumes
  MarketDataListeners --> QuoteBroadcaster
  MarketDataListeners --> UsageReporter
```

### Sequence Diagram (control flow)

One `POST /api/ticks` request for a new tick on an open line. A crossed quote is refused before anything is stored. Otherwise the tick is either applied and distributed, or buffered.

```mermaid
sequenceDiagram
  participant C as Client
  participant MC as MarketDataController
  participant S as FeedIngestService
  participant LR as FeedLineRepository
  participant L as FeedLine
  participant TR as MarketTickRepository
  participant P as ApplicationEventPublisher
  participant ML as MarketDataListeners
  C->>MC: POST /api/ticks
  MC->>S: ingest(tick)
  S->>LR: findForUpdate(symbol)
  LR-->>S: line
  S->>L: classify(seqNo)
  L-->>S: outcome
  S->>TR: findBySymbolAndSeqNo(symbol, seqNo)
  TR-->>S: empty
  alt bid is above ask
    S-->>MC: RuleViolationException CROSSED_QUOTE
    MC-->>C: 422 ProblemDetail via ApiExceptionHandler
  else outcome is APPLIED
    S->>TR: save(tick)
    S->>L: advanceTo(seqNo)
    S->>L: moveTo(LIVE)
    S->>P: publishEvent(QuoteUpdated)
    P->>ML: onQuoteUpdated
    ML->>ML: broadcaster.broadcast(quote)
    S-->>MC: IngestResult APPLIED
    MC-->>C: 200 IngestResponse
  else outcome is BUFFERED
    S->>TR: save(tick)
    S->>L: moveTo(GAPPED)
    S->>P: publishEvent(GapDetected)
    P->>ML: onGapDetected
    S-->>MC: IngestResult BUFFERED
    MC-->>C: 200 IngestResponse
  end
```

### State Diagram

The transitions allowed by `LineStatus.canMoveTo`. There is no path from `GAPPED` to `CLOSED`, and `CLOSED` is final.

```mermaid
stateDiagram-v2
  [*] --> PRE_OPEN
  PRE_OPEN --> LIVE : first tick in sequence
  PRE_OPEN --> GAPPED : first tick is ahead
  LIVE --> GAPPED : gap detected
  GAPPED --> LIVE : all gaps filled
  LIVE --> CLOSED : close
  CLOSED --> [*]
```

### Activity Diagram

The decisions inside `FeedIngestService.ingest`, including `store` and `distributeReadyTicks`.

```mermaid
flowchart TD
  A["ingest(tick)"] --> B["Lock feed line"]
  B --> C{"Line found?"}
  C -- No --> C1["Throw UNKNOWN_SYMBOL"]
  C -- Yes --> D{"classify is DUPLICATE or tick already stored?"}
  D -- Yes --> D1["Return DUPLICATE"]
  D -- No --> E{"Status is CLOSED?"}
  E -- Yes --> E1["Throw LINE_CLOSED"]
  E -- No --> F{"tick.isCrossed()?"}
  F -- Yes --> F1["Throw CROSSED_QUOTE"]
  F -- No --> G["Save tick"]
  G --> H{"Outcome is BUFFERED?"}
  H -- Yes --> I{"moveTo(GAPPED) changed status?"}
  I -- Yes --> I1["Publish GapDetected"]
  I -- No --> I2["Return BUFFERED"]
  I1 --> I2
  H -- No --> J["Advance through contiguous stored ticks"]
  J --> K{"Buffered ticks remain?"}
  K -- Yes --> N["Return APPLIED"]
  K -- No --> L{"Was GAPPED?"}
  L -- Yes --> L1["Move to LIVE and publish LineRecovered"]
  L -- No --> L2["Move to LIVE if not already"]
  L1 --> M["Publish QuoteUpdated with newest tick"]
  L2 --> M
  M --> N
```

## AI Opportunities

| Use case | Data it needs | Main risk or control |
|---|---|---|
| **Bad tick detection.** Flag prices that pass simple rules but look wrong compared with recent volatility and other venues | Tick history, related instruments, trading status, confirmed past errors | Hiding a real price move. Flag for review or cross-check with a second source, never silently drop |
| **Feed incident assistant.** An LLM agent groups gap, lag and heartbeat alerts, finds the matching runbook and drafts the client notice | Alerts, metrics, runbooks, exchange notices | Wrong diagnosis under pressure. Read-only tools, cited evidence, and an operator approves every action |
| **Usage anomaly detection.** Find shared logins, scraping or misclassified professional users | Usage records, sessions, entitlement declarations | Unfair treatment and privacy. A person reviews each case before access changes |
| **Contract question answering.** Search exchange agreements for display, delay and reporting terms | Signed agreements and policy documents | Invented terms. Answers must quote the clause, and the licensing team decides |
| **Burst forecasting.** Predict peak message rates to add capacity early | Message rates, economic and earnings calendars | Under-prediction on unusual days. Keep a fixed safety margin and load shedding |

Check whether the exchange licence allows the data to be used for model training or other non-display purposes. These uses are often licensed separately.

## Common Pitfalls

- **Treating the latest arrival as the latest price.** Networks reorder messages. Compare sequence numbers.
- **Showing the last price without its age.** Always send the exchange time and a stale flag, and alert on silence as well as gaps.
- **Letting one slow consumer block the rest.** Use a bounded buffer per client, conflate, and disconnect a client that cannot keep up.
- **Checking entitlements only in the UI.** Enforce them in the quote service and the streaming gateway.
- **Checking an entitlement once per connection.** A socket can outlive the entitlement. Recheck on a timer and on change events.
- **Subscribing before or after the snapshot without comparing sequences.** Either order can lose or repeat updates unless the client keeps the higher sequence number.
- **Writing every tick to the transactional database.** It works in a small example, not at exchange volumes. Keep live state in memory and archive in batches.
- **Sizing for the average.** The open and close can be many times busier than midday. Test with recorded peak data.
- **Assuming all exchanges behave alike.** Sequence scope, session resets, delay, fees and halt codes differ. Keep them in the adapter or in data.

## Interview Questions

### Junior

**1. What are the bid, the ask and the spread?**
The bid is the highest price a buyer currently offers, and the ask is the lowest price a seller currently accepts. The spread is the difference between them.

**2. Why does each feed message have a sequence number?**
It lets the receiver put messages in order, ignore repeats and notice missing ones. After 4, receiving 6 means 5 is missing.

**3. Why do some users see delayed quotes?**
Exchanges license real-time data and usually charge for it. Delayed data, often 15 minutes old in US equities, normally has fewer restrictions, so firms show it to users without a real-time entitlement.

### Mid-Level

**1. What should happen when a gap is detected?**
Mark the line as gapped, keep the last good quote but flag it stale, and buffer later messages. Fill the gap from the second feed, a retransmission or a fresh snapshot, apply the buffered messages in order, then return to live.

**2. What is conflation, and when is it wrong?**
Conflation sends only the latest value to a consumer that cannot take every update. It suits quotes on a screen. It is wrong for trades, volume, archives and any calculation that needs each event.

**3. How do you join a snapshot to a live stream without losing updates?**
Subscribe and buffer first, then load a snapshot with its sequence number. Drop buffered updates at or below that number and apply the rest in order. Alternatively, have the gateway send a snapshot at the start of each subscription. The second option works for latest-value quotes and is what the screen on this page relies on.

### Senior / Architect

**1. Design quote distribution to one million connected clients.**
A strong answer covers: separating ingest from fan-out; latest-value caches in the gateways; subscriptions by symbol so each gateway receives only what it needs; per-client conflation and bounded buffers; handling very popular symbols; reconnect storms with jitter and snapshots; entitlement checks and revocation on open streams; and capacity based on peak outbound bytes.

**2. Would you put Kafka between the exchange feed and the trading engine?**
A strong answer covers: the latency budget of each consumer; Kafka's strengths in replay, decoupling and many consumers; the added latency and jitter; a direct feed or low-latency messaging for the trading path with Kafka for everything else; and how to keep the two paths consistent when they show different prices at the same moment.

**3. How would you make the feed handler highly available without publishing duplicates or going backwards?**
A strong answer covers: active-active or active-standby handlers fed by A/B lines; a leader lease with fencing so an old leader cannot publish; resuming from the last durable sequence; consumers that ignore older or equal sequences; snapshot recovery when the gap is too large to replay; and regular failover tests during market-like load.

## Further Learning

- FIX Protocol, FAST and Simple Binary Encoding (SBE)
- Nasdaq TotalView-ITCH and MoldUDP64 as examples of a published exchange feed and its sequencing layer
- Regulation NMS, the SIP feeds and the National Best Bid and Offer (US)
- MiFID II and MiFIR transparency rules and the consolidated tape (EU)
- Order book reconstruction from depth-of-book feeds
- IP multicast, A/B line arbitration and Precision Time Protocol (IEEE 1588)
- Time-series and columnar storage for tick data
- Exchange market data policies: display, non-display, derived data and redistribution

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
