package com.dke.airline.irregular_operations_irops_and_rebooking.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.DisruptionType;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.Flight;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RebookingPolicyTest {

    private final Instant now = Instant.parse("2027-03-01T08:00:00Z");
    private final Flight original = new Flight(1L, "BF210", "LHR", "JFK", now.plus(Duration.ofHours(6)), 0);

    @Test
    void laterFlightOnSameRouteWithSeatsIsValid() {
        Flight candidate = new Flight(2L, "BF212", "LHR", "JFK", now.plus(Duration.ofHours(10)), 2);
        assertThat(RebookingPolicy.violations(original, candidate, now)).isEmpty();
    }

    @Test
    void differentRouteFullFlightIsRejectedWithEveryReason() {
        Flight candidate = new Flight(5L, "BF300", "LHR", "BOS", now.plus(Duration.ofHours(8)), 0);
        assertThat(RebookingPolicy.violations(original, candidate, now))
                .extracting(v -> v.substring(0, v.indexOf(':')))
                .containsExactly("ROUTE_MISMATCH", "NO_SEATS");
    }

    @Test
    void flightBeyondProtectionWindowIsRejected() {
        Flight candidate = new Flight(4L, "BF216", "LHR", "JFK", now.plus(Duration.ofHours(60)), 9);
        assertThat(RebookingPolicy.violations(original, candidate, now)).singleElement()
                .asString().startsWith("OUTSIDE_WINDOW");
    }

    @Test
    void cancelledOrDepartedFlightsAreRejected() {
        Flight cancelled = new Flight(2L, "BF212", "LHR", "JFK", now.plus(Duration.ofHours(10)), 2);
        cancelled.cancel();
        Flight departed = new Flight(3L, "BF208", "LHR", "JFK", now.minus(Duration.ofMinutes(5)), 3);
        assertThat(RebookingPolicy.violations(original, cancelled, now)).singleElement().asString().startsWith("NOT_OPERATING");
        assertThat(RebookingPolicy.violations(original, departed, now)).singleElement().asString().startsWith("ALREADY_DEPARTED");
    }

    @Test
    void onlyCancellationsAndSignificantDelaysTriggerReaccommodation() {
        assertThat(RebookingPolicy.requiresReaccommodation(DisruptionType.CANCELLATION, 0)).isTrue();
        assertThat(RebookingPolicy.requiresReaccommodation(DisruptionType.DELAY, 179)).isFalse();
        assertThat(RebookingPolicy.requiresReaccommodation(DisruptionType.DELAY, 180)).isTrue();
    }
}
