package com.dke.logistics.last_mile_delivery.domain;

import java.time.Instant;

/** Domain events. Each record stands in for an Apache Kafka topic of the same name. */
public final class DeliveryEvents {

    private DeliveryEvents() {
    }

    /** Topic: delivery.out-for-delivery */
    public record OutForDelivery(String deliveryId, String trackingNumber, String routeId,
                                 int attemptNumber, Instant at) {
    }

    /** Topic: delivery.completed */
    public record Delivered(String deliveryId, String trackingNumber, ProofType proofType,
                            double distanceMeters, Instant at) {
    }

    /** Topic: delivery.attempt-failed */
    public record AttemptFailed(String deliveryId, String trackingNumber, FailureReason reason,
                                int attempts, int maxAttempts, Instant at) {
    }

    /** Topic: delivery.returned-to-depot */
    public record ReturnedToDepot(String deliveryId, String trackingNumber, FailureReason lastReason,
                                  Instant at) {
    }
}
