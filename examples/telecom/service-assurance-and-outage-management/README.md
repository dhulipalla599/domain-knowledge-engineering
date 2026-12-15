# Service Assurance and Outage Management (runnable example)

Part of **Telecom** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/telecom/service-assurance-and-outage-management.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/telecom/service-assurance-and-outage-management.md)

## What this example shows
A small Spring Boot 3 service for **service assurance and outage management** at Northwind Mobile, a fictional mobile operator. Alarms from network element managers are ingested idempotently (by `sourceAlarmId`), validated for clock skew, and correlated into **one open incident per cell site**. Priority is derived from customer impact (subscribers served by the site, looked up through an inventory port), an alarm that comes back within 30 minutes of restoration **reopens** the incident instead of opening a new ticket, and restoration requires a root cause code. The incident lifecycle (`DETECTED → ACKNOWLEDGED → RESTORED → CLOSED`, plus `RESTORED → DETECTED` on reopen) is enforced in the entity, and domain events are published with Spring's `ApplicationEventPublisher` as stand-ins for Kafka topics `outage.incident.opened`, `.updated`, `.restored` and `.closed`.

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/telecom/service-assurance-and-outage-management
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Seed data: incident 1 (`SITE-NW-0077`, ACKNOWLEDGED), 2 (`SITE-NW-0310`, RESTORED), 3 (`SITE-NW-0005`, CLOSED).

A critical alarm at a large site opens a P1 incident (the on-call engineer is paged and customers are notified; see the log):

```bash
curl -s -X POST localhost:8080/api/alarms -H 'Content-Type: application/json' \
  -d '{"sourceAlarmId":"EMS-EAST-990001","siteId":"SITE-NW-0142","alarmType":"CELL_UNAVAILABLE","severity":"CRITICAL","raisedAt":"2026-12-15T13:58:00Z"}'
# 201
{"alarmId":5,"incidentId":4,"correlation":"NEW_INCIDENT","incidentStatus":"DETECTED","priority":"P1","alarmCount":1}
```

A second alarm from the same site is correlated into the same incident (re-sending the same `sourceAlarmId` returns 200 with `"correlation":"DUPLICATE"`):

```bash
curl -s -X POST localhost:8080/api/alarms -H 'Content-Type: application/json' \
  -d '{"sourceAlarmId":"EMS-EAST-990002","siteId":"SITE-NW-0142","alarmType":"S1_LINK_DOWN","severity":"MAJOR","raisedAt":"2026-12-15T13:58:20Z"}'
# 201
{"alarmId":6,"incidentId":4,"correlation":"CORRELATED","incidentStatus":"DETECTED","priority":"P1","alarmCount":2}
```

Restoring without a root cause is refused; with one it succeeds:

```bash
curl -s -X POST localhost:8080/api/incidents/4/restore -H 'Content-Type: application/json' -d '{}'
# 422
{"type":"about:blank","title":"ROOT_CAUSE_REQUIRED","status":422,"detail":"Incident 4 cannot be restored without a root cause code","instance":"/api/incidents/4/restore"}

curl -s -X POST localhost:8080/api/incidents/4/restore -H 'Content-Type: application/json' -d '{"rootCauseCode":"POWER_MAINS_FAILURE"}'
# 200 {"id":4,"siteId":"SITE-NW-0142","status":"RESTORED","priority":"P1",...,"rootCauseCode":"POWER_MAINS_FAILURE",...}
```

Other rule failures:

```bash
# Alarm time more than 5 minutes in the future -> 422 INVALID_EVENT_TIME
curl -s -X POST localhost:8080/api/alarms -H 'Content-Type: application/json' \
  -d '{"sourceAlarmId":"EMS-EAST-990003","siteId":"SITE-NW-0077","alarmType":"CELL_UNAVAILABLE","severity":"MAJOR","raisedAt":"2030-01-01T00:00:00Z"}'

# Closing an incident that is not restored -> 409 ILLEGAL_STATE_TRANSITION
curl -s -X POST localhost:8080/api/incidents/1/close
```

Other endpoints: `GET /api/incidents?status=ACKNOWLEDGED`, `GET /api/incidents/{id}`, `POST /api/incidents/{id}/acknowledge` with `{"assignee":"noc-tier2"}`.

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `IncidentController` | api | REST endpoints for alarms and incidents |
| `AlarmRequest`, `AlarmIngestResponse`, `IncidentResponse`, `IncidentActionRequests` | api | Request/response records |
| `ApiExceptionHandler` | api | Maps rule violations to `ProblemDetail` (422, 409, 404) |
| `AssuranceService` | service | Ingest/correlate alarms, acknowledge, restore, close; publishes events |
| `IncidentPolicy` | service | Pure rules: clock skew, priority from impact, correlation and flap window |
| `AssuranceRuleViolation`, `IncidentNotFound`, `ClockConfig` | service | Errors and injectable clock |
| `Incident`, `IncidentStatus` | domain | Incident entity and lifecycle with legal transitions |
| `Alarm`, `AlarmSeverity`, `Priority` | domain | Raw alarm entity and enums |
| `IncidentEvents` | domain | Event records named after Kafka topics |
| `IncidentRepository`, `AlarmRepository` | repository | Spring Data JPA |
| `ServiceImpactGateway` / `StubServiceImpactGateway` | integration | Inventory lookup port and deterministic stub |
| `NotificationGateway` / `InMemoryNotificationGateway` | integration | Paging and customer messaging port and in-memory stub |
| `IncidentEventListener` | integration | `@EventListener` consumers (paging, customer notices) |

## From example to production
- **Database:** H2 becomes PostgreSQL (run with `-Dspring-boot.run.profiles=postgres`) with Flyway migrations, a partial unique index enforcing one open incident per site, and partitioned alarm history.
- **Alarm intake:** the REST endpoint becomes a Kafka consumer of normalised alarms from element managers (SNMP traps, streaming telemetry, TMF642 Alarm Management APIs), keyed by site so one site's alarms are processed in order.
- **Events:** `ApplicationEventPublisher` becomes Apache Kafka topics `outage.incident.*` via a transactional outbox, with idempotent consumers keyed by incident id.
- **Adapters:** `StubServiceImpactGateway` becomes a call to the network inventory/topology system (TMF639-style resource inventory); `InMemoryNotificationGateway` becomes adapters to the paging tool, SMS gateway and public status page.
- **Platform:** containerised on Amazon EKS with RDS PostgreSQL and Amazon MSK, Terraform-managed, traced with OpenTelemetry into CloudWatch.
- **Not modelled:** topology-based root-cause correlation across sites, trouble-ticket integration, SLA credits, maintenance windows, and authentication.
