package com.dke.ai_engineering.llm_evaluation_and_guardrails.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Domain events. Each record is named after the Kafka topic it would be published to in production. */
public final class GuardrailEvents {

    private GuardrailEvents() {
    }

    /** Topic llm.guardrail.blocked. Carries violation codes only, never the raw prompt (it may hold PII). */
    public record GuardrailBlocked(String promptVersion, String stage, List<Violation> violations, Instant occurredAt) {
    }

    /** Topic llm.evaluation.completed. */
    public record EvaluationCompleted(UUID runId, String promptVersion, RunStatus status, BigDecimal passRate,
                                      int safetyFailures, Instant occurredAt) {
    }

    /** Topic llm.prompt.promoted. */
    public record PromptVersionPromoted(UUID runId, String promptVersion, Instant occurredAt) {
    }
}
