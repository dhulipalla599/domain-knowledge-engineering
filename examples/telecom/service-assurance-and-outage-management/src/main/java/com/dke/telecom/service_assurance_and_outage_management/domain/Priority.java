package com.dke.telecom.service_assurance_and_outage_management.domain;

/** Business priority of an incident; P1 is the most urgent. */
public enum Priority {
    P1, P2, P3;

    public boolean isHigherThan(Priority other) {
        return this.ordinal() < other.ordinal();
    }
}
