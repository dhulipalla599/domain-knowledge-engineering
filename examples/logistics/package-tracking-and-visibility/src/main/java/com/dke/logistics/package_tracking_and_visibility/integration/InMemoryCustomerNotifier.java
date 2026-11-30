package com.dke.logistics.package_tracking_and_visibility.integration;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Deterministic stub: logs and remembers every notification instead of sending it. */
@Component
public class InMemoryCustomerNotifier implements CustomerNotifier {

    private static final Logger log = LoggerFactory.getLogger(InMemoryCustomerNotifier.class);
    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    public void notify(String trackingNumber, String message) {
        String line = trackingNumber + ": " + message;
        sent.add(line);
        log.info("NOTIFY {}", line);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
