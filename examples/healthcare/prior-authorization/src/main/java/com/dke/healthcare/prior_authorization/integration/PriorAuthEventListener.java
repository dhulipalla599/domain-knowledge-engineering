package com.dke.healthcare.prior_authorization.integration;

import com.dke.healthcare.prior_authorization.domain.PriorAuthEvents;
import com.dke.healthcare.prior_authorization.domain.PriorAuthEvents.PriorAuthDecided;
import com.dke.healthcare.prior_authorization.domain.PriorAuthEvents.PriorAuthSubmitted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for the Kafka consumers of prior-auth.submitted and prior-auth.decided. */
@Component
public class PriorAuthEventListener {

    private static final Logger log = LoggerFactory.getLogger(PriorAuthEventListener.class);
    private final ProviderNotificationGateway notifications;

    public PriorAuthEventListener(ProviderNotificationGateway notifications) {
        this.notifications = notifications;
    }

    @EventListener
    public void onSubmitted(PriorAuthSubmitted event) {
        log.info("[{}] request {} for {} due by {}", PriorAuthEvents.SUBMITTED_TOPIC,
                event.requestId(), event.serviceCode(), event.decisionDueAt());
    }

    @EventListener
    public void onDecided(PriorAuthDecided event) {
        log.info("[{}] request {} -> {}", PriorAuthEvents.DECIDED_TOPIC, event.requestId(), event.status());
        notifications.notifyDecision(event);
    }
}
