package com.dke.logistics.package_tracking_and_visibility.integration;

import com.dke.logistics.package_tracking_and_visibility.domain.ParcelStatusChanged;
import com.dke.logistics.package_tracking_and_visibility.domain.ScanRecorded;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for Kafka consumers of tracking.scan-recorded and tracking.parcel-status-changed. */
@Component
public class TrackingEventListener {

    private static final Logger log = LoggerFactory.getLogger(TrackingEventListener.class);
    private final CustomerNotifier notifier;

    public TrackingEventListener(CustomerNotifier notifier) {
        this.notifier = notifier;
    }

    @EventListener
    public void onScanRecorded(ScanRecorded event) {
        log.info("tracking.scan-recorded {} {} late={}", event.trackingNumber(), event.scanType(), event.lateArrival());
    }

    @EventListener
    public void onStatusChanged(ParcelStatusChanged event) {
        String message = switch (event.newStatus()) {
            case OUT_FOR_DELIVERY -> "Your parcel is out for delivery today.";
            case DELIVERED -> "Your parcel has been delivered.";
            case DELIVERY_ATTEMPTED -> "We missed you. We will try again on the next working day.";
            case EXCEPTION -> "Your parcel is delayed. We are looking into it.";
            case RETURN_TO_SENDER -> "We could not deliver your parcel and are returning it to the sender.";
            default -> null; // hub-to-hub moves are not worth a message
        };
        if (message != null) {
            notifier.notify(event.trackingNumber(), message);
        }
    }
}
