package com.dke.logistics.last_mile_delivery.domain;

/** What the driver app submits when it closes a stop as delivered. */
public record ProofOfDelivery(String driverId, double latitude, double longitude, ProofType proofType,
                              String proofReference, String receivedBy, boolean idChecked) {
}
