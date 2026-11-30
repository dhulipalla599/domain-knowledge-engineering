package com.dke.logistics.package_tracking_and_visibility.api;

import com.dke.logistics.package_tracking_and_visibility.domain.Parcel;
import com.dke.logistics.package_tracking_and_visibility.domain.ParcelStatus;
import com.dke.logistics.package_tracking_and_visibility.domain.ScanType;
import com.dke.logistics.package_tracking_and_visibility.domain.TrackingEvent;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Customer-safe tracking page: no recipient name or full address. */
public record ParcelView(String trackingNumber, String shipperName, String destinationCity,
                         ParcelStatus status, LocalDate promisedDate, int failedAttempts,
                         List<Milestone> timeline) {

    public record Milestone(ScanType scanType, String location, Instant occurredAt) {
    }

    static ParcelView of(Parcel p, List<TrackingEvent> events) {
        return new ParcelView(p.getTrackingNumber(), p.getShipperName(), p.getDestinationCity(),
                p.getStatus(), p.getPromisedDate(), p.getFailedAttempts(),
                events.stream().map(e -> new Milestone(e.getScanType(), e.getLocation(), e.getOccurredAt())).toList());
    }
}
