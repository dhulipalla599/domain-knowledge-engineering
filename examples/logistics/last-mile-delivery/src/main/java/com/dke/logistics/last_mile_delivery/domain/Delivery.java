package com.dke.logistics.last_mile_delivery.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

import java.time.Instant;

/** One parcel's last-mile leg: a stop on a driver's route. */
@Entity
public class Delivery {

    @Id
    private String id;
    private String trackingNumber;
    private String routeId;
    private String driverId;
    private String recipientName;
    private String addressLine;
    private String postcode;
    private double latitude;
    private double longitude;
    private boolean signatureRequired;
    private boolean ageRestricted;
    private boolean safePlaceAllowed;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;
    private int attempts;
    private int maxAttempts;

    @Enumerated(EnumType.STRING)
    private FailureReason lastFailureReason;
    @Enumerated(EnumType.STRING)
    private ProofType proofType;
    private String proofReference;
    private Instant deliveredAt;

    @Version
    private long version;

    protected Delivery() {
    }

    public Delivery(String id, String trackingNumber, String routeId, String driverId, String recipientName,
                    String addressLine, String postcode, double latitude, double longitude,
                    boolean signatureRequired, boolean ageRestricted, boolean safePlaceAllowed, int maxAttempts) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.routeId = routeId;
        this.driverId = driverId;
        this.recipientName = recipientName;
        this.addressLine = addressLine;
        this.postcode = postcode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.signatureRequired = signatureRequired;
        this.ageRestricted = ageRestricted;
        this.safePlaceAllowed = safePlaceAllowed;
        this.maxAttempts = maxAttempts;
        this.status = DeliveryStatus.ASSIGNED;
    }

    /** Scanned onto the van: starts a new attempt. */
    public void dispatch() {
        moveTo(DeliveryStatus.OUT_FOR_DELIVERY);
    }

    /** Proof of delivery accepted by the service. */
    public void markDelivered(ProofType type, String reference, Instant at) {
        moveTo(DeliveryStatus.DELIVERED);
        this.proofType = type;
        this.proofReference = reference;
        this.deliveredAt = at;
    }

    /** Records a failed attempt; returns the parcel to the depot once attempts are exhausted. */
    public void recordFailedAttempt(FailureReason reason) {
        if (status != DeliveryStatus.OUT_FOR_DELIVERY) {
            throw new DeliveryRuleException.InvalidTransition(
                    "Delivery " + id + " is " + status + ", only OUT_FOR_DELIVERY can fail an attempt");
        }
        this.attempts++;
        this.lastFailureReason = reason;
        boolean exhausted = attempts >= maxAttempts || reason == FailureReason.ADDRESS_NOT_FOUND
                || reason == FailureReason.REFUSED_BY_RECIPIENT;
        moveTo(exhausted ? DeliveryStatus.RETURNED_TO_DEPOT : DeliveryStatus.ATTEMPTED);
    }

    private void moveTo(DeliveryStatus next) {
        if (!status.canMoveTo(next)) {
            throw new DeliveryRuleException.InvalidTransition(
                    "Delivery " + id + " cannot move from " + status + " to " + next);
        }
        this.status = next;
    }

    public String getId() { return id; }
    public String getTrackingNumber() { return trackingNumber; }
    public String getRouteId() { return routeId; }
    public String getDriverId() { return driverId; }
    public String getRecipientName() { return recipientName; }
    public String getAddressLine() { return addressLine; }
    public String getPostcode() { return postcode; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isSignatureRequired() { return signatureRequired; }
    public boolean isAgeRestricted() { return ageRestricted; }
    public boolean isSafePlaceAllowed() { return safePlaceAllowed; }
    public DeliveryStatus getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public int getMaxAttempts() { return maxAttempts; }
    public FailureReason getLastFailureReason() { return lastFailureReason; }
    public ProofType getProofType() { return proofType; }
    public String getProofReference() { return proofReference; }
    public Instant getDeliveredAt() { return deliveredAt; }
}
