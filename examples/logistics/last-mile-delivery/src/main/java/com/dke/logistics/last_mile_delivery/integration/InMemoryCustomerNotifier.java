package com.dke.logistics.last_mile_delivery.integration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Deterministic stand-in for a real messaging provider: logs and remembers every message. */
@Component
public class InMemoryCustomerNotifier implements CustomerNotifier {

    private static final Logger log = LoggerFactory.getLogger(InMemoryCustomerNotifier.class);
    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    public void notify(String trackingNumber, String message) {
        String line = trackingNumber + ": " + message;
        sent.add(line);
        log.info("notify {}", line);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
