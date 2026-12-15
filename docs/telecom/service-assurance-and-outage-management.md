---
title: "Service Assurance and Outage Management"
domain: "Telecom"
generated: '2026-12-15'
author: naveenks720
reviewer: dhulipalla599
example: examples/telecom/service-assurance-and-outage-management
---

# Service Assurance and Outage Management

> **Domain:** Telecom · **Author:** [@naveenks720](https://github.com/naveenks720) · **Published:** December 15, 2026

> **Runnable code:** [`examples/telecom/service-assurance-and-outage-management`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/telecom/service-assurance-and-outage-management)

## Explain It Like I'm Five

Imagine a big house where every room has a smoke detector. When one beeps, lots of detectors in nearby rooms often beep too, even though there is only one small fire in the kitchen. A good grown-up does not run to every beeping detector; they figure out there is one fire, call the right helper, tell the family "we know, we are fixing it", and later write down what caused it so it does not happen again. If the kitchen starts smoking again five minutes after the fire is out, it is the same fire, not a new one.

Service assurance is that grown-up for a phone network: it turns thousands of alarms into a few real outages, gets them fixed fast, and keeps customers informed.

## Business Overview

**Service assurance** is the set of processes and systems an operator uses to keep services working once they are live: fault management (alarms), performance monitoring, incident and outage management, customer impact analysis, and problem management (fixing root causes). In the TM Forum eTOM model it sits in the *Operations → Assurance* vertical, next to Fulfilment (provisioning) and Billing.

**Outage management** is the part that handles a customer-affecting failure from detection to closure: correlate the alarms, decide priority, dispatch engineers, tell customers, restore service, record the root cause and report the outage.

Why the business cares:

| Driver | Why it matters |
|---|---|
| Revenue | Down sites stop usage and roaming revenue; enterprise contracts carry SLA credits or penalties for unavailability. |
| Churn and experience | Customers forgive outages they were told about far more than ones they discover themselves. Proactive notices also cut call-centre volume. |
| Regulation | Many regulators require operators to report significant outages (by size, duration or emergency-call impact) within set deadlines. Thresholds and deadlines differ by country, so the reporting rules must be configurable, not hard-coded. |
| Safety | Outages that affect emergency calling are usually treated as the highest priority everywhere. |
| Cost | Good correlation means fewer duplicate tickets and fewer wasted truck rolls. |

Value chain position: **Plan → Build → Provision/Fulfil → Assure → Bill**. Assurance consumes the inventory that provisioning creates (which customers are served by which site) and feeds billing (SLA credits) and customer care (status messages).

## Real-World Example

**Northwind Mobile** (fictional) runs about 9,000 cell sites. At 13:58 UTC a mains-power failure hits **SITE-NW-0142**, a rooftop site serving roughly 4,200 subscribers in a business district.

1. **13:58:00** - The radio element manager sends `CELL_UNAVAILABLE` (CRITICAL) for the site. The assurance platform has no open incident for the site, so it opens **incident 4**. The inventory system says 4,200 subscribers are served there; critical + over 1,000 subscribers makes it **P1**.
2. **13:58:01** - The P1 triggers a page to the on-call NOC engineer, **Leila Haddad**, and a "we are aware of an issue in your area" notice goes to affected customers and the status page.
3. **13:58:20** - The transport network raises `S1_LINK_DOWN` (MAJOR) for the same site. It is **correlated** into incident 4 (alarm count 2), not a new ticket. The element manager retries the same alarm a minute later; it is recognised as a **duplicate** and ignored.
4. **14:03** - Leila acknowledges the incident and assigns field team `field-ops-east`. The battery backup is running down; a generator is dispatched.
5. **14:50** - Power is back. Leila marks the incident **restored** with root cause `POWER_MAINS_FAILURE`. Customers get a "service restored" message.
6. **15:05** - The site flaps: a new `CELL_UNAVAILABLE` alarm arrives 15 minutes after restoration. Because it is inside the 30-minute **flap window**, incident 4 is **reopened** rather than a new incident created, so the outage duration and the regulator report stay honest.
7. **15:30** - Stable again; restored a second time. Next morning the problem manager confirms the root cause and **closes** the incident. The closed event feeds SLA and regulatory reporting.

## Stakeholders

| Stakeholder | What they need | What they fear |
|---|---|---|
| NOC engineer | One clear incident per real fault, correct priority, full alarm history | Alarm storms that hide the real outage; duplicate tickets |
| Field operations | Accurate site, cause hints and priority before driving out | Wasted truck rolls to the wrong site |
| Affected customer | To be told early and told when it is fixed | Silence; finding out via social media |
| Customer care agent | A live view of outages by area to answer calls | Promising a fix time nobody gave them |
| Problem manager | A root cause on every restored incident to stop repeats | Incidents closed with "unknown" or no cause |
| Enterprise account manager | Accurate outage start/end times for SLA credits | Disputes over durations that the data cannot settle |
| Regulatory/compliance officer | Reportable outages flagged and reported on time | Missing a reporting deadline |
| Network element managers (system) | An intake that accepts retries safely | Being blocked or flooded during alarm storms |

## Use Case Diagram

```mermaid
flowchart LR
    ems["👤 Element manager"]
    noc["👤 NOC engineer"]
    field["👤 Field operations"]
    cust["👤 Affected customer"]
    care["👤 Customer care agent"]
    prob["👤 Problem manager"]
    comp["👤 Compliance officer"]
    subgraph SAP["Service Assurance Platform"]
        uc1(["Ingest alarm"])
        uc2(["Correlate into incident"])
        uc3(["Assess customer impact"])
        uc4(["Acknowledge incident"])
        uc5(["Restore service"])
        uc6(["Notify customers"])
        uc7(["Reopen flapping incident"])
        uc8(["Close incident"])
        uc9(["Report outage"])
    end
    ems --> uc1
    noc --> uc4
    noc --> uc5
    field --> uc5
    cust --> uc6
    care --> uc6
    prob --> uc8
    comp --> uc9
    uc1 -.->|include| uc2
    uc2 -.->|include| uc3
    uc7 -.->|extend| uc2
    uc5 -.->|include| uc6
    uc9 -.->|extend| uc8
```

| Use Case | Primary Actor | Goal | Main success outcome |
|---|---|---|---|
| Ingest alarm | Element manager | Get a fault into the platform exactly once | Alarm stored, duplicates ignored |
| Correlate into incident | Element manager (via ingest) | One incident per real fault | Alarm attached to the open incident for the site, or a new incident opened |
| Assess customer impact | NOC engineer (system-driven) | Know who is affected | Impacted subscriber count and priority set |
| Acknowledge incident | NOC engineer | Take ownership | Incident ACKNOWLEDGED with an assignee |
| Restore service | NOC engineer / Field operations | Record that service is back | Incident RESTORED with root cause and restore time |
| Notify customers | Affected customer / Customer care agent | Keep customers informed | Outage and restoration notices sent |
| Reopen flapping incident | Element manager (via correlation) | Avoid split outages | Recently restored incident goes back to DETECTED |
| Close incident | Problem manager | Finish the record | Incident CLOSED, available for SLA reporting |
| Report outage | Compliance officer | Meet regulatory duties | Reportable outages identified from closed incidents |

## Key Terms

| Term | Plain-English meaning |
|---|---|
| Alarm | A fault notification from a network element or its element manager, with a type, severity and time. |
| Perceived severity | The alarm's own severity level (critical, major, minor, warning), as defined in ITU-T X.733. |
| Element manager (EMS) | Vendor software that manages a group of network elements and emits their alarms. |
| NOC | Network Operations Centre: the team that watches the network 24/7. |
| Correlation | Grouping many related alarms into one incident so humans see one fault, not fifty. |
| Alarm storm | A burst of hundreds or thousands of alarms caused by one underlying failure. |
| Incident / outage | A customer-affecting service disruption that is tracked until restored and closed. |
| Customer impact | Which and how many customers or services are affected, from inventory and topology. |
| Flapping | A fault that clears and returns repeatedly in a short time. |
| MTTR | Mean time to restore: average time from detection to restoration. |
| Root cause code | A standard classification of why the outage happened (power, fibre cut, hardware, software). |
| Problem management | The follow-up process that removes the root cause so the incident does not recur. |

## Process Flow

Alarms arrive from element managers. Each is checked for duplicates and for a sane timestamp, then the platform looks for a not-yet-closed incident at the same site. It attaches the alarm to an open incident, reopens a recently restored one, or opens a new incident with a priority based on customer impact. P1 incidents page the on-call engineer and every new incident notifies affected customers. The engineer acknowledges, the fault is fixed, the incident is restored with a root cause, customers are told, and it is later closed and fed into SLA and regulatory reporting.

```mermaid
flowchart TD
    A["Alarm received"] --> B{"Seen this sourceAlarmId?"}
    B -- Yes --> B1["Return existing result (duplicate)"]
    B -- No --> C{"raisedAt within clock skew?"}
    C -- No --> C1["Reject: INVALID_EVENT_TIME"]
    C -- Yes --> D["Look up impacted subscribers"]
    D --> E{"Not-closed incident at site?"}
    E -- None --> F["Open new incident with priority"]
    E -- Open --> G["Correlate: attach and maybe escalate"]
    E -- Restored --> H{"Within 30 min flap window?"}
    H -- Yes --> I["Reopen incident"]
    H -- No --> F
    F --> J{"Priority P1?"}
    J -- Yes --> K["Page on-call"]
    J -- No --> L["Notify customers"]
    K --> L
    G --> M["NOC acknowledges"]
    I --> M
    L --> M
    M --> N{"Root cause supplied?"}
    N -- No --> N1["Reject: ROOT_CAUSE_REQUIRED"]
    N1 --> N
    N -- Yes --> O["Restored and customers told"]
    O --> P["Problem manager closes"]
    P --> Q["SLA and regulatory reporting"]
```

```mermaid
sequenceDiagram
    participant EMS as Element manager
    participant SAP as Assurance platform
    participant INV as Inventory
    participant BUS as Kafka
    participant NTF as Notification service
    actor NOC as NOC engineer
    EMS->>SAP: Alarm CELL_UNAVAILABLE CRITICAL
    SAP->>INV: Subscribers served by SITE-NW-0142?
    INV-->>SAP: 4200
    SAP->>BUS: outage.incident.opened (P1)
    BUS->>NTF: incident opened
    NTF->>NOC: Page on-call
    NTF-->>NTF: Notify 4200 customers
    NOC->>SAP: Acknowledge
    NOC->>SAP: Restore with root cause
    SAP->>BUS: outage.incident.restored
    BUS->>NTF: incident restored
    NTF-->>NTF: Send restored notice
```

## Business Rules and Edge Cases

- **Idempotent intake.** Element managers retry. Every alarm carries its source identifier; the same id must never create a second alarm or incident. In the example, a duplicate returns `200` with `DUPLICATE`.
- **One open incident per site (or per affected service).** The simplest correlation key is the site. Real platforms also correlate across topology (a transport ring failure takes down many sites), but per-site is the baseline that prevents ticket floods.
- **Event time vs. receipt time.** Outage duration uses the time the alarm was *raised*, not when it was *received*. Element clocks drift, so reject timestamps too far in the future (the example allows 5 minutes of skew).
- **Late alarms must not reopen.** An alarm raised *before* the restore time but received *after* it belongs to the old outage; attach it, do not reopen.
- **Flapping.** A fault returning soon after restoration reopens the same incident (the example uses a 30-minute window). Otherwise one long outage is reported as several short ones, which can understate regulatory reportability and SLA impact.
- **Priority from impact, not severity alone.** A critical alarm on a site serving 25 people is not a P1; a major alarm on a site serving thousands might be. Priority may escalate automatically as alarms arrive but should not silently downgrade.
- **Root cause on restore.** Restoration without a cause code breaks problem management and reporting; it is refused.
- **Legal state transitions only.** You cannot close an incident that has not been restored; a closed incident is terminal.
- **Planned maintenance.** Alarms inside an approved maintenance window should be suppressed or tagged, otherwise planned work pages engineers and messages customers. (Not modelled in the example.)
- **Regulatory reporting differs by country.** Thresholds (subscribers affected, duration, emergency-service impact) and deadlines vary; keep them as configuration per jurisdiction.
- **Partial failure.** Notifying customers or paging can fail after the incident is saved. Use an outbox so events are published at least once, and idempotent consumers so customers are not messaged twice.

## From Business to System

| Business concept / step | System component | Data entity | Event |
|---|---|---|---|
| Alarm arrives from element manager | Alarm intake (Kafka consumer / `POST /api/alarms`) | `alarm` | - |
| Correlate into one incident per site | Assurance service (`IncidentPolicy.decide`) | `incident` | `outage.incident.opened` / `outage.incident.updated` |
| Assess customer impact | Impact adapter to inventory | `incident.impacted_subscribers` | - |
| Set priority | `IncidentPolicy.priorityFor` | `incident.priority` | carried in `opened` / `updated` |
| Page on-call, notify customers | Notification service (listener) | `notification_log` | consumes `opened`, `restored` |
| Acknowledge | Incident API | `incident.assignee`, `status` | `outage.incident.updated` (ACKNOWLEDGED) |
| Restore with root cause | Incident API | `incident.root_cause_code`, `restored_at` | `outage.incident.restored` |
| Reopen on flap | Assurance service | `incident.status` | `outage.incident.updated` (REOPENED) |
| Close and report | Incident API, reporting service | `incident`, `incident_status_history` | `outage.incident.closed` |

## Architecture

```mermaid
flowchart LR
    EMS["Element managers (SNMP, telemetry)"] --> MED["Alarm mediation"]
    MED --> K1[("Kafka: alarms.normalised")]
    K1 --> ASR["Assurance service"]
    UI["NOC console (React)"] --> GW["API gateway"]
    GW --> ASR
    ASR --> DB[("PostgreSQL: incidents, alarms, outbox")]
    ASR --> INV["Inventory / topology service"]
    ASR --> K2[("Kafka: outage.incident.*")]
    K2 --> NTF["Notification service"]
    K2 --> RPT["SLA and regulatory reporting"]
    K2 --> CARE["Customer care / status page"]
    NTF --> PAGE["Paging provider"]
    NTF --> SMS["SMS and app push"]
```

- **Alarm mediation** is separate because it speaks vendor protocols (SNMP traps, streaming telemetry, vendor APIs) and must absorb alarm storms; it normalises and publishes to Kafka keyed by site id so one site's alarms stay ordered.
- **Assurance service** owns the incident aggregate and the correlation rules. It is the only writer of incident state, which keeps the lifecycle consistent.
- **Inventory/topology** is owned by another team (it is shared with provisioning); assurance only reads it.
- **Notification, reporting and care** are consumers of incident events, so a slow SMS gateway cannot slow down correlation, and new consumers can be added without changing the core.

## Data Model

```sql
CREATE TABLE incident (
    id                    BIGSERIAL PRIMARY KEY,
    site_id               VARCHAR(32)  NOT NULL,
    status                VARCHAR(16)  NOT NULL CHECK (status IN ('DETECTED','ACKNOWLEDGED','RESTORED','CLOSED')),
    priority              VARCHAR(4)   NOT NULL CHECK (priority IN ('P1','P2','P3')),
    impacted_subscribers  INT          NOT NULL,
    alarm_count           INT          NOT NULL DEFAULT 1,
    assignee              VARCHAR(64),
    root_cause_code       VARCHAR(64),
    detected_at           TIMESTAMPTZ  NOT NULL,
    restored_at           TIMESTAMPTZ,
    version               BIGINT       NOT NULL DEFAULT 0
);
-- At most one open incident per site: the correlation invariant, enforced by the database.
CREATE UNIQUE INDEX ux_incident_open_site ON incident (site_id) WHERE status IN ('DETECTED','ACKNOWLEDGED');

CREATE TABLE alarm (
    id               BIGSERIAL PRIMARY KEY,
    source_alarm_id  VARCHAR(64)  NOT NULL UNIQUE,      -- idempotency key from the element manager
    site_id          VARCHAR(32)  NOT NULL,
    alarm_type       VARCHAR(64)  NOT NULL,
    severity         VARCHAR(16)  NOT NULL,
    raised_at        TIMESTAMPTZ  NOT NULL,
    received_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    incident_id      BIGINT       NOT NULL REFERENCES incident(id)
);
CREATE INDEX ix_alarm_incident ON alarm (incident_id);

CREATE TABLE incident_status_history (
    id           BIGSERIAL PRIMARY KEY,
    incident_id  BIGINT      NOT NULL REFERENCES incident(id),
    from_status  VARCHAR(16),
    to_status    VARCHAR(16) NOT NULL,
    changed_by   VARCHAR(64) NOT NULL,
    changed_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE outbox_event (
    id            UUID PRIMARY KEY,
    topic         VARCHAR(64)  NOT NULL,
    message_key   VARCHAR(64)  NOT NULL,
    payload       JSONB        NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at  TIMESTAMPTZ
);
```

The runnable example keeps only `incident` and `alarm` (generated by JPA on H2); the history and outbox tables are the production additions.

```mermaid
erDiagram
    INCIDENT ||--o{ ALARM : "groups"
    INCIDENT ||--o{ INCIDENT_STATUS_HISTORY : "audited by"
    INCIDENT {
        bigint id PK
        varchar site_id
        varchar status
        varchar priority
        int impacted_subscribers
        int alarm_count
        varchar root_cause_code
        timestamptz detected_at
        timestamptz restored_at
    }
    ALARM {
        bigint id PK
        varchar source_alarm_id UK
        varchar site_id
        varchar alarm_type
        varchar severity
        timestamptz raised_at
        bigint incident_id FK
    }
    INCIDENT_STATUS_HISTORY {
        bigint id PK
        bigint incident_id FK
        varchar from_status
        varchar to_status
        timestamptz changed_at
    }
    OUTBOX_EVENT {
        uuid id PK
        varchar topic
        varchar message_key
        jsonb payload
    }
```

## APIs

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/alarms` | Ingest an alarm; returns 201 (new, correlated, reopened) or 200 (duplicate) |
| GET | `/api/incidents?status=` | List incidents, optionally by status |
| GET | `/api/incidents/{id}` | Incident detail |
| POST | `/api/incidents/{id}/acknowledge` | Take ownership (`assignee`) |
| POST | `/api/incidents/{id}/restore` | Mark service restored with `rootCauseCode` |
| POST | `/api/incidents/{id}/close` | Close a restored incident |

`POST /api/alarms` request:

```json
{
  "sourceAlarmId": "EMS-EAST-990001",
  "siteId": "SITE-NW-0142",
  "alarmType": "CELL_UNAVAILABLE",
  "severity": "CRITICAL",
  "raisedAt": "2026-12-15T13:58:00Z"
}
```

Response `201 Created`:

```json
{
  "alarmId": 5,
  "incidentId": 4,
  "correlation": "NEW_INCIDENT",
  "incidentStatus": "DETECTED",
  "priority": "P1",
  "alarmCount": 1
}
```

In production, high-volume alarm intake is usually a Kafka consumer rather than REST; the REST endpoint stays useful for integrations and testing. TM Forum's Open APIs (for example TMF642 Alarm Management) are a common reference for alarm payloads.

## Events

| Event (topic) | Producer | Consumers | Key fields |
|---|---|---|---|
| `outage.incident.opened` | Assurance service | Notification, care/status page, reporting | `incidentId`, `siteId`, `priority`, `impactedSubscribers`, `detectedAt` |
| `outage.incident.updated` | Assurance service | NOC console, reporting | `incidentId`, `reason` (CORRELATED, REOPENED, ACKNOWLEDGED), `status`, `priority`, `alarmCount` |
| `outage.incident.restored` | Assurance service | Notification, care/status page, SLA | `incidentId`, `siteId`, `rootCauseCode`, `impactedSubscribers`, `restoredAt` |
| `outage.incident.closed` | Assurance service | SLA and regulatory reporting | `incidentId`, `detectedAt`, `restoredAt` |

- **Ordering:** key incident events by `incidentId` (and incoming alarms by `siteId`) so a `restored` is never processed before its `opened` within a partition. Consumers should still ignore events whose status is older than what they have.
- **Idempotency:** delivery is at least once. Consumers dedupe on `(incidentId, reason/status, timestamp)` or an event id so customers are not messaged twice.
- **Atomicity:** write the incident change and the outbox row in one database transaction; a relay publishes the outbox. The example publishes in-process with `ApplicationEventPublisher` instead.

## Backend Implementation

> The Java tab is the runnable example's code; the Python tab uses FastAPI + SQLAlchemy and the Node.js tab uses NestJS + TypeORM.

Full source: [`examples/telecom/service-assurance-and-outage-management`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/telecom/service-assurance-and-outage-management).

The correlation rule (`IncidentPolicy.decide`) and the method that applies it (`AssuranceService.ingestAlarm`):

=== "Java"

    ```java
    /** One open incident per site; a fault that returns within the flap window reopens the old one. */
    public Correlation decide(Optional<Incident> candidate, Instant raisedAt) {
        if (candidate.isEmpty()) {
            return Correlation.NEW_INCIDENT;
        }
        Incident incident = candidate.get();
        if (incident.getStatus().isOpen()) {
            return Correlation.CORRELATED;
        }
        if (incident.getStatus() == IncidentStatus.RESTORED) {
            Instant restoredAt = incident.getRestoredAt();
            if (raisedAt.isBefore(restoredAt)) {
                return Correlation.CORRELATED;          // late alarm from before the fix: attach, do not reopen
            }
            if (!raisedAt.isAfter(restoredAt.plus(FLAP_WINDOW))) {
                return Correlation.REOPENED;
            }
        }
        return Correlation.NEW_INCIDENT;
    }

    /** Idempotent alarm ingestion: dedupe, validate time, then correlate into one incident per site. */
    @Transactional
    public IngestResult ingestAlarm(String sourceAlarmId, String siteId, String alarmType,
                                    AlarmSeverity severity, Instant raisedAt) {
        Optional<Alarm> existing = alarms.findBySourceAlarmId(sourceAlarmId);
        if (existing.isPresent()) {
            return new IngestResult(existing.get(), existing.get().getIncident(), Correlation.DUPLICATE);
        }
        policy.checkEventTime(raisedAt);

        int impacted = impact.impactedSubscribers(siteId);
        Priority alarmPriority = policy.priorityFor(severity, impacted);
        Optional<Incident> candidate =
                incidents.findFirstBySiteIdAndStatusNotOrderByDetectedAtDesc(siteId, IncidentStatus.CLOSED);
        Correlation correlation = policy.decide(candidate, raisedAt);

        Incident incident = switch (correlation) {
            case NEW_INCIDENT -> incidents.save(new Incident(siteId, alarmPriority, impacted, raisedAt));
            case CORRELATED -> { candidate.get().correlate(alarmPriority); yield candidate.get(); }
            case REOPENED -> { candidate.get().reopen(alarmPriority); yield candidate.get(); }
            case DUPLICATE -> throw new IllegalStateException("handled above");
        };
        Alarm alarm = alarms.save(new Alarm(sourceAlarmId, siteId, alarmType, severity, raisedAt, incident));

        if (correlation == Correlation.NEW_INCIDENT) {
            events.publishEvent(new IncidentOpened(incident.getId(), siteId, incident.getPriority(),
                    impacted, incident.getDetectedAt()));
        } else {
            events.publishEvent(new IncidentUpdated(incident.getId(), correlation.name(), incident.getStatus(),
                    incident.getPriority(), incident.getAlarmCount()));
        }
        return new IngestResult(alarm, incident, correlation);
    }
    ```

=== "Python"

    ```python
    FLAP_WINDOW = timedelta(minutes=30)

    def decide(candidate: Incident | None, raised_at: datetime) -> Correlation:
        """One open incident per site; a fault returning within the flap window reopens the old one."""
        if candidate is None:
            return Correlation.NEW_INCIDENT
        if candidate.status in (IncidentStatus.DETECTED, IncidentStatus.ACKNOWLEDGED):
            return Correlation.CORRELATED
        if candidate.status == IncidentStatus.RESTORED:
            if raised_at < candidate.restored_at:
                return Correlation.CORRELATED  # late alarm from before the fix: attach, do not reopen
            if raised_at <= candidate.restored_at + FLAP_WINDOW:
                return Correlation.REOPENED
        return Correlation.NEW_INCIDENT

    def ingest_alarm(db: Session, policy: IncidentPolicy, impact: ServiceImpactGateway,
                     events: EventPublisher, cmd: AlarmRequest) -> IngestResult:
        """Idempotent alarm ingestion: dedupe, validate time, then correlate into one incident per site."""
        with db.begin():
            existing = db.scalar(select(Alarm).where(Alarm.source_alarm_id == cmd.source_alarm_id))
            if existing:
                return IngestResult(existing, existing.incident, Correlation.DUPLICATE)
            policy.check_event_time(cmd.raised_at)

            impacted = impact.impacted_subscribers(cmd.site_id)
            alarm_priority = policy.priority_for(cmd.severity, impacted)
            candidate = db.scalar(
                select(Incident)
                .where(Incident.site_id == cmd.site_id, Incident.status != IncidentStatus.CLOSED)
                .order_by(Incident.detected_at.desc()).limit(1))
            correlation = decide(candidate, cmd.raised_at)

            if correlation == Correlation.NEW_INCIDENT:
                incident = Incident(site_id=cmd.site_id, priority=alarm_priority,
                                    impacted_subscribers=impacted, detected_at=cmd.raised_at)
                db.add(incident)
            elif correlation == Correlation.CORRELATED:
                incident = candidate
                incident.correlate(alarm_priority)
            else:
                incident = candidate
                incident.reopen(alarm_priority)
            alarm = Alarm(source_alarm_id=cmd.source_alarm_id, site_id=cmd.site_id, alarm_type=cmd.alarm_type,
                          severity=cmd.severity, raised_at=cmd.raised_at, incident=incident)
            db.add(alarm)
            db.flush()

            if correlation == Correlation.NEW_INCIDENT:
                events.publish("outage.incident.opened", IncidentOpened.from_incident(incident))
            else:
                events.publish("outage.incident.updated", IncidentUpdated.from_incident(incident, correlation.name))
            return IngestResult(alarm, incident, correlation)
    ```

=== "Node.js"

    ```typescript
    const FLAP_WINDOW_MS = 30 * 60 * 1000;

    /** One open incident per site; a fault returning within the flap window reopens the old one. */
    export function decide(candidate: Incident | null, raisedAt: Date): Correlation {
      if (!candidate) return Correlation.NEW_INCIDENT;
      if (candidate.status === 'DETECTED' || candidate.status === 'ACKNOWLEDGED') return Correlation.CORRELATED;
      if (candidate.status === 'RESTORED' && candidate.restoredAt) {
        if (raisedAt < candidate.restoredAt) return Correlation.CORRELATED; // late alarm: attach, do not reopen
        if (raisedAt.getTime() <= candidate.restoredAt.getTime() + FLAP_WINDOW_MS) return Correlation.REOPENED;
      }
      return Correlation.NEW_INCIDENT;
    }

    @Injectable()
    export class AssuranceService {
      constructor(
        private readonly dataSource: DataSource,
        private readonly policy: IncidentPolicy,
        private readonly impact: ServiceImpactGateway,
        private readonly events: EventEmitter2,
      ) {}

      /** Idempotent alarm ingestion: dedupe, validate time, then correlate into one incident per site. */
      async ingestAlarm(cmd: AlarmRequest): Promise<IngestResult> {
        return this.dataSource.transaction(async (em) => {
          const existing = await em.findOne(Alarm, { where: { sourceAlarmId: cmd.sourceAlarmId }, relations: ['incident'] });
          if (existing) return { alarm: existing, incident: existing.incident, correlation: Correlation.DUPLICATE };
          this.policy.checkEventTime(cmd.raisedAt);

          const impacted = await this.impact.impactedSubscribers(cmd.siteId);
          const alarmPriority = this.policy.priorityFor(cmd.severity, impacted);
          const candidate = await em.findOne(Incident, {
            where: { siteId: cmd.siteId, status: Not('CLOSED') },
            order: { detectedAt: 'DESC' },
          });
          const correlation = decide(candidate, cmd.raisedAt);

          let incident: Incident;
          if (correlation === Correlation.NEW_INCIDENT) {
            incident = await em.save(Incident.open(cmd.siteId, alarmPriority, impacted, cmd.raisedAt));
          } else {
            incident = candidate!;
            correlation === Correlation.REOPENED ? incident.reopen(alarmPriority) : incident.correlate(alarmPriority);
            await em.save(incident);
          }
          const alarm = await em.save(Alarm.of(cmd, incident));

          if (correlation === Correlation.NEW_INCIDENT) {
            this.events.emit('outage.incident.opened', IncidentOpened.from(incident));
          } else {
            this.events.emit('outage.incident.updated', IncidentUpdated.from(incident, correlation));
          }
          return { alarm, incident, correlation };
        });
      }
    }
    ```

The controller endpoint that calls it:

=== "Java"

    ```java
    /** 201 when the alarm was stored (new, correlated or reopened); 200 when it is a duplicate. */
    @PostMapping("/alarms")
    public ResponseEntity<AlarmIngestResponse> ingest(@Valid @RequestBody AlarmRequest req) {
        IngestResult result = service.ingestAlarm(req.sourceAlarmId(), req.siteId(), req.alarmType(),
                req.severity(), req.raisedAt());
        HttpStatus status = result.correlation() == Correlation.DUPLICATE ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(AlarmIngestResponse.from(result));
    }
    ```

=== "Python"

    ```python
    @router.post("/api/alarms", response_model=AlarmIngestResponse)
    def ingest(req: AlarmRequest, response: Response, service: AssuranceService = Depends(get_service)):
        """201 when the alarm was stored (new, correlated or reopened); 200 when it is a duplicate."""
        result = service.ingest_alarm(req)
        response.status_code = 200 if result.correlation == Correlation.DUPLICATE else 201
        return AlarmIngestResponse.from_result(result)
    ```

=== "Node.js"

    ```typescript
    /** 201 when the alarm was stored (new, correlated or reopened); 200 when it is a duplicate. */
    @Post('alarms')
    async ingest(@Body() req: AlarmRequest, @Res({ passthrough: true }) res: Response): Promise<AlarmIngestResponse> {
      const result = await this.service.ingestAlarm(req);
      res.status(result.correlation === Correlation.DUPLICATE ? 200 : 201);
      return AlarmIngestResponse.from(result);
    }
    ```

Rule violations become RFC 9457 `ProblemDetail` responses in `ApiExceptionHandler`: `AssuranceRuleViolation` (INVALID_EVENT_TIME, ROOT_CAUSE_REQUIRED) maps to 422 and `IllegalIncidentStateException` to 409.

## Frontend Screen

The NOC incident board: open incidents sorted by priority, with acknowledge and restore actions.

```tsx
import { useEffect, useState } from 'react';

type Incident = {
  id: number; siteId: string; status: 'DETECTED' | 'ACKNOWLEDGED' | 'RESTORED' | 'CLOSED';
  priority: 'P1' | 'P2' | 'P3'; impactedSubscribers: number; alarmCount: number;
  assignee: string | null; detectedAt: string;
};

async function post(url: string, body: unknown) {
  const res = await fetch(url, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
  if (!res.ok) throw new Error((await res.json()).detail ?? res.statusText);
}

export function IncidentBoard({ engineer }: { engineer: string }) {
  const [incidents, setIncidents] = useState<Incident[]>([]);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    const lists = await Promise.all(['DETECTED', 'ACKNOWLEDGED'].map(s =>
      fetch(`/api/incidents?status=${s}`).then(r => r.json() as Promise<Incident[]>)));
    setIncidents(lists.flat().sort((a, b) => a.priority.localeCompare(b.priority)));
  };
  useEffect(() => { load(); const t = setInterval(load, 15000); return () => clearInterval(t); }, []);

  const act = async (fn: () => Promise<void>) => {
    try { setError(null); await fn(); await load(); } catch (e) { setError((e as Error).message); }
  };

  return (
    <section aria-label="Open incidents">
      {error && <p role="alert">{error}</p>}
      <table>
        <thead><tr><th>Priority</th><th>Site</th><th>Status</th><th>Customers</th><th>Alarms</th><th>Since</th><th /></tr></thead>
        <tbody>
          {incidents.map(i => (
            <tr key={i.id}>
              <td>{i.priority}</td><td>{i.siteId}</td><td>{i.status}{i.assignee ? ` (${i.assignee})` : ''}</td>
              <td>{i.impactedSubscribers.toLocaleString()}</td><td>{i.alarmCount}</td>
              <td>{new Date(i.detectedAt).toLocaleTimeString()}</td>
              <td>
                {i.status === 'DETECTED' && (
                  <button onClick={() => act(() => post(`/api/incidents/${i.id}/acknowledge`, { assignee: engineer }))}>Acknowledge</button>
                )}
                <button onClick={() => {
                  const rootCauseCode = window.prompt('Root cause code (e.g. POWER_MAINS_FAILURE)') ?? '';
                  act(() => post(`/api/incidents/${i.id}/restore`, { rootCauseCode }));
                }}>Restore</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
```

## Cloud Deployment

On AWS the platform runs on **Amazon EKS** with:

- **Amazon MSK** for the `alarms.normalised` and `outage.incident.*` topics (multi-AZ, replication factor 3).
- **Amazon RDS for PostgreSQL** (Multi-AZ) for incidents, alarms, history and outbox.
- **AWS Secrets Manager** for database and paging/SMS provider credentials, injected via IRSA-scoped access.
- **Amazon CloudWatch** for logs, metrics and alarms; the AWS Distro for OpenTelemetry collector runs in the cluster.
- **Application Load Balancer** (via the AWS Load Balancer Controller) in front of the API and NOC console.

```hcl
resource "aws_msk_cluster" "assurance" {
  cluster_name           = "assurance-events"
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

- **Security:** private subnets only; IAM authentication to MSK; network policies so only mediation can write `alarms.normalised`; NOC console behind SSO with role-based access (restore/close limited to NOC roles); every status change audited with the user.
- **Scaling:** the assurance service scales horizontally up to the partition count of the alarm topic (keyed by site id, so ordering per site is kept). Size for alarm storms, not averages: use KEDA or HPA on consumer lag.
- **Observability:** trace each alarm from intake to incident with OpenTelemetry (propagate trace context in Kafka headers), export to CloudWatch. Key metrics: consumer lag, alarm-to-incident latency, incidents opened per minute, duplicate rate, MTTR by priority. Alert on lag, because a lagging assurance platform means the operator is blind exactly when the network is failing.

## Non-Functional Requirements

| Concern | Expectation | How the design meets it |
|---|---|---|
| Availability | The assurance platform must be at least as available as the network it watches; it is most needed during large failures. | Multi-AZ EKS, MSK and RDS; alarm intake decoupled by Kafka so the backlog survives service restarts. Deploy in a region/AZ set independent of the network's own failure domains where possible. |
| Latency | Alarm to incident (and P1 page) within seconds under normal load; bounded lag during storms. | Single-row lookups by site id, partitioned consumers, notifications off the critical path via events. |
| Consistency | One open incident per site; no lost or doubled alarms. | Unique `source_alarm_id`, partial unique index on open incidents per site, per-site ordering by Kafka key, optimistic locking (`version`). |
| Time accuracy | Outage durations must be defensible for SLA and regulators. | Durations use `raised_at`; clock-skew check; late alarms do not reopen; flap window prevents split outages. |
| Audit | Who changed what, when. | `incident_status_history`, immutable alarm records, events retained in Kafka and archived. |
| Compliance | Reportable outages identified and reported within each jurisdiction's deadline. | Reporting service consumes `closed` and `opened` events and applies per-country thresholds held as configuration. |
| Privacy | Customer notifications must not leak data. | Notification service resolves contacts itself; incident events carry counts, not subscriber identities. |

## Runnable Example

The example is a Spring Boot 3 service that ingests alarms idempotently, rejects timestamps beyond a 5-minute clock skew, derives priority from customer impact via an inventory stub, correlates alarms into one open incident per site, reopens incidents that flap within 30 minutes of restoration, requires a root cause to restore, and enforces the `DETECTED → ACKNOWLEDGED → RESTORED → CLOSED` lifecycle. Events are published with `ApplicationEventPublisher` and consumed by an `@EventListener` that pages on-call for P1 and notifies customers through an in-memory gateway. It runs on H2 with no external services.

Source: [`examples/telecom/service-assurance-and-outage-management`](https://github.com/dhulipalla599/domain-knowledge-engineering/tree/main/examples/telecom/service-assurance-and-outage-management)

```bash
cd examples/telecom/service-assurance-and-outage-management
mvn spring-boot:run          # http://localhost:8080
mvn verify                   # unit + API tests
```

Open a P1 incident:

```bash
curl -s -X POST localhost:8080/api/alarms -H 'Content-Type: application/json' \
  -d '{"sourceAlarmId":"EMS-EAST-990001","siteId":"SITE-NW-0142","alarmType":"CELL_UNAVAILABLE","severity":"CRITICAL","raisedAt":"2026-12-15T13:58:00Z"}'
# 201
{"alarmId":5,"incidentId":4,"correlation":"NEW_INCIDENT","incidentStatus":"DETECTED","priority":"P1","alarmCount":1}
```

Restore without a root cause:

```bash
curl -s -X POST localhost:8080/api/incidents/4/restore -H 'Content-Type: application/json' -d '{}'
# 422
{"type":"about:blank","title":"ROOT_CAUSE_REQUIRED","status":422,"detail":"Incident 4 cannot be restored without a root cause code","instance":"/api/incidents/4/restore"}
```

| Class | Package | Responsibility |
|---|---|---|
| `IncidentController` | api | REST endpoints for alarms and incidents |
| `AlarmRequest`, `AlarmIngestResponse`, `IncidentResponse`, `IncidentActionRequests` | api | Request/response records |
| `ApiExceptionHandler` | api | Maps rule violations to `ProblemDetail` |
| `AssuranceService` | service | Ingest and correlate alarms, acknowledge, restore, close; publishes events |
| `IncidentPolicy` | service | Clock skew, priority and correlation rules (pure, unit-tested) |
| `AssuranceRuleViolation`, `IncidentNotFound`, `ClockConfig` | service | Errors and injectable clock |
| `Incident`, `IncidentStatus` | domain | Incident entity and lifecycle |
| `Alarm`, `AlarmSeverity`, `Priority` | domain | Alarm entity and enums |
| `IncidentEvents` | domain | Event records named after Kafka topics |
| `IncidentRepository`, `AlarmRepository` | repository | Spring Data JPA |
| `ServiceImpactGateway`, `StubServiceImpactGateway` | integration | Inventory port and stub |
| `NotificationGateway`, `InMemoryNotificationGateway` | integration | Paging/customer messaging port and stub |
| `IncidentEventListener` | integration | Event consumers |

## UML Diagrams

### Class Diagram

The controller delegates to `AssuranceService`, which uses the pure `IncidentPolicy`, the repositories and the impact gateway, and publishes `IncidentEvents` records that `IncidentEventListener` consumes.

```mermaid
classDiagram
    class IncidentController {
        +ingest(AlarmRequest) ResponseEntity
        +list(IncidentStatus) List
        +acknowledge(Long, AcknowledgeRequest) IncidentResponse
        +restore(Long, RestoreRequest) IncidentResponse
        +close(Long) IncidentResponse
    }
    class AssuranceService {
        +ingestAlarm(sourceAlarmId, siteId, alarmType, severity, raisedAt) IngestResult
        +acknowledge(Long, String) Incident
        +restore(Long, String) Incident
        +close(Long) Incident
    }
    class IncidentPolicy {
        +checkEventTime(Instant)
        +priorityFor(AlarmSeverity, int) Priority
        +decide(Optional, Instant) Correlation
    }
    class Correlation {
        <<enumeration>>
        NEW_INCIDENT
        CORRELATED
        REOPENED
        DUPLICATE
    }
    class Incident {
        -Long id
        -String siteId
        -IncidentStatus status
        -Priority priority
        -int impactedSubscribers
        -int alarmCount
        -String rootCauseCode
        -Instant detectedAt
        -Instant restoredAt
        +correlate(Priority)
        +reopen(Priority)
        +acknowledge(String)
        +restore(String, Instant)
        +close()
    }
    class Alarm {
        -Long id
        -String sourceAlarmId
        -String siteId
        -String alarmType
        -AlarmSeverity severity
        -Instant raisedAt
    }
    class IncidentStatus {
        <<enumeration>>
        DETECTED
        ACKNOWLEDGED
        RESTORED
        CLOSED
        +canMoveTo(IncidentStatus) boolean
        +isOpen() boolean
    }
    class Priority {
        <<enumeration>>
        P1
        P2
        P3
    }
    class AlarmSeverity {
        <<enumeration>>
        CRITICAL
        MAJOR
        MINOR
        WARNING
    }
    class IncidentRepository {
        <<interface>>
        +findFirstBySiteIdAndStatusNotOrderByDetectedAtDesc(String, IncidentStatus) Optional
    }
    class AlarmRepository {
        <<interface>>
        +findBySourceAlarmId(String) Optional
    }
    class ServiceImpactGateway {
        <<interface>>
        +impactedSubscribers(String) int
    }
    class NotificationGateway {
        <<interface>>
        +pageOnCall(Long, String)
        +notifyCustomers(String, int, String)
    }
    class IncidentEventListener {
        +onOpened(IncidentOpened)
        +onUpdated(IncidentUpdated)
        +onRestored(IncidentRestored)
        +onClosed(IncidentClosed)
    }
    class IncidentEvents {
        IncidentOpened
        IncidentUpdated
        IncidentRestored
        IncidentClosed
    }
    IncidentController --> AssuranceService
    AssuranceService --> IncidentPolicy
    AssuranceService --> IncidentRepository
    AssuranceService --> AlarmRepository
    AssuranceService --> ServiceImpactGateway
    AssuranceService ..> IncidentEvents : publishes
    IncidentPolicy ..> Correlation
    IncidentEventListener ..> IncidentEvents : consumes
    IncidentEventListener --> NotificationGateway
    StubServiceImpactGateway ..|> ServiceImpactGateway
    InMemoryNotificationGateway ..|> NotificationGateway
    Alarm "*" --> "1" Incident
    Incident --> IncidentStatus
    Incident --> Priority
    Alarm --> AlarmSeverity
```

### Sequence Diagram (control flow)

One `POST /api/alarms` request through the code. The `alt` shows the clock-skew rejection and the three correlation outcomes.

```mermaid
sequenceDiagram
    participant C as Client
    participant IC as IncidentController
    participant AS as AssuranceService
    participant AR as AlarmRepository
    participant P as IncidentPolicy
    participant SI as ServiceImpactGateway
    participant IR as IncidentRepository
    participant EP as ApplicationEventPublisher
    participant L as IncidentEventListener
    C->>IC: POST /api/alarms
    IC->>AS: ingestAlarm(...)
    AS->>AR: findBySourceAlarmId
    AR-->>AS: empty
    AS->>P: checkEventTime(raisedAt)
    alt raisedAt beyond MAX_CLOCK_SKEW
        P-->>AS: throw AssuranceRuleViolation
        AS-->>IC: INVALID_EVENT_TIME
        IC-->>C: 422 ProblemDetail
    else time is valid
        AS->>SI: impactedSubscribers(siteId)
        SI-->>AS: 4200
        AS->>P: priorityFor(severity, 4200)
        AS->>IR: findFirstBySiteIdAndStatusNotOrderByDetectedAtDesc
        AS->>P: decide(candidate, raisedAt)
        alt NEW_INCIDENT
            AS->>IR: save(new Incident)
            AS->>AR: save(Alarm)
            AS->>EP: publishEvent(IncidentOpened)
            EP->>L: onOpened
        else CORRELATED or REOPENED
            AS->>AS: incident.correlate or reopen
            AS->>AR: save(Alarm)
            AS->>EP: publishEvent(IncidentUpdated)
            EP->>L: onUpdated
        end
        AS-->>IC: IngestResult
        IC-->>C: 201 AlarmIngestResponse
    end
```

### State Diagram

The `IncidentStatus` enum and its allowed transitions, enforced by `Incident.transitionTo`.

```mermaid
stateDiagram-v2
    [*] --> DETECTED : first alarm at site
    DETECTED --> ACKNOWLEDGED : acknowledge
    DETECTED --> RESTORED : restore
    ACKNOWLEDGED --> RESTORED : restore
    RESTORED --> DETECTED : reopen within flap window
    RESTORED --> CLOSED : close
    CLOSED --> [*]
```

### Activity Diagram

The decision logic inside `IncidentPolicy.decide`.

```mermaid
flowchart TD
    A["decide(candidate, raisedAt)"] --> B{"candidate empty?"}
    B -- Yes --> N["NEW_INCIDENT"]
    B -- No --> C{"status isOpen?"}
    C -- Yes --> K["CORRELATED"]
    C -- No --> D{"status RESTORED?"}
    D -- No --> N
    D -- Yes --> E{"raisedAt before restoredAt?"}
    E -- Yes --> K
    E -- No --> F{"raisedAt within restoredAt + FLAP_WINDOW?"}
    F -- Yes --> R["REOPENED"]
    F -- No --> N
```

## AI Opportunities

1. **Topology-aware root-cause correlation.** ML or graph-based models group alarms across sites (for example, 40 cell sites down because one transport node failed) and suggest the probable root element. *Data:* alarm history, network topology, past incident root causes. *Risk/control:* wrong grouping hides a second, independent outage; keep suggestions reviewable, show the evidence alarms, and measure precision against confirmed root causes.
2. **Anomaly detection on performance counters.** Detect degradations (dropped calls, throughput collapse) that raise no alarm at all, so-called silent failures. *Data:* KPI time series per cell. *Risk/control:* false positives erode NOC trust; tune per site type, and route low-confidence anomalies to a review queue, not a page.
3. **LLM incident assistant for the NOC.** Summarise alarm timelines, retrieve similar past incidents and runbook steps, and draft customer and executive updates. *Data:* incident records, runbooks, past postmortems. *Risk/control:* hallucinated steps or restore times; ground answers in retrieved documents, require human approval before any customer-facing message, never let it change network configuration.
4. **Restoration time prediction.** Estimate time to restore so care agents and status pages give realistic expectations. *Data:* incident history, root cause, site access constraints, field team location. *Risk/control:* over-precise estimates become broken promises; publish ranges and refresh as the incident evolves.
5. **Predictive maintenance.** Predict hardware or power failures (battery health, temperature trends) before they cause outages. *Data:* equipment telemetry, failure history. *Risk/control:* explainability for field teams and cost of unnecessary site visits; track hit rate.

## Common Pitfalls

- **One ticket per alarm.** Without correlation an alarm storm creates hundreds of tickets and the real fault is lost. Correlate by site at minimum, and enforce it in the database.
- **Using receipt time for durations.** Queues and retries delay delivery; outage start must come from the alarm's raised time, validated for clock skew.
- **Non-idempotent intake.** Element managers and Kafka both redeliver. Dedupe on the source alarm id.
- **Reopening on late alarms.** An old alarm delivered after restoration is history, not a new failure.
- **Treating flaps as new outages.** Split outages understate durations and can dodge regulatory thresholds by accident. Use a flap window.
- **Priority from severity only.** Customer impact (subscribers, enterprise SLAs, emergency services) matters more than the vendor's severity flag.
- **Restoring without a root cause.** It feels faster during the incident and costs far more later in repeated outages.
- **Ignoring maintenance windows.** Planned work then pages engineers and messages customers.
- **Coupling notifications to the transaction.** A slow SMS provider must not block correlation; publish events and notify asynchronously, idempotently.
- **Hard-coding regulatory rules.** Reporting thresholds and deadlines differ by country and change over time; keep them configurable.

## Interview Questions

### Junior

**1. What is the difference between an alarm and an incident?**
An alarm is a single fault notification from a network element. An incident is the customer-affecting problem that many alarms may point to; it has an owner, priority and lifecycle until restored and closed.

**2. Why must alarm ingestion be idempotent?**
Element managers and message brokers retry, so the same alarm can arrive more than once. Without deduplication on its source id, retries create duplicate alarms, inflated counts or even extra incidents and customer messages.

**3. Why can't you close an incident that is not restored?**
Closure means the outage is over and the record is final for reporting. Closing an unrestored incident would hide a live outage and corrupt SLA and regulatory data, so the lifecycle forbids it.

### Mid-Level

**1. How would you guarantee only one open incident per site under concurrent alarms?**
Process a site's alarms in order (Kafka key = site id, one consumer per partition), and back it with a partial unique index on open incidents per site plus optimistic locking. On a unique violation, retry the correlation, which will now find the open incident.

**2. An alarm raised at 10:00 arrives at 10:20; the incident was restored at 10:10. What should happen?**
It is a late alarm from before the fix: attach it to the incident for history but do not reopen. Only alarms raised after the restore time, within the flap window, reopen it.

**3. How do you notify customers reliably without messaging them twice?**
Save the incident change and an outbox row in one transaction; a relay publishes to Kafka at least once; the notification consumer dedupes on an event id or (incident id, status) before sending.

### Senior / Architect

**1. Design alarm correlation for a national network with alarm storms of tens of thousands of alarms per minute.**
Key points: mediation layer normalising vendor alarms; Kafka partitioned by site or topology domain; stateless correlation workers with state in PostgreSQL or a state store; per-site baseline plus topology-based parent/child suppression; back-pressure and lag-based autoscaling; storms degrade gracefully (correlate first, enrich later); metrics on lag and duplicate rate.

**2. How would you make the assurance platform available when the network itself is failing?**
Key points: independent failure domains (separate region/AZ, power and connectivity from the monitored network); multi-AZ data stores; buffered intake so alarms are not lost; out-of-band paging paths; tested runbooks for a degraded platform; the platform must not depend on services it is monitoring.

**3. How would you support outage reporting in several countries with different regulatory rules?**
Key points: keep incident facts (raised time, restore time, impacted subscribers, service types, emergency-call impact) accurate and immutable; separate a rules engine with per-jurisdiction thresholds and deadlines as versioned configuration; timers driven from detected time; audit trail of what was reported and when; legal/compliance owns the rule content, engineering owns the mechanism.

## Further Learning

- TM Forum Business Process Framework (eTOM), Assurance processes
- TM Forum Open APIs, especially TMF642 Alarm Management and TMF621 Trouble Ticket
- ITU-T X.733 (alarm reporting function) and the FCAPS model from ITU-T M.3400
- 3GPP fault management specifications (TS 32.111 series)
- ITIL incident and problem management practices
- Site Reliability Engineering practices for incident response and postmortems
- Transactional outbox and idempotent consumer patterns with Apache Kafka
- OpenTelemetry tracing across asynchronous messaging

## Practitioner Notes

> _Reviewer: add real-world experience, corrections or gotchas here before approving._
