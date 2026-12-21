package com.dke.ai_engineering.llm_evaluation_and_guardrails.service;

import org.springframework.http.HttpStatus;

/** A business-rule violation that maps to a specific HTTP status. */
public class RuleViolationException extends RuntimeException {

    private final HttpStatus status;

    public RuleViolationException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
