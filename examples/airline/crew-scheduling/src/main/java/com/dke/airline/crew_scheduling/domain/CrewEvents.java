package com.dke.airline.crew_scheduling.domain;

import java.time.Instant;
import java.util.UUID;

/** Domain events. Each record is named after the Kafka topic it would be published to in production. */
public final class CrewEvents {

    private CrewEvents() {
    }

    /** Topic: crew.assignment.proposed */
    public record AssignmentProposed(UUID assignmentId, String crewId, String pairingCode, Instant occurredAt) {
    }

    /** Topic: crew.assignment.published */
    public record AssignmentPublished(UUID assignmentId, String crewId, String pairingCode, Instant occurredAt) {
    }

    /** Topic: crew.assignment.acknowledged */
    public record AssignmentAcknowledged(UUID assignmentId, String crewId, String pairingCode, Instant occurredAt) {
    }

    /** Topic: crew.assignment.removed */
    public record AssignmentRemoved(UUID assignmentId, String crewId, String pairingCode, String reason, Instant occurredAt) {
    }
}
