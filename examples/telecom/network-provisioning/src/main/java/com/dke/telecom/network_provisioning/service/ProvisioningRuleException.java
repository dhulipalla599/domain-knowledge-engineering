package com.dke.telecom.network_provisioning.service;

import org.springframework.http.HttpStatus;

/** A business rule rejected the request. Mapped to an RFC 9457 ProblemDetail by the API layer. */
public class ProvisioningRuleException extends RuntimeException {

    private final HttpStatus status;

    public ProvisioningRuleException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
