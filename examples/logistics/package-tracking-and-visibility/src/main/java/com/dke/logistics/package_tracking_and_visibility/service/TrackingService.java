package com.dke.logistics.package_tracking_and_visibility.service;

import com.dke.logistics.package_tracking_and_visibility.domain.Parcel;
import com.dke.logistics.package_tracking_and_visibility.domain.ParcelStatus;
import com.dke.logistics.package_tracking_and_visibility.domain.ParcelStatusChanged;
import com.dke.logistics.package_tracking_and_visibility.domain.ScanRecorded;
import com.dke.logistics.package_tracking_and_visibility.domain.ScanType;
import com.dke.logistics.package_tracking_and_visibility.domain.TrackingEvent;
import com.dke.logistics.package_tracking_and_visibility.repository.ParcelRepository;
import com.dke.logistics.package_tracking_and_visibility.repository.TrackingEventRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrackingService {

    static final Duration MAX_CLOCK_SKEW = Duration.ofMinutes(5);

    private final ParcelRepository parcels;
    private final TrackingEventRepository events;
    private final ApplicationEventPublisher publisher;
    private final Clock clock;

    public TrackingService(ParcelRepository parcels, TrackingEventRepository events,
                           ApplicationEventPublisher publisher, Clock clock) {
        this.parcels = parcels;
        this.events = events;
        this.publisher = publisher;
        this.clock = clock;
    }

    /** Ingests one carrier scan: idempotent, tolerant of late arrivals, strict about illegal moves. */
    @Transactional
    public ScanResult recordScan(String eventId, String trackingNumber, ScanType scanType,
                                 String location, Instant occurredAt) {
        Instant now = clock.instant();
        if (occurredAt.isAfter(now.plus(MAX_CLOCK_SKEW))) {
            throw new TrackingRuleException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Scan %s is dated %s, which is in the future".formatted(eventId, occurredAt));
        }
        Parcel parcel = parcels.findById(trackingNumber).orElseThrow(() -> new TrackingRuleException(
                HttpStatus.NOT_FOUND, "Unknown tracking number " + trackingNumber));
        if (events.existsByEventId(eventId)) {
            return new ScanResult(eventId, trackingNumber, ScanResult.Outcome.DUPLICATE, parcel.getStatus());
        }

        boolean late = parcel.isLateArrival(occurredAt);
        ParcelStatus previous = parcel.getStatus();
        if (!late) {
            parcel.applyScan(scanType, occurredAt); // throws IllegalStateException on an illegal move
        }
        events.save(new TrackingEvent(eventId, trackingNumber, scanType, location, occurredAt, now, late));

        publisher.publishEvent(new ScanRecorded(eventId, trackingNumber, scanType, location, occurredAt, late));
        if (parcel.getStatus() != previous) {
            publisher.publishEvent(new ParcelStatusChanged(
                    trackingNumber, previous, parcel.getStatus(), eventId, occurredAt));
        }
        return new ScanResult(eventId, trackingNumber,
                late ? ScanResult.Outcome.LATE_ARRIVAL : ScanResult.Outcome.APPLIED, parcel.getStatus());
    }

    @Transactional(readOnly = true)
    public Parcel getParcel(String trackingNumber) {
        return parcels.findById(trackingNumber).orElseThrow(() -> new TrackingRuleException(
                HttpStatus.NOT_FOUND, "Unknown tracking number " + trackingNumber));
    }

    @Transactional(readOnly = true)
    public List<TrackingEvent> timeline(String trackingNumber) {
        return events.findByTrackingNumberOrderByOccurredAtAsc(trackingNumber);
    }
}
