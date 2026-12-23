package com.dke.insurance.claims_fraud_detection.integration;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Keeps held claim numbers in a set, so repeated holds and releases are harmless. */
@Component
public class InMemoryPaymentHoldGateway implements PaymentHoldGateway {

    private final Set<String> held = ConcurrentHashMap.newKeySet();

    @Override
    public void hold(String claimNumber) {
        held.add(claimNumber);
    }

    @Override
    public void release(String claimNumber) {
        held.remove(claimNumber);
    }

    public boolean isHeld(String claimNumber) {
        return held.contains(claimNumber);
    }
}
