package com.dke.airline.irregular_operations_irops_and_rebooking.domain;

/** Operational status of a flight leg. A DELAYED flight still operates; a CANCELLED one does not. */
public enum FlightStatus {
    SCHEDULED, DELAYED, CANCELLED
}
