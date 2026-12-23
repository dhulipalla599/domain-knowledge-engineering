package com.dke.insurance.claims_fraud_detection.domain;

import org.springframework.http.HttpStatus;

/** A business rule said no. The code is stable for clients; the message is for people. */
public class RuleViolationException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public RuleViolationException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
