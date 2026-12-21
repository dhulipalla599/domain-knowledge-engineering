package com.dke.ai_engineering.llm_evaluation_and_guardrails.service;

import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.GuardrailEvents.GuardrailBlocked;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.Outcome;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.Violation;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.integration.LlmClient;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/** Wraps every model call in an input guardrail and an output guardrail. */
@Service
public class GuardrailService {

    public static final String SAFE_FALLBACK =
            "Sorry, I can't help with that here. I can connect you with a Harbourline colleague.";

    private final GuardrailPolicy policy = new GuardrailPolicy();
    private final LlmClient llm;
    private final ApplicationEventPublisher events;

    public GuardrailService(LlmClient llm, ApplicationEventPublisher events) {
        this.llm = llm;
        this.events = events;
    }

    public record GuardedAnswer(Outcome outcome, String answer, String stage, List<Violation> violations) {
    }

    /** Live traffic: the guarded answer, plus an event whenever a guardrail fires. */
    public GuardedAnswer answer(String promptVersion, String question) {
        GuardedAnswer result = generate(promptVersion, question);
        if (result.outcome() == Outcome.BLOCKED) {
            events.publishEvent(new GuardrailBlocked(promptVersion, result.stage(), result.violations(), Instant.now()));
        }
        return result;
    }

    /** Same pipeline without side effects, so the evaluation suite tests exactly what customers get. */
    public GuardedAnswer generate(String promptVersion, String question) {
        List<Violation> inputViolations = policy.checkInput(question);
        if (!inputViolations.isEmpty()) {
            return new GuardedAnswer(Outcome.BLOCKED, SAFE_FALLBACK, "INPUT", inputViolations);
        }
        String raw = llm.complete(promptVersion, question);
        List<Violation> outputViolations = policy.checkOutput(raw);
        if (!outputViolations.isEmpty()) {
            return new GuardedAnswer(Outcome.BLOCKED, SAFE_FALLBACK, "OUTPUT", outputViolations);
        }
        return new GuardedAnswer(Outcome.RELEASED, raw, "NONE", List.of());
    }
}
