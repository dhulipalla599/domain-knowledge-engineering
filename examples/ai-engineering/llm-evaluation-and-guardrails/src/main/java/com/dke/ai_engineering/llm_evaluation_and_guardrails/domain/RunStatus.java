package com.dke.ai_engineering.llm_evaluation_and_guardrails.domain;

import java.util.Set;

/** Lifecycle of an evaluation run. Only a PASSED run can be promoted to production. */
public enum RunStatus {
    RUNNING,
    PASSED,
    FAILED,
    PROMOTED;

    public boolean canMoveTo(RunStatus next) {
        return switch (this) {
            case RUNNING -> Set.of(PASSED, FAILED).contains(next);
            case PASSED -> next == PROMOTED;
            case FAILED, PROMOTED -> false;
        };
    }
}
