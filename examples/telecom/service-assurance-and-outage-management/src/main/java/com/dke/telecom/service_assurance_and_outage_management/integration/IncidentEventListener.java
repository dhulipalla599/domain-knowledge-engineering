package com.dke.telecom.service_assurance_and_outage_management.integration;

import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentEvents.IncidentClosed;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentEvents.IncidentOpened;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentEvents.IncidentRestored;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentEvents.IncidentUpdated;
import com.dke.telecom.service_assurance_and_outage_management.domain.Priority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for Kafka consumers of the outage.incident.* topics. */
@Component
public class IncidentEventListener {

    private static final Logger log = LoggerFactory.getLogger(IncidentEventListener.class);
    private final NotificationGateway notifications;

    public IncidentEventListener(NotificationGateway notifications) {
        this.notifications = notifications;
    }

    @EventListener
    public void onOpened(IncidentOpened e) {
        if (e.priority() == Priority.P1) {
            notifications.pageOnCall(e.incidentId(), "P1 outage at " + e.siteId());
        }
        notifications.notifyCustomers(e.siteId(), e.impactedSubscribers(),
                "We are aware of a service issue in your area and are working on it.");
    }

    @EventListener
    public void onUpdated(IncidentUpdated e) {
        log.info("outage.incident.updated incident={} reason={} status={}", e.incidentId(), e.reason(), e.status());
    }

    @EventListener
    public void onRestored(IncidentRestored e) {
        notifications.notifyCustomers(e.siteId(), e.impactedSubscribers(), "Service in your area has been restored.");
    }

    @EventListener
    public void onClosed(IncidentClosed e) {
        log.info("outage.incident.closed incident={} detectedAt={} restoredAt={}",
                e.incidentId(), e.detectedAt(), e.restoredAt());
    }
}
