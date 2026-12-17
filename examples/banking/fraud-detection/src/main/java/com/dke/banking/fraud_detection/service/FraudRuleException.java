package com.dke.banking.fraud_detection.service;

import org.springframework.http.HttpStatus;

/** A business-rule violation that maps to a specific HTTP status. */
public class FraudRuleException extends RuntimeException {

    private final HttpStatus status;

    public FraudRuleException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
