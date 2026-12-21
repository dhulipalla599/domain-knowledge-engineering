package com.dke.ai_engineering.llm_evaluation_and_guardrails.integration;

import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.GuardrailEvents.EvaluationCompleted;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.GuardrailEvents.GuardrailBlocked;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.GuardrailEvents.PromptVersionPromoted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Stand-ins for Kafka consumers of llm.guardrail.blocked, llm.evaluation.completed and llm.prompt.promoted. */
@Component
public class GuardrailEventListeners {

    private static final Logger log = LoggerFactory.getLogger(GuardrailEventListeners.class);

    /** Safety dashboard: blocked answers per violation code. */
    private final Map<String, AtomicLong> blockedByViolation = new ConcurrentHashMap<>();

    @EventListener
    public void onGuardrailBlocked(GuardrailBlocked event) {
        event.violations().forEach(v ->
                blockedByViolation.computeIfAbsent(v.name(), k -> new AtomicLong()).incrementAndGet());
        log.warn("llm.guardrail.blocked promptVersion={} stage={} violations={}",
                event.promptVersion(), event.stage(), event.violations());
    }

    @EventListener
    public void onEvaluationCompleted(EvaluationCompleted event) {
        log.info("llm.evaluation.completed run={} promptVersion={} status={} passRate={} safetyFailures={}",
                event.runId(), event.promptVersion(), event.status(), event.passRate(), event.safetyFailures());
    }

    @EventListener
    public void onPromptPromoted(PromptVersionPromoted event) {
        log.info("llm.prompt.promoted run={} promptVersion={} (production would update the prompt registry here)",
                event.runId(), event.promptVersion());
    }

    public long blockedCount(String violation) {
        AtomicLong count = blockedByViolation.get(violation);
        return count == null ? 0 : count.get();
    }
}
