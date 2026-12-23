package com.dke.insurance.claims_fraud_detection.integration;

/** Port to the claims payment system. Both calls must be safe to repeat. */
public interface PaymentHoldGateway {

    void hold(String claimNumber);

    void release(String claimNumber);
}
