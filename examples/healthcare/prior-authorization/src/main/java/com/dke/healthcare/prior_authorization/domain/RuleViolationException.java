package com.dke.healthcare.prior_authorization.domain;

import org.springframework.http.HttpStatus;

/** A business rule was broken. Carries a stable code and the HTTP status the API should return. */
public class RuleViolationException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    private RuleViolationException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static RuleViolationException unprocessable(String code, String message) {
        return new RuleViolationException(HttpStatus.UNPROCESSABLE_ENTITY, code, message);
    }

    public static RuleViolationException conflict(String code, String message) {
        return new RuleViolationException(HttpStatus.CONFLICT, code, message);
    }

    public static RuleViolationException notFound(String code, String message) {
        return new RuleViolationException(HttpStatus.NOT_FOUND, code, message);
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }
}
