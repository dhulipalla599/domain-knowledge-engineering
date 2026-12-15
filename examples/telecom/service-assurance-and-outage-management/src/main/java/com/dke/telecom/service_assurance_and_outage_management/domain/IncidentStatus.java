package com.dke.telecom.service_assurance_and_outage_management.domain;

import java.util.Map;
import java.util.Set;

/** Lifecycle of a network incident (outage). */
public enum IncidentStatus {
    DETECTED, ACKNOWLEDGED, RESTORED, CLOSED;

    private static final Map<IncidentStatus, Set<IncidentStatus>> ALLOWED = Map.of(
            DETECTED, Set.of(ACKNOWLEDGED, RESTORED),
            ACKNOWLEDGED, Set.of(RESTORED),
            RESTORED, Set.of(DETECTED, CLOSED),   // RESTORED -> DETECTED is a reopen (flapping)
            CLOSED, Set.of());

    public boolean canMoveTo(IncidentStatus target) {
        return ALLOWED.get(this).contains(target);
    }

    public boolean isOpen() {
        return this == DETECTED || this == ACKNOWLEDGED;
    }
}
