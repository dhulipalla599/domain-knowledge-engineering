package com.dke.airline.irregular_operations_irops_and_rebooking.domain;

import java.time.Instant;

/** Domain events. Each record is named after the Apache Kafka topic it would be published to. */
public final class IropsEvents {

    private IropsEvents() {
    }

    /** Topic irops.flight-disrupted */
    public record FlightDisrupted(String flightNumber, DisruptionType type, int delayMinutes,
                                  String reason, Instant occurredAt) {
    }

    /** Topic irops.passenger-protected */
    public record PassengerProtected(long caseId, String recordLocator, String originalFlight,
                                     String protectedFlight, Instant occurredAt) {
    }

    /** Topic irops.rebooking-confirmed */
    public record RebookingConfirmed(long caseId, String recordLocator, String newFlight,
                                     String ticketNumber, Instant occurredAt) {
    }

    /** Topic irops.refund-requested */
    public record RefundRequested(long caseId, String recordLocator, String ticketNumber, Instant occurredAt) {
    }
}
