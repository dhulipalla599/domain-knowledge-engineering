package com.dke.telecom.service_assurance_and_outage_management.integration;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Records notifications instead of sending them; tests read {@link #sent()}. */
@Component
public class InMemoryNotificationGateway implements NotificationGateway {

    private static final Logger log = LoggerFactory.getLogger(InMemoryNotificationGateway.class);
    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    public void pageOnCall(Long incidentId, String message) {
        record("PAGE incident=" + incidentId + " " + message);
    }

    @Override
    public void notifyCustomers(String siteId, int subscribers, String message) {
        record("CUSTOMERS site=" + siteId + " count=" + subscribers + " " + message);
    }

    private void record(String line) {
        log.info(line);
        sent.add(line);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
