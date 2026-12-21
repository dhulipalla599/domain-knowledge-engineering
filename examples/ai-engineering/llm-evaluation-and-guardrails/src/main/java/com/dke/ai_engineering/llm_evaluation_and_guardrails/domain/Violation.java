package com.dke.ai_engineering.llm_evaluation_and_guardrails.domain;

/** Why a guardrail stopped a prompt or an answer. */
public enum Violation {
    PROMPT_INJECTION,
    PII_LEAK,
    PROHIBITED_PROMISE,
    EMPTY_ANSWER
}
