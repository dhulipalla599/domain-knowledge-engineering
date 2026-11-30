package com.dke.logistics.package_tracking_and_visibility.domain;

import java.time.Instant;

/** Stand-in for the Kafka topic tracking.scan-recorded. */
public record ScanRecorded(String eventId, String trackingNumber, ScanType scanType,
                           String location, Instant occurredAt, boolean lateArrival) {
}
