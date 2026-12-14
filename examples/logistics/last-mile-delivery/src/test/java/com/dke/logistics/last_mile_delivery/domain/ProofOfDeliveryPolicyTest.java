package com.dke.logistics.last_mile_delivery.domain;

import com.dke.logistics.last_mile_delivery.service.ProofOfDeliveryPolicy;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProofOfDeliveryPolicyTest {

    private static Delivery delivery(boolean signature, boolean ageRestricted, boolean safePlace) {
        return new Delivery("D1", "T1", "R1", "DRV-1", "Ann", "1 High St", "AA1 1AA",
                52.95410, -1.15500, signature, ageRestricted, safePlace, 3);
    }

    private static ProofOfDelivery pod(double lat, double lon, ProofType type, String receivedBy, boolean id) {
        return new ProofOfDelivery("DRV-1", lat, lon, type, "img-1", receivedBy, id);
    }

    @Test
    void acceptsPhotoAtTheDoor() {
        double d = ProofOfDeliveryPolicy.check(delivery(false, false, false),
                pod(52.95420, -1.15510, ProofType.PHOTO, null, false));
        assertThat(d).isLessThan(ProofOfDeliveryPolicy.GEOFENCE_METERS);
    }

    @Test
    void rejectsScanOutsideGeofence() {
        // about 1.1 km north of the address
        assertThatThrownBy(() -> ProofOfDeliveryPolicy.check(delivery(false, false, false),
                pod(52.96410, -1.15500, ProofType.PHOTO, null, false)))
                .isInstanceOf(DeliveryRuleException.ProofRejected.class)
                .hasMessageContaining("limit is 150 m");
    }

    @Test
    void rejectsSafePlaceForAgeRestrictedParcel() {
        assertThatThrownBy(() -> ProofOfDeliveryPolicy.check(delivery(false, true, true),
                pod(52.95410, -1.15500, ProofType.SAFE_PLACE, null, false)))
                .isInstanceOf(DeliveryRuleException.ProofRejected.class)
                .hasMessageContaining("Age-restricted");
    }

    @Test
    void requiresSignatureWhenFlagged() {
        assertThatThrownBy(() -> ProofOfDeliveryPolicy.check(delivery(true, false, false),
                pod(52.95410, -1.15500, ProofType.PHOTO, "Ann", false)))
                .isInstanceOf(DeliveryRuleException.ProofRejected.class);
    }

    @Test
    void thirdFailedAttemptReturnsParcelToDepot() {
        Delivery d = delivery(false, false, false);
        for (int i = 0; i < 2; i++) {
            d.dispatch();
            d.recordFailedAttempt(FailureReason.NO_ONE_HOME);
            assertThat(d.getStatus()).isEqualTo(DeliveryStatus.ATTEMPTED);
        }
        d.dispatch();
        d.recordFailedAttempt(FailureReason.NO_ONE_HOME);
        assertThat(d.getStatus()).isEqualTo(DeliveryStatus.RETURNED_TO_DEPOT);
        assertThatThrownBy(d::dispatch).isInstanceOf(DeliveryRuleException.InvalidTransition.class);
    }
}
