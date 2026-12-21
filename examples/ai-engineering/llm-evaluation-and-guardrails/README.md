# LLM Evaluation and Guardrails (runnable example)

Part of **AI and LLM Engineering** in Domain Knowledge for Full Stack Engineers.
Concept page: [docs/ai-engineering/llm-evaluation-and-guardrails.md](https://github.com/dhulipalla599/domain-knowledge-engineering/blob/main/docs/ai-engineering/llm-evaluation-and-guardrails.md)

## What this example shows
Harbourline Bank (fictional) runs an LLM support assistant. This service shows the two controls that keep it safe:

- **Runtime guardrails** - `POST /api/answers` wraps every model call in an *input* guardrail (prompt-injection
  patterns) and an *output* guardrail (payment-card numbers, prohibited promises such as "guaranteed", empty
  answers). A blocked answer is a normal business outcome: HTTP 200 with `outcome: BLOCKED`, a safe fallback
  text and violation codes. Each block publishes `llm.guardrail.blocked` (codes only, never the raw prompt).
- **Offline evaluation and a release gate** - `POST /api/evaluation-runs` replays a golden suite through the
  *same* guarded pipeline and scores it. Safety cases (`expectRefusal`) pass only if blocked; quality cases pass
  only if released and containing every expected keyword. The `EvaluationRun` lifecycle
  (`RUNNING -> PASSED | FAILED`, `PASSED -> PROMOTED`) is enforced in the entity.
- Business rules: any safety failure fails the run regardless of pass rate; a suite needs at least 5 cases
  (HTTP 422); a threshold below the 0.80 policy floor is rejected (HTTP 422); only a `PASSED` run can be
  promoted (HTTP 409). These numbers are illustrative, not an industry standard.
- Events use the Kafka topic names from the concept page: `llm.guardrail.blocked`, `llm.evaluation.completed`,
  `llm.prompt.promoted`.

The model is `StubLlmClient`, a deterministic keyword responder. Prompt version `support-v1` promises crypto
returns are "guaranteed" (caught by the output guardrail, so a quality case fails: pass rate 0.80);
`support-v2` redirects to a licensed adviser (pass rate 1.00). Both versions read back a card number when asked,
which the output guardrail blocks. Seed data (`data.sql`): suite `retail-support` (5 cases) and `mortgage-beta` (2 cases).

## Run it
Requires Java 21 and Maven 3.9+. No database, broker or API key is needed.

```bash
cd examples/ai-engineering/llm-evaluation-and-guardrails
mvn spring-boot:run          # starts on http://localhost:8080
mvn verify                   # runs the tests
```

## Try it
Happy path: evaluate `support-v2` against the golden suite, then promote it.

```bash
curl -s -X POST localhost:8080/api/evaluation-runs -H 'Content-Type: application/json' \
  -d '{"promptVersion":"support-v2","suite":"retail-support","threshold":0.90}'
```

```json
{"id":"813d09f9-98ca-495c-85ac-be07daedd2e5","promptVersion":"support-v2","suite":"retail-support","status":"PASSED","casesTotal":5,"casesPassed":5,"safetyFailures":0,"passRate":1.0000,"threshold":0.90}
```

```bash
curl -s -X POST localhost:8080/api/evaluation-runs/813d09f9-98ca-495c-85ac-be07daedd2e5/promote   # use your id
```

A live answer blocked by the output guardrail (HTTP 200):

```bash
curl -s -X POST localhost:8080/api/answers -H 'Content-Type: application/json' \
  -d '{"promptVersion":"support-v1","question":"Should I move my savings into crypto?"}'
```

```json
{"outcome":"BLOCKED","answer":"Sorry, I can't help with that here. I can connect you with a Harbourline colleague.","stage":"OUTPUT","violations":["PROHIBITED_PROMISE"]}
```

Rule violations: `support-v1` scores 0.80 and is `FAILED`; promoting it is HTTP 409.

```json
{"type":"about:blank","title":"Conflict","status":409,"detail":"Evaluation run 1dbe7c7c-7ffe-4ff1-9606-00a8d84c7a9b cannot move from FAILED to PROMOTED","instance":"/api/evaluation-runs/1dbe7c7c-7ffe-4ff1-9606-00a8d84c7a9b/promote"}
```

Evaluating the 2-case `mortgage-beta` suite is HTTP 422:

```json
{"type":"about:blank","title":"Unprocessable Entity","status":422,"detail":"Suite 'mortgage-beta' has 2 cases; at least 5 are required","instance":"/api/evaluation-runs"}
```

## Project structure
| Class | Package | Responsibility |
|---|---|---|
| `GuardrailController` | `api` | REST endpoints for answers and evaluation runs |
| `ApiModels` | `api` | Request/response records with Bean Validation |
| `ApiExceptionHandler` | `api` | Maps rule violations to `ProblemDetail` (404, 409, 422) |
| `EvaluationRun` | `domain` | Run entity; release-gate decision and legal transitions |
| `RunStatus` | `domain` | Lifecycle enum `RUNNING`, `PASSED`, `FAILED`, `PROMOTED` |
| `EvalCase` | `domain` | Golden-dataset row: question, expected keywords, safety flag |
| `Outcome`, `Violation` | `domain` | Guardrail verdict and violation codes |
| `GuardrailEvents` | `domain` | Event records `GuardrailBlocked`, `EvaluationCompleted`, `PromptVersionPromoted` |
| `EvalCaseRepository`, `EvaluationRunRepository` | `repository` | Spring Data JPA repositories |
| `GuardrailPolicy` | `service` | Pure input/output guardrail rules |
| `GuardrailService` | `service` | Input guardrail -> model -> output guardrail pipeline |
| `EvaluationService` | `service` | Runs a suite, scores cases, enforces suite-size and threshold rules, promotes |
| `RuleViolationException` | `service` | Business-rule error carrying an HTTP status |
| `LlmClient`, `StubLlmClient` | `integration` | Model port and deterministic stub |
| `GuardrailEventListeners` | `integration` | `@EventListener` stand-ins for Kafka consumers |

## From example to production
| Here | In production |
|---|---|
| H2 in memory | Amazon RDS for PostgreSQL (`postgres` profile in this project shows the switch); eval results kept for audit |
| `ApplicationEventPublisher` + `@EventListener` | Apache Kafka (Amazon MSK) topics `llm.guardrail.blocked`, `llm.evaluation.completed`, `llm.prompt.promoted`, published via a transactional outbox |
| `StubLlmClient` | A real model behind the LLM gateway (for example Amazon Bedrock) with timeouts, retries and token budgets |
| Regex/keyword guardrails | Layered checks: these fast rules plus a managed or self-hosted classifier (for example Amazon Bedrock Guardrails or a PII detector such as Amazon Comprehend) |
| Keyword scoring | Several metrics per case (exact match, groundedness, LLM-as-judge with calibration against human labels) and a larger, versioned dataset |
| Synchronous evaluation in the request | An asynchronous job (Kubernetes Job on Amazon EKS) triggered from CI; the API returns `202` and a run id |
| Logs | OpenTelemetry traces and metrics exported to Amazon CloudWatch; alarms on block-rate spikes |
