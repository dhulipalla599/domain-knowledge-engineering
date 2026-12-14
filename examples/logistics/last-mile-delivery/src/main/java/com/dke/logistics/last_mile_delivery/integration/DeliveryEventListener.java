package com.dke.logistics.last_mile_delivery.integration;

import com.dke.logistics.last_mile_delivery.domain.DeliveryEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stands in for the Kafka consumers of the delivery.* topics (customer comms, depot returns). */
@Component
public class DeliveryEventListener {

    private static final Logger log = LoggerFactory.getLogger(DeliveryEventListener.class);
    private final CustomerNotifier notifier;

    public DeliveryEventListener(CustomerNotifier notifier) {
        this.notifier = notifier;
    }

    @EventListener
    public void on(DeliveryEvents.OutForDelivery e) {
        notifier.notify(e.trackingNumber(), "Your parcel is out for delivery today (attempt " + e.attemptNumber() + ")");
    }

    @EventListener
    public void on(DeliveryEvents.Delivered e) {
        notifier.notify(e.trackingNumber(), "Delivered (" + e.proofType() + ")");
    }

    @EventListener
    public void on(DeliveryEvents.AttemptFailed e) {
        notifier.notify(e.trackingNumber(), "We missed you (" + e.reason() + "), attempt "
                + e.attempts() + " of " + e.maxAttempts());
    }

    @EventListener
    public void on(DeliveryEvents.ReturnedToDepot e) {
        log.info("delivery.returned-to-depot {} reason={}", e.deliveryId(), e.lastReason());
        notifier.notify(e.trackingNumber(), "Returned to the delivery station, contact us to rebook or collect");
    }
}
