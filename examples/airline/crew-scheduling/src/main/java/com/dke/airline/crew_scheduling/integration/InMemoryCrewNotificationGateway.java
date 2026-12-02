package com.dke.airline.crew_scheduling.integration;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Deterministic stand-in: logs and keeps every notification in memory so tests can inspect it. */
@Component
public class InMemoryCrewNotificationGateway implements CrewNotificationGateway {

    private static final Logger log = LoggerFactory.getLogger(InMemoryCrewNotificationGateway.class);
    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    public void notify(String crewId, String message) {
        String line = crewId + ": " + message;
        sent.add(line);
        log.info("crew notification -> {}", line);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
