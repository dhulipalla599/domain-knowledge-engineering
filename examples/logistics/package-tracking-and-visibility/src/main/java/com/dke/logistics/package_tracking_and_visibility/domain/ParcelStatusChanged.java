package com.dke.logistics.package_tracking_and_visibility.domain;

import java.time.Instant;

/** Stand-in for the Kafka topic tracking.parcel-status-changed. */
public record ParcelStatusChanged(String trackingNumber, ParcelStatus previousStatus,
                                  ParcelStatus newStatus, String causedByEventId, Instant occurredAt) {
}
