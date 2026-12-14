package com.dke.logistics.last_mile_delivery.service;

import com.dke.logistics.last_mile_delivery.domain.Delivery;
import com.dke.logistics.last_mile_delivery.domain.DeliveryRuleException;
import com.dke.logistics.last_mile_delivery.domain.ProofOfDelivery;
import com.dke.logistics.last_mile_delivery.domain.ProofType;

/** The rules a proof of delivery must pass before a parcel may be marked DELIVERED. Pure, no I/O. */
public final class ProofOfDeliveryPolicy {

    public static final double GEOFENCE_METERS = 150.0;
    private static final double EARTH_RADIUS_METERS = 6_371_000;

    private ProofOfDeliveryPolicy() {
    }

    /** Throws if the proof is not acceptable; returns the scan's distance from the address in meters. */
    public static double check(Delivery delivery, ProofOfDelivery pod) {
        if (!delivery.getDriverId().equals(pod.driverId())) {
            throw new DeliveryRuleException.WrongDriver(
                    "Driver " + pod.driverId() + " is not assigned to delivery " + delivery.getId());
        }
        double distance = distanceMeters(delivery.getLatitude(), delivery.getLongitude(),
                pod.latitude(), pod.longitude());
        if (distance > GEOFENCE_METERS) {
            throw new DeliveryRuleException.ProofRejected(String.format(
                    "Scan is %.0f m from the delivery address, limit is %.0f m", distance, GEOFENCE_METERS));
        }
        if (isBlank(pod.proofReference())) {
            throw new DeliveryRuleException.ProofRejected("A signature or photo reference is required");
        }
        if (pod.proofType() == ProofType.SAFE_PLACE && !delivery.isSafePlaceAllowed()) {
            throw new DeliveryRuleException.ProofRejected("Customer has not authorised a safe place");
        }
        if (delivery.isSignatureRequired()
                && (pod.proofType() != ProofType.SIGNATURE || isBlank(pod.receivedBy()))) {
            throw new DeliveryRuleException.ProofRejected("This parcel needs a signature and the recipient's name");
        }
        if (delivery.isAgeRestricted() && (pod.proofType() == ProofType.SAFE_PLACE || !pod.idChecked())) {
            throw new DeliveryRuleException.ProofRejected(
                    "Age-restricted parcel: hand to a person and check ID, never leave in a safe place");
        }
        return distance;
    }

    /** Haversine great-circle distance. */
    static double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
        return 2 * EARTH_RADIUS_METERS * Math.asin(Math.sqrt(a));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
