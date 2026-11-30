package com.dke.logistics.package_tracking_and_visibility.service;

import com.dke.logistics.package_tracking_and_visibility.domain.ParcelStatus;

/** What happened to one incoming scan. */
public record ScanResult(String eventId, String trackingNumber, Outcome outcome, ParcelStatus status) {

    public enum Outcome { APPLIED, LATE_ARRIVAL, DUPLICATE }
}
