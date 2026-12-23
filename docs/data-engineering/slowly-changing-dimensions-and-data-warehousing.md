---
title: "Slowly Changing Dimensions and Data Warehousing"
domain: "Data Engineering"
generated: '2026-12-22'
author: dhulipalla599
reviewer: naveenks720
example: examples/data-engineering/slowly-changing-dimensions-and-data-warehousing
---

# Slowly Changing Dimensions and Data Warehousing

> **Domain:** Data Engineering · **Author:** [@dhulipalla599](https://github.com/dhulipalla599) · **Published:** December 22, 2026

> **Runnable code:** [`examples/data-engineering/slowly-changing-dimensions-and-data-warehousing`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/data-engineering/slowly-changing-dimensions-and-data-warehousing)

## Explain It Like I'm Five

Imagine a photo album of your friend Priya. When she moves to a new house, you don't rub out the old house in last year's photos. You start a new page that says "Priya, new house" and write the date on it. Later, if someone asks where Priya lived when she gave you that birthday present, you turn to the page for that day. But if you had spelled her name wrong, you would simply fix it on every page.

A data warehouse keeps the same kind of album: when a customer changes in a way that matters for reporting, it adds a new dated page, and every sale points to the page that was true on the day it happened.

## Business Overview

A **data warehouse** is a database organised for analysis instead of day-to-day transactions. Its most common design, the **star schema**, has two kinds of table:

- **Fact tables** hold events and measurements: a sale, its date, its amount.
- **Dimension tables** hold the context used to group and filter facts: customer, product, store, date.

Facts are mostly appended. Dimensions change occasionally: a customer moves, a product changes category, a store gets a new manager. These are **slowly changing dimensions (SCDs)**, and each change raises one question: *should past facts be reported with the old value or the new one?*

The usual answers have numbers, popularised by Ralph Kimball's work on dimensional modelling:

| Type | What happens on a change | Use it when |
|---|---|---|
| Type 0 | Keep the original value | The value is a fact about the start, such as first sign-up channel |
| Type 1 | Overwrite | The old value was wrong or nobody needs it |
| Type 2 | Close the old row, add a new dated row | Past facts must keep their original context |
| Type 3 | Keep the previous value in an extra column | People compare "before" and "after" one planned change |

The type is chosen **per attribute**, not per table. Other types exist (4 to 7), mostly combinations of these.

This page follows **Larkfield Home**, a fictional home-goods retailer with four sales regions. Its warehouse tracks a customer's region and segment as Type 2, and name and email as Type 1.

Why the business cares:

- **Money.** Regional targets and bonuses depend on which region a sale is credited to. If history is overwritten, last quarter's figures change each time a customer moves.
- **Risk and audit.** Finance must be able to reproduce a figure it has already reported.
- **Customer insight.** Questions such as "what did customers spend before and after becoming Gold?" can only be answered with history.
- **Privacy.** History about people is personal data. How long it may be kept, and how erasure requests are handled, depends on the country and on the company's legal basis.

In the data engineering value chain, this step sits after ingestion and data quality checks and before dashboards, finance reports and machine learning features.

## Real-World Example

Priya Raman, customer `C-1001`, lives in Larkfield Home's **North** region.

1. **10 November 2026.** Priya buys a lamp for 200.00. The warehouse links the sale to customer key 1, the version of Priya that says "North".
2. **19 December.** She buys a rug for 120.00 in a store whose network is down. The till keeps the sale and sends it two days later.
3. **21 December.** Priya updates her address to the **South** region and orders cushions for 80.00.
4. **22 December, 02:00.** The nightly load for business date 21 December starts. The customer extract says Priya is now in South. The load closes version 1 on 21 December and creates version 5, valid from that day.
5. The sales extract contains both the delayed rug and the cushions. The rug was sold on 19 December, so it links to version 1, North. The cushions link to version 5, South.
6. The same extract contains a sale for customer `C-1999`, who is not in the warehouse yet. The load creates a **placeholder** customer with region "Unknown", so the revenue is not lost.
7. **Next night.** The customer record for `C-1999`, Aisha Karim in West, arrives. The placeholder is filled in, and the sale now shows under West without being touched.
8. **Daniel Osei**, sales manager for North, opens his report. North is credited with Priya's 320.00 from before the move. If the warehouse had overwritten her region, North would have lost all of it to South.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| Regional sales manager | Sales credited to the region the customer was in at the time | Past results changing after targets are agreed |
| Finance controller | Totals that match the ledger and can be reproduced | Double-counted or missing sales |
| Data engineer | Loads that are safe to retry and easy to diagnose | Corrupted history that needs a full rebuild |
| Marketing analyst | Both the historical view and today's view of customers | Using the wrong view without knowing it |
| Data protection officer | To know what history is held about a person, and why | Old personal details kept without a reason |
| CRM product owner | Freedom to change the source system | Being blamed when a source change breaks reports |
| Customer | Correct details and fair use of their data | Their old data being kept or exposed |

## Use Case Diagram

The CRM product owner and the customer influence the data but do not use the warehouse directly, so they are not actors. The nightly scheduler is a system actor.

```mermaid
flowchart LR
    manager["👤 Regional sales manager"]
    finance["👤 Finance controller"]
    engineer["👤 Data engineer"]
    analyst["👤 Marketing analyst"]
    dpo["👤 Data protection officer"]
    scheduler["⚙️ Nightly scheduler"]
    subgraph warehouse["Larkfield Home Warehouse"]
        uc1(["Run daily load"])
        uc2(["Apply customer changes"])
        uc3(["Link sales to customer version"])
        uc4(["Create placeholder customer"])
        uc5(["Review load runs"])
        uc6(["View revenue by region"])
        uc7(["View customer history"])
    end
    scheduler --> uc1
    engineer --> uc1
    engineer --> uc5
    finance --> uc5
    finance --> uc6
    manager --> uc6
    analyst --> uc6
    analyst --> uc7
    dpo --> uc7
    uc1 -.->|include| uc2
    uc1 -.->|include| uc3
    uc4 -.->|extend| uc3
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Run daily load | Nightly scheduler | Bring one business date into the warehouse | Changes, sales and run metrics are committed together |
| Apply customer changes | Included in the daily load | Record what changed about each customer | Type 1 values overwritten, Type 2 changes versioned |
| Link sales to customer version | Included in the daily load | Give each sale its context at the time | Every sale points to exactly one version |
| Create placeholder customer | Extends linking | Keep a sale whose customer is not known yet | Sale loaded, placeholder waiting for details |
| Review load runs | Data engineer | Check that last night's load is right | Row counts match the source |
| View revenue by region | Regional sales manager | See results as sold, or by today's region | Figures with a clearly named view |
| View customer history | Marketing analyst | See how a customer changed over time | Ordered versions with their dates |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Fact | An event with numbers attached, such as one sale |
| Dimension | The who, what and where used to group facts |
| Star schema | A fact table in the middle with dimension tables around it |
| Grain | What one row stands for, for example "one row per sale" |
| Business key (natural key) | The identifier the source system uses, such as `C-1001` |
| Surrogate key | A meaningless number made by the warehouse; here it identifies one version of a customer |
| Effective dates | The period in which a version was true: `valid_from` up to, but not including, `valid_to` |
| As-of lookup | Finding the version that was valid on a given date |
| Late-arriving fact | An event that reaches the warehouse after the day it happened |
| Inferred member | A placeholder dimension row, created because a fact arrived first |
| Delta extract | A file with only new and changed records, as opposed to a full snapshot |
| Business date | The day the data is about, not the day the job runs |

## Process Flow

Each night the load takes one business date. It first checks that this date is the next one due, because Type 2 history can only be built in order. It then reads and checks the whole extract before writing anything. Customers are processed before sales, so that a customer who moved today already has the new version when today's sales look for it. Everything is committed in one transaction: a failed load leaves the warehouse as it was.

```mermaid
flowchart TD
    A["Load requested for a business date"] --> B{"Next date due?"}
    B -->|"No"| X1["Reject: already loaded or out of order"]
    B -->|"Yes"| C{"Extract available?"}
    C -->|"No"| X2["Reject: no extract, retry later"]
    C -->|"Yes"| D{"Extract valid?"}
    D -->|"No"| X3["Reject: ask the source team for a corrected file"]
    D -->|"Yes"| E["Apply customer changes"]
    E --> F["Take each sale"]
    F --> G{"Sale already loaded?"}
    G -->|"Yes"| H["Skip and count it"]
    G -->|"No"| I{"Customer known?"}
    I -->|"Yes"| J["Link to the version valid on the sale date"]
    I -->|"No"| K["Create placeholder and link to it"]
    H --> L{"More sales?"}
    J --> L
    K --> L
    L -->|"Yes"| F
    L -->|"No"| M["Commit and announce the completed load"]
```

```mermaid
sequenceDiagram
    participant CRM as CRM and till systems
    participant Store as Landing storage
    participant Scheduler as Nightly scheduler
    participant Loader as Warehouse loader
    participant DW as Warehouse
    participant Report as Revenue report
    actor Manager as Regional sales manager
    CRM->>Store: Customer and sales extracts
    Scheduler->>Loader: Load business date
    Loader->>DW: Is this the next date due?
    DW-->>Loader: Yes
    Loader->>Store: Read extracts
    Store-->>Loader: Customers and sales
    Loader->>DW: Close old versions, add new ones
    Loader->>DW: Add sales linked to versions
    Loader->>Report: Load completed
    Manager->>Report: Open revenue by region
    Report->>DW: Query sales by version
    DW-->>Report: Revenue as sold
    Report-->>Manager: Regional figures
```

## Business Rules and Edge Cases

1. **Exactly one version per customer per date.** Versions must not overlap or leave gaps. Using an inclusive start and an exclusive end makes this simple: the old version's `valid_to` equals the new version's `valid_from`.
2. **One open version per customer.** Two "current" rows make every join on the current customer count sales twice.
3. **Loads run in date order.** Loading 22 December before 21 December would put versions in the wrong order. With a delta extract, a skipped day also means lost changes. Larkfield Home rejects any date except the next one.
4. **A repeated load must not change anything.** Retries happen. A business date can be loaded once, and a sale that is delivered again on a later day is skipped by its `sale_id`.
5. **One row per customer in an extract.** If a customer appears twice with different regions, the loader cannot know which is right. It rejects the file instead of guessing.
6. **Late sales use the sale date.** Linking them to the open version is the most common SCD bug, and it is silent: totals still match, only the regions are wrong.
7. **A sale never waits for its customer.** Dropping it loses revenue. A placeholder keeps the total right and is completed later under the same surrogate key.
8. **A missing customer is not a deleted customer.** In a delta extract, missing only means "unchanged". Deletions need an explicit signal from the source, or a full snapshot to compare with.
9. **Corrections are not changes.** If the source recorded the wrong region by mistake, a Type 2 version preserves the mistake as history. The source has to say which it is, or someone has to repair the version by hand.
10. **The effective date is a choice.** Larkfield Home uses the business date of the load. If the source supplies the real date of the change, that is more accurate, but the loader must then handle changes dated in the past.

Two simplifications are built in. History has a daily grain, so two moves on one day show only the last. And the first version of a customer is valid from 1900-01-01, so that a sale from before the customer reached the warehouse still finds a version; that value is an assumption, not known history.

## From Business to System

| Business concept or step | Component | Data entity | Event |
|---|---|---|---|
| Nightly extract from CRM and tills | Source extract adapter | S3 objects | None |
| Run daily load | Warehouse loader | `load_run` | `dw.load.completed` |
| Customer changes region or segment | Dimension rules in the loader | `dim_customer` (old and new row) | `dw.customer.versioned` |
| Customer corrects name or email | Dimension rules in the loader | `dim_customer` (all rows of the customer) | None |
| Sale arrives before its customer | Dimension rules in the loader | `dim_customer` with status `INFERRED` | `dw.customer.inferred` |
| Sale is recorded | Fact load in the loader | `fact_sale` | Counted in `dw.load.completed` |
| View revenue by region | Reporting API | `fact_sale` joined to `dim_customer` | None |

## Architecture

```mermaid
flowchart LR
    crm["CRM"] --> s3[("Amazon S3 landing bucket")]
    tills["Store tills"] --> s3
    scheduler["Orchestrator"] --> loader["Warehouse loader"]
    s3 --> loader
    loader --> dw[("PostgreSQL warehouse")]
    dw --> relay["Outbox relay"]
    relay --> kafka{{"Apache Kafka"}}
    kafka --> cache["Dashboard cache refresh"]
    kafka --> alerts["Data alerts"]
    dw --> api["Reporting API"]
    api --> ui["React reports"]
```

- **The loader is the only writer.** Every rule about versions lives in one place. If two jobs could write `dim_customer`, neither could guarantee one open version.
- **Reading is separate from loading.** The reporting API only reads, so it scales with users while the loader runs once a night. The runnable example puts both in one application to stay small.
- **Files are the contract with source systems.** Landing extracts in S3 means a slow CRM cannot block a load, and the original files are there if history must be rebuilt.
- **The outbox relay publishes events only after the commit**, so nobody refreshes a dashboard for a load that was rolled back.

PostgreSQL is a reasonable warehouse for moderate volumes. For very large fact tables, teams usually move to a columnar engine such as Amazon Redshift, Snowflake or BigQuery. The model and the rules stay the same, but those engines often do not enforce unique constraints, so uniqueness must be tested by the pipeline.

## Data Model

```sql
CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE dim_customer (
    customer_key bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- one per version
    customer_id  text NOT NULL,                                   -- one per customer
    name         text NOT NULL,                                   -- Type 1
    email        text NOT NULL,                                   -- Type 1
    region       text NOT NULL,                                   -- Type 2
    segment      text NOT NULL,                                   -- Type 2
    valid_from   date NOT NULL,
    valid_to     date NOT NULL DEFAULT DATE '9999-12-31',
    status       text NOT NULL CHECK (status IN ('INFERRED', 'CURRENT', 'EXPIRED')),
    CHECK (valid_from < valid_to),
    -- '[)' = start included, end excluded: versions of one customer may touch, never overlap
    EXCLUDE USING gist (customer_id WITH =, daterange(valid_from, valid_to, '[)') WITH &&)
);
CREATE UNIQUE INDEX one_open_version ON dim_customer (customer_id) WHERE status <> 'EXPIRED';

CREATE TABLE load_run (
    id                   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    business_date        date NOT NULL UNIQUE,
    started_at           timestamptz NOT NULL,
    customers_inserted   int NOT NULL DEFAULT 0,
    customers_versioned  int NOT NULL DEFAULT 0,
    customers_corrected  int NOT NULL DEFAULT 0,
    customers_completed  int NOT NULL DEFAULT 0,
    customers_inferred   int NOT NULL DEFAULT 0,
    sales_loaded         int NOT NULL DEFAULT 0,
    sales_skipped        int NOT NULL DEFAULT 0
);

CREATE TABLE fact_sale (
    sale_id      text PRIMARY KEY,
    customer_key bigint NOT NULL REFERENCES dim_customer,
    sale_date    date NOT NULL,
    amount       numeric(12,2) NOT NULL,   -- single currency; returns are negative
    load_run_id  bigint NOT NULL REFERENCES load_run
);
CREATE INDEX ON fact_sale (customer_key);

CREATE TABLE outbox_event (
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    topic        text NOT NULL,
    message_key  text NOT NULL,
    payload      jsonb NOT NULL,
    published_at timestamptz
);
```

The exclusion constraint lets the database itself refuse overlapping versions. It does not detect gaps, so check for those with a scheduled query. The example lets JPA create its tables in H2, with a simpler unique constraint on `(customer_id, valid_from)` and no outbox. A full star schema would also have date, product and store dimensions.

```mermaid
erDiagram
    DIM_CUSTOMER ||--o{ FACT_SALE : "describes"
    LOAD_RUN ||--o{ FACT_SALE : "loaded"
    DIM_CUSTOMER {
        bigint customer_key PK
        text customer_id
        text name
        text email
        text region
        text segment
        date valid_from
        date valid_to
        text status
    }
    FACT_SALE {
        text sale_id PK
        bigint customer_key FK
        date sale_date
        numeric amount
        bigint load_run_id FK
    }
    LOAD_RUN {
        bigint id PK
        date business_date UK
        timestamptz started_at
        int customers_versioned
        int sales_loaded
        int sales_skipped
    }
    OUTBOX_EVENT {
        bigint id PK
        text topic
        text message_key
        jsonb payload
        timestamptz published_at
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/loads` | Load one business date |
| GET | `/api/loads` | List load runs with their metrics |
| GET | `/api/customers/{customerId}/history` | All versions of a customer, oldest first |
| GET | `/api/customers/{customerId}?asOf=2026-12-19` | The version valid on a date |
| GET | `/api/reports/revenue-by-region?view=AS_SOLD` | Revenue by region at the time of sale, or `CURRENT` for today's region |

The most important endpoint is `POST /api/loads`:

```json
{ "businessDate": "2026-12-21" }
```

Response `201 Created`:

```json
{
  "id": 2,
  "businessDate": "2026-12-21",
  "customersInserted": 1,
  "customersVersioned": 1,
  "customersCorrected": 1,
  "customersCompleted": 0,
  "customersInferred": 1,
  "salesLoaded": 4,
  "salesSkipped": 1
}
```

Errors are `ProblemDetail` responses: `409` when the date is already loaded or not the next one due, `404` when there is no extract, `422` when the extract breaks a rule, and `400` for a missing or malformed date.

## Events

| Event | Producer | Consumers | Key fields |
|---|---|---|---|
| `dw.customer.versioned` | Warehouse loader | Customer segment features, data alerts (unusual number of changes) | `customerId`, `previousKey`, `customerKey`, `validFrom` |
| `dw.customer.inferred` | Warehouse loader | Data alerts (placeholders that stay open) | `customerId`, `customerKey` |
| `dw.load.completed` | Warehouse loader | Dashboard cache refresh, finance reconciliation | `runId`, `businessDate`, `salesLoaded` |

**Ordering.** Use `customerId` as the message key for the customer events. Kafka keeps order within a partition, so a consumer sees one customer's versions in the right sequence. There is no order between topics: a consumer that needs a finished day should wait for `dw.load.completed` and then read the warehouse.

**Idempotency.** An outbox relay can deliver an event more than once. Consumers can recognise repeats by `customerKey` or `runId`. Events carry keys and dates but no names or email addresses, so personal data does not spread into topic storage.

## Backend Implementation

> The Java tab is the runnable example's code (Spring Boot 3). The Python tab uses FastAPI with SQLAlchemy, and the Node.js tab uses Express with TypeScript; both show the same logic.

Full source: [`examples/data-engineering/slowly-changing-dimensions-and-data-warehousing`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/data-engineering/slowly-changing-dimensions-and-data-warehousing).

The core rule, `DimensionService.apply`, decides what one incoming customer row does to the dimension:

=== "Java"

    ```java
    public Change apply(CustomerRow row, LocalDate effectiveDate) {
        List<CustomerVersion> history = versions.findByCustomerIdOrderByValidFrom(row.customerId());
        if (history.isEmpty()) {
            versions.save(CustomerVersion.first(row.customerId(), row.name(), row.email(), row.region(), row.segment()));
            return Change.INSERTED;
        }

        CustomerVersion open = history.getLast();
        if (open.isInferred()) {
            open.complete(row.name(), row.email(), row.region(), row.segment());
            return Change.COMPLETED;
        }

        // Type 1: contact details are corrected on every version, no history kept.
        boolean contactChanged = !open.hasSameContact(row.name(), row.email());
        if (contactChanged) {
            history.forEach(version -> version.correct(row.name(), row.email()));
        }

        // Type 2: a change of region or segment closes the open version and starts a new one.
        if (!open.hasSameTrackedAttributes(row.region(), row.segment())) {
            CustomerVersion next = open.supersede(row.region(), row.segment(), effectiveDate);
            versions.saveAndFlush(open); // close the old row first: only one version may be open
            versions.save(next);
            events.publishEvent(new CustomerVersioned(
                    row.customerId(), open.getCustomerKey(), next.getCustomerKey(), effectiveDate));
            return Change.VERSIONED;
        }
        return contactChanged ? Change.CORRECTED : Change.UNCHANGED;
    }
    ```

=== "Python"

    ```python
    def apply(self, row: CustomerRow, effective_date: date) -> Change:
        history = self.versions.find_by_customer_id(row.customer_id)  # ordered by valid_from
        if not history:
            self.session.add(CustomerVersion.first(row))
            return Change.INSERTED

        current = history[-1]
        if current.status is VersionStatus.INFERRED:
            current.complete(row)
            return Change.COMPLETED

        # Type 1: contact details are corrected on every version, no history kept.
        contact_changed = (current.name, current.email) != (row.name, row.email)
        if contact_changed:
            for version in history:
                version.correct(row.name, row.email)

        # Type 2: a change of region or segment closes the open version and starts a new one.
        if (current.region, current.segment) != (row.region, row.segment):
            following = current.supersede(row.region, row.segment, effective_date)
            self.session.flush()  # close the old row first: only one version may be open
            self.session.add(following)
            self.session.flush()  # assigns the surrogate key
            self.events.publish(CustomerVersioned(
                row.customer_id, current.customer_key, following.customer_key, effective_date))
            return Change.VERSIONED
        return Change.CORRECTED if contact_changed else Change.UNCHANGED
    ```

=== "Node.js"

    ```typescript
    async apply(row: CustomerRow, effectiveDate: string): Promise<Change> {
      const history = await this.versions.findByCustomerId(row.customerId); // ordered by validFrom
      if (history.length === 0) {
        await this.versions.insert(CustomerVersion.first(row));
        return "INSERTED";
      }

      const open = history[history.length - 1];
      if (open.status === "INFERRED") {
        open.complete(row);
        await this.versions.update(open);
        return "COMPLETED";
      }

      // Type 1: contact details are corrected on every version, no history kept.
      const contactChanged = open.name !== row.name || open.email !== row.email;
      if (contactChanged) {
        for (const version of history) {
          version.correct(row.name, row.email);
          await this.versions.update(version);
        }
      }

      // Type 2: a change of region or segment closes the open version and starts a new one.
      if (open.region !== row.region || open.segment !== row.segment) {
        const next = open.supersede(row.region, row.segment, effectiveDate);
        await this.versions.update(open); // close the old row first: only one version may be open
        const customerKey = await this.versions.insert(next);
        await this.events.publish({
          type: "CustomerVersioned", customerId: row.customerId,
          previousKey: open.customerKey, customerKey, validFrom: effectiveDate,
        });
        return "VERSIONED";
      }
      return contactChanged ? "CORRECTED" : "UNCHANGED";
    }
    ```

`WarehouseLoadService.load` wraps the whole day in one transaction, with customers before sales:

=== "Java"

    ```java
    @Transactional
    public LoadRun load(LocalDate businessDate) {
        requireNextInOrder(businessDate);
        DailyExtract extract = source.read(businessDate)
                .orElseThrow(() -> new WarehouseException(HttpStatus.NOT_FOUND, "No extract for " + businessDate));
        requireValid(extract, businessDate);

        // Flushed at once so the unique business_date stops a concurrent load of the same day.
        LoadRun run = runs.saveAndFlush(new LoadRun(businessDate, Instant.now()));
        loadCustomers(run, extract.customers());
        loadSales(run, extract.sales());
        events.publishEvent(new LoadCompleted(run.getId(), businessDate, run.getSalesLoaded()));
        return run;
    }
    ```

=== "Python"

    ```python
    def load(self, business_date: date) -> LoadRun:
        with self.session.begin():
            self._require_next_in_order(business_date)
            extract = self.source.read(business_date)
            if extract is None:
                raise WarehouseError(404, f"No extract for {business_date}")
            self._require_valid(extract, business_date)

            # Flushed at once so the unique business_date stops a concurrent load of the same day.
            run = LoadRun(business_date=business_date, started_at=datetime.now(timezone.utc))
            self.session.add(run)
            self.session.flush()
            self._load_customers(run, extract.customers)
            self._load_sales(run, extract.sales)
            self.events.publish(LoadCompleted(run.id, business_date, run.sales_loaded))
            return run
    ```

=== "Node.js"

    ```typescript
    async load(businessDate: string): Promise<LoadRun> {
      return this.db.transaction(async (tx) => {
        await this.requireNextInOrder(tx, businessDate);
        const extract = await this.source.read(businessDate);
        if (!extract) throw new WarehouseError(404, `No extract for ${businessDate}`);
        this.requireValid(extract, businessDate);

        // Inserted first so the unique business_date stops a concurrent load of the same day.
        const run = await this.runs.insert(tx, new LoadRun(businessDate, new Date()));
        await this.loadCustomers(tx, run, extract.customers);
        await this.loadSales(tx, run, extract.sales);
        await this.runs.update(tx, run);
        await this.events.publish(tx, {
          type: "LoadCompleted", runId: run.id, businessDate, salesLoaded: run.salesLoaded,
        });
        return run;
      });
    }
    ```

The controller endpoint that calls it:

=== "Java"

    ```java
    @PostMapping("/loads")
    @ResponseStatus(HttpStatus.CREATED)
    public LoadResponse load(@Valid @RequestBody LoadRequest request) {
        return LoadResponse.from(loads.load(request.businessDate()));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/loads", status_code=201)
    def load(request: LoadRequest, loads: WarehouseLoadService = Depends(get_loads)) -> LoadResponse:
        return LoadResponse.from_run(loads.load(request.business_date))
    ```

=== "Node.js"

    ```typescript
    router.post("/api/loads", async (req, res, next) => {
      try {
        const { businessDate } = loadRequestSchema.parse(req.body);
        res.status(201).json(toLoadResponse(await loads.load(businessDate)));
      } catch (error) {
        next(error); // error middleware maps WarehouseError to a problem response
      }
    });
    ```

The example works row by row so that the rule is easy to read. For large extracts, do the same steps as set-based SQL: copy the extract into a staging table, close all changed versions with one `UPDATE`, then add the new versions with one `INSERT ... SELECT`.

## Frontend Screen

The regional revenue report. The user picks the view, and the screen always says what that view means, because both sets of figures are correct answers to different questions.

```tsx
import { useEffect, useState } from "react";

type View = "AS_SOLD" | "CURRENT";
type Row = { region: string; revenue: number };

const VIEWS: Record<View, { label: string; help: string }> = {
  AS_SOLD: { label: "Region at time of sale", help: "Use for targets and bonuses. A customer's move does not change past results." },
  CURRENT: { label: "Region today", help: "Use for planning. All past sales follow the customer to their current region." },
};

export function RevenueByRegion() {
  const [view, setView] = useState<View>("AS_SOLD");
  const [rows, setRows] = useState<Row[] | null>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    const request = new AbortController();
    setRows(null);
    setFailed(false);
    fetch(`/api/reports/revenue-by-region?view=${view}`, { signal: request.signal })
      .then((res) => (res.ok ? res.json() : Promise.reject(new Error(res.statusText))))
      .then(setRows)
      .catch(() => { if (!request.signal.aborted) setFailed(true); });
    return () => request.abort(); // a slow response must not overwrite the newer view
  }, [view]);

  return (
    <section>
      <h2>Revenue by region</h2>
      <fieldset>
        <legend>Credit sales to</legend>
        {(Object.keys(VIEWS) as View[]).map((option) => (
          <label key={option}>
            <input type="radio" name="view" checked={view === option} onChange={() => setView(option)} />
            {VIEWS[option].label}
          </label>
        ))}
      </fieldset>
      <p>{VIEWS[view].help}</p>
      {failed && <p role="alert">The report could not be loaded. Try again.</p>}
      {!failed && !rows && <p role="status">Loading…</p>}
      {rows && (
        <table>
          <thead><tr><th scope="col">Region</th><th scope="col">Revenue (GBP)</th></tr></thead>
          <tbody>
            {rows.map((row) => (
              <tr key={row.region}><th scope="row">{row.region}</th><td>{row.revenue.toFixed(2)}</td></tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
```

## Cloud Deployment

- **Amazon EKS** runs the reporting API as a Deployment and each nightly load as a Kubernetes Job.
- **Amazon RDS for PostgreSQL** holds the warehouse, with a read replica for reports.
- **Amazon S3** holds the extracts. Versioning keeps the original if a file is replaced.
- **Amazon MSK** provides the Kafka topics.
- **Amazon MWAA** (managed Airflow), or a Kubernetes CronJob for a simple setup, starts the load and retries it.

The landing bucket matters most, because it is what history is rebuilt from:

```hcl
resource "aws_s3_bucket" "landing" {
  bucket = "larkfield-warehouse-landing"
}

resource "aws_s3_bucket_versioning" "landing" {
  bucket = aws_s3_bucket.landing.id
  versioning_configuration {
    status = "Enabled"
  }
}

resource "aws_s3_bucket_server_side_encryption_configuration" "landing" {
  bucket = aws_s3_bucket.landing.id
  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm     = "aws:kms"
      kms_master_key_id = aws_kms_key.warehouse.arn
    }
  }
}

resource "aws_s3_bucket_public_access_block" "landing" {
  bucket                  = aws_s3_bucket.landing.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}
```

**Security.** Give the loader and the API separate IAM roles and database users; only the loader can write. Let most analysts query a view without names and email addresses. Set a retention rule on the bucket that matches the company's privacy policy.

**Scaling.** Reports scale with API replicas and the read replica. Loads do not benefit from more pods, since dates must run in order; make them faster with set-based SQL. Partition `fact_sale` by `sale_date` when it grows large. PostgreSQL then requires `sale_date` in the primary key, so `sale_id` alone is no longer guaranteed unique by the database.

**Observability.** Trace each load with OpenTelemetry and tag it with the business date. Send the `load_run` counts to CloudWatch as metrics. Alert when no load has completed by the agreed time, when the number of new versions is far from normal, and when placeholders stay open for more than a few days.

## Non-Functional Requirements

The targets below are Larkfield Home's own; agree yours with the people who use the reports.

| Quality | Expectation | How the design meets it |
|---|---|---|
| Freshness | Yesterday's sales are visible by 06:00 | Load starts at 02:00, leaving time for a retry; alert if `dw.load.completed` is missing |
| Availability | Reports keep working during a load, or after a failed one | One transaction per load; readers see the last committed state |
| Latency | Regional report opens within 2 seconds | Small star-schema joins, read replica, cached results refreshed after each load |
| Consistency | No sale is counted twice; no version overlaps | Primary key on `sale_id`, unique business date, exclusion constraint |
| Reproducibility | A reported figure can be explained later | `load_run_id` on each sale, dated versions, original extracts in S3 |
| Privacy | Personal details can be found and removed | Name and email are Type 1, so one update changes them on every version; S3 files need their own process |

Reproducibility has a limit. Late sales and completed placeholders do change past "as sold" figures. If finance needs the exact numbers it published, store a snapshot at the period close, or keep a second time axis that records when each row was known (bitemporal modelling).

## Runnable Example

The example implements Larkfield Home's nightly load in one Spring Boot 3 application with no external services. A REST call (or a `@Scheduled` job, off by default) reads the customer and sales CSV files for one business date, applies the Type 1 and Type 2 rules, links each sale to the version valid on its date, creates placeholders for unknown customers and stores the run metrics. It rejects repeated and out-of-order dates, duplicate customers, future-dated sales and malformed rows. Seed data represents the warehouse after the load of 20 December.

Source: [`examples/data-engineering/slowly-changing-dimensions-and-data-warehousing`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/data-engineering/slowly-changing-dimensions-and-data-warehousing)

```bash
cd examples/data-engineering/slowly-changing-dimensions-and-data-warehousing
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the unit and API tests
```

Load 21 December (`201 Created`):

```bash
curl -s -X POST localhost:8080/api/loads -H 'Content-Type: application/json' -d '{"businessDate":"2026-12-21"}'
```

```json
{"id":2,"businessDate":"2026-12-21","customersInserted":1,"customersVersioned":1,"customersCorrected":1,"customersCompleted":0,"customersInferred":1,"salesLoaded":4,"salesSkipped":1}
```

Run the same command again (`409 Conflict`):

```bash
curl -s -X POST localhost:8080/api/loads -H 'Content-Type: application/json' -d '{"businessDate":"2026-12-21"}'
```

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"2026-12-21 is already loaded","instance":"/api/loads"}
```

Now compare `/api/reports/revenue-by-region?view=AS_SOLD` with `?view=CURRENT`. North shows 320.00 in the first and is missing from the second, because its only customer has moved. Both views add up to 820.50.

| Class | Package | Responsibility |
|---|---|---|
| `CustomerVersion` | domain | One row of `dim_customer`: closes itself, completes placeholders, guards its lifecycle |
| `VersionStatus` | domain | Lifecycle enum with legal transitions |
| `SaleFact` | domain | One sale, linked to a customer version by surrogate key |
| `LoadRun` | domain | Metrics of one committed load; unique business date |
| `WarehouseEvents` | domain | `CustomerVersioned`, `CustomerInferred`, `LoadCompleted` |
| `CustomerVersionRepository`, `SaleFactRepository`, `LoadRunRepository` | repository | Spring Data JPA, the as-of lookup and both revenue queries |
| `DimensionService` | service | Type 1 and Type 2 rules, version lookup, placeholders |
| `WarehouseLoadService` | service | Load order, extract validation, dimension-then-facts transaction |
| `WarehouseException` | service | Rule violation carrying an HTTP status |
| `WarehouseController`, `ApiModels` | api | REST endpoints and DTO records |
| `ApiExceptionHandler` | api | Maps errors to `ProblemDetail` |
| `SourceExtract`, `CsvSourceExtract` | integration | Extract port and classpath CSV adapter |
| `WarehouseEventListeners` | integration | `@EventListener` consumers, log only |
| `LoadScheduler` | integration | `@Scheduled` nightly load, off by default |

## UML Diagrams

### Class Diagram

`WarehouseLoadService` controls the load and leaves all version decisions to `DimensionService`. `CustomerVersion` changes its own status, so no other class can reopen or re-close a version. DTO records and `LoadScheduler` details are left out.

```mermaid
classDiagram
    class WarehouseController {
        +load(LoadRequest) LoadResponse
        +loads() List~LoadResponse~
        +history(String) List~VersionResponse~
        +asOf(String, LocalDate) VersionResponse
        +revenueByRegion(RegionView) List~RevenueResponse~
    }
    class LoadScheduler {
        +loadYesterday()
    }
    class WarehouseLoadService {
        +load(LocalDate) LoadRun
        -requireNextInOrder(LocalDate)
        -requireValid(DailyExtract, LocalDate)
        -loadCustomers(LoadRun, List~CustomerRow~)
        -loadSales(LoadRun, List~SaleRow~)
    }
    class DimensionService {
        +apply(CustomerRow, LocalDate) Change
        +resolve(String, LocalDate) CustomerVersion
    }
    class Change {
        <<enumeration>>
        INSERTED
        VERSIONED
        CORRECTED
        COMPLETED
        UNCHANGED
    }
    class SourceExtract {
        <<interface>>
        +read(LocalDate) Optional~DailyExtract~
    }
    class CsvSourceExtract
    class CustomerVersion {
        -Long customerKey
        -String customerId
        -String name
        -String email
        -String region
        -String segment
        -LocalDate validFrom
        -LocalDate validTo
        -VersionStatus status
        +first(String, String, String, String, String)$ CustomerVersion
        +inferred(String)$ CustomerVersion
        +supersede(String, String, LocalDate) CustomerVersion
        +complete(String, String, String, String)
        +correct(String, String)
        +isInferred() boolean
        -moveTo(VersionStatus)
    }
    class VersionStatus {
        <<enumeration>>
        INFERRED
        CURRENT
        EXPIRED
        +canMoveTo(VersionStatus) boolean
    }
    class SaleFact {
        -String saleId
        -Long customerKey
        -LocalDate saleDate
        -BigDecimal amount
        -Long loadRunId
    }
    class LoadRun {
        -Long id
        -LocalDate businessDate
        -Instant startedAt
        +recordCustomers(int, int, int, int)
        +recordSales(int, int, int)
    }
    class CustomerVersionRepository {
        <<interface>>
        +findByCustomerIdOrderByValidFrom(String) List~CustomerVersion~
        +findAsOf(String, LocalDate) Optional~CustomerVersion~
    }
    class SaleFactRepository {
        <<interface>>
        +revenueAsSold() List~RegionRevenue~
        +revenueByCurrentRegion() List~RegionRevenue~
    }
    class LoadRunRepository {
        <<interface>>
        +existsByBusinessDate(LocalDate) boolean
        +findTopByOrderByBusinessDateDesc() Optional~LoadRun~
        +findAllByOrderByBusinessDateDesc() List~LoadRun~
    }
    class CustomerVersioned {
        <<record>>
    }
    class CustomerInferred {
        <<record>>
    }
    class LoadCompleted {
        <<record>>
    }
    class WarehouseEventListeners {
        +onCustomerVersioned(CustomerVersioned)
        +onCustomerInferred(CustomerInferred)
        +onLoadCompleted(LoadCompleted)
    }
    WarehouseController --> WarehouseLoadService
    WarehouseController --> CustomerVersionRepository
    WarehouseController --> SaleFactRepository
    WarehouseController --> LoadRunRepository
    LoadScheduler --> WarehouseLoadService
    WarehouseLoadService --> SourceExtract
    WarehouseLoadService --> DimensionService
    WarehouseLoadService --> SaleFactRepository
    WarehouseLoadService --> LoadRunRepository
    CsvSourceExtract ..|> SourceExtract
    DimensionService --> CustomerVersionRepository
    DimensionService ..> Change
    CustomerVersion --> VersionStatus
    CustomerVersionRepository ..> CustomerVersion
    SaleFactRepository ..> SaleFact
    LoadRunRepository ..> LoadRun
    SaleFact ..> CustomerVersion : customerKey
    DimensionService ..> CustomerVersioned : publishes
    DimensionService ..> CustomerInferred : publishes
    WarehouseLoadService ..> LoadCompleted : publishes
    WarehouseEventListeners ..> CustomerVersioned
    WarehouseEventListeners ..> CustomerInferred
    WarehouseEventListeners ..> LoadCompleted
```

### Sequence Diagram (control flow)

One `POST /api/loads` call. The `alt` shows the load-order rule, which rejects the request before the extract is read.

```mermaid
sequenceDiagram
    participant Client
    participant Controller as WarehouseController
    participant Service as WarehouseLoadService
    participant Runs as LoadRunRepository
    participant Source as CsvSourceExtract
    participant Dimension as DimensionService
    participant Versions as CustomerVersionRepository
    participant Sales as SaleFactRepository
    participant Publisher as ApplicationEventPublisher
    participant Listener as WarehouseEventListeners
    Client->>Controller: POST /api/loads
    Controller->>Service: load(businessDate)
    Service->>Runs: existsByBusinessDate, findTopByOrderByBusinessDateDesc
    alt already loaded or not the next date
        Service-->>Controller: throws WarehouseException
        Controller-->>Client: 409 ProblemDetail via ApiExceptionHandler
    else next date due
        Service->>Source: read(businessDate)
        Source-->>Service: DailyExtract
        Service->>Service: requireValid(extract, businessDate)
        Service->>Runs: saveAndFlush(new LoadRun)
        loop each CustomerRow
            Service->>Dimension: apply(row, businessDate)
            Dimension->>Versions: findByCustomerIdOrderByValidFrom
            opt region or segment changed
                Dimension->>Versions: saveAndFlush(open), save(next)
                Dimension->>Publisher: publishEvent(CustomerVersioned)
                Publisher->>Listener: onCustomerVersioned
            end
            Dimension-->>Service: Change
        end
        loop each SaleRow not loaded before
            Service->>Dimension: resolve(customerId, saleDate)
            Dimension->>Versions: findAsOf(customerId, saleDate)
            opt customer unknown
                Dimension->>Versions: save(placeholder)
                Dimension->>Publisher: publishEvent(CustomerInferred)
                Publisher->>Listener: onCustomerInferred
            end
            Dimension-->>Service: CustomerVersion
            Service->>Sales: save(new SaleFact)
        end
        Service->>Publisher: publishEvent(LoadCompleted)
        Publisher->>Listener: onLoadCompleted
        Service-->>Controller: LoadRun
        Controller-->>Client: 201 LoadResponse
    end
```

The listeners run inside the transaction, so they would also react to a load that later rolls back. That is harmless here because they only log; production uses the outbox.

### State Diagram

The lifecycle of one `CustomerVersion`, as enforced by `VersionStatus.canMoveTo`. A Type 1 correction changes values but not the status, and `EXPIRED` is final.

```mermaid
stateDiagram-v2
    [*] --> INFERRED : inferred()
    [*] --> CURRENT : first() or created by supersede()
    INFERRED --> CURRENT : complete()
    CURRENT --> EXPIRED : supersede()
    EXPIRED --> [*]
```

### Activity Diagram

The decision logic of `DimensionService.apply`. When both kinds of attribute change at once, the Type 1 correction happens first, and the new version copies the corrected contact details.

```mermaid
flowchart TD
    A["apply(row, effectiveDate)"] --> B["Find all versions of the customer"]
    B --> C{"Any versions?"}
    C -->|"No"| D["Save first version"]
    D --> R1["INSERTED"]
    C -->|"Yes"| E{"Open version is INFERRED?"}
    E -->|"Yes"| F["Complete the placeholder"]
    F --> R2["COMPLETED"]
    E -->|"No"| G{"Name or email changed?"}
    G -->|"Yes"| H["Correct every version"]
    G -->|"No"| I{"Region or segment changed?"}
    H --> I
    I -->|"Yes"| J["Close the open version on effectiveDate"]
    J --> K["Save the new version"]
    K --> L["Publish CustomerVersioned"]
    L --> R3["VERSIONED"]
    I -->|"No"| M{"Contact was corrected?"}
    M -->|"Yes"| R4["CORRECTED"]
    M -->|"No"| R5["UNCHANGED"]
```

## AI Opportunities

| Use case | Data it needs | Main risk or control |
|---|---|---|
| Point-in-time features for models, such as churn prediction | Sales joined to the customer version valid on each date | Leakage: using today's segment to predict the past makes a model look better than it is. Always use the as-of join |
| Detecting unusual loads | History of `load_run` counts, by weekday and season | False alarms, or a real change treated as an error. Alert a person; do not block loads automatically |
| Asking questions of the warehouse in plain language | Schema, metric definitions, and the meaning of the two region views | A plausible answer from the wrong view. Restrict the assistant to approved metrics, read-only access, and show the view used |
| Suggesting an SCD type for new attributes | Column descriptions, change frequency, existing reports | The choice is a business decision. Treat the output as a draft for the data owner to approve |
| Matching duplicate customers | Names, addresses, contact details across systems | A wrong merge mixes two people's histories. Require review for uncertain matches, and be able to undo a merge |

## Common Pitfalls

- **Joining facts on the business key.** `C-1001` has several rows, so each sale is counted once per version. Join on the surrogate key, or filter to one version.
- **Using the open version for late sales.** Always look up by the sale date.
- **Using `BETWEEN` for effective dates.** It includes both ends, so a sale on the day of a change matches two versions. Use `valid_from <= d AND d < valid_to`.
- **Using the job's run time as the effective date.** The load for 21 December runs on 22 December. Pass the business date explicitly, and agree which time zone defines a day.
- **Making every attribute Type 2.** A frequently changing value, such as a last login time, creates endless versions. Track only what reports need, and move fast-changing values to a fact table or a separate dimension.
- **Comparing with SQL `<>` when values can be null.** `NULL <> 'South'` is not true, so the change is missed. In PostgreSQL use `IS DISTINCT FROM`.
- **Creating a new version for a formatting change.** "SOUTH" and "South " are not a move. Clean values before comparing them.
- **Closing and opening versions in separate transactions.** A crash in between leaves a customer with no open version.
- **Not telling users which view they see.** Two correct reports that disagree cost more trust than one that is late.

## Interview Questions

### Junior

**1. What is the difference between a fact table and a dimension table?**
A fact table stores events and measurements, such as sales amounts. A dimension table stores the context used to group and filter them, such as customer or product. Facts refer to dimensions by key.

**2. What is the difference between SCD Type 1 and Type 2?**
Type 1 overwrites the old value, so history is lost. Type 2 closes the existing row with an end date and adds a new row, so past facts keep the value that was true at the time.

**3. Why does a Type 2 dimension need a surrogate key?**
The business key is the same for all versions of a customer, so it cannot identify one row. The surrogate key identifies a specific version, and that is what the fact stores.

### Mid-Level

**1. A sale arrives three days late, and the customer moved yesterday. How do you load it?**
Look up the version where `valid_from <= sale_date < valid_to` and store its surrogate key. The sale is then credited to the old region. Using the current version would be wrong without any error showing.

**2. A sale arrives for a customer the warehouse does not know. What are the options?**
Reject it, hold it in a queue, link it to a shared "unknown" row, or create a placeholder for that customer. The placeholder keeps totals complete and is fixed when the customer arrives, because the key does not change. Monitor placeholders that are never completed.

**3. How do you make an SCD Type 2 load safe to retry?**
Run the load for an explicit business date, in one transaction, with a unique record per date. Compare values so that unchanged rows create no version, and use a unique key on the fact. Then a failed load leaves nothing behind, and a repeated one is rejected or has no effect.

### Senior / Architect

**1. A bug in the loader has written wrong customer history for the last 40 days. How do you repair it?**
A strong answer covers:

- Finding the extent first: which customers, dates and published reports are affected.
- Rebuilding from the stored original extracts, into separate tables, in date order.
- Facts must be re-linked, because their surrogate keys point to the wrong versions.
- Comparing old and new totals: overall revenue should match, only the grouping should differ.
- Switching over in one step, telling the report users, and adding a test that would have caught the bug.

**2. Finance wants a report to show exactly what it showed at the end of last quarter. Is Type 2 enough?**
A strong answer covers:

- No. Type 2 records when something was true, not when the warehouse learned it. Late sales and corrections still change past periods.
- Options: a snapshot at period close, or bitemporal tables with both valid time and recorded time.
- Snapshots are simple and enough for fixed reports; bitemporal tables answer any "as known on" question but make each query and load harder.
- Agreeing on a closing process with finance, including where late items are reported.

**3. Customers grow to 200 million and changes must be visible within minutes. What changes in the design?**
A strong answer covers:

- Moving from nightly files to change data capture, with ordering per customer and events that can arrive late.
- Set-based micro-batches and a columnar engine or lakehouse table format, since single-row updates are expensive there.
- The load-order rule changes from "one date at a time" to ordering per customer by source sequence.
- Inserting a version between two existing ones becomes normal, and so does re-linking recent facts.
- Asking whether minutes are really needed for the history, or only for the current view, which can be served separately.

## Further Learning

- Dimensional modelling as described in *The Data Warehouse Toolkit* by Ralph Kimball and Margy Ross
- Bitemporal modelling, and the temporal features in the SQL:2011 standard
- Data Vault 2.0 modelling
- PostgreSQL range types and exclusion constraints
- dbt snapshots
- Time travel and merge operations in Apache Iceberg and Delta Lake
- Change data capture with Debezium
- Point-in-time joins in machine learning feature stores

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
