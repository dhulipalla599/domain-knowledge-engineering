package com.dke.airline.irregular_operations_irops_and_rebooking.integration;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.IropsEvents.FlightDisrupted;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.IropsEvents.PassengerProtected;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.IropsEvents.RebookingConfirmed;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.IropsEvents.RefundRequested;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for Kafka consumers of the irops.* topics: turns events into passenger notifications. */
@Component
public class IropsEventListener {

    private static final Logger log = LoggerFactory.getLogger(IropsEventListener.class);
    private final NotificationGateway notifications;

    public IropsEventListener(NotificationGateway notifications) {
        this.notifications = notifications;
    }

    @EventListener
    public void onFlightDisrupted(FlightDisrupted e) {
        log.info("irops.flight-disrupted {} {} delay={}m reason={}", e.flightNumber(), e.type(), e.delayMinutes(), e.reason());
    }

    @EventListener
    public void onPassengerProtected(PassengerProtected e) {
        notifications.send(e.recordLocator(), "Flight " + e.originalFlight() + " is disrupted. We are holding a seat for you on "
                + e.protectedFlight() + ". Accept it or choose a refund.");
    }

    @EventListener
    public void onRebookingConfirmed(RebookingConfirmed e) {
        notifications.send(e.recordLocator(), "You are confirmed on " + e.newFlight() + ", ticket " + e.ticketNumber() + ".");
    }

    @EventListener
    public void onRefundRequested(RefundRequested e) {
        notifications.send(e.recordLocator(), "Your refund for ticket " + e.ticketNumber() + " has been requested.");
    }
}
