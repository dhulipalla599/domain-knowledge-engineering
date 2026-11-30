package com.dke.logistics.package_tracking_and_visibility.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ParcelTest {

    private static final Instant T0 = Instant.parse("2026-11-28T08:00:00Z");

    private static Parcel parcel() {
        return new Parcel("KP-TEST", "Fernhill Books", "York", "YO1 7HH", LocalDate.of(2026, 11, 30));
    }

    @Test
    void hubScansMoveParcelIntoTransitAndMissingScansAreTolerated() {
        Parcel p = parcel();
        assertThat(p.applyScan(ScanType.ARRIVED_AT_HUB, T0)).isEqualTo(ParcelStatus.IN_TRANSIT);
        assertThat(p.applyScan(ScanType.DELIVERED, T0.plusSeconds(3600))).isEqualTo(ParcelStatus.DELIVERED);
    }

    @Test
    void thirdFailedAttemptReturnsParcelToSender() {
        Parcel p = parcel();
        for (int i = 0; i < 2; i++) {
            p.applyScan(ScanType.OUT_FOR_DELIVERY, T0.plusSeconds(i * 100L));
            assertThat(p.applyScan(ScanType.DELIVERY_FAILED, T0.plusSeconds(i * 100L + 50)))
                    .isEqualTo(ParcelStatus.DELIVERY_ATTEMPTED);
        }
        p.applyScan(ScanType.OUT_FOR_DELIVERY, T0.plusSeconds(300));
        assertThat(p.applyScan(ScanType.DELIVERY_FAILED, T0.plusSeconds(350))).isEqualTo(ParcelStatus.RETURN_TO_SENDER);
        assertThat(p.getFailedAttempts()).isEqualTo(Parcel.MAX_DELIVERY_ATTEMPTS);
    }

    @Test
    void deliveredIsTerminal() {
        Parcel p = parcel();
        p.applyScan(ScanType.DELIVERED, T0);
        assertThatThrownBy(() -> p.applyScan(ScanType.OUT_FOR_DELIVERY, T0.plusSeconds(60)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot move from DELIVERED to OUT_FOR_DELIVERY");
    }

    @Test
    void failedDeliveryNeedsAnOutForDeliveryFirst() {
        assertThatThrownBy(() -> parcel().applyScan(ScanType.DELIVERY_FAILED, T0))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void olderScanIsALateArrival() {
        Parcel p = parcel();
        p.applyScan(ScanType.DEPARTED_HUB, T0);
        assertThat(p.isLateArrival(T0.minusSeconds(1))).isTrue();
        assertThat(p.isLateArrival(T0.plusSeconds(1))).isFalse();
    }
}
