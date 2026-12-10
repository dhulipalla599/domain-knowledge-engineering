package com.dke.capital_markets.portfolio_accounting_and_positions.service;

/** A business rule rejected the request. Mapped to HTTP 422 with the rule code. */
public class RuleViolationException extends RuntimeException {

    private final String rule;

    public RuleViolationException(String rule, String message) {
        super(message);
        this.rule = rule;
    }

    public String getRule() {
        return rule;
    }
}
