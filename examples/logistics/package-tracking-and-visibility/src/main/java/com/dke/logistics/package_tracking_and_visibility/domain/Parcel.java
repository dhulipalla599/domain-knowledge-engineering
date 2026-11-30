package com.dke.logistics.package_tracking_and_visibility.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;

/** A parcel as the customer sees it: current status plus the facts needed to explain it. */
@Entity
public class Parcel {

    public static final int MAX_DELIVERY_ATTEMPTS = 3;

    @Id
    private String trackingNumber;
    private String shipperName;
    private String destinationCity;
    private String destinationPostcode;
    private LocalDate promisedDate;
    @Enumerated(EnumType.STRING)
    private ParcelStatus status;
    private int failedAttempts;
    private Instant lastScanAt;
    @Version
    private long version;

    protected Parcel() {
    }

    public Parcel(String trackingNumber, String shipperName, String destinationCity,
                  String destinationPostcode, LocalDate promisedDate) {
        this.trackingNumber = trackingNumber;
        this.shipperName = shipperName;
        this.destinationCity = destinationCity;
        this.destinationPostcode = destinationPostcode;
        this.promisedDate = promisedDate;
        this.status = ParcelStatus.LABEL_CREATED;
    }

    /** True when a scan is older than the newest one already applied (it only joins the history). */
    public boolean isLateArrival(Instant occurredAt) {
        return lastScanAt != null && occurredAt.isBefore(lastScanAt);
    }

    /** Applies an in-order scan and returns the new status; rejects illegal transitions. */
    public ParcelStatus applyScan(ScanType scan, Instant occurredAt) {
        ParcelStatus next = scan.impliedStatus();
        if (scan == ScanType.DELIVERY_FAILED && failedAttempts + 1 >= MAX_DELIVERY_ATTEMPTS) {
            next = ParcelStatus.RETURN_TO_SENDER;
        }
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(
                    "Parcel %s cannot move from %s to %s".formatted(trackingNumber, status, next));
        }
        if (scan == ScanType.DELIVERY_FAILED) {
            failedAttempts++;
        }
        status = next;
        lastScanAt = occurredAt;
        return status;
    }

    public String getTrackingNumber() { return trackingNumber; }
    public String getShipperName() { return shipperName; }
    public String getDestinationCity() { return destinationCity; }
    public String getDestinationPostcode() { return destinationPostcode; }
    public LocalDate getPromisedDate() { return promisedDate; }
    public ParcelStatus getStatus() { return status; }
    public int getFailedAttempts() { return failedAttempts; }
    public Instant getLastScanAt() { return lastScanAt; }
}
