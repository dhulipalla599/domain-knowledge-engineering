package com.dke.ai_engineering.llm_evaluation_and_guardrails.domain;

/** What the customer sees: the model's answer, or a safe refusal. */
public enum Outcome {
    RELEASED,
    BLOCKED
}
