package com.dke.logistics.package_tracking_and_visibility.domain;

import java.util.EnumSet;
import java.util.Set;

/** Customer-facing lifecycle of a parcel. Forward skips are allowed because carriers miss scans. */
public enum ParcelStatus {
    LABEL_CREATED,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERY_ATTEMPTED,
    EXCEPTION,
    DELIVERED,
    RETURN_TO_SENDER;

    public Set<ParcelStatus> allowedNext() {
        return switch (this) {
            case LABEL_CREATED -> EnumSet.of(IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, EXCEPTION);
            case IN_TRANSIT -> EnumSet.of(OUT_FOR_DELIVERY, DELIVERED, EXCEPTION);
            case OUT_FOR_DELIVERY -> EnumSet.of(IN_TRANSIT, DELIVERED, DELIVERY_ATTEMPTED, EXCEPTION, RETURN_TO_SENDER);
            case DELIVERY_ATTEMPTED -> EnumSet.of(IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, EXCEPTION, RETURN_TO_SENDER);
            case EXCEPTION -> EnumSet.of(IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, RETURN_TO_SENDER);
            case DELIVERED, RETURN_TO_SENDER -> EnumSet.noneOf(ParcelStatus.class);
        };
    }

    public boolean canMoveTo(ParcelStatus next) {
        return next == this && !isTerminal() || allowedNext().contains(next);
    }

    public boolean isTerminal() {
        return this == DELIVERED || this == RETURN_TO_SENDER;
    }
}
