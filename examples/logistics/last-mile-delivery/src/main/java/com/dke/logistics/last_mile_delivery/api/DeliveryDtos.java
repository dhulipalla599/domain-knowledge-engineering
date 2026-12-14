package com.dke.logistics.last_mile_delivery.api;

import com.dke.logistics.last_mile_delivery.domain.Delivery;
import com.dke.logistics.last_mile_delivery.domain.DeliveryStatus;
import com.dke.logistics.last_mile_delivery.domain.FailureReason;
import com.dke.logistics.last_mile_delivery.domain.ProofOfDelivery;
import com.dke.logistics.last_mile_delivery.domain.ProofType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class DeliveryDtos {

    private DeliveryDtos() {
    }

    public record ProofOfDeliveryRequest(
            @NotBlank String driverId,
            @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
            @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
            @NotNull ProofType proofType,
            @NotBlank String proofReference,
            String receivedBy,
            boolean idChecked) {

        ProofOfDelivery toDomain() {
            return new ProofOfDelivery(driverId, latitude, longitude, proofType, proofReference, receivedBy, idChecked);
        }
    }

    public record FailedAttemptRequest(@NotBlank String driverId, @NotNull FailureReason reason) {
    }

    public record DeliveryResponse(String id, String trackingNumber, String routeId, String driverId,
                                   String recipientName, String addressLine, String postcode,
                                   DeliveryStatus status, int attempts, int maxAttempts,
                                   FailureReason lastFailureReason, ProofType proofType, Instant deliveredAt) {

        static DeliveryResponse from(Delivery d) {
            return new DeliveryResponse(d.getId(), d.getTrackingNumber(), d.getRouteId(), d.getDriverId(),
                    d.getRecipientName(), d.getAddressLine(), d.getPostcode(), d.getStatus(), d.getAttempts(),
                    d.getMaxAttempts(), d.getLastFailureReason(), d.getProofType(), d.getDeliveredAt());
        }
    }
}
