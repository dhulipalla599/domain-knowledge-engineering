package com.dke.logistics.package_tracking_and_visibility.service;

import org.springframework.http.HttpStatus;

/** A business-rule violation that maps to a specific HTTP status. */
public class TrackingRuleException extends RuntimeException {

    private final HttpStatus status;

    public TrackingRuleException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
