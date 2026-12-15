package com.dke.telecom.service_assurance_and_outage_management.domain;

import java.time.Instant;

/** Domain events; each record names the Kafka topic it stands in for. */
public final class IncidentEvents {

    private IncidentEvents() {
    }

    /** Topic: outage.incident.opened */
    public record IncidentOpened(Long incidentId, String siteId, Priority priority,
                                 int impactedSubscribers, Instant detectedAt) {
    }

    /** Topic: outage.incident.updated (reason: CORRELATED, REOPENED or ACKNOWLEDGED) */
    public record IncidentUpdated(Long incidentId, String reason, IncidentStatus status,
                                  Priority priority, int alarmCount) {
    }

    /** Topic: outage.incident.restored */
    public record IncidentRestored(Long incidentId, String siteId, String rootCauseCode,
                                   int impactedSubscribers, Instant restoredAt) {
    }

    /** Topic: outage.incident.closed */
    public record IncidentClosed(Long incidentId, Instant detectedAt, Instant restoredAt) {
    }
}
