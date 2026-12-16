package com.dke.airline.irregular_operations_irops_and_rebooking.integration;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Keeps messages in memory and logs them, so tests and curl users can see what passengers would receive. */
@Component
public class InMemoryNotificationGateway implements NotificationGateway {

    private static final Logger log = LoggerFactory.getLogger(InMemoryNotificationGateway.class);
    private final List<String> messages = new CopyOnWriteArrayList<>();

    @Override
    public void send(String recordLocator, String message) {
        String line = recordLocator + ": " + message;
        messages.add(line);
        log.info("notify {}", line);
    }

    @Override
    public List<String> sent() {
        return List.copyOf(messages);
    }
}
