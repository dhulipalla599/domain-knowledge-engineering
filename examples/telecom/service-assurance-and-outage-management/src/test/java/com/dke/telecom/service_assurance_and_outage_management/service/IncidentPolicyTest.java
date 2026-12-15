package com.dke.telecom.service_assurance_and_outage_management.service;

import static org.junit.jupiter.api.Assertions.*;

import com.dke.telecom.service_assurance_and_outage_management.domain.AlarmSeverity;
import com.dke.telecom.service_assurance_and_outage_management.domain.Incident;
import com.dke.telecom.service_assurance_and_outage_management.domain.Priority;
import com.dke.telecom.service_assurance_and_outage_management.service.IncidentPolicy.Correlation;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IncidentPolicyTest {

    private static final Instant NOW = Instant.parse("2026-12-15T14:00:00Z");
    private final IncidentPolicy policy = new IncidentPolicy(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void priorityDependsOnCustomerImpactNotJustSeverity() {
        assertEquals(Priority.P1, policy.priorityFor(AlarmSeverity.CRITICAL, 4200));
        assertEquals(Priority.P2, policy.priorityFor(AlarmSeverity.CRITICAL, 25));
        assertEquals(Priority.P2, policy.priorityFor(AlarmSeverity.MAJOR, 350));
        assertEquals(Priority.P3, policy.priorityFor(AlarmSeverity.MAJOR, 40));
    }

    @Test
    void alarmFromTheFutureBeyondSkewIsRejected() {
        policy.checkEventTime(NOW.plusSeconds(240));
        AssuranceRuleViolation e = assertThrows(AssuranceRuleViolation.class,
                () -> policy.checkEventTime(NOW.plusSeconds(600)));
        assertEquals("INVALID_EVENT_TIME", e.getCode());
    }

    @Test
    void correlatesIntoOpenIncidentAndReopensOnlyInsideFlapWindow() {
        Instant detected = NOW.minusSeconds(3600);
        Incident open = new Incident("SITE-NW-0142", Priority.P2, 4200, detected);
        assertEquals(Correlation.NEW_INCIDENT, policy.decide(Optional.empty(), NOW));
        assertEquals(Correlation.CORRELATED, policy.decide(Optional.of(open), NOW));

        Incident restored = new Incident("SITE-NW-0142", Priority.P2, 4200, detected);
        Instant restoredAt = NOW.minusSeconds(1200);
        restored.restore("POWER_MAINS_FAILURE", restoredAt);
        assertEquals(Correlation.REOPENED, policy.decide(Optional.of(restored), NOW));
        assertEquals(Correlation.CORRELATED, policy.decide(Optional.of(restored), restoredAt.minusSeconds(60)));
        assertEquals(Correlation.NEW_INCIDENT,
                policy.decide(Optional.of(restored), restoredAt.plus(IncidentPolicy.FLAP_WINDOW).plusSeconds(1)));
    }
}
