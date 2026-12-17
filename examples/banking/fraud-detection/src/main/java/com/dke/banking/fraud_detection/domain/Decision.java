package com.dke.banking.fraud_detection.domain;

/** Real-time answer returned to the payment flow. */
public enum Decision {
    /** Let the payment through. */
    ALLOW,
    /** Hold the payment and ask an analyst (or the customer, via step-up) to confirm. */
    REVIEW,
    /** Decline the payment now and open a case. */
    BLOCK
}
