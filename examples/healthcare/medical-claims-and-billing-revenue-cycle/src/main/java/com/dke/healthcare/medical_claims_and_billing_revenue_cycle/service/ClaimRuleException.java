package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.service;

/** A claim or remittance breaks a billing rule; mapped to HTTP 422. */
public class ClaimRuleException extends RuntimeException {

    public ClaimRuleException(String message) {
        super(message);
    }
}
