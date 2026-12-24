package com.dke.capital_markets.market_data_distribution.service;

import org.springframework.http.HttpStatus;

/** A business rule rejected the request; carries a stable rule code and the HTTP status to return. */
public class RuleViolationException extends RuntimeException {

    private final String rule;
    private final HttpStatus status;

    public RuleViolationException(String rule, HttpStatus status, String message) {
        super(message);
        this.rule = rule;
        this.status = status;
    }

    public String getRule() {
        return rule;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
