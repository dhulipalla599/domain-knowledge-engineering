package com.dke.telecom.service_assurance_and_outage_management.service;

import com.dke.telecom.service_assurance_and_outage_management.domain.AlarmSeverity;
import com.dke.telecom.service_assurance_and_outage_management.domain.Incident;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentStatus;
import com.dke.telecom.service_assurance_and_outage_management.domain.Priority;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Pure correlation, priority and timing rules: no I/O, so they are unit-testable. */
@Component
public class IncidentPolicy {

    public enum Correlation { NEW_INCIDENT, CORRELATED, REOPENED, DUPLICATE }

    static final Duration MAX_CLOCK_SKEW = Duration.ofMinutes(5);
    static final Duration FLAP_WINDOW = Duration.ofMinutes(30);
    static final int MASS_OUTAGE_SUBSCRIBERS = 1000;
    static final int SIGNIFICANT_SUBSCRIBERS = 100;

    private final Clock clock;

    public IncidentPolicy(Clock clock) {
        this.clock = clock;
    }

    /** Element clocks drift; an alarm too far in the future would corrupt outage durations. */
    public void checkEventTime(Instant raisedAt) {
        Instant latestAllowed = clock.instant().plus(MAX_CLOCK_SKEW);
        if (raisedAt.isAfter(latestAllowed)) {
            throw new AssuranceRuleViolation("INVALID_EVENT_TIME",
                    "Alarm raisedAt " + raisedAt + " is more than " + MAX_CLOCK_SKEW.toMinutes()
                            + " minutes in the future");
        }
    }

    /** Priority comes from customer impact, not from alarm severity alone. */
    public Priority priorityFor(AlarmSeverity severity, int impactedSubscribers) {
        if (severity == AlarmSeverity.CRITICAL && impactedSubscribers >= MASS_OUTAGE_SUBSCRIBERS) {
            return Priority.P1;
        }
        if (severity == AlarmSeverity.CRITICAL
                || (severity == AlarmSeverity.MAJOR && impactedSubscribers >= SIGNIFICANT_SUBSCRIBERS)) {
            return Priority.P2;
        }
        return Priority.P3;
    }

    /** One open incident per site; a fault that returns within the flap window reopens the old one. */
    public Correlation decide(Optional<Incident> candidate, Instant raisedAt) {
        if (candidate.isEmpty()) {
            return Correlation.NEW_INCIDENT;
        }
        Incident incident = candidate.get();
        if (incident.getStatus().isOpen()) {
            return Correlation.CORRELATED;
        }
        if (incident.getStatus() == IncidentStatus.RESTORED) {
            Instant restoredAt = incident.getRestoredAt();
            if (raisedAt.isBefore(restoredAt)) {
                return Correlation.CORRELATED;          // late alarm from before the fix: attach, do not reopen
            }
            if (!raisedAt.isAfter(restoredAt.plus(FLAP_WINDOW))) {
                return Correlation.REOPENED;
            }
        }
        return Correlation.NEW_INCIDENT;
    }
}
