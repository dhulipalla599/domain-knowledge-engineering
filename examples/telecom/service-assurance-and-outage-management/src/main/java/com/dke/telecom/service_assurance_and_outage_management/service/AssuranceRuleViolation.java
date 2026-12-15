package com.dke.telecom.service_assurance_and_outage_management.service;

/** A business rule refused the request; {@code code} becomes the ProblemDetail title. */
public class AssuranceRuleViolation extends RuntimeException {

    private final String code;

    public AssuranceRuleViolation(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
