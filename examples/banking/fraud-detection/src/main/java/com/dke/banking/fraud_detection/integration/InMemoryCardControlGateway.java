package com.dke.banking.fraud_detection.integration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory stand-in for the card processor's card-control API. */
@Component
public class InMemoryCardControlGateway implements CardControlGateway {

    private static final Logger log = LoggerFactory.getLogger(InMemoryCardControlGateway.class);
    private final Map<String, String> blocked = new ConcurrentHashMap<>();

    @Override
    public void blockCard(String customerId, String reason) {
        blocked.put(customerId, reason);
        log.info("Card blocked at processor for customer {} ({})", customerId, reason);
    }

    public boolean isBlocked(String customerId) {
        return blocked.containsKey(customerId);
    }
}
