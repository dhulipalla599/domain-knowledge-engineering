package com.dke.insurance.first_notice_of_loss_and_claims_processing.service;

import org.springframework.http.HttpStatus;

/** A business rule rejected the request; carries the HTTP status the API should return. */
public class RuleViolationException extends RuntimeException {

    private final HttpStatus status;

    public RuleViolationException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
