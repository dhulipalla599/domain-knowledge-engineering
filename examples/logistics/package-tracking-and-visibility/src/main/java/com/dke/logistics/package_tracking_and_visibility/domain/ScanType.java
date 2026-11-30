package com.dke.logistics.package_tracking_and_visibility.domain;

/** Physical scan codes sent by the carrier network, and the status each one implies. */
public enum ScanType {
    PICKED_UP(ParcelStatus.IN_TRANSIT),
    ARRIVED_AT_HUB(ParcelStatus.IN_TRANSIT),
    DEPARTED_HUB(ParcelStatus.IN_TRANSIT),
    OUT_FOR_DELIVERY(ParcelStatus.OUT_FOR_DELIVERY),
    DELIVERY_FAILED(ParcelStatus.DELIVERY_ATTEMPTED),
    DELIVERED(ParcelStatus.DELIVERED),
    EXCEPTION(ParcelStatus.EXCEPTION);

    private final ParcelStatus impliedStatus;

    ScanType(ParcelStatus impliedStatus) {
        this.impliedStatus = impliedStatus;
    }

    public ParcelStatus impliedStatus() {
        return impliedStatus;
    }
}
