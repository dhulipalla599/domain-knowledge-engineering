package com.dke.healthcare.prior_authorization.integration;

import com.dke.healthcare.prior_authorization.domain.PriorAuthEvents.PriorAuthDecided;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Records notifications in memory so tests can assert on them. */
@Component
public class InMemoryProviderNotificationGateway implements ProviderNotificationGateway {

    private static final Logger log = LoggerFactory.getLogger(InMemoryProviderNotificationGateway.class);
    private final List<PriorAuthDecided> sent = new CopyOnWriteArrayList<>();

    @Override
    public void notifyDecision(PriorAuthDecided decision) {
        sent.add(decision);
        log.info("Notified provider {} : request {} is {}", decision.providerNpi(), decision.requestId(), decision.status());
    }

    public List<PriorAuthDecided> sent() {
        return List.copyOf(sent);
    }
}
