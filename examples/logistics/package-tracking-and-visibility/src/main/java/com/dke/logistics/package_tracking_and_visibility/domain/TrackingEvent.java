package com.dke.logistics.package_tracking_and_visibility.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** One immutable scan from the carrier network. eventId is the carrier's id and is unique. */
@Entity
public class TrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String eventId;
    private String trackingNumber;
    @Enumerated(EnumType.STRING)
    private ScanType scanType;
    private String location;
    private Instant occurredAt;
    private Instant receivedAt;
    private boolean lateArrival;

    protected TrackingEvent() {
    }

    public TrackingEvent(String eventId, String trackingNumber, ScanType scanType, String location,
                         Instant occurredAt, Instant receivedAt, boolean lateArrival) {
        this.eventId = eventId;
        this.trackingNumber = trackingNumber;
        this.scanType = scanType;
        this.location = location;
        this.occurredAt = occurredAt;
        this.receivedAt = receivedAt;
        this.lateArrival = lateArrival;
    }

    public String getEventId() { return eventId; }
    public String getTrackingNumber() { return trackingNumber; }
    public ScanType getScanType() { return scanType; }
    public String getLocation() { return location; }
    public Instant getOccurredAt() { return occurredAt; }
    public Instant getReceivedAt() { return receivedAt; }
    public boolean isLateArrival() { return lateArrival; }
}
