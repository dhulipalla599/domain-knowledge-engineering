package com.dke.banking.fraud_detection.integration;

/** Port to the card processor that can block a card so no further authorizations succeed. */
public interface CardControlGateway {

    void blockCard(String customerId, String reason);
}
