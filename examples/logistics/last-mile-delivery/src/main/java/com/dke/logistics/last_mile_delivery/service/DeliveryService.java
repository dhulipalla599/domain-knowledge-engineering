package com.dke.logistics.last_mile_delivery.service;

import com.dke.logistics.last_mile_delivery.domain.Delivery;
import com.dke.logistics.last_mile_delivery.domain.DeliveryEvents;
import com.dke.logistics.last_mile_delivery.domain.DeliveryRuleException;
import com.dke.logistics.last_mile_delivery.domain.DeliveryStatus;
import com.dke.logistics.last_mile_delivery.domain.FailureReason;
import com.dke.logistics.last_mile_delivery.domain.ProofOfDelivery;
import com.dke.logistics.last_mile_delivery.repository.DeliveryRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveries;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public DeliveryService(DeliveryRepository deliveries, ApplicationEventPublisher events, Clock clock) {
        this.deliveries = deliveries;
        this.events = events;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Delivery get(String id) {
        return deliveries.findById(id).orElseThrow(() -> new DeliveryRuleException.NotFound(id));
    }

    @Transactional(readOnly = true)
    public List<Delivery> route(String routeId) {
        return deliveries.findByRouteIdOrderById(routeId);
    }

    @Transactional
    public Delivery dispatch(String id) {
        Delivery delivery = get(id);
        delivery.dispatch();
        events.publishEvent(new DeliveryEvents.OutForDelivery(delivery.getId(), delivery.getTrackingNumber(),
                delivery.getRouteId(), delivery.getAttempts() + 1, Instant.now(clock)));
        return delivery;
    }

    /** Key business rule: a parcel is DELIVERED only with valid proof captured at the door. */
    @Transactional
    public Delivery confirmDelivery(String id, ProofOfDelivery pod) {
        Delivery delivery = get(id);
        if (delivery.getStatus() == DeliveryStatus.DELIVERED
                && pod.proofReference().equals(delivery.getProofReference())) {
            return delivery; // driver app retried after a timeout: same proof, same answer
        }
        if (delivery.getStatus() != DeliveryStatus.OUT_FOR_DELIVERY) {
            throw new DeliveryRuleException.InvalidTransition(
                    "Delivery " + id + " is " + delivery.getStatus() + ", not OUT_FOR_DELIVERY");
        }
        double distance = ProofOfDeliveryPolicy.check(delivery, pod);
        Instant now = Instant.now(clock);
        delivery.markDelivered(pod.proofType(), pod.proofReference(), now);
        events.publishEvent(new DeliveryEvents.Delivered(delivery.getId(), delivery.getTrackingNumber(),
                pod.proofType(), Math.round(distance * 10) / 10.0, now));
        return delivery;
    }

    @Transactional
    public Delivery recordFailedAttempt(String id, String driverId, FailureReason reason) {
        Delivery delivery = get(id);
        if (!delivery.getDriverId().equals(driverId)) {
            throw new DeliveryRuleException.WrongDriver(
                    "Driver " + driverId + " is not assigned to delivery " + id);
        }
        delivery.recordFailedAttempt(reason);
        Instant now = Instant.now(clock);
        events.publishEvent(new DeliveryEvents.AttemptFailed(delivery.getId(), delivery.getTrackingNumber(),
                reason, delivery.getAttempts(), delivery.getMaxAttempts(), now));
        if (delivery.getStatus() == DeliveryStatus.RETURNED_TO_DEPOT) {
            events.publishEvent(new DeliveryEvents.ReturnedToDepot(delivery.getId(),
                    delivery.getTrackingNumber(), reason, now));
        }
        return delivery;
    }
}
