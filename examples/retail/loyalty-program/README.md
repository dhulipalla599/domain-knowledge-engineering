# Loyalty Program (runnable example)

Part of **Retail** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/retail/loyalty-program.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/retail/loyalty-program.md)

## What this example shows

A small points-ledger service for "Pine Rewards", the loyalty program of a fictional grocer, Harbor & Pine Market:

- **Earn** (`POST /api/members/{id}/earn`): a completed purchase credits points. The eligible amount is rounded
  down to whole currency units and multiplied by the member's tier rate (BASE 100%, SILVER 125%, GOLD 150%).
  Earning is **idempotent per order**: the till retrying the same order returns the original entry with HTTP 200.
- **Redeem** (`POST /api/members/{id}/redemptions`): at checkout points are **reserved** (held) against an order.
  Redemptions must be at least 500 points in blocks of 100 (100 points = 1.00 off), cannot exceed the balance,
  and are refused for suspended (fraud-hold) members.
- A redemption follows the lifecycle `RESERVED -> CONFIRMED` (payment captured) or `RESERVED -> RELEASED`
  (checkout abandoned, points go back), enforced in the entity.
- Every balance change writes an append-only **ledger entry** with a unique idempotency key in the same transaction.
  `Member` uses optimistic locking (`@Version`) so two tills cannot spend the same points.
- Domain events `loyalty.points-earned`, `loyalty.points-reserved`, `loyalty.redemption-confirmed` and
  `loyalty.redemption-released` are published with Spring's `ApplicationEventPublisher` as stand-ins for
  Apache Kafka topics; a listener sends member notifications through a stub `MemberNotifier`.

Seed data (`src/main/resources/data.sql`): `M-1001` Asha Verma (GOLD, 2,400 points), `M-1002` Tom Becker
(BASE, 300 points) and `M-1003` Lina Ortiz (SILVER, 5,000 points, suspended).

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/retail/loyalty-program
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it

Earn points for an 84.99 basket (GOLD: 84 x 150% = 126 points):

```bash
curl -s -X POST localhost:8080/api/members/M-1001/earn \
  -H 'Content-Type: application/json' \
  -d '{"orderId":"ORD-60001","eligibleAmount":84.99}'
```

```json
{"entryId":"<uuid>","memberId":"M-1001","orderId":"ORD-60001","pointsEarned":126,"balanceAfter":2526}
```

Sending the same request again returns HTTP 200 with the same body; the balance does not change.

Reserve 1,500 points (15.00 off) at checkout, then confirm once payment is captured:

```bash
curl -s -X POST localhost:8080/api/members/M-1001/redemptions \
  -H 'Content-Type: application/json' -d '{"orderId":"ORD-60002","points":1500}'
```

```json
{"redemption":{"id":"<redemption-id>","memberId":"M-1001","orderId":"ORD-60002","points":1500,"discountValue":15.00,"status":"RESERVED"},"balanceAfter":1026}
```

```bash
curl -s -X POST localhost:8080/api/redemptions/<redemption-id>/confirm
# {"id":"<redemption-id>","memberId":"M-1001","orderId":"ORD-60002","points":1500,"discountValue":15.00,"status":"CONFIRMED"}
```

Use `/release` instead of `/confirm` to give the points back. Business-rule failures:

```bash
# not a whole block of 100 -> 422
curl -s -X POST localhost:8080/api/members/M-1002/redemptions -H 'Content-Type: application/json' \
  -d '{"orderId":"ORD-60010","points":550}'
# {"type":"about:blank","title":"Unprocessable Entity","status":422,"detail":"Redemptions must be at least 500 points in blocks of 100, was 550","instance":"/api/members/M-1002/redemptions"}

# more than the balance -> 409
curl -s -X POST localhost:8080/api/members/M-1002/redemptions -H 'Content-Type: application/json' \
  -d '{"orderId":"ORD-60010","points":500}'
# {"type":"about:blank","title":"Conflict","status":409,"detail":"Member M-1002 has 300 points, cannot redeem 500","instance":"/api/members/M-1002/redemptions"}

# suspended member -> 403
curl -s -X POST localhost:8080/api/members/M-1003/redemptions -H 'Content-Type: application/json' \
  -d '{"orderId":"ORD-60011","points":1000}'
```

Check a member and their ledger: `curl -s localhost:8080/api/members/M-1001` and
`curl -s localhost:8080/api/members/M-1001/ledger`.

## Project structure

| Class | Package | Responsibility |
|---|---|---|
| `Member` | `domain` | Member, tier and available balance; `reserve()` enforces the redemption rules |
| `Tier` | `domain` | `BASE`, `SILVER`, `GOLD` and the earn rate; `pointsFor()` computes points for a spend |
| `LedgerEntry` | `domain` | Append-only points movement (`EARN`, `REDEEM`, `RELEASE`) with a unique idempotency key |
| `Redemption` | `domain` | Points held against one order; enforces lifecycle transitions |
| `RedemptionStatus` | `domain` | `RESERVED`, `CONFIRMED`, `RELEASED` and the legal moves between them |
| `LoyaltyEvent` | `domain` | Sealed interface of event records, one per Kafka topic |
| `LoyaltyException` | `domain` | Sealed hierarchy of business-rule violations |
| `MemberRepository`, `LedgerEntryRepository`, `RedemptionRepository` | `repository` | Spring Data JPA access |
| `LoyaltyService` | `service` | Earn, reserve, confirm, release; writes the ledger and publishes events |
| `LoyaltyController` | `api` | REST endpoints |
| `LoyaltyDtos` | `api` | Request and response records |
| `ApiExceptionHandler` | `api` | Maps rule violations to `ProblemDetail` (400, 403, 404, 409, 422) |
| `MemberNotifier` | `integration` | Port to the CRM / messaging platform |
| `StubMemberNotifier` | `integration` | Deterministic in-memory notifier that logs and records messages |
| `LoyaltyEventListeners` | `integration` | `@EventListener` stand-ins for Kafka consumers (audit log, member notifications) |

## From example to production

| Here | In production |
|---|---|
| H2 in-memory database, `ddl-auto` | PostgreSQL (Amazon RDS or Aurora) with Flyway or Liquibase migrations; unique keys on `ledger_entry.idempotency_key` and `redemption.order_id` stay |
| Balance column updated with optimistic locking | Same pattern, or `SELECT ... FOR UPDATE` on the member row for hot accounts; nightly reconciliation of balance vs `SUM(ledger_entry.points)` |
| `ApplicationEventPublisher` + `@EventListener` | Apache Kafka (for example Amazon MSK) via a transactional outbox, keyed by `memberId` so one member's events stay ordered; consumers dedupe on event id |
| `StubMemberNotifier` | An adapter to the CRM or messaging platform (email, SMS, app push) that honours marketing consent |
| Earn called directly over HTTP | Earn driven by an `order.completed` event from the order or POS system, plus reversals on `order.returned` |
| No expiry, tier qualification or partner earn | Scheduled jobs for points expiry and tier re-qualification; partner and promotion rules from a rules/campaign service |
| Points as a plain integer | Points carried as a liability on the balance sheet; finance needs the ledger for breakage and revenue-deferral reporting |
| Single process | Containers on Amazon EKS, provisioned with Terraform, traced with OpenTelemetry and monitored in Amazon CloudWatch |
