package com.dke.airline.crew_scheduling.integration;

import com.dke.airline.crew_scheduling.domain.CrewEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for Kafka consumers of the crew.assignment.* topics. */
@Component
public class CrewEventListener {

    private static final Logger log = LoggerFactory.getLogger(CrewEventListener.class);
    private final CrewNotificationGateway notifications;

    public CrewEventListener(CrewNotificationGateway notifications) {
        this.notifications = notifications;
    }

    @EventListener
    public void on(CrewEvents.AssignmentProposed e) {
        log.info("[crew.assignment.proposed] {} -> {}", e.crewId(), e.pairingCode());
    }

    @EventListener
    public void on(CrewEvents.AssignmentPublished e) {
        notifications.notify(e.crewId(), "New duty " + e.pairingCode() + " published; please acknowledge");
    }

    @EventListener
    public void on(CrewEvents.AssignmentAcknowledged e) {
        log.info("[crew.assignment.acknowledged] {} acknowledged {}", e.crewId(), e.pairingCode());
    }

    @EventListener
    public void on(CrewEvents.AssignmentRemoved e) {
        notifications.notify(e.crewId(), "Duty " + e.pairingCode() + " removed: " + e.reason());
    }
}
