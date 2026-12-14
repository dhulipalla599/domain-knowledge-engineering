package com.dke.logistics.last_mile_delivery.domain;

import java.util.Set;

/** Lifecycle of one parcel on its last-mile leg, from the delivery station to the door. */
public enum DeliveryStatus {
    ASSIGNED,           // sorted to a route and driver at the delivery station
    OUT_FOR_DELIVERY,   // scanned onto the van
    ATTEMPTED,          // a failed attempt, waiting for the next dispatch
    DELIVERED,          // proof of delivery captured (terminal)
    RETURNED_TO_DEPOT;  // attempts exhausted, back to the station (terminal)

    public Set<DeliveryStatus> allowedNext() {
        return switch (this) {
            case ASSIGNED, ATTEMPTED -> Set.of(OUT_FOR_DELIVERY);
            case OUT_FOR_DELIVERY -> Set.of(DELIVERED, ATTEMPTED, RETURNED_TO_DEPOT);
            case DELIVERED, RETURNED_TO_DEPOT -> Set.of();
        };
    }

    public boolean canMoveTo(DeliveryStatus next) {
        return allowedNext().contains(next);
    }
}
